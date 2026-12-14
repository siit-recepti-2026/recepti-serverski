package rs.ac.uns.ftn.siit.recepti.dto;

import rs.ac.uns.ftn.siit.recepti.model.Komentar;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

//Komentar sa svojim odgovorima (stablo); odgovori su ugnezdeni na isti nacin
public record KomentarOdgovor(
        Long id,
        String tekst,
        String autor,
        LocalDateTime datumObjave,
        LocalDateTime datumIzmene,
        Long roditeljId,
        List<KomentarOdgovor> odgovori) {

    //Bez odgovora; servis ih dodaje dok slaze stablo
    public static KomentarOdgovor od(Komentar komentar) {
        return new KomentarOdgovor(
                komentar.getId(),
                komentar.getTekst(),
                komentar.getAutor().getKorisnickoIme(),
                komentar.getDatumObjave(),
                komentar.getDatumIzmene(),
                komentar.getRoditelj() != null ? komentar.getRoditelj().getId() : null,
                new ArrayList<>());
    }
}