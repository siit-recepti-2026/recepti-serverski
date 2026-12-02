package rs.ac.uns.ftn.siit.recepti.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import rs.ac.uns.ftn.siit.recepti.dto.ReceptDetaljiOdgovor;
import rs.ac.uns.ftn.siit.recepti.exception.NijePronadjenoException;
import rs.ac.uns.ftn.siit.recepti.model.Recept;
import rs.ac.uns.ftn.siit.recepti.repository.OcenaRepository;
import rs.ac.uns.ftn.siit.recepti.repository.OcenaRepository.OceneRecepta;
import rs.ac.uns.ftn.siit.recepti.repository.ReceptRepository;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ReceptService {

    private final ReceptRepository receptRepository;
    private final OcenaRepository ocenaRepository;

    //readOnly: samo citanje, a transakcija drzi vezu sa bazom otvorenom dok se ucitavaju
    //sastojci, koraci, fotografije i lokacije (LAZY)
    @Transactional(readOnly = true)
    public ReceptDetaljiOdgovor detalji(Long id) {
        //Uklonjen (logicki obrisan) recept se ponasa kao da ne postoji
        Recept recept = receptRepository.findById(id)
                .filter(r -> !r.isUklonjen())
                .orElseThrow(() -> new NijePronadjenoException("Recept ne postoji"));

        //Isti upit kao za kartice; recept bez ocena nema red u rezultatu
        List<OceneRecepta> ocene = ocenaRepository.oceneRecepata(List.of(id));
        double prosek = ocene.isEmpty() ? 0 : ocene.getFirst().getProsek();
        long broj = ocene.isEmpty() ? 0 : ocene.getFirst().getBroj();

        return ReceptDetaljiOdgovor.od(recept, prosek, broj);
    }
}
