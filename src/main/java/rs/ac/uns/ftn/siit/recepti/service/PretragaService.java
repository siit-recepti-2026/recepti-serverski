package rs.ac.uns.ftn.siit.recepti.service;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import rs.ac.uns.ftn.siit.recepti.dto.FilteriPretrage;
import rs.ac.uns.ftn.siit.recepti.dto.ReceptKarticaOdgovor;
import rs.ac.uns.ftn.siit.recepti.dto.StranaOdgovor;
import rs.ac.uns.ftn.siit.recepti.exception.NeispravanZahtevException;
import rs.ac.uns.ftn.siit.recepti.model.Recept;
import rs.ac.uns.ftn.siit.recepti.repository.ReceptRepository;
import rs.ac.uns.ftn.siit.recepti.repository.ReceptSpecifikacije;

import java.util.ArrayList;
import java.util.List;

//Pretraga recepata po nazivu (S2-01) i filterima (S2-02, S2-03), sa paginacijom
@Service
@RequiredArgsConstructor
public class PretragaService {

    static final int MAKS_VELICINA_STRANE = 48;

    private final ReceptRepository receptRepository;
    private final KarticeRecepata kartice;

    //Bez naziva i filtera vraca sve recepte; najnoviji su prvi
    @Transactional(readOnly = true)
    public StranaOdgovor<ReceptKarticaOdgovor> pretrazi(FilteriPretrage filteri, int strana, int velicina) {
        PageRequest zahtev = PageRequest.of(
                Math.max(strana, 0),
                Math.clamp(velicina, 1, MAKS_VELICINA_STRANE),
                Sort.by(Sort.Order.desc("datumObjave"), Sort.Order.desc("id")));

        Page<Recept> rezultat = receptRepository.findAll(Specification.allOf(uslovi(filteri)), zahtev);
        return StranaOdgovor.od(rezultat, kartice.od(rezultat.getContent()));
    }

    //U upit ulaze samo filteri koje je korisnik izabrao
    private List<Specification<Recept>> uslovi(FilteriPretrage filteri) {
        List<Specification<Recept>> uslovi = new ArrayList<>();
        uslovi.add(ReceptSpecifikacije.vidljiv());
        if (filteri.naziv() != null && !filteri.naziv().isBlank()) {
            uslovi.add(ReceptSpecifikacije.nazivSadrzi(filteri.naziv().strip()));
        }
        if (!filteri.tipJela().isEmpty()) {
            uslovi.add(ReceptSpecifikacije.tipJelaJedanOd(filteri.tipJela()));
        }
        if (!filteri.tipObroka().isEmpty()) {
            uslovi.add(ReceptSpecifikacije.tipObrokaJedanOd(filteri.tipObroka()));
        }
        if (!filteri.tipIshrane().isEmpty()) {
            uslovi.add(ReceptSpecifikacije.tipIshraneJedanOd(filteri.tipIshrane()));
        }
        if (!filteri.tipPripreme().isEmpty()) {
            uslovi.add(ReceptSpecifikacije.tipPripremeJedanOd(filteri.tipPripreme()));
        }
        if (!filteri.bezAlergena().isEmpty()) {
            uslovi.add(ReceptSpecifikacije.bezAlergena(filteri.bezAlergena()));
        }
        if (filteri.vremeOd() != null || filteri.vremeDo() != null) {
            proveriVreme(filteri.vremeOd(), filteri.vremeDo());
            uslovi.add(ReceptSpecifikacije.vremeIzmedju(filteri.vremeOd(), filteri.vremeDo()));
        }
        return uslovi;
    }

    private static void proveriVreme(Integer od, Integer doMinuta) {
        if ((od != null && od < 0) || (doMinuta != null && doMinuta < 0)) {
            throw new NeispravanZahtevException("Vreme pripreme ne moze biti negativno");
        }
        if (od != null && doMinuta != null && od > doMinuta) {
            throw new NeispravanZahtevException("Minimalno vreme pripreme ne moze biti vece od maksimalnog");
        }
    }
}