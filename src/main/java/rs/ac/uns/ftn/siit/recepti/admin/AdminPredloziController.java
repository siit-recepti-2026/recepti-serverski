package rs.ac.uns.ftn.siit.recepti.admin;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/admin/predlozi-kategorija")
@RequiredArgsConstructor
public class AdminPredloziController {
    private final AdminPredloziService service;

    @GetMapping
    public List<AdminPredlogOdgovor> pregled() {
        return service.pregled();
    }

    @PostMapping("/{id}/odluka")
    public AdminPredlogOdgovor odluci(@PathVariable long id, @Valid @RequestBody OdlukaZahtev zahtev) {
        return service.odluci(id, zahtev);
    }

    public enum Odluka {
        PRIHVATI, ODBIJ, PREDLOZI_DRUGU
    }

    public record OdlukaZahtev(
            @NotNull Odluka odluka,
            @Positive Long kategorijaId,
            @Size(max = 500) String odgovor
    ) {
        public OdlukaZahtev {
            odgovor = odgovor == null || odgovor.isBlank() ? null : odgovor.strip();
        }
    }
}
