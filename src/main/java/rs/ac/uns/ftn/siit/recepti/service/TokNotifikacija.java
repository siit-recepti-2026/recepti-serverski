package rs.ac.uns.ftn.siit.recepti.service;

import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.stereotype.Service;
import org.springframework.transaction.event.TransactionalEventListener;
import org.springframework.web.socket.CloseStatus;
import org.springframework.web.socket.SubProtocolCapable;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;
import org.springframework.web.socket.handler.ConcurrentWebSocketSessionDecorator;
import org.springframework.web.socket.handler.TextWebSocketHandler;
import rs.ac.uns.ftn.siit.recepti.dto.NotifikacijaOdgovor;
import tools.jackson.databind.json.JsonMapper;

import java.io.IOException;
import java.time.Instant;
import java.util.List;
import java.util.concurrent.ConcurrentHashMap;

@Service
@RequiredArgsConstructor
public class TokNotifikacija extends TextWebSocketHandler implements SubProtocolCapable {
    private final JsonMapper jsonMapper;
    private final ConcurrentHashMap<String, Veza> veze = new ConcurrentHashMap<>();

    @Override
    public List<String> getSubProtocols() {
        // U odgovoru na handshake se potvrđuje samo javni naziv protokola.
        return List.of("recepti-notifikacije");
    }

    @Override
    public void afterConnectionEstablished(WebSocketSession sesija) throws IOException {
        if (!(sesija.getPrincipal() instanceof JwtAuthenticationToken autentifikacija)
                || !autentifikacija.getToken().hasClaim(JwtService.CLAIM_ID)) {
            sesija.close(CloseStatus.POLICY_VIOLATION);
            return;
        }
        var token = autentifikacija.getToken();
        Instant istek = token.getExpiresAt();
        if (istek == null || !istek.isAfter(Instant.now())) {
            sesija.close(CloseStatus.POLICY_VIOLATION);
            return;
        }
        long primalacId = ((Number) token.getClaim(JwtService.CLAIM_ID)).longValue();
        var veza = new Veza(primalacId, istek, new ConcurrentWebSocketSessionDecorator(sesija, 5_000, 64 * 1024));
        veze.put(sesija.getId(), veza);
        posalji(veza, new Poruka("spremno", null));
    }

    @TransactionalEventListener
    public void objavi(NovaNotifikacija dogadjaj) {
        for (var veza : veze.values()) {
            if (veza.primalacId() == dogadjaj.primalacId()) {
                posalji(veza, new Poruka("notifikacija", dogadjaj.notifikacija()));
            }
        }
    }

    @Scheduled(fixedDelay = 1000)
    public void zatvoriIstekleVeze() {
        for (var veza : veze.values()) {
            if (!veza.istekTokena().isAfter(Instant.now())) {
                zatvori(veza, CloseStatus.POLICY_VIOLATION);
            }
        }
    }

    private void posalji(Veza veza, Poruka poruka) {
        if (!veza.istekTokena().isAfter(Instant.now())) {
            zatvori(veza, CloseStatus.POLICY_VIOLATION);
            return;
        }
        try {
            veza.sesija().sendMessage(new TextMessage(jsonMapper.writeValueAsString(poruka)));
        } catch (IOException | RuntimeException greska) {
            zatvori(veza, CloseStatus.SERVER_ERROR);
        }
    }

    private void zatvori(Veza veza, CloseStatus status) {
        veze.remove(veza.sesija().getId(), veza);
        try {
            veza.sesija().close(status);
        } catch (IOException ignored) {
            // Veza je već uklonjena iz evidencije.
        }
    }

    @Override
    public void afterConnectionClosed(WebSocketSession sesija, CloseStatus status) {
        veze.remove(sesija.getId());
    }

    @Override
    public void handleTransportError(WebSocketSession sesija, Throwable greska) {
        var veza = veze.get(sesija.getId());
        if (veza != null) {
            zatvori(veza, CloseStatus.SERVER_ERROR);
        }
    }

    @Override
    protected void handleTextMessage(WebSocketSession sesija, TextMessage poruka) {
        var veza = veze.get(sesija.getId());
        if (veza != null) {
            zatvori(veza, CloseStatus.POLICY_VIOLATION);
        }
    }

    private record Veza(long primalacId, Instant istekTokena, WebSocketSession sesija) {
    }

    private record Poruka(String dogadjaj, NotifikacijaOdgovor notifikacija) {
    }

    record NovaNotifikacija(long primalacId, NotifikacijaOdgovor notifikacija) {
    }
}
