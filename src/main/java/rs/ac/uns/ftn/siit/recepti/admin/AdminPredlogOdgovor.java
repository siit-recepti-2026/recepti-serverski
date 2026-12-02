package rs.ac.uns.ftn.siit.recepti.admin;

import rs.ac.uns.ftn.siit.recepti.model.PredlogKategorije;
import rs.ac.uns.ftn.siit.recepti.model.enums.StatusPredloga;

import java.time.LocalDateTime;

public record AdminPredlogOdgovor(
        Long id,
        String element,
        String predlozeniNaziv,
        String objasnjenje,
        String podnosilac,
        LocalDateTime datumPodnosenja,
        StatusPredloga status,
        String usvojenaKategorija,
        String odgovorAdministratora
) {
    static AdminPredlogOdgovor od(PredlogKategorije predlog) {
        var kategorija = predlog.getUsvojenaKategorija();
        return new AdminPredlogOdgovor(predlog.getId(), predlog.getElement(), predlog.getPredlozeniNaziv(),
                predlog.getObjasnjenje(), predlog.getPodnosilac().getKorisnickoIme(), predlog.getDatumPodnosenja(),
                predlog.getStatus(), kategorija == null ? null : kategorija.getNaziv(),
                predlog.getOdgovorAdministratora());
    }
}
