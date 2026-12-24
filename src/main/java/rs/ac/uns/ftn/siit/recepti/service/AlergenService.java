package rs.ac.uns.ftn.siit.recepti.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import rs.ac.uns.ftn.siit.recepti.dto.AlergenOdgovor;
import rs.ac.uns.ftn.siit.recepti.repository.AlergenRepository;

import java.util.List;

@Service
@RequiredArgsConstructor
public class AlergenService {

    private final AlergenRepository alergenRepository;

    //Lista se cita iz baze (njome upravlja administrator), deaktivirani alergeni se ne nude
    @Transactional(readOnly = true)
    public List<AlergenOdgovor> aktivni() {
        return alergenRepository.findByAktivanTrueOrderByNazivAsc().stream()
                .map(AlergenOdgovor::od)
                .toList();
    }
}