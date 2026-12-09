package rs.ac.uns.ftn.siit.recepti.dto;

import rs.ac.uns.ftn.siit.recepti.model.Fotografija;
import rs.ac.uns.ftn.siit.recepti.model.Prijava;
import rs.ac.uns.ftn.siit.recepti.model.Recept;
import rs.ac.uns.ftn.siit.recepti.model.enums.StatusPrijave;
import rs.ac.uns.ftn.siit.recepti.model.enums.VrstaSadrzaja;

import java.time.LocalDateTime;

//Jedna prijava korisnika: sta je prijavljeno, zasto, kada i u kom je statusu
public record PrijavaSadrzajaOdgovor(
        Long id,
        VrstaSadrzaja vrsta,
        Long receptId,
        String nazivRecepta,
        String fotografija,
        String razlog,
        LocalDateTime datumPodnosenja,
        StatusPrijave status,
        String razlogOdbijanja) {

    public static PrijavaSadrzajaOdgovor od(Prijava prijava) {
        Recept recept = prijava.getPrijavljenRecept();
        Fotografija fotografija = prijava.getPrijavljenaFotografija();
        return new PrijavaSadrzajaOdgovor(
                prijava.getId(),
                recept != null ? VrstaSadrzaja.RECEPT : VrstaSadrzaja.FOTOGRAFIJA,
                recept != null ? recept.getId() : null,
                recept != null ? recept.getNaziv() : null,
                fotografija != null ? fotografija.getUrl() : null,
                prijava.getRazlog(),
                prijava.getDatumPodnosenja(),
                prijava.getStatus(),
                prijava.getRazlogOdbijanja());
    }
}