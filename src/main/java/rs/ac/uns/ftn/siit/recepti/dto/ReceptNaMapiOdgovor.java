package rs.ac.uns.ftn.siit.recepti.dto;

import rs.ac.uns.ftn.siit.recepti.model.Lokacija;
import rs.ac.uns.ftn.siit.recepti.model.Recept;

public record ReceptNaMapiOdgovor(Long id, String naziv, String drzava, String region, String grad,
                                double geografskaSirina, double geografskaDuzina,
                                String autor, String tipJela, String glavnaFotografija,
                                LokacijaOdgovor poreklo, double prosecnaOcena, long brojOcena) {

    public static ReceptNaMapiOdgovor od(Recept recept, Lokacija lokacija, double prosek, long broj) {
        return new ReceptNaMapiOdgovor(recept.getId(), recept.getNaziv(), lokacija.getDrzava(),
                lokacija.getRegion(), lokacija.getGrad(),
                lokacija.getGeografskaSirina(), lokacija.getGeografskaDuzina(),
                recept.getAutor().getKorisnickoIme(), recept.getTipJela().getNaziv(),
                recept.getGlavnaFotografija().isUklonjena() ? null : recept.getGlavnaFotografija().getUrl(),
                recept.getPoreklo() == null ? null : LokacijaOdgovor.od(recept.getPoreklo()), prosek, broj);
    }
}
