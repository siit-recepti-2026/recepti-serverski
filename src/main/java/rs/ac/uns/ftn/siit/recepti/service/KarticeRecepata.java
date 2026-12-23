package rs.ac.uns.ftn.siit.recepti.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import rs.ac.uns.ftn.siit.recepti.dto.ReceptKarticaOdgovor;
import rs.ac.uns.ftn.siit.recepti.model.Recept;
import rs.ac.uns.ftn.siit.recepti.repository.OcenaRepository;
import rs.ac.uns.ftn.siit.recepti.repository.OcenaRepository.OceneRecepta;

import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

//Pravi kartice recepata sa prosecnom ocenom i brojem ocena; koriste ga pocetna strana, pretraga (S2-01) i profil (S1-11).
//Poziva se iz servisa koji su vec u transakciji.
@Component
@RequiredArgsConstructor
public class KarticeRecepata {
    private final OcenaRepository ocenaRepository;

    //Ocene se ucitavaju jednim upitom za sve recepte, a redosled recepata ostaje isti
    public List<ReceptKarticaOdgovor> od(List<Recept> recepti) {
        List<Long> ids = recepti.stream().map(Recept::getId).toList();
        Map<Long, OceneRecepta> ocene = ocenaRepository.oceneRecepata(ids).stream()
                .collect(Collectors.toMap(OceneRecepta::getReceptId, Function.identity()));

        return recepti.stream()
                .map(recept -> {
                    OceneRecepta ocena = ocene.get(recept.getId());
                    double prosek = ocena != null ? ocena.getProsek() : 0;
                    long broj = ocena != null ? ocena.getBroj() : 0;
                    return ReceptKarticaOdgovor.od(recept, prosek, broj);
                })
                .toList();
    }
}