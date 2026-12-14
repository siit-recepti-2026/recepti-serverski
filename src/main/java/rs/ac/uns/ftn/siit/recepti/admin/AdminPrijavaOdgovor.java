package rs.ac.uns.ftn.siit.recepti.admin;

import rs.ac.uns.ftn.siit.recepti.dto.MestoSadrzaja;
import rs.ac.uns.ftn.siit.recepti.dto.PrijavaSadrzajaOdgovor;
import rs.ac.uns.ftn.siit.recepti.model.Fotografija;
import rs.ac.uns.ftn.siit.recepti.model.Komentar;
import rs.ac.uns.ftn.siit.recepti.model.Prijava;
import rs.ac.uns.ftn.siit.recepti.model.Recept;
import rs.ac.uns.ftn.siit.recepti.model.enums.StatusPrijave;
import rs.ac.uns.ftn.siit.recepti.model.enums.VrstaSadrzaja;

import java.time.LocalDateTime;

//Prijava kako je vidi administrator: prijavljeni sadrzaj, gde se nalazi, ciji je, ko ga je prijavio i zasto (S2-13)
public record AdminPrijavaOdgovor(
        Long id,
        VrstaSadrzaja vrsta,
        Long receptId,
        String nazivRecepta,
        Long komentarId,
        String komentar,
        Long fotografijaId,
        String fotografija,
        String autorSadrzaja,
        boolean sadrzajUklonjen,
        String razlog,
        String podnosilac,
        LocalDateTime datumPodnosenja,
        StatusPrijave status,
        String razlogOdbijanja,
        LocalDateTime datumObrade
) {
    static AdminPrijavaOdgovor od(Prijava prijava, MestoSadrzaja mesto) {
        Recept recept = prijava.getPrijavljenRecept();
        Komentar komentar = prijava.getPrijavljenKomentar();
        Fotografija fotografija = prijava.getPrijavljenaFotografija();
        return new AdminPrijavaOdgovor(
                prijava.getId(),
                PrijavaSadrzajaOdgovor.vrsta(prijava),
                mesto.receptId(),
                mesto.nazivRecepta(),
                mesto.komentarId(),
                komentar != null ? komentar.getTekst() : null,
                fotografija != null ? fotografija.getId() : null,
                fotografija != null ? fotografija.getUrl() : null,
                mesto.autor(),
                uklonjen(recept, komentar, fotografija),
                prijava.getRazlog(),
                prijava.getPodnosilac().getKorisnickoIme(),
                prijava.getDatumPodnosenja(),
                prijava.getStatus(),
                prijava.getRazlogOdbijanja(),
                prijava.getDatumObrade());
    }

    //Sadrzaj je mozda vec uklonjen (odlukom o drugoj prijavi ili ga je autor obrisao)
    private static boolean uklonjen(Recept recept, Komentar komentar, Fotografija fotografija) {
        if (recept != null) {
            return recept.isUklonjen();
        }
        if (komentar != null) {
            return komentar.isUklonjen();
        }
        return fotografija.isUklonjena();
    }
}