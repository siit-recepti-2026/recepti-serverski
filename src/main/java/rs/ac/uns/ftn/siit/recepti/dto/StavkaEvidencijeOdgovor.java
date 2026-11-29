package rs.ac.uns.ftn.siit.recepti.dto;

import rs.ac.uns.ftn.siit.recepti.model.StavkaEvidencije;
import rs.ac.uns.ftn.siit.recepti.model.enums.MernaJedinica;

import java.time.LocalDate;

//Stavka evidencije za prikaz; namirnica nosi i vrstu i boju teksta, za prikaz brendiranih namirnica
public record StavkaEvidencijeOdgovor(
        Long id,
        NamirnicaOdgovor namirnica,
        String brend,
        Double kolicina,
        MernaJedinica mernaJedinica,
        LocalDate rokTrajanja) {

    public static StavkaEvidencijeOdgovor od(StavkaEvidencije stavka) {
        return new StavkaEvidencijeOdgovor(
                stavka.getId(),
                NamirnicaOdgovor.od(stavka.getNamirnica()),
                stavka.getBrend(),
                stavka.getKolicina(),
                stavka.getMernaJedinica(),
                stavka.getRokTrajanja());
    }
}