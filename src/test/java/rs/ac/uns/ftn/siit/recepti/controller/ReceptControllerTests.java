package rs.ac.uns.ftn.siit.recepti.controller;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;
import rs.ac.uns.ftn.siit.recepti.service.JwtService;

import static org.hamcrest.Matchers.hasItem;
import static org.hamcrest.Matchers.not;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class ReceptControllerTests {
    @Autowired
    private MockMvc mvc;
    @Autowired
    private JdbcTemplate jdbc;

    private Long korisnik;
    private Long tipJela;
    private Long tipObroka;
    private Long tipIshrane;
    private Long brasno;
    private Long so;

    //Korisnik, tipovi, namirnice (brasno sa alergenom, so bez) za svaki test; @Transactional ih posle brise
    @BeforeEach
    void pripremi() {
        Long admin = jdbc.queryForObject("select id from korisnik where korisnicko_ime = 'admin'", Long.class);
        jdbc.update("""
                insert into korisnik
                  (korisnicko_ime, email, lozinka, uloga, aktiviran, datum_registracije, region_id)
                select 't29_autor', 't29@example.invalid', lozinka, 'KORISNIK', true,
                       datum_registracije, region_id
                from korisnik where id = ?
                """, admin);
        korisnik = id("select id from korisnik where korisnicko_ime = 't29_autor'");

        jdbc.update("insert into tip_jela (naziv, aktivan) values ('T-29 jelo', true), ('T-29 stari tip', false)");
        jdbc.update("insert into tip_obroka (naziv, aktivan) values ('T-29 obrok', true)");
        jdbc.update("insert into tip_ishrane (naziv, aktivan) values ('T-29 ishrana', true)");
        tipJela = id("select id from tip_jela where naziv = 'T-29 jelo'");
        tipObroka = id("select id from tip_obroka where naziv = 'T-29 obrok'");
        tipIshrane = id("select id from tip_ishrane where naziv = 'T-29 ishrana'");

        jdbc.update("insert into kategorija_namirnice (naziv, aktivan) values ('T-29 kategorija', true)");
        jdbc.update("insert into alergen (naziv, opis, aktivan) values ('T-29 gluten', 'Test', true)");
        jdbc.update("""
                insert into namirnica
                  (naziv, vrsta, podrazumevana_jedinica, dozvoljena_bez_kolicine, aktivan, kategorija_id)
                select podaci.naziv, 'GENERICKA', 'GRAM', false, true, kategorija.id
                from (values ('T-29 brasno'), ('T-29 so')) as podaci(naziv)
                cross join kategorija_namirnice kategorija
                where kategorija.naziv = 'T-29 kategorija'
                """);
        brasno = id("select id from namirnica where naziv = 'T-29 brasno'");
        so = id("select id from namirnica where naziv = 'T-29 so'");
        jdbc.update("insert into namirnica_alergen (namirnica_id, alergen_id) "
                + "select ?, id from alergen where naziv = 'T-29 gluten'", brasno);
    }

    @Test
    void kreiraReceptKojiSeOtvaraUPrikazuDetalja() throws Exception {
        Long glavna = slika();
        Long dodatna = slika();
        Long slikaKoraka = slika();

        String odgovor = mvc.perform(post("/api/recepti")
                        .with(jwt().jwt(token -> token.claim(JwtService.CLAIM_ID, korisnik)))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(recept(glavna, dodatna, slikaKoraka, "\"trajanjeMin\":20")))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.naziv").value("T-29 palacinke"))
                .andExpect(jsonPath("$.autor").value("t29_autor"))
                //Alergeni se ne salju, vec se racunaju iz namirnica
                .andExpect(jsonPath("$.alergeni[0]").value("T-29 gluten"))
                .andExpect(jsonPath("$.sastojci[1].kolicina").doesNotExist())
                .andExpect(jsonPath("$.sastojci[1].mernaJedinica").doesNotExist())
                .andExpect(jsonPath("$.koraci[0].redniBroj").value(1))
                .andExpect(jsonPath("$.koraci[1].redniBroj").value(2))
                .andExpect(jsonPath("$.koraci[1].fotografije.length()").value(1))
                .andExpect(jsonPath("$.dodatneFotografije.length()").value(1))
                .andReturn().getResponse().getContentAsString();
        Long id = Long.valueOf(odgovor.replaceAll("(?s).*?\"id\":(\\d+).*", "$1"));

        //Sacuvan recept se otvara na javnoj stranici recepta (S1-15), i bez prijave
        mvc.perform(get("/api/recepti/" + id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.naziv").value("T-29 palacinke"))
                .andExpect(jsonPath("$.tipJela").value("T-29 jelo"))
                .andExpect(jsonPath("$.poreklo.grad").value("Novi Sad"))
                .andExpect(jsonPath("$.sastojci.length()").value(2));

        mvc.perform(get("/api/recepti/mapa"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(id))
                .andExpect(jsonPath("$[0].drzava").value("Srbija"))
                .andExpect(jsonPath("$[0].autor").value("t29_autor"))
                .andExpect(jsonPath("$[0].tipJela").value("T-29 jelo"))
                .andExpect(jsonPath("$[0].glavnaFotografija").isString())
                .andExpect(jsonPath("$[0].poreklo.grad").value("Novi Sad"))
                .andExpect(jsonPath("$[0].brojOcena").value(0))
                .andExpect(jsonPath("$[0].geografskaSirina").value(44.0165))
                .andExpect(jsonPath("$[0].geografskaDuzina").value(21.0059));

        mvc.perform(get("/api/recepti/mapa").param("prema", "POREKLO"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(id))
                .andExpect(jsonPath("$[0].grad").value("Novi Sad"))
                .andExpect(jsonPath("$[0].geografskaSirina").value(45.25));

        jdbc.update("update recept set poreklo_id = null where id = ?", id);
        mvc.perform(get("/api/recepti/mapa").param("prema", "POREKLO"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[*].id", not(hasItem(id.intValue()))));
        mvc.perform(get("/api/recepti/mapa").param("prema", "REGION_AUTORA"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(id));

        jdbc.update("update recept set uklonjen = true where id = ?", id);
        mvc.perform(get("/api/recepti/mapa"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[*].id", not(hasItem(id.intValue()))));
    }

    @Test
    void odbijaGostaINeispravanRecept() throws Exception {
        Long glavna = slika();
        String ispravan = recept(glavna, slika(), slika(), "\"trajanjeMin\":20");

        mvc.perform(post("/api/recepti").contentType(MediaType.APPLICATION_JSON).content(ispravan))
                .andExpect(status().isUnauthorized());

        mvc.perform(post("/api/recepti")
                        .with(jwt().jwt(token -> token.claim(JwtService.CLAIM_ID, korisnik)))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.greske.naziv").value("Naziv je obavezan"))
                .andExpect(jsonPath("$.greske.sastojci").exists())
                .andExpect(jsonPath("$.greske.glavnaFotografijaId").exists());

        //Przenje bez trajanja: uslovni validator
        mvc.perform(post("/api/recepti")
                        .with(jwt().jwt(token -> token.claim(JwtService.CLAIM_ID, korisnik)))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(recept(glavna, slika(), slika(), "\"trajanjeMin\":null")))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.greske['koraci[1].trajanjeUzTermickuObradu']").exists());

        assertEquals(0, jdbc.queryForObject("select count(*) from recept where naziv = 'T-29 palacinke'",
                Integer.class));
    }

    @Test
    void odbijaNeaktivanTipIVecIskoriscenuFotografiju() throws Exception {
        Long stariTip = id("select id from tip_jela where naziv = 'T-29 stari tip'");
        Long glavna = slika();

        mvc.perform(post("/api/recepti")
                        .with(jwt().jwt(token -> token.claim(JwtService.CLAIM_ID, korisnik)))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(recept(glavna, slika(), slika(), "\"trajanjeMin\":20")
                                .replace("\"tipJelaId\": " + tipJela, "\"tipJelaId\": " + stariTip)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.greske.tipJelaId").value("Izabrani tip jela ne postoji"));

        mvc.perform(post("/api/recepti")
                        .with(jwt().jwt(token -> token.claim(JwtService.CLAIM_ID, korisnik)))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(recept(glavna, slika(), slika(), "\"trajanjeMin\":20")))
                .andExpect(status().isCreated());

        //Ista glavna fotografija u drugom receptu
        mvc.perform(post("/api/recepti")
                        .with(jwt().jwt(token -> token.claim(JwtService.CLAIM_ID, korisnik)))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(recept(glavna, slika(), slika(), "\"trajanjeMin\":20")))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.greske.glavnaFotografijaId").value("Izabrana fotografija je vec iskoriscena"));
    }

    @Test
    void tipoviReceptaSuJavniIBezNeaktivnih() throws Exception {
        mvc.perform(get("/api/tipovi-recepta"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.tipoviJela[*].naziv", hasItem("T-29 jelo")))
                .andExpect(jsonPath("$.tipoviJela[*].naziv", not(hasItem("T-29 stari tip"))))
                .andExpect(jsonPath("$.tipoviObroka[*].naziv", hasItem("T-29 obrok")))
                .andExpect(jsonPath("$.tipoviIshrane[*].naziv", hasItem("T-29 ishrana")));
    }

    //Recept sa dva sastojka (brasno sa kolicinom, so po ukusu) i dva koraka; trajanje drugog koraka se zadaje
    private String recept(Long glavna, Long dodatna, Long slikaKoraka, String trajanjeDrugogKoraka) {
        return """
                {
                  "naziv": "T-29 palacinke",
                  "tipJelaId": %d,
                  "tipoviObrokaIds": [%d],
                  "tipoviIshraneIds": [%d],
                  "brojPorcija": 4,
                  "ukupnoVremePripremeMin": 30,
                  "glavnaFotografijaId": %d,
                  "dodatneFotografijeIds": [%d],
                  "videoUrl": "https://www.youtube.com/watch?v=t29",
                  "prica": "Test prica",
                  "poreklo": {"drzava": "Srbija", "region": "Vojvodina", "grad": "Novi Sad",
                              "geografskaSirina": 45.25, "geografskaDuzina": 19.84},
                  "sastojci": [
                    {"namirnicaId": %d, "kolicina": 200, "mernaJedinica": "GRAM"},
                    {"namirnicaId": %d}
                  ],
                  "koraci": [
                    {"opis": "Umutiti testo", "tipPripreme": "BEZ_TERMICKE_OBRADE"},
                    {"opis": "Przenje", "tipPripreme": "PRZENJE", %s, "fotografijeIds": [%d]}
                  ]
                }
                """.formatted(tipJela, tipObroka, tipIshrane, glavna, dodatna, brasno, so,
                trajanjeDrugogKoraka, slikaKoraka);
    }

    //Fotografija kao da je otpremljena preko POST /api/slike (samo red u bazi, bez fajla)
    private Long slika() {
        jdbc.update("insert into fotografija (url, datum_postavljanja, uklonjena) values ('/slike/t29.png', now(), false)");
        return id("select max(id) from fotografija");
    }

    private Long id(String upit) {
        return jdbc.queryForObject(upit, Long.class);
    }
}
