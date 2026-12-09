package rs.ac.uns.ftn.siit.recepti.dto;

import rs.ac.uns.ftn.siit.recepti.model.PredlogKategorije;
import rs.ac.uns.ftn.siit.recepti.model.enums.StatusPredloga;

public record DetaljiPredlogaKategorije(
        String element, String predlozeniNaziv, String objasnjenje, StatusPredloga status,
        String usvojenaKategorija, String odgovorAdministratora
) {
    public static DetaljiPredlogaKategorije od(PredlogKategorije predlog) {
        var kategorija = predlog.getUsvojenaKategorija();
        return new DetaljiPredlogaKategorije(
                predlog.getElement(), predlog.getPredlozeniNaziv(), predlog.getObjasnjenje(),
                predlog.getStatus(), kategorija == null ? null : kategorija.getNaziv(),
                predlog.getOdgovorAdministratora());
    }
}
