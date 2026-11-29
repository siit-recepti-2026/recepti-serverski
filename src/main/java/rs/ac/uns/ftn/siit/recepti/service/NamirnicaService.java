package rs.ac.uns.ftn.siit.recepti.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import rs.ac.uns.ftn.siit.recepti.dto.NamirnicaOdgovor;
import rs.ac.uns.ftn.siit.recepti.repository.NamirnicaRepository;

import java.util.List;

//Predefinisana lista namirnica za izbor u formama
@Service
@RequiredArgsConstructor
public class NamirnicaService {

    private final NamirnicaRepository namirnicaRepository;

    @Transactional(readOnly = true)
    public List<NamirnicaOdgovor> aktivne() {
        return namirnicaRepository.findByAktivanTrueOrderByNazivAsc().stream()
                .map(NamirnicaOdgovor::od)
                .toList();
    }
}