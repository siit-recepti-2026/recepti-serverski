package rs.ac.uns.ftn.siit.recepti.dto;

import rs.ac.uns.ftn.siit.recepti.model.Alergen;
import rs.ac.uns.ftn.siit.recepti.model.Fotografija;
import rs.ac.uns.ftn.siit.recepti.model.Recept;
import rs.ac.uns.ftn.siit.recepti.model.StavkaRecepta;
import rs.ac.uns.ftn.siit.recepti.model.TipIshrane;
import rs.ac.uns.ftn.siit.recepti.model.TipObroka;

import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;

//Svi podaci recepta za stranicu recepta: osnovne informacije kao na kartici, plus sastojci,
//koraci pripreme, dodatne fotografije, video, prica i poreklo
public record ReceptDetaljiOdgovor(
        Long id,
        String naziv,
        String autor,
        LocalDateTime datumObjave,
        String tipJela,
        List<String> tipoviObroka,
        List<String> tipoviIshrane,
        List<String> alergeni,
        int brojPorcija,
        int ukupnoVremePripremeMin,
        SlikaOdgovor glavnaFotografija,
        List<SlikaOdgovor> dodatneFotografije,
        String videoUrl,
        String prica,
        LokacijaOdgovor poreklo,
        LokacijaOdgovor regionAutora,
        double prosecnaOcena,
        long brojOcena,
        List<SastojakOdgovor> sastojci,
        List<KorakOdgovor> koraci) {

    //Ocena se racuna upitom nad ocenama, pa se prosledjuje spolja
    public static ReceptDetaljiOdgovor od(Recept recept, double prosecnaOcena, long brojOcena) {
        return new ReceptDetaljiOdgovor(
                recept.getId(),
                recept.getNaziv(),
                recept.getAutor().getKorisnickoIme(),
                recept.getDatumObjave(),
                recept.getTipJela().getNaziv(),
                recept.getTipoviObroka().stream().map(TipObroka::getNaziv).sorted().toList(),
                recept.getTipoviIshrane().stream().map(TipIshrane::getNaziv).sorted().toList(),
                //Alergeni recepta su alergeni svih njegovih namirnica, bez ponavljanja
                recept.getSastojci().stream()
                        .flatMap(sastojak -> sastojak.getNamirnica().getAlergeni().stream())
                        .map(Alergen::getNaziv)
                        .distinct()
                        .sorted()
                        .toList(),
                recept.getBrojPorcija(),
                recept.getUkupnoVremePripremeMin(),
                //Glavna fotografija koju je administrator uklonio (S2-14) ide bez putanje, pa klijent prikazuje "Bez slike"
                recept.getGlavnaFotografija().isUklonjena()
                        ? new SlikaOdgovor(recept.getGlavnaFotografija().getId(), null)
                        : SlikaOdgovor.od(recept.getGlavnaFotografija()),
                recept.getDodatneFotografije().stream()
                        .filter(fotografija -> !fotografija.isUklonjena())
                        .map(SlikaOdgovor::od)
                        .toList(),
                recept.getVideoUrl(),
                recept.getPrica(),
                recept.getPoreklo() != null ? LokacijaOdgovor.od(recept.getPoreklo()) : null,
                LokacijaOdgovor.od(recept.getRegionAutora()),
                prosecnaOcena,
                brojOcena,
                //Sastojci nemaju redni broj, pa se prikazuju redom kojim ih je autor uneo
                recept.getSastojci().stream()
                        .sorted(Comparator.comparing(StavkaRecepta::getId))
                        .map(SastojakOdgovor::od)
                        .toList(),
                //Logicki obrisani koraci se ne prikazuju; redosled je vec po rednom broju (@OrderBy)
                recept.getKoraci().stream()
                        .filter(korak -> !korak.isObrisan())
                        .map(KorakOdgovor::od)
                        .toList());
    }
}
