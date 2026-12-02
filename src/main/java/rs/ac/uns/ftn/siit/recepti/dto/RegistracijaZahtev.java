package rs.ac.uns.ftn.siit.recepti.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import rs.ac.uns.ftn.siit.recepti.validation.IspravnaLozinka;

public record RegistracijaZahtev(
        @NotBlank(message = "Korisnicko ime je obavezno")
        @Size(min = 3, max = 50, message = "Korisnicko ime mora imati od 3 do 50 karaktera")
        @Pattern(regexp = "^[A-Za-z0-9._-]+$",
                message = "Korisnicko ime moze sadrzati samo slova bez kvacica, brojeve i znakove . _ -")
        String korisnickoIme,

        @NotBlank(message = "Email je obavezan")
        @Email(message = "Email nije u ispravnom formatu")
        @Size(max = 255, message = "Email moze imati najvise 255 karaktera")
        String email,

        @IspravnaLozinka
        String lozinka,

        @NotNull(message = "Region je obavezan")
        @Valid
        LokacijaZahtev region
) {
}
