package rs.ac.uns.ftn.siit.recepti.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

public record PredlogKategorijeZahtev(
        @NotNull @Positive Long namirnicaId,
        @NotBlank @Size(max = 100) String predlozeniNaziv,
        @Size(max = 1000) String objasnjenje
) {
    public PredlogKategorijeZahtev {
        predlozeniNaziv = predlozeniNaziv == null ? null : predlozeniNaziv.strip();
        objasnjenje = objasnjenje == null || objasnjenje.isBlank() ? null : objasnjenje.strip();
    }
}
