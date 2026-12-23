package rs.ac.uns.ftn.siit.recepti.dto;

import rs.ac.uns.ftn.siit.recepti.model.Lokacija;
import rs.ac.uns.ftn.siit.recepti.model.Recept;
import rs.ac.uns.ftn.siit.recepti.model.StavkaRecepta;
import rs.ac.uns.ftn.siit.recepti.model.enums.MernaJedinica;

import java.util.Comparator;
import java.util.List;

//Podaci recepta za popunjavanje forme za izmenu (S1-16). Za razliku od detalja, tipovi, namirnice i poreklo
//nose sve sto forma salje nazad, pa mogu da ostanu i ako vise nisu u listama za izbor (npr. deaktiviran tip).
public record ReceptZaIzmenuOdgovor(
        Long id,
        String naziv,
        TipOdgovor tipJela,
        List<TipOdgovor> tipoviObroka,
        List<TipOdgovor> tipoviIshrane,
        int brojPorcija,
        int ukupnoVremePripremeMin,
        SlikaOdgovor glavnaFotografija,
        List<SlikaOdgovor> dodatneFotografije,
        String videoUrl,
        String prica,
        Poreklo poreklo,
        List<Sastojak> sastojci,
        List<KorakOdgovor> koraci) {

    public record Poreklo(String drzava, String region, String grad,
                          double geografskaSirina, double geografskaDuzina) {

        static Poreklo od(Lokacija lokacija) {
            return new Poreklo(lokacija.getDrzava(), lokacija.getRegion(), lokacija.getGrad(),
                    lokacija.getGeografskaSirina(), lokacija.getGeografskaDuzina());
        }
    }

    public record Sastojak(NamirnicaOdgovor namirnica, Double kolicina, MernaJedinica mernaJedinica) {
    }

    public static ReceptZaIzmenuOdgovor od(Recept recept) {
        return new ReceptZaIzmenuOdgovor(
                recept.getId(),
                recept.getNaziv(),
                new TipOdgovor(recept.getTipJela().getId(), recept.getTipJela().getNaziv()),
                recept.getTipoviObroka().stream()
                        .map(tip -> new TipOdgovor(tip.getId(), tip.getNaziv()))
                        .sorted(Comparator.comparing(TipOdgovor::naziv))
                        .toList(),
                recept.getTipoviIshrane().stream()
                        .map(tip -> new TipOdgovor(tip.getId(), tip.getNaziv()))
                        .sorted(Comparator.comparing(TipOdgovor::naziv))
                        .toList(),
                recept.getBrojPorcija(),
                recept.getUkupnoVremePripremeMin(),
                //Fotografiju koju je administrator uklonio autor mora da zameni novom
                recept.getGlavnaFotografija().isUklonjena() ? null : SlikaOdgovor.od(recept.getGlavnaFotografija()),
                recept.getDodatneFotografije().stream()
                        .filter(fotografija -> !fotografija.isUklonjena())
                        .map(SlikaOdgovor::od)
                        .toList(),
                recept.getVideoUrl(),
                recept.getPrica(),
                recept.getPoreklo() != null ? Poreklo.od(recept.getPoreklo()) : null,
                recept.getSastojci().stream()
                        .sorted(Comparator.comparing(StavkaRecepta::getId))
                        .map(stavka -> new Sastojak(NamirnicaOdgovor.od(stavka.getNamirnica()),
                                stavka.getKolicina(), stavka.getMernaJedinica()))
                        .toList(),
                recept.getKoraci().stream()
                        .filter(korak -> !korak.isObrisan())
                        .map(KorakOdgovor::od)
                        .toList());
    }
}
