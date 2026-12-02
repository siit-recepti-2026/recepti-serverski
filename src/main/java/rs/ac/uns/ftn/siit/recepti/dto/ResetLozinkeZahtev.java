package rs.ac.uns.ftn.siit.recepti.dto;

import jakarta.validation.constraints.NotBlank;
import rs.ac.uns.ftn.siit.recepti.validation.IspravnaLozinka;

//Token iz linka u mejlu i nova lozinka, sa istim pravilima kao pri registraciji
public record ResetLozinkeZahtev(
        @NotBlank(message = "Token je obavezan")
        String token,

        @IspravnaLozinka
        String novaLozinka
) {
}
