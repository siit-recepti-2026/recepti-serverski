package rs.ac.uns.ftn.siit.recepti.dto;

import rs.ac.uns.ftn.siit.recepti.model.Alergen;

//Jedan alergen iz predefinisane liste, za izbor u filteru pretrage (S2-03)
public record AlergenOdgovor(Long id, String naziv) {

    public static AlergenOdgovor od(Alergen alergen) {
        return new AlergenOdgovor(alergen.getId(), alergen.getNaziv());
    }
}