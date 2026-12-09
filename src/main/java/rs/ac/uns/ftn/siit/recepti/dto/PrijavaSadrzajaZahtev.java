package rs.ac.uns.ftn.siit.recepti.dto;

import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

//Prijava neprikladnog sadrzaja: tacno jedno od receptId i fotografijaId je popunjeno
public record PrijavaSadrzajaZahtev(
        Long receptId,
        Long fotografijaId,

        @NotBlank(message = "Razlog prijave je obavezan")
        @Size(max = 1000, message = "Razlog moze imati najvise 1000 karaktera")
        String razlog) {

    @AssertTrue(message = "Prijavljuje se tacno jedan sadrzaj: recept ili fotografija")
    public boolean isJedanSadrzaj() {
        return (receptId == null) != (fotografijaId == null);
    }
}