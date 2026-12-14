package rs.ac.uns.ftn.siit.recepti.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

//Izmena se odnosi samo na tekst; recept i roditelj komentara se ne menjaju
public record IzmenaKomentaraZahtev(
        @NotBlank(message = "Tekst komentara je obavezan")
        @Size(max = 2000, message = "Komentar moze imati najvise 2000 karaktera")
        String tekst) {
}