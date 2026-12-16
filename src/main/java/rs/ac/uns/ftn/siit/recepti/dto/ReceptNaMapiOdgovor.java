package rs.ac.uns.ftn.siit.recepti.dto;

import rs.ac.uns.ftn.siit.recepti.model.Lokacija;
import rs.ac.uns.ftn.siit.recepti.model.Recept;

public record ReceptNaMapiOdgovor(Long id, String naziv, String drzava, String region, String grad,
                                double geografskaSirina, double geografskaDuzina) {

    public static ReceptNaMapiOdgovor od(Recept recept, Lokacija lokacija) {
        return new ReceptNaMapiOdgovor(recept.getId(), recept.getNaziv(), lokacija.getDrzava(),
                lokacija.getRegion(), lokacija.getGrad(),
                lokacija.getGeografskaSirina(), lokacija.getGeografskaDuzina());
    }
}
