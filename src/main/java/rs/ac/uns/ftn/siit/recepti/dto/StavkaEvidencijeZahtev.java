package rs.ac.uns.ftn.siit.recepti.dto;

import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import rs.ac.uns.ftn.siit.recepti.model.enums.MernaJedinica;

import java.time.LocalDate;

//Dodavanje i izmena stavke evidencije - obavezna je samo namirnica iz predefinisane liste
public record StavkaEvidencijeZahtev(
        @NotNull(message = "Namirnica je obavezna")
        Long namirnicaId,

        @Size(max = 100, message = "Brend moze imati najvise 100 karaktera")
        String brend,

        @Positive(message = "Kolicina mora biti veca od 0")
        Double kolicina,

        MernaJedinica mernaJedinica,

        LocalDate rokTrajanja) {

    //Kolicina bez merne jedinice nema smisla, a jedinica bez kolicine je u redu
    @AssertTrue(message = "Uz kolicinu je potrebna merna jedinica")
    public boolean isJedinicaUzKolicinu() {
        return kolicina == null || mernaJedinica != null;
    }
}