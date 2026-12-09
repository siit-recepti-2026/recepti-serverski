package rs.ac.uns.ftn.siit.recepti.controller;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;
import rs.ac.uns.ftn.siit.recepti.service.JwtService;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class PredlogKategorijeControllerTests {
    @Autowired
    private MockMvc mvc;
    @Autowired
    private JdbcTemplate jdbc;

    @Test
    void cuvaPredlogPrijavljenogKorisnikaIObavestavaAdministratora() throws Exception {
        Long admin = jdbc.queryForObject("select id from korisnik where korisnicko_ime = 'admin'", Long.class);
        jdbc.update("""
                insert into korisnik
                  (korisnicko_ime, email, lozinka, uloga, aktiviran, datum_registracije, region_id)
                select 's305_korisnik', 's305@example.invalid', lozinka, 'KORISNIK', true,
                       datum_registracije, region_id
                from korisnik where id = ?
                """, admin);
        Long korisnik = jdbc.queryForObject("select id from korisnik where korisnicko_ime = 's305_korisnik'", Long.class);
        jdbc.update("insert into kategorija_namirnice (naziv, aktivan) values ('S3-05 test', true)");
        jdbc.update("""
                insert into namirnica
                  (naziv, vrsta, podrazumevana_jedinica, dozvoljena_bez_kolicine, aktivan, kategorija_id)
                select 'Testna namirnica', 'GENERICKA', 'GRAM', false, true, id
                from kategorija_namirnice where naziv = 'S3-05 test'
                """);
        Long namirnica = jdbc.queryForObject("select id from namirnica where naziv = 'Testna namirnica'", Long.class);

        mvc.perform(post("/api/predlozi-kategorija")
                        .with(jwt().jwt(token -> token.claim(JwtService.CLAIM_ID, korisnik)))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"namirnicaId":%d,"predlozeniNaziv":"  Nova testna kategorija  "}
                                """.formatted(namirnica)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").isNumber());
        var red = jdbc.queryForMap("""
                select id, element, status, objasnjenje, podnosilac_id from predlog_kategorije
                where predlozeni_naziv = 'Nova testna kategorija'
                """);
        assertEquals("Testna namirnica", red.get("element"));
        assertEquals("NA_CEKANJU", red.get("status"));
        assertEquals(korisnik, red.get("podnosilac_id"));
        assertNull(red.get("objasnjenje"));
        assertEquals(admin, jdbc.queryForObject("""
                select primalac_id from notifikacija where tip = 'NOVI_PREDLOG' and id_sadrzaja = ?
                """, Long.class, red.get("id")));
        mvc.perform(get("/api/notifikacije").with(jwt().jwt(token -> token.claim(JwtService.CLAIM_ID, admin))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].naslov").value("Novi predlog kategorije"));

        mvc.perform(get("/api/predlozi-kategorija/{id}", red.get("id"))
                        .with(jwt().jwt(token -> token.claim(JwtService.CLAIM_ID, korisnik))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.predlozeniNaziv").value("Nova testna kategorija"))
                .andExpect(jsonPath("$.status").value("NA_CEKANJU"));
        mvc.perform(get("/api/predlozi-kategorija/{id}", red.get("id"))
                        .with(jwt().jwt(token -> token.claim(JwtService.CLAIM_ID, admin))))
                .andExpect(status().isNotFound());
    }

    @Test
    void odbijaGostaINepostojecuNamirnicu() throws Exception {
        Long admin = jdbc.queryForObject("select id from korisnik where korisnicko_ime = 'admin'", Long.class);
        String telo = """
                {"namirnicaId":9223372036854775807,"predlozeniNaziv":"Nedostupna kategorija"}
                """;
        mvc.perform(post("/api/predlozi-kategorija").contentType(MediaType.APPLICATION_JSON).content(telo))
                .andExpect(status().isUnauthorized());
        mvc.perform(post("/api/predlozi-kategorija")
                        .with(jwt().jwt(token -> token.claim(JwtService.CLAIM_ID, admin)))
                        .contentType(MediaType.APPLICATION_JSON).content(telo))
                .andExpect(status().isBadRequest());
        assertEquals(0, jdbc.queryForObject(
                "select count(*) from predlog_kategorije where predlozeni_naziv = 'Nedostupna kategorija'",
                Integer.class));
    }
}
