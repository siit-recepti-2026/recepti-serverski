package rs.ac.uns.ftn.siit.recepti.dto;

import rs.ac.uns.ftn.siit.recepti.model.Fotografija;
import rs.ac.uns.ftn.siit.recepti.model.Komentar;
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
        String komentar,
        Long komentarId,
        String razlog,
        LocalDateTime datumPodnosenja,
        StatusPrijave status,
        String razlogOdbijanja) {

    public static PrijavaSadrzajaOdgovor od(Prijava prijava) {
        Komentar komentar = prijava.getPrijavljenKomentar();
        Fotografija fotografija = prijava.getPrijavljenaFotografija();
        //Za komentar se vraca i recept na kom je napisan, da bi mogao da se otvori
        Recept recept = komentar != null ? komentar.getRecept() : prijava.getPrijavljenRecept();
        return new PrijavaSadrzajaOdgovor(
                prijava.getId(),
                vrsta(prijava),
                recept != null ? recept.getId() : null,
                recept != null ? recept.getNaziv() : null,
                fotografija != null ? fotografija.getUrl() : null,
                komentar != null ? komentar.getTekst() : null,
                komentar != null ? komentar.getId() : null,
                prijava.getRazlog(),
                prijava.getDatumPodnosenja(),
                prijava.getStatus(),
                prijava.getRazlogOdbijanja());
    }

    private static VrstaSadrzaja vrsta(Prijava prijava) {
        if (prijava.getPrijavljenKomentar() != null) {
            return VrstaSadrzaja.KOMENTAR;
        }
        if (prijava.getPrijavljenaFotografija() != null) {
            return VrstaSadrzaja.FOTOGRAFIJA;
        }
        return VrstaSadrzaja.RECEPT;
    }
}