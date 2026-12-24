package rs.ac.uns.ftn.siit.recepti.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.util.List;

//Novi recept ili izmena postojeceg (S1-16). Autor i region autora se ne salju: server ih odredjuje iz tokena.
//Alergeni se takodje ne salju, jer ih sistem odredjuje na osnovu namirnica.
//Fotografije se prvo otpremaju preko POST /api/slike, a ovde se salju samo njihovi id-jevi.
public record KreiranjeReceptaZahtev(
        @NotBlank(message = "Naziv je obavezan")
        @Size(max = 200, message = "Naziv moze imati najvise 200 karaktera")
        String naziv,

        @NotNull(message = "Tip jela je obavezan")
        Long tipJelaId,

        @NotEmpty(message = "Izaberite bar jedan tip obroka")
        List<@NotNull(message = "Tip obroka nije izabran") Long> tipoviObrokaIds,

        @NotEmpty(message = "Izaberite bar jedan tip ishrane")
        List<@NotNull(message = "Tip ishrane nije izabran") Long> tipoviIshraneIds,

        @NotNull(message = "Broj porcija je obavezan")
        @Min(value = 1, message = "Broj porcija mora biti bar 1")
        @Max(value = 100, message = "Broj porcija moze biti najvise 100")
        Integer brojPorcija,

        @NotNull(message = "Vreme pripreme je obavezno")
        @Min(value = 1, message = "Vreme pripreme mora biti bar 1 minut")
        @Max(value = 10080, message = "Vreme pripreme moze biti najvise 7 dana")
        Integer ukupnoVremePripremeMin,

        @NotNull(message = "Glavna fotografija je obavezna")
        Long glavnaFotografijaId,

        @Size(max = 10, message = "Recept moze imati najvise 10 dodatnih fotografija")
        List<@NotNull(message = "Fotografija nije izabrana") Long> dodatneFotografijeIds,

        //Video se navodi kao link (npr. YouTube)
        @Size(max = 500, message = "Link do videa moze imati najvise 500 karaktera")
        @Pattern(regexp = "^https?://\\S+$", message = "Link do videa mora pocinjati sa http:// ili https://")
        String videoUrl,

        @Size(max = 5000, message = "Prica o receptu moze imati najvise 5000 karaktera")
        String prica,

        @Valid
        LokacijaZahtev poreklo,

        @NotEmpty(message = "Recept mora imati bar jedan sastojak")
        @Size(max = 100, message = "Recept moze imati najvise 100 sastojaka")
        List<@NotNull(message = "Sastojak nije popunjen") @Valid SastojakZahtev> sastojci,

        @NotEmpty(message = "Recept mora imati bar jedan korak pripreme")
        @Size(max = 50, message = "Recept moze imati najvise 50 koraka")
        List<@NotNull(message = "Korak nije popunjen") @Valid KorakZahtev> koraci) {
}
