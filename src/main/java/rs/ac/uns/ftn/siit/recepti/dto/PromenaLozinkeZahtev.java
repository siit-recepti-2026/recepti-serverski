package rs.ac.uns.ftn.siit.recepti.dto;

import jakarta.validation.constraints.NotBlank;
import rs.ac.uns.ftn.siit.recepti.validation.IspravnaLozinka;

//Trenutna lozinka se samo proverava, a nova mora da zadovolji ista pravila kao pri registraciji
public record PromenaLozinkeZahtev(
        @NotBlank(message = "Trenutna lozinka je obavezna")
        String staraLozinka,

        @IspravnaLozinka
        String novaLozinka
) {
}
