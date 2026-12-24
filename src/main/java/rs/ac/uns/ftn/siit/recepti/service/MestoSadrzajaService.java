package rs.ac.uns.ftn.siit.recepti.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import rs.ac.uns.ftn.siit.recepti.dto.MestoSadrzaja;
import rs.ac.uns.ftn.siit.recepti.model.Fotografija;
import rs.ac.uns.ftn.siit.recepti.model.Prijava;
import rs.ac.uns.ftn.siit.recepti.repository.ReceptRepository;

//Odredjuje recept (i komentar) na kom se nalazi prijavljeni sadrzaj, da bi se iz prijave otvorio na pravom mestu (S2-13).
//Poziva se iz servisa koji su vec u transakciji, pa lenje veze mogu da se ucitaju.
@Service
@RequiredArgsConstructor
public class MestoSadrzajaService {

    private final ReceptRepository receptRepository;

    public MestoSadrzaja odredi(Prijava prijava) {
        if (prijava.getPrijavljenKomentar() != null) {
            return MestoSadrzaja.komentara(prijava.getPrijavljenKomentar());
        }
        if (prijava.getPrijavljenRecept() != null) {
            return MestoSadrzaja.recepta(prijava.getPrijavljenRecept());
        }
        return fotografije(prijava.getPrijavljenaFotografija());
    }

    //Opis prijavljenog sadrzaja za poruku u notifikaciji, npr. "recepta „Proja“" ili "komentara na receptu „Pica margarita“"
    public String opis(Prijava prijava, MestoSadrzaja mesto) {
        String sadrzaj = prijava.getPrijavljenRecept() != null ? "recepta"
                : prijava.getPrijavljenKomentar() != null ? "komentara" : "fotografije";
        if (mesto.nazivRecepta() == null) {
            return sadrzaj;
        }
        return prijava.getPrijavljenRecept() != null
                ? sadrzaj + " „" + mesto.nazivRecepta() + "“"
                : sadrzaj + " na receptu „" + mesto.nazivRecepta() + "“";
    }

    //Fotografija moze biti uz komentar, dodatna fotografija recepta, fotografija koraka ili glavna fotografija recepta
    private MestoSadrzaja fotografije(Fotografija fotografija) {
        if (fotografija.getKomentar() != null) {
            return MestoSadrzaja.komentara(fotografija.getKomentar());
        }
        if (fotografija.getReceptDodatne() != null) {
            return MestoSadrzaja.recepta(fotografija.getReceptDodatne());
        }
        if (fotografija.getKorak() != null) {
            return MestoSadrzaja.recepta(fotografija.getKorak().getRecept());
        }
        //Za glavnu fotografiju veza postoji samo u receptu, pa se recept trazi upitom
        return receptRepository.findFirstByGlavnaFotografijaId(fotografija.getId())
                .map(MestoSadrzaja::recepta)
                .orElse(MestoSadrzaja.NEPOZNATO);
    }
}