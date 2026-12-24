package rs.ac.uns.ftn.siit.recepti.dto;

import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import rs.ac.uns.ftn.siit.recepti.model.enums.MernaJedinica;

//Jedan sastojak novog recepta: namirnica iz predefinisane liste, uz kolicinu i mernu jedinicu.
//Kolicina moze izostati (npr. so po ukusu), pa tada ni jedinica nije potrebna.
public record SastojakZahtev(
        @NotNull(message = "Namirnica je obavezna")
        Long namirnicaId,

        @Positive(message = "Kolicina mora biti veca od 0")
        Double kolicina,

        MernaJedinica mernaJedinica) {

    @AssertTrue(message = "Uz kolicinu je potrebna merna jedinica")
    public boolean isJedinicaUzKolicinu() {
        return kolicina == null || mernaJedinica != null;
    }
}
