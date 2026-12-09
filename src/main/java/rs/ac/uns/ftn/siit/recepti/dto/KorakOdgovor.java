package rs.ac.uns.ftn.siit.recepti.dto;

import rs.ac.uns.ftn.siit.recepti.model.Fotografija;
import rs.ac.uns.ftn.siit.recepti.model.KorakPripreme;
import rs.ac.uns.ftn.siit.recepti.model.enums.TipPripreme;

import java.util.List;

//Jedan korak pripreme na stranici recepta; trajanje je prazno kod pripreme bez termicke obrade
public record KorakOdgovor(
        int redniBroj,
        String naslov,
        String opis,
        TipPripreme tipPripreme,
        Integer trajanjeMin,
        List<SlikaOdgovor> fotografije) {

    public static KorakOdgovor od(KorakPripreme korak) {
        return new KorakOdgovor(
                korak.getRedniBroj(),
                korak.getNaslov(),
                korak.getOpis(),
                korak.getTipPripreme(),
                korak.getTrajanjeMin(),
                korak.getFotografije().stream()
                        .filter(fotografija -> !fotografija.isUklonjena())
                        .map(SlikaOdgovor::od)
                        .toList());
    }
}
