package rs.ac.uns.ftn.siit.recepti.controller;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.transaction.annotation.Transactional;
import rs.ac.uns.ftn.siit.recepti.service.JwtService;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

//Prijava sadrzaja i notifikacija administratoru o novoj prijavi (S2-11)
@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class PrijavaSadrzajaControllerTests {
    @Autowired
    private MockMvc mvc;
    @Autowired
    private JdbcTemplate jdbc;

    private Long admin;
    private Long korisnik;
    private Long recept;

    //Korisnik i recept za svaki test; @Transactional ih posle brise
    @BeforeEach
    void pripremi() {
        admin = id("select id from korisnik where korisnicko_ime = 'admin'");
        jdbc.update("""
                insert into korisnik
                  (korisnicko_ime, email, lozinka, uloga, aktiviran, datum_registracije, region_id)
                select 's211_korisnik', 's211@example.invalid', lozinka, 'KORISNIK', true,
                       datum_registracije, region_id
                from korisnik where id = ?
                """, admin);
        korisnik = id("select id from korisnik where korisnicko_ime = 's211_korisnik'");
        jdbc.update("insert into tip_jela (naziv, aktivan) values ('S2-11 jelo', true)");
        jdbc.update("""
                insert into fotografija (url, datum_postavljanja, uklonjena)
                values ('/slike/s211-test.jpg', current_timestamp, false)
                """);
        jdbc.update("""
                insert into recept
                  (naziv, broj_porcija, ukupno_vreme_pripreme_min, datum_objave, uklonjen,
                   autor_id, region_autora_id, tip_jela_id, glavna_fotografija_id)
                select 'S2-11 proja', 4, 45, current_timestamp, false, autor.id, autor.region_id,
                       (select id from tip_jela where naziv = 'S2-11 jelo'),
                       (select id from fotografija where url = '/slike/s211-test.jpg')
                from korisnik autor where autor.id = ?
                """, admin);
        recept = id("select id from recept where naziv = 'S2-11 proja'");
    }

    @Test
    void novaPrijavaObavestavaAdministratora() throws Exception {
        prijaviRecept().andExpect(status().is2xxSuccessful());

        Long prijava = id("select id from prijava where razlog = 'S2-11 test razlog'");
        var notifikacija = jdbc.queryForMap(
                "select primalac_id, naslov, poruka, id_sadrzaja from notifikacija where tip = 'NOVA_PRIJAVA'");
        assertEquals(admin, notifikacija.get("primalac_id"));
        assertEquals("Nova prijava sadržaja", notifikacija.get("naslov"));
        assertEquals("Korisnik s211_korisnik je poslao prijavu recepta „S2-11 proja“.", notifikacija.get("poruka"));
        assertEquals(prijava, notifikacija.get("id_sadrzaja"));
    }

    @Test
    void odbijenaPonovljenaPrijavaNeSaljeNovuNotifikaciju() throws Exception {
        prijaviRecept().andExpect(status().is2xxSuccessful());
        prijaviRecept().andExpect(status().isConflict());

        assertEquals(1, jdbc.queryForObject(
                "select count(*) from notifikacija where tip = 'NOVA_PRIJAVA'", Integer.class));
    }

    private ResultActions prijaviRecept() throws Exception {
        return mvc.perform(post("/api/prijave")
                .with(jwt().jwt(token -> token.claim(JwtService.CLAIM_ID, korisnik)))
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {"receptId":%d,"razlog":"S2-11 test razlog"}
                        """.formatted(recept)));
    }

    private Long id(String upit) {
        return jdbc.queryForObject(upit, Long.class);
    }
}