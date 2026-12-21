package rs.ac.uns.ftn.siit.recepti.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.authorization.AuthorizationDecision;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.security.oauth2.server.resource.authentication.JwtGrantedAuthoritiesConverter;
import org.springframework.security.oauth2.server.resource.web.BearerTokenResolver;
import org.springframework.security.oauth2.server.resource.web.DefaultBearerTokenResolver;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.HttpStatusEntryPoint;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;
import rs.ac.uns.ftn.siit.recepti.service.JwtService;

import java.time.Instant;
import java.util.Arrays;
import java.util.List;

@Configuration
public class SecurityConfig {

    @Value("${app.frontend-url}")
    private String frontendUrl;

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                //REST API ne koristi sesije ni kolacice, pa CSRF zastita nije potrebna
                .csrf(AbstractHttpConfigurer::disable)
                .cors(cors -> cors.configurationSource(corsConfigurationSource()))
                .sessionManagement(s -> s.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .httpBasic(AbstractHttpConfigurer::disable)
                .formLogin(AbstractHttpConfigurer::disable)
                //Neprijavljen korisnik dobija 401 umesto podrazumevanog 403
                .exceptionHandling(e -> e.authenticationEntryPoint(new HttpStatusEntryPoint(HttpStatus.UNAUTHORIZED)))
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers("/api/auth/**").permitAll()
                        .requestMatchers(HttpMethod.GET, "/api/notifikacije/tok").access((autentifikacija, kontekst) ->
                                new AuthorizationDecision(autentifikacija.get() instanceof JwtAuthenticationToken jwt
                                        && jwt.getToken().getClaim(JwtService.CLAIM_ID) instanceof Number
                                        && jwt.getToken().getExpiresAt() != null
                                        && jwt.getToken().getExpiresAt().isAfter(Instant.now())))
                        //Slike ucitava <img> tag, koji ne salje token, pa su dostupne bez prijave
                        .requestMatchers(HttpMethod.GET, SlikeConfig.URL_PREFIKS + "**").permitAll()
                        //Popularni i najnoviji recepti na pocetnoj strani su dostupni i bez prijave
                        .requestMatchers(HttpMethod.GET, "/api/recepti/popularni", "/api/recepti/najnoviji").permitAll()
                        //Pretraga recepata je dostupna i bez prijave (S2-01)
                        .requestMatchers(HttpMethod.GET, "/api/recepti/pretraga").permitAll()
                        .requestMatchers(HttpMethod.GET, "/api/recepti/mapa").permitAll()
                        //Stranica recepta je javna; samo brojevi, da /mogu-da-pripremim i dalje trazi prijavu
                        .requestMatchers(HttpMethod.GET, "/api/recepti/{id:\\d+}").permitAll()
                        //Komentari se citaju i bez prijave, kao i stranica recepta; pisanje trazi prijavu
                        .requestMatchers(HttpMethod.GET, "/api/recepti/{id:\\d+}/komentari").permitAll()
                        //Predefinisana lista namirnica je javna (izbor u formama, pretraga po namirnicama)
                        .requestMatchers(HttpMethod.GET, "/api/namirnice").permitAll()
                        //Isto vazi za tipove jela, obroka i ishrane
                        .requestMatchers(HttpMethod.GET, "/api/tipovi-recepta").permitAll()
                        //i za predefinisanu listu alergena (filter pretrage, S2-03)
                        .requestMatchers(HttpMethod.GET, "/api/alergeni").permitAll()
                        .requestMatchers("/api/admin/**").hasRole("ADMINISTRATOR")
                        //Spring prosledjuje greske (npr. 404 za nepostojecu adresu) na /error;
                        //bez ovoga neprijavljen korisnik umesto prave greske dobija 401
                        .requestMatchers("/error").permitAll()
                        .anyRequest().authenticated())
                //Svaki zahtev sa zaglavljem "Authorization: Bearer <token>" proverava se pomocu JwtDecoder-a
                .oauth2ResourceServer(o -> o
                        .bearerTokenResolver(bearerTokenResolver())
                        .authenticationEntryPoint(new HttpStatusEntryPoint(HttpStatus.UNAUTHORIZED))
                        .jwt(jwt -> jwt.jwtAuthenticationConverter(jwtAuthenticationConverter())));
        return http.build();
    }

    //Uloga iz tokena ("uloga": "ADMINISTRATOR") postaje ROLE_ADMINISTRATOR, sto proverava hasRole
    @Bean
    public JwtAuthenticationConverter jwtAuthenticationConverter() {
        JwtGrantedAuthoritiesConverter uloge = new JwtGrantedAuthoritiesConverter();
        uloge.setAuthoritiesClaimName(JwtService.CLAIM_ULOGA);
        uloge.setAuthorityPrefix("ROLE_");

        JwtAuthenticationConverter converter = new JwtAuthenticationConverter();
        converter.setJwtGrantedAuthoritiesConverter(uloge);
        return converter;
    }

    //Na /api/auth/** token se ne cita, pa istekao token u localStorage ne moze da blokira ponovnu prijavu.
    //Isto vazi za slike i stranicu za greske: istekao token ne sme da sakrije javnu sliku ni pravu gresku.
    private BearerTokenResolver bearerTokenResolver() {
        DefaultBearerTokenResolver podrazumevani = new DefaultBearerTokenResolver();
        return zahtev -> {
            String putanja = zahtev.getRequestURI();
            boolean bezTokena = putanja.startsWith("/api/auth/")
                    || putanja.startsWith(SlikeConfig.URL_PREFIKS)
                    || putanja.equals("/error");
            if (bezTokena) {
                return null;
            }
            String token = podrazumevani.resolve(zahtev);
            if (token != null || !putanja.equals("/api/notifikacije/tok")
                    || !"websocket".equalsIgnoreCase(zahtev.getHeader("Upgrade"))) {
                return token;
            }

            // Browser WebSocket ne dozvoljava proizvoljno Authorization zaglavlje.
            // JWT se prosleđuje kao ponuđeni potprotokol, bez tokena u URL-u.
            String protokoli = zahtev.getHeader("Sec-WebSocket-Protocol");
            return protokoli == null ? null : Arrays.stream(protokoli.split(","))
                    .map(String::trim)
                    .filter(protokol -> protokol.startsWith("bearer."))
                    .map(protokol -> protokol.substring("bearer.".length()))
                    .filter(jwt -> !jwt.isBlank())
                    .findFirst().orElse(null);
        };
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    //Dozvoljava Angular aplikaciji (druga adresa i port) da salje zahteve serveru
    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration config = new CorsConfiguration();
        config.setAllowedOrigins(List.of(frontendUrl));
        config.setAllowedMethods(List.of("GET", "POST", "PUT", "PATCH", "DELETE", "OPTIONS"));
        config.setAllowedHeaders(List.of("Authorization", "Content-Type"));

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/api/**", config);
        return source;
    }
}
