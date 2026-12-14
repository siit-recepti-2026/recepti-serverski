package rs.ac.uns.ftn.siit.recepti.dto;

import rs.ac.uns.ftn.siit.recepti.model.Komentar;
import rs.ac.uns.ftn.siit.recepti.model.Recept;

//Gde se nalazi prijavljeni sadrzaj: recept i, za komentar ili fotografiju uz komentar, komentar.
//Autor je korisnik ciji je sadrzaj (autor recepta ili komentara). Koristi se za link iz prijave (S2-13).
public record MestoSadrzaja(Long receptId, String nazivRecepta, Long komentarId, String autor) {

    public static final MestoSadrzaja NEPOZNATO = new MestoSadrzaja(null, null, null, null);

    public static MestoSadrzaja recepta(Recept recept) {
        return new MestoSadrzaja(recept.getId(), recept.getNaziv(), null, recept.getAutor().getKorisnickoIme());
    }

    public static MestoSadrzaja komentara(Komentar komentar) {
        Recept recept = komentar.getRecept();
        return new MestoSadrzaja(recept.getId(), recept.getNaziv(), komentar.getId(),
                komentar.getAutor().getKorisnickoIme());
    }
}