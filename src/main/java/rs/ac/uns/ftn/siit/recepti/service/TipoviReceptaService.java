package rs.ac.uns.ftn.siit.recepti.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import rs.ac.uns.ftn.siit.recepti.dto.TipOdgovor;
import rs.ac.uns.ftn.siit.recepti.dto.TipoviReceptaOdgovor;
import rs.ac.uns.ftn.siit.recepti.repository.TipIshraneRepository;
import rs.ac.uns.ftn.siit.recepti.repository.TipJelaRepository;
import rs.ac.uns.ftn.siit.recepti.repository.TipObrokaRepository;

@Service
@RequiredArgsConstructor
public class TipoviReceptaService {

    private final TipJelaRepository tipJelaRepository;
    private final TipObrokaRepository tipObrokaRepository;
    private final TipIshraneRepository tipIshraneRepository;

    //Liste se citaju iz baze (njima upravlja administrator), a ne pisu se u kod
    @Transactional(readOnly = true)
    public TipoviReceptaOdgovor aktivni() {
        return new TipoviReceptaOdgovor(
                tipJelaRepository.findByAktivanTrueOrderByNazivAsc().stream()
                        .map(tip -> new TipOdgovor(tip.getId(), tip.getNaziv())).toList(),
                tipObrokaRepository.findByAktivanTrueOrderByNazivAsc().stream()
                        .map(tip -> new TipOdgovor(tip.getId(), tip.getNaziv())).toList(),
                tipIshraneRepository.findByAktivanTrueOrderByNazivAsc().stream()
                        .map(tip -> new TipOdgovor(tip.getId(), tip.getNaziv())).toList());
    }
}
