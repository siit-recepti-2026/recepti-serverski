package rs.ac.uns.ftn.siit.recepti.admin;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

//Odluka administratora o prijavi (S2-14): prihvatanje (uz izbor da li se sadrzaj uklanja) ili odbijanje sa razlogom
public record OdlukaOPrijaviZahtev(
        @NotNull(message = "Odluka je obavezna")
        Boolean prihvacena,

        boolean ukloniSadrzaj,

        @Size(max = 1000, message = "Razlog odbijanja moze imati najvise 1000 karaktera")
        String razlogOdbijanja
) {
    //Prazan razlog se cuva kao null, ostalo bez razmaka na krajevima
    public OdlukaOPrijaviZahtev {
        razlogOdbijanja = razlogOdbijanja == null || razlogOdbijanja.isBlank() ? null : razlogOdbijanja.strip();
    }
}