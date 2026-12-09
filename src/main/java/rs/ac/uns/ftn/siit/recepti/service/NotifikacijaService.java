package rs.ac.uns.ftn.siit.recepti.service;

import lombok.RequiredArgsConstructor;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import rs.ac.uns.ftn.siit.recepti.dto.NotifikacijaOdgovor;
import rs.ac.uns.ftn.siit.recepti.model.Notifikacija;
import rs.ac.uns.ftn.siit.recepti.repository.NotifikacijaRepository;

@Service
@RequiredArgsConstructor
public class NotifikacijaService {
    private final NotifikacijaRepository notifikacije;
    private final ApplicationEventPublisher dogadjaji;

    @Transactional
    public void sacuvaj(Notifikacija notifikacija) {
        var sacuvana = notifikacije.save(notifikacija);
        var odgovor = new NotifikacijaOdgovor(sacuvana.getId(), sacuvana.getNaslov(),
                sacuvana.getPoruka(), sacuvana.getVremeKreiranja(), sacuvana.isProcitana(),
                sacuvana.getTip(), sacuvana.getIdSadrzaja());
        dogadjaji.publishEvent(new TokNotifikacija.NovaNotifikacija(sacuvana.getPrimalac().getId(), odgovor));
    }
}
