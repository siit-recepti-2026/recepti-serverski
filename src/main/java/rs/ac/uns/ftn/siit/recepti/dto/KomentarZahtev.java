package rs.ac.uns.ftn.siit.recepti.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.List;

//Novi komentar na recept; roditeljId je popunjen kad je ovo odgovor na drugi komentar.
//Fotografije se prvo otpremaju preko POST /api/slike, a ovde se salju samo njihovi id-jevi (S2-10).
public record KomentarZahtev(
        @NotBlank(message = "Tekst komentara je obavezan")
        @Size(max = 2000, message = "Komentar moze imati najvise 2000 karaktera")
        String tekst,

        Long roditeljId,

        @Size(max = 4, message = "Uz komentar mogu da idu najvise 4 fotografije")
        List<@NotNull(message = "Fotografija nije izabrana") Long> fotografijeIds) {
}