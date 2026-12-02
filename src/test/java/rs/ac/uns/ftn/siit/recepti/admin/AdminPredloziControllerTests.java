package rs.ac.uns.ftn.siit.recepti.admin;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.transaction.annotation.Transactional;
import rs.ac.uns.ftn.siit.recepti.service.JwtService;

import static org.hamcrest.Matchers.containsString;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class AdminPredloziControllerTests {
    private static final String PREDLOZI = "/api/admin/predlozi-kategorija";
    private static final SimpleGrantedAuthority ADMIN = new SimpleGrantedAuthority("ROLE_ADMINISTRATOR");

    @Autowired
    private MockMvc mvc;
    @Autowired
    private JdbcTemplate jdbc;

    @Test
    void administratorObradjujePredlogeIKorisnikDobijaOdluke() throws Exception {
        jdbc.update("""
                insert into korisnik
                  (korisnicko_ime, email, lozinka, uloga, aktiviran, datum_registracije, region_id)
                select 's306_korisnik', 's306@example.invalid', lozinka, 'KORISNIK', true,
                       datum_registracije, region_id
                from korisnik where korisnicko_ime = 'admin'
                """);
        Long korisnik = jdbc.queryForObject(
                "select id from korisnik where korisnicko_ime = 's306_korisnik'", Long.class);
        long prihvacen = dodajPredlog("Nova kategorija S306", korisnik);
        long odbijen = dodajPredlog("Odbijena kategorija S306", korisnik);
        long alternativa = dodajPredlog("Alternativni predlog S306", korisnik);
        jdbc.update("insert into kategorija_namirnice (naziv, aktivan) values ('Druga kategorija S306', true)");
        Long kategorijaId = jdbc.queryForObject(
                "select id from kategorija_namirnice where naziv = 'Druga kategorija S306'", Long.class);

        mvc.perform(get(PREDLOZI).with(jwt())).andExpect(status().isForbidden());
        mvc.perform(get(PREDLOZI).with(jwt().authorities(ADMIN)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(alternativa))
                .andExpect(jsonPath("$[0].podnosilac").value("s306_korisnik"))
                .andExpect(jsonPath("$[0].status").value("NA_CEKANJU"));
        odluci(prihvacen, """
                {"odluka":"PRIHVATI","odgovor":"  Odgovara predloženom nazivu.  "}
                """)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("PRIHVACEN"))
                .andExpect(jsonPath("$.usvojenaKategorija").value("Nova kategorija S306"));
        odluci(prihvacen, """
                {"odluka":"ODBIJ"}
                """).andExpect(status().isConflict());
        odluci(odbijen, """
                {"odluka":"ODBIJ"}
                """)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("ODBIJEN"))
                .andExpect(jsonPath("$.usvojenaKategorija").doesNotExist());
        odluci(alternativa, """
                {"odluka":"PREDLOZI_DRUGU"}
                """).andExpect(status().isBadRequest());
        odluci(alternativa, """
                {"odluka":"PREDLOZI_DRUGU","kategorijaId":%d}
                """.formatted(kategorijaId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.usvojenaKategorija").value("Druga kategorija S306"));

        mvc.perform(get("/api/notifikacije").with(jwt().jwt(token -> token.claim(JwtService.CLAIM_ID, korisnik))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(3))
                .andExpect(jsonPath("$[0].naslov").value("Odluka o predlogu kategorije"))
                .andExpect(jsonPath("$[0].poruka").value(containsString("Druga kategorija S306")))
                .andExpect(jsonPath("$[1].poruka").value(containsString("je odbijen")))
                .andExpect(jsonPath("$[2].poruka").value(containsString("Odgovara predloženom nazivu.")));
        mvc.perform(get(PREDLOZI).with(jwt().authorities(ADMIN)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].usvojenaKategorija").value("Druga kategorija S306"));
        assertEquals(kategorijaId, jdbc.queryForObject(
                "select usvojena_kategorija_id from predlog_kategorije where id = ?", Long.class, alternativa));
        assertEquals(3, jdbc.queryForObject("""
                select count(*) from notifikacija where primalac_id = ? and tip = 'ODLUKA_O_PREDLOGU'
                """, Integer.class, korisnik));
        assertEquals(1, jdbc.queryForObject("""
                select count(*) from kategorija_namirnice where naziv = 'Nova kategorija S306' and aktivan
                """, Integer.class));
        assertEquals(0, jdbc.queryForObject("""
                select count(*) from kategorija_namirnice where naziv = 'Odbijena kategorija S306'
                """, Integer.class));
    }

    private long dodajPredlog(String naziv, long korisnik) {
        jdbc.update("""
                insert into predlog_kategorije
                  (element, predlozeni_naziv, status, datum_podnosenja, podnosilac_id)
                values ('Proba namirnice', ?, 'NA_CEKANJU', current_timestamp, ?)
                """, naziv, korisnik);
        return jdbc.queryForObject("select id from predlog_kategorije where predlozeni_naziv = ?", Long.class, naziv);
    }

    private ResultActions odluci(long id, String telo) throws Exception {
        return mvc.perform(post(PREDLOZI + "/{id}/odluka", id).with(jwt().authorities(ADMIN))
                .contentType(MediaType.APPLICATION_JSON).content(telo));
    }
}
