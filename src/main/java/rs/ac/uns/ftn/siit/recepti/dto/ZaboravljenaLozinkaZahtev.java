package rs.ac.uns.ftn.siit.recepti.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

//Email naloga na koji se salje link za postavljanje nove lozinke
public record ZaboravljenaLozinkaZahtev(
        @NotBlank(message = "Email je obavezan")
        @Email(message = "Email nije u ispravnom formatu")
        String email
) {
}
