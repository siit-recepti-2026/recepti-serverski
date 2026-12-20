package rs.ac.uns.ftn.siit.recepti.service;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import rs.ac.uns.ftn.siit.recepti.dto.ReceptKarticaOdgovor;
import rs.ac.uns.ftn.siit.recepti.dto.StranaOdgovor;
import rs.ac.uns.ftn.siit.recepti.model.Recept;
import rs.ac.uns.ftn.siit.recepti.repository.ReceptRepository;
import rs.ac.uns.ftn.siit.recepti.repository.ReceptSpecifikacije;

import java.util.ArrayList;
import java.util.List;

//Pretraga recepata po nazivu, sa paginacijom (S2-01); filteri iz S2-02 i S2-03 dodaju uslove u istu listu
@Service
@RequiredArgsConstructor
public class PretragaService {

    static final int MAKS_VELICINA_STRANE = 48;

    private final ReceptRepository receptRepository;
    private final KarticeRecepata kartice;

    //Prazan naziv vraca sve recepte; najnoviji su prvi
    @Transactional(readOnly = true)
    public StranaOdgovor<ReceptKarticaOdgovor> pretrazi(String naziv, int strana, int velicina) {
        List<Specification<Recept>> uslovi = new ArrayList<>();
        uslovi.add(ReceptSpecifikacije.vidljiv());
        if (naziv != null && !naziv.isBlank()) {
            uslovi.add(ReceptSpecifikacije.nazivSadrzi(naziv.strip()));
        }

        //Neispravna strana ili velicina se ispravljaju, umesto da se vraca greska
        PageRequest zahtev = PageRequest.of(
                Math.max(strana, 0),
                Math.clamp(velicina, 1, MAKS_VELICINA_STRANE),
                Sort.by(Sort.Order.desc("datumObjave"), Sort.Order.desc("id")));

        Page<Recept> rezultat = receptRepository.findAll(Specification.allOf(uslovi), zahtev);
        return StranaOdgovor.od(rezultat, kartice.od(rezultat.getContent()));
    }
}