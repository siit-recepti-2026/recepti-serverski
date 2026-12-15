package rs.ac.uns.ftn.siit.recepti.dto;

import rs.ac.uns.ftn.siit.recepti.model.Fotografija;
import rs.ac.uns.ftn.siit.recepti.model.Komentar;
import rs.ac.uns.ftn.siit.recepti.model.Prijava;
import rs.ac.uns.ftn.siit.recepti.model.enums.StatusPrijave;
import rs.ac.uns.ftn.siit.recepti.model.enums.VrstaSadrzaja;

import java.time.LocalDateTime;

//Jedna prijava korisnika: sta je prijavljeno, zasto, kada i u kom je statusu.
//Recept i komentar su mesto gde se sadrzaj nalazi, pa i fotografija moze da se otvori na pravom mestu (S2-13).
public record PrijavaSadrzajaOdgovor(
        Long id,
        VrstaSadrzaja vrsta,
        Long receptId,
        String nazivRecepta,
        String fotografija,
        Long fotografijaId,
        String komentar,
        Long komentarId,
        String razlog,
        LocalDateTime datumPodnosenja,
        StatusPrijave status,
        String razlogOdbijanja) {

    public static PrijavaSadrzajaOdgovor od(Prijava prijava, MestoSadrzaja mesto) {
        Komentar komentar = prijava.getPrijavljenKomentar();
        Fotografija fotografija = prijava.getPrijavljenaFotografija();
        return new PrijavaSadrzajaOdgovor(
                prijava.getId(),
                vrsta(prijava),
                mesto.receptId(),
                mesto.nazivRecepta(),
                fotografija != null ? fotografija.getUrl() : null,
                fotografija != null ? fotografija.getId() : null,
                komentar != null ? komentar.getTekst() : null,
                mesto.komentarId(),
                prijava.getRazlog(),
                prijava.getDatumPodnosenja(),
                prijava.getStatus(),
                prijava.getRazlogOdbijanja());
    }

    //Koristi je i pregled prijava za administratora
    public static VrstaSadrzaja vrsta(Prijava prijava) {
        if (prijava.getPrijavljenKomentar() != null) {
            return VrstaSadrzaja.KOMENTAR;
        }
        if (prijava.getPrijavljenaFotografija() != null) {
            return VrstaSadrzaja.FOTOGRAFIJA;
        }
        return VrstaSadrzaja.RECEPT;
    }
}