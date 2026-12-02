package rs.ac.uns.ftn.siit.recepti.dto;

import rs.ac.uns.ftn.siit.recepti.model.Alergen;
import rs.ac.uns.ftn.siit.recepti.model.Namirnica;
import rs.ac.uns.ftn.siit.recepti.model.StavkaRecepta;
import rs.ac.uns.ftn.siit.recepti.model.enums.MernaJedinica;
import rs.ac.uns.ftn.siit.recepti.model.enums.VrstaNamirnice;

import java.util.List;

//Jedan sastojak na stranici recepta. Kolicina i jedinica su prazne kod namirnica "po ukusu",
//a brendirana namirnica ima svoju boju teksta kojom se razlikuje od genericke.
public record SastojakOdgovor(
        Long namirnicaId,
        String naziv,
        Double kolicina,
        MernaJedinica mernaJedinica,
        VrstaNamirnice vrsta,
        String bojaTeksta,
        List<String> alergeni) {

    public static SastojakOdgovor od(StavkaRecepta stavka) {
        Namirnica namirnica = stavka.getNamirnica();
        return new SastojakOdgovor(
                namirnica.getId(),
                namirnica.getNaziv(),
                stavka.getKolicina(),
                stavka.getMernaJedinica(),
                namirnica.getVrsta(),
                namirnica.getBojaTeksta(),
                namirnica.getAlergeni().stream().map(Alergen::getNaziv).sorted().toList());
    }
}
