package rs.ac.uns.ftn.siit.recepti.service;

import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import rs.ac.uns.ftn.siit.recepti.dto.PromenaLozinkeZahtev;
import rs.ac.uns.ftn.siit.recepti.dto.ResetLozinkeZahtev;
import rs.ac.uns.ftn.siit.recepti.exception.NeispravanZahtevException;
import rs.ac.uns.ftn.siit.recepti.exception.NeispravnoPoljeException;
import rs.ac.uns.ftn.siit.recepti.exception.NeuspesnaPrijavaException;
import rs.ac.uns.ftn.siit.recepti.model.Korisnik;
import rs.ac.uns.ftn.siit.recepti.model.VerifikacioniToken;
import rs.ac.uns.ftn.siit.recepti.model.enums.TipTokena;
import rs.ac.uns.ftn.siit.recepti.repository.KorisnikRepository;
import rs.ac.uns.ftn.siit.recepti.repository.VerifikacioniTokenRepository;

import java.time.LocalDateTime;
import java.util.Locale;

@Service
@RequiredArgsConstructor
public class LozinkaService {

    private final KorisnikRepository korisnikRepository;
    private final VerifikacioniTokenRepository tokenRepository;
    private final PasswordEncoder passwordEncoder;
    private final TokenService tokenService;
    private final EmailService emailService;

    @Value("${app.reset-lozinke.trajanje-minuti}")
    private long trajanjeResetaMinuti;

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

    //Salje link za postavljanje nove lozinke, samo za aktiviran nalog. Prethodni linkovi prestaju da vaze.
    //Odgovor kontrolera je uvek isti, da se preko ovog endpointa ne bi otkrivalo koji emailovi imaju nalog.
    @Transactional
    public void posaljiLinkZaReset(String email) {
        korisnikRepository.findByEmailIgnoreCase(email.trim().toLowerCase(Locale.ROOT))
                .filter(Korisnik::isAktiviran)
                .ifPresent(korisnik -> {
                    tokenRepository.deleteByKorisnikAndTip(korisnik, TipTokena.RESET_LOZINKE);

                    //U bazi se cuva samo hes tokena, a korisnik dobija pravi token u linku
                    String token = tokenService.generisiToken();
                    VerifikacioniToken verifikacioniToken = new VerifikacioniToken();
                    verifikacioniToken.setToken(tokenService.hesiraj(token));
                    verifikacioniToken.setTip(TipTokena.RESET_LOZINKE);
                    verifikacioniToken.setVaziDo(LocalDateTime.now().plusMinutes(trajanjeResetaMinuti));
                    verifikacioniToken.setKorisnik(korisnik);
                    tokenRepository.save(verifikacioniToken);

                    emailService.posaljiMejlZaResetLozinke(korisnik.getEmail(), korisnik.getKorisnickoIme(), token);
                });
    }

    //Postavlja novu lozinku pomocu tokena iz linka; token se brise, pa link vazi samo jednom
    @Transactional
    public void resetuj(ResetLozinkeZahtev zahtev) {
        VerifikacioniToken verifikacioniToken = tokenRepository
                .findByTokenAndTip(tokenService.hesiraj(zahtev.token()), TipTokena.RESET_LOZINKE)
                .orElseThrow(() -> new NeispravanZahtevException(
                        "Link za promenu lozinke nije ispravan ili je vec iskoriscen"));

        if (verifikacioniToken.getVaziDo().isBefore(LocalDateTime.now())) {
            throw new NeispravanZahtevException("Link za promenu lozinke je istekao. Zatrazite novi link.");
        }

        Korisnik korisnik = verifikacioniToken.getKorisnik();
        korisnik.setLozinka(passwordEncoder.encode(zahtev.novaLozinka()));
        tokenRepository.delete(verifikacioniToken);
    }
}
