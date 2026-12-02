package rs.ac.uns.ftn.siit.recepti.service;

import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import rs.ac.uns.ftn.siit.recepti.dto.PromenaLozinkeZahtev;
import rs.ac.uns.ftn.siit.recepti.exception.NeispravnoPoljeException;
import rs.ac.uns.ftn.siit.recepti.exception.NeuspesnaPrijavaException;
import rs.ac.uns.ftn.siit.recepti.model.Korisnik;
import rs.ac.uns.ftn.siit.recepti.repository.KorisnikRepository;

@Service
@RequiredArgsConstructor
public class LozinkaService {

    private final KorisnikRepository korisnikRepository;
    private final PasswordEncoder passwordEncoder;

    //Korisnik se odredjuje iz tokena, pa svako menja samo svoju lozinku.
    //Pogresna trenutna lozinka vraca 400, a ne 401, jer bi 401 odjavio korisnika u veb aplikaciji.
    @Transactional
    public void promeni(Long idKorisnika, PromenaLozinkeZahtev zahtev) {
        Korisnik korisnik = korisnikRepository.findById(idKorisnika)
                .filter(Korisnik::isAktiviran)
                .orElseThrow(() -> new NeuspesnaPrijavaException("Sesija vise ne vazi. Prijavite se ponovo."));

        if (!passwordEncoder.matches(zahtev.staraLozinka(), korisnik.getLozinka())) {
            throw new NeispravnoPoljeException("staraLozinka", "Trenutna lozinka nije ispravna");
        }
        if (passwordEncoder.matches(zahtev.novaLozinka(), korisnik.getLozinka())) {
            throw new NeispravnoPoljeException("novaLozinka", "Nova lozinka mora biti drugacija od trenutne");
        }
        korisnik.setLozinka(passwordEncoder.encode(zahtev.novaLozinka()));
    }
}
