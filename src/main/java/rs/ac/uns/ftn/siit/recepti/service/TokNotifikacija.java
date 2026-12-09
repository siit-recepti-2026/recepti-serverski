package rs.ac.uns.ftn.siit.recepti.service;

import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.transaction.event.TransactionalEventListener;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;
import rs.ac.uns.ftn.siit.recepti.dto.NotifikacijaOdgovor;

import java.io.IOException;
import java.time.Duration;
import java.time.Instant;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class TokNotifikacija {
    private static final long TRAJANJE_TOKA_MS = 45_000;
    private final ConcurrentHashMap<Long, Set<SseEmitter>> veze = new ConcurrentHashMap<>();

    public SseEmitter otvori(long primalacId, Instant istekTokena) {
        long trajanje = istekTokena == null ? TRAJANJE_TOKA_MS
                : Math.clamp(Duration.between(Instant.now(), istekTokena).toMillis(), 1, TRAJANJE_TOKA_MS);
        var veza = new SseEmitter(trajanje);
        veza.onCompletion(() -> ukloni(primalacId, veza));
        veza.onError(greska -> ukloni(primalacId, veza));
        veza.onTimeout(() -> {
            ukloni(primalacId, veza);
            veza.complete();
        });
        veze.compute(primalacId, (id, postojece) -> {
            var primaoci = postojece == null ? ConcurrentHashMap.<SseEmitter>newKeySet() : postojece;
            primaoci.add(veza);
            return primaoci;
        });
        posalji(primalacId, veza, SseEmitter.event().name("spremno").data("ok"));
        return veza;
    }

    @TransactionalEventListener
    public void objavi(NovaNotifikacija dogadjaj) {
        long primalacId = dogadjaj.primalacId();
        for (var veza : veze.getOrDefault(primalacId, Set.of())) {
            posalji(primalacId, veza, SseEmitter.event().name("notifikacija")
                    .data(dogadjaj.notifikacija(), MediaType.APPLICATION_JSON));
        }
    }

    private void posalji(long primalacId, SseEmitter veza, SseEmitter.SseEventBuilder dogadjaj) {
        try {
            veza.send(dogadjaj);
        } catch (IOException | IllegalStateException greska) {
            ukloni(primalacId, veza);
            veza.completeWithError(greska);
        }
    }

    private void ukloni(long primalacId, SseEmitter veza) {
        veze.computeIfPresent(primalacId, (id, postojece) -> {
            postojece.remove(veza);
            return postojece.isEmpty() ? null : postojece;
        });
    }

    record NovaNotifikacija(long primalacId, NotifikacijaOdgovor notifikacija) {
    }
}
