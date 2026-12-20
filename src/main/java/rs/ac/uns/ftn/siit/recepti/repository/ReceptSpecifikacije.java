package rs.ac.uns.ftn.siit.recepti.repository;

import org.springframework.data.jpa.domain.Specification;
import rs.ac.uns.ftn.siit.recepti.model.Recept;

import java.util.Locale;

//Delovi upita za pretragu recepata (S2-01). Svaki metod vraca jedan uslov, a servis spaja samo one koje
//je korisnik izabrao, pa se filteri slobodno kombinuju. Filteri iz S2-02 i S2-03 dodaju se ovde.
public final class ReceptSpecifikacije {

    //Slova sa kvacicama (mala i velika) i slova kojima se zamenjuju, istim redom
    private static final String SA_KVACICAMA = "čćšžđČĆŠŽĐ";
    private static final String BEZ_KVACICA = "ccszdccszd";

    private ReceptSpecifikacije() {
    }

    //Uklonjeni (logicki obrisani) recepti se nikad ne prikazuju (S1-17, S2-14)
    public static Specification<Recept> vidljiv() {
        return (recept, upit, cb) -> cb.isFalse(recept.get("uklonjen"));
    }

    //Naziv sadrzi uneti tekst, bez obzira na velika i mala slova i na kvacice ("palacinke" nalazi "Palačinke")
    public static Specification<Recept> nazivSadrzi(String tekst) {
        String obrazac = "%" + escapeLike(bezKvacica(tekst)) + "%";
        return (recept, upit, cb) -> cb.like(
                cb.function("translate", String.class,
                        cb.lower(recept.get("naziv")), cb.literal(SA_KVACICAMA), cb.literal(BEZ_KVACICA)),
                obrazac, '\\');
    }

    //Isto pretvaranje kao u bazi: mala slova, pa slova bez kvacica
    static String bezKvacica(String tekst) {
        String rezultat = tekst.toLowerCase(Locale.ROOT);
        for (int i = 0; i < SA_KVACICAMA.length(); i++) {
            rezultat = rezultat.replace(SA_KVACICAMA.charAt(i), BEZ_KVACICA.charAt(i));
        }
        return rezultat;
    }

    //% i _ u unetom tekstu su obicni znakovi, a ne dzokeri LIKE upita
    private static String escapeLike(String tekst) {
        return tekst.replace("\\", "\\\\").replace("%", "\\%").replace("_", "\\_");
    }
}