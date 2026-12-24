package rs.ac.uns.ftn.siit.recepti.dto;

import rs.ac.uns.ftn.siit.recepti.model.Fotografija;
import rs.ac.uns.ftn.siit.recepti.model.Komentar;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

//Komentar sa odgovorima; autorSlika je putanja profilne slike autora ili null (S2-09), fotografije su uz komentar (S2-10)
public record KomentarOdgovor(
        Long id,
        String tekst,
        List<SlikaOdgovor> fotografije,
        String autor,
        String autorSlika,
        LocalDateTime datumObjave,
        LocalDateTime datumIzmene,
        Long roditeljId,
        List<KomentarOdgovor> odgovori
) {

    //Odgovori se popunjavaju posle, kad servis slozi stablo
    public static KomentarOdgovor od(Komentar komentar) {
        Fotografija slika = komentar.getAutor().getProfilnaSlika();
        String autorSlika = slika != null && !slika.isUklonjena() ? slika.getUrl() : null;
        return new KomentarOdgovor(
                komentar.getId(),
                komentar.getTekst(),
                komentar.getFotografije().stream()
                        .filter(f -> !f.isUklonjena())
                        .sorted(Comparator.comparing(Fotografija::getId))
                        .map(SlikaOdgovor::od)
                        .toList(),
                komentar.getAutor().getKorisnickoIme(),
                autorSlika,
                komentar.getDatumObjave(),
                komentar.getDatumIzmene(),
                komentar.getRoditelj() != null ? komentar.getRoditelj().getId() : null,
                new ArrayList<>());
    }
}