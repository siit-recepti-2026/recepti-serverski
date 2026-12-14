package rs.ac.uns.ftn.siit.recepti.admin;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import rs.ac.uns.ftn.siit.recepti.repository.PrijavaRepository;
import rs.ac.uns.ftn.siit.recepti.service.MestoSadrzajaService;

import java.util.List;

//Pregled prijava neprikladnog sadrzaja za administratora (S2-13)
@Service
@RequiredArgsConstructor
public class AdminPrijaveService {
    private final PrijavaRepository prijavaRepository;
    private final MestoSadrzajaService mestoSadrzajaService;

    //Sve prijave, od najnovije; podela na aktivne i obradjene, sortiranje i pretraga su na klijentu
    @Transactional(readOnly = true)
    public List<AdminPrijavaOdgovor> pregled() {
        return prijavaRepository.sveZaAdministratora().stream()
                .map(prijava -> AdminPrijavaOdgovor.od(prijava, mestoSadrzajaService.odredi(prijava)))
                .toList();
    }
}