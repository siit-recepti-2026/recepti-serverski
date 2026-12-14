package rs.ac.uns.ftn.siit.recepti.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

//Novi komentar na recept; roditeljId je popunjen kad je ovo odgovor na drugi komentar
public record KomentarZahtev(
        @NotBlank(message = "Tekst komentara je obavezan")
        @Size(max = 2000, message = "Komentar moze imati najvise 2000 karaktera")
        String tekst,

        Long roditeljId) {
}