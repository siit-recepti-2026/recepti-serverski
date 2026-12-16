package rs.ac.uns.ftn.siit.recepti.service;

import com.fasterxml.jackson.annotation.JsonProperty;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

import java.text.Normalizer;
import java.time.Duration;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Optional;

@Service
public class GeokodiranjeGrada {

    private static final Locale SRPSKI = Locale.forLanguageTag("sr-Latn");
    private final RestClient klijent;
    private final String url;

    public GeokodiranjeGrada(@Value("${app.geokodiranje-gradova-url}") String url) {
        this.url = url;
        var zahtevi = new SimpleClientHttpRequestFactory();
        zahtevi.setConnectTimeout(Duration.ofSeconds(2));
        zahtevi.setReadTimeout(Duration.ofSeconds(2));
        this.klijent = RestClient.builder().requestFactory(zahtevi).build();
    }

    public Optional<Koordinate> nadji(String drzava, String grad, Koordinate region) {
        if (url.isBlank()) {
            return Optional.empty();
        }
        return kodDrzave(drzava).flatMap(kod -> nadjiGrad(kod, grad, region));
    }

    private Optional<Koordinate> nadjiGrad(String kod, String grad, Koordinate region) {
        try {
            var odgovor = klijent.get().uri(url + "?name={grad}&countryCode={kod}&language=sr&count=10",
                            grad, kod)
                    .retrieve().body(Rezultati.class);
            if (odgovor == null || odgovor.results() == null) {
                return Optional.empty();
            }
            String naziv = kljuc(grad);
            return odgovor.results().stream()
                    .filter(mesto -> mesto.naziv() != null && naziv.equals(kljuc(mesto.naziv())))
                    .filter(mesto -> mesto.vrsta() != null && mesto.vrsta().startsWith("PPL"))
                    .filter(mesto -> mesto.sirina() != null && mesto.duzina() != null)
                    .map(mesto -> new Koordinate(mesto.sirina(), mesto.duzina()))
                    .min(Comparator.comparingDouble(mesto ->
                            Math.hypot(mesto.sirina() - region.sirina(), mesto.duzina() - region.duzina())));
        } catch (RestClientException ex) {
            // Ako je geokoder nedostupan, recept može da koristi koordinate izabranog regiona.
            return Optional.empty();
        }
    }

    private Optional<String> kodDrzave(String drzava) {
        String naziv = kljuc(drzava);
        if ("sad".equals(naziv)) {
            return Optional.of("US");
        }
        return Arrays.stream(Locale.getISOCountries()).filter(kod -> {
            Locale locale = Locale.of("", kod);
            return naziv.equals(kljuc(kod)) || naziv.equals(kljuc(locale.getDisplayCountry(SRPSKI)))
                    || naziv.equals(kljuc(locale.getDisplayCountry(Locale.ENGLISH)));
        }).findFirst();
    }

    private String kljuc(String naziv) {
        return Normalizer.normalize(naziv.toLowerCase(Locale.ROOT), Normalizer.Form.NFD)
                .replaceAll("\\p{M}+", "").replace('đ', 'd');
    }

    public record Koordinate(double sirina, double duzina) {
    }

    private record Rezultati(List<Mesto> results) {
    }

    private record Mesto(@JsonProperty("name") String naziv, @JsonProperty("feature_code") String vrsta,
                         @JsonProperty("latitude") Double sirina, @JsonProperty("longitude") Double duzina) {
    }
}
