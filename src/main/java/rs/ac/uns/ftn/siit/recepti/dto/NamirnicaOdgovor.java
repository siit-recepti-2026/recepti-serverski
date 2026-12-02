package rs.ac.uns.ftn.siit.recepti.dto;

import rs.ac.uns.ftn.siit.recepti.model.Namirnica;
import rs.ac.uns.ftn.siit.recepti.model.enums.MernaJedinica;
import rs.ac.uns.ftn.siit.recepti.model.enums.VrstaNamirnice;

//Namirnica iz predefinisane liste, za izbor u formama (evidencija, pretraga, predlog kategorije)
public record NamirnicaOdgovor(
        Long id,
        String naziv,
        VrstaNamirnice vrsta,
        String bojaTeksta,
        MernaJedinica podrazumevanaJedinica,
        boolean dozvoljenaBezKolicine) {

    public static NamirnicaOdgovor od(Namirnica namirnica) {
        return new NamirnicaOdgovor(
                namirnica.getId(),
                namirnica.getNaziv(),
                namirnica.getVrsta(),
                namirnica.getBojaTeksta(),
                namirnica.getPodrazumevanaJedinica(),
                namirnica.isDozvoljenaBezKolicine());
    }
}