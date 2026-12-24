package rs.ac.uns.ftn.siit.recepti.dto;

import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import rs.ac.uns.ftn.siit.recepti.model.enums.TipPripreme;

import java.util.List;

//Jedan korak pripreme; redosled koraka je redosled u listi, pa redni broj ne salje klijent.
//fotografijeIds: id-jevi slika otpremljenih preko POST /api/slike.
public record KorakZahtev(
        @Size(max = 200, message = "Naslov koraka moze imati najvise 200 karaktera")
        String naslov,

        @NotBlank(message = "Opis koraka je obavezan")
        @Size(max = 4000, message = "Opis koraka moze imati najvise 4000 karaktera")
        String opis,

        @NotNull(message = "Tip pripreme je obavezan")
        TipPripreme tipPripreme,

        @Positive(message = "Trajanje mora biti vece od 0")
        @Max(value = 10080, message = "Trajanje moze biti najvise 7 dana")
        Integer trajanjeMin,

        @Size(max = 10, message = "Korak moze imati najvise 10 fotografija")
        List<@NotNull(message = "Fotografija nije izabrana") Long> fotografijeIds) {

    //Trajanje je obavezno za sve tipove osim pripreme bez termicke obrade i ostalog
    @AssertTrue(message = "Trajanje je obavezno za ovaj tip pripreme")
    public boolean isTrajanjeUzTermickuObradu() {
        return tipPripreme == null
                || tipPripreme == TipPripreme.BEZ_TERMICKE_OBRADE
                || tipPripreme == TipPripreme.OSTALO
                || trajanjeMin != null;
    }
}
