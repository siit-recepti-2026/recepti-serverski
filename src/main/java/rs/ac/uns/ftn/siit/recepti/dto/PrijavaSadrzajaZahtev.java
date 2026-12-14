package rs.ac.uns.ftn.siit.recepti.dto;

import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

//Prijava neprikladnog sadrzaja: tacno jedno od receptId, fotografijaId i komentarId je popunjeno
public record PrijavaSadrzajaZahtev(
        Long receptId,
        Long fotografijaId,
        Long komentarId,

        @NotBlank(message = "Razlog prijave je obavezan")
        @Size(max = 1000, message = "Razlog moze imati najvise 1000 karaktera")
        String razlog) {

    @AssertTrue(message = "Prijavljuje se tacno jedan sadrzaj: recept, fotografija ili komentar")
    public boolean isJedanSadrzaj() {
        int popunjeno = (receptId != null ? 1 : 0) + (fotografijaId != null ? 1 : 0) + (komentarId != null ? 1 : 0);
        return popunjeno == 1;
    }
}