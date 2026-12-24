package rs.ac.uns.ftn.siit.recepti.repository;

import jakarta.persistence.criteria.Join;
import jakarta.persistence.criteria.Root;
import jakarta.persistence.criteria.Subquery;
import org.springframework.data.jpa.domain.Specification;
import rs.ac.uns.ftn.siit.recepti.model.KorakPripreme;
import rs.ac.uns.ftn.siit.recepti.model.Namirnica;
import rs.ac.uns.ftn.siit.recepti.model.Recept;
import rs.ac.uns.ftn.siit.recepti.model.StavkaRecepta;
import rs.ac.uns.ftn.siit.recepti.model.enums.TipPripreme;

import java.util.Collection;
import java.util.Locale;

//Delovi upita za pretragu recepata (S2-01 - S2-03). Svaki metod vraca jedan uslov, a servis spaja samo one koje
//je korisnik izabrao, pa se filteri slobodno kombinuju.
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

    //Tip jela je jedan po receptu, pa je dovoljno da bude medju izabranima (S2-02)
    public static Specification<Recept> tipJelaJedanOd(Collection<Long> ids) {
        return (recept, upit, cb) -> recept.get("tipJela").get("id").in(ids);
    }

    //Recept ima bar jedan od izabranih tipova obroka (S2-02)
    public static Specification<Recept> tipObrokaJedanOd(Collection<Long> ids) {
        return imaBarJedan("tipoviObroka", ids);
    }

    //Recept ima bar jedan od izabranih tipova ishrane (S2-02)
    public static Specification<Recept> tipIshraneJedanOd(Collection<Long> ids) {
        return imaBarJedan("tipoviIshrane", ids);
    }

    //Bar jedan (neobrisan) korak recepta ima neki od izabranih tipova pripreme (S2-02)
    public static Specification<Recept> tipPripremeJedanOd(Collection<TipPripreme> tipovi) {
        return (recept, upit, cb) -> {
            Subquery<Long> podupit = upit.subquery(Long.class);
            Root<KorakPripreme> korak = podupit.from(KorakPripreme.class);
            podupit.select(korak.get("id")).where(
                    cb.equal(korak.get("recept"), recept),
                    cb.isFalse(korak.get("obrisan")),
                    korak.get("tipPripreme").in(tipovi));
            return cb.exists(podupit);
        };
    }

    //Ukupno vreme pripreme u minutima je u zadatom opsegu; granica koja nije zadata se ne proverava (S2-02)
    public static Specification<Recept> vremeIzmedju(Integer od, Integer doMinuta) {
        return (recept, upit, cb) -> {
            if (od != null && doMinuta != null) {
                return cb.between(recept.get("ukupnoVremePripremeMin"), od, doMinuta);
            }
            return od != null
                    ? cb.greaterThanOrEqualTo(recept.get("ukupnoVremePripremeMin"), od)
                    : cb.lessThanOrEqualTo(recept.get("ukupnoVremePripremeMin"), doMinuta);
        };
    }

    //Nijedan sastojak recepta nema namirnicu sa nekim od izabranih alergena (S2-03).
    //Alergeni se ne cuvaju uz recept, nego se odredjuju iz namirnica, isto kao na kartici i stranici recepta:
    //NOT EXISTS (sastojak ovog recepta cija namirnica ima izabrani alergen)
    public static Specification<Recept> bezAlergena(Collection<Long> ids) {
        return (recept, upit, cb) -> {
            Subquery<Long> podupit = upit.subquery(Long.class);
            Root<StavkaRecepta> sastojak = podupit.from(StavkaRecepta.class);
            Join<StavkaRecepta, Namirnica> namirnica = sastojak.join("namirnica");
            Join<Namirnica, ?> alergen = namirnica.join("alergeni");
            podupit.select(sastojak.get("id")).where(
                    cb.equal(sastojak.get("recept"), recept),
                    alergen.get("id").in(ids));
            return cb.not(cb.exists(podupit));
        };
    }

    //Za veze vise-na-vise: postoji (EXISTS) bar jedan povezani tip sa id-jem iz liste.
    //Podupit umesto obicnog join-a, da se recept ne bi ponovio u rezultatu kad ima vise izabranih tipova.
    private static Specification<Recept> imaBarJedan(String veza, Collection<Long> ids) {
        return (recept, upit, cb) -> {
            Subquery<Long> podupit = upit.subquery(Long.class);
            Root<Recept> isti = podupit.from(Recept.class);
            Join<Recept, ?> tip = isti.join(veza);
            podupit.select(isti.get("id")).where(
                    cb.equal(isti, recept),
                    tip.get("id").in(ids));
            return cb.exists(podupit);
        };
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