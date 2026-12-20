BEGIN;

-- Istovremena pokretanja servera dele isti početni unos za ovu bazu.
SELECT pg_advisory_xact_lock(hashtext('recepti:T-16:pocetni-podaci'));

CREATE TABLE IF NOT EXISTS pocetni_unosi (
                                             oznaka VARCHAR(50) PRIMARY KEY
    );

-- Oznaka i podaci se čuvaju u istoj transakciji. Kasnije izmene se ne prepisuju.
WITH prvi_unos AS (
INSERT INTO pocetni_unosi (oznaka)
VALUES ('T-16')
ON CONFLICT (oznaka) DO NOTHING
    RETURNING oznaka
    ), tipovi_jela AS (
INSERT INTO tip_jela (naziv, aktivan)
SELECT podaci.naziv, TRUE
FROM (VALUES
    ('Supa'),
    ('Čorba'),
    ('Testenina'),
    ('Pica'),
    ('Sendvič'),
    ('Burger'),
    ('Rižoto'),
    ('Jelo od mesa'),
    ('Jelo od ribe'),
    ('Jelo od povrća'),
    ('Pekarski proizvod'),
    ('Kolač'),
    ('Torta'),
    ('Palačinke')
    ) AS podaci(naziv)
    CROSS JOIN prvi_unos
ON CONFLICT (naziv) DO NOTHING
    ), tipovi_obroka AS (
INSERT INTO tip_obroka (naziv, aktivan)
SELECT podaci.naziv, TRUE
FROM (VALUES
    ('Doručak'),
    ('Ručak'),
    ('Večera'),
    ('Glavna jela'),
    ('Predjela'),
    ('Salate'),
    ('Deserti'),
    ('Pića')
    ) AS podaci(naziv)
    CROSS JOIN prvi_unos
ON CONFLICT (naziv) DO NOTHING
    ), tipovi_ishrane AS (
INSERT INTO tip_ishrane (naziv, aktivan)
SELECT podaci.naziv, TRUE
FROM (VALUES
    ('Vegetarijanska'),
    ('Veganska'),
    ('Posna'),
    ('Mrsna'),
    ('Hrono'),
    ('Pesketarijanska')
    ) AS podaci(naziv)
    CROSS JOIN prvi_unos
ON CONFLICT (naziv) DO NOTHING
    )
INSERT INTO kategorija_namirnice (naziv, aktivan)
SELECT podaci.naziv, TRUE
FROM (VALUES
          ('Povrće'),
          ('Voće'),
          ('Meso'),
          ('Riba'),
          ('Mlečni proizvodi'),
          ('Žitarice'),
          ('Začini'),
          ('Orašasti plodovi')
     ) AS podaci(naziv)
         CROSS JOIN prvi_unos
    ON CONFLICT (naziv) DO NOTHING;

-- T-18 koristi kategorije iz T-16. Postojeći unosi zadržavaju svoje vrednosti.
WITH prvi_unos AS (
INSERT INTO pocetni_unosi (oznaka)
VALUES ('T-18')
ON CONFLICT (oznaka) DO NOTHING
    RETURNING oznaka
    ), alergeni AS (
INSERT INTO alergen (naziv, opis, aktivan)
SELECT podaci.naziv, podaci.opis, TRUE
FROM (VALUES
    ('Gluten', 'Žitarice koje sadrže gluten, poput pšenice, raži i ječma.'),
    ('Ljuskari', 'Ljuskari, poput kozica, rakova i jastoga.'),
    ('Jaja', 'Jaja i proizvodi od jaja.'),
    ('Riba', 'Riba i proizvodi od ribe.'),
    ('Kikiriki', 'Kikiriki i proizvodi od kikirikija.'),
    ('Soja', 'Soja i proizvodi od soje.'),
    ('Mleko', 'Mleko i mlečni proizvodi.'),
    ('Orašasti plodovi', 'Orašasti plodovi, poput oraha, badema i lešnika.'),
    ('Celer', 'Celer i proizvodi od celera.'),
    ('Slačica', 'Slačica i proizvodi od slačice, poput senfa.'),
    ('Susam', 'Susam i proizvodi od susama.'),
    ('Sumpor-dioksid i sulfiti', 'Sumpor-dioksid i sulfiti u hrani i piću.'),
    ('Lupina', 'Lupina i proizvodi od lupine.'),
    ('Mekušci', 'Mekušci, poput dagnji, lignji i hobotnice.')
    ) AS podaci(naziv, opis)
    CROSS JOIN prvi_unos
ON CONFLICT (naziv) DO NOTHING
    )
INSERT INTO namirnica (
    naziv, vrsta, podrazumevana_jedinica, dozvoljena_bez_kolicine, aktivan, kategorija_id
)
SELECT podaci.naziv, 'GENERICKA', podaci.jedinica, podaci.bez_kolicine, TRUE, kategorija.id
FROM (VALUES
          ('Krompir', 'Povrće', 'GRAM', FALSE),
          ('Crni luk', 'Povrće', 'KOMAD', FALSE),
          ('Beli luk', 'Povrće', 'GRAM', FALSE),
          ('Šargarepa', 'Povrće', 'KOMAD', FALSE),
          ('Paradajz', 'Povrće', 'KOMAD', FALSE),
          ('Paprika', 'Povrće', 'KOMAD', FALSE),
          ('Krastavac', 'Povrće', 'KOMAD', FALSE),
          ('Tikvica', 'Povrće', 'KOMAD', FALSE),
          ('Jabuka', 'Voće', 'KOMAD', FALSE),
          ('Banana', 'Voće', 'KOMAD', FALSE),
          ('Limun', 'Voće', 'KOMAD', FALSE),
          ('Pomorandža', 'Voće', 'KOMAD', FALSE),
          ('Jagoda', 'Voće', 'GRAM', FALSE),
          ('Borovnica', 'Voće', 'GRAM', FALSE),
          ('Pileći file', 'Meso', 'GRAM', FALSE),
          ('Ćureći file', 'Meso', 'GRAM', FALSE),
          ('Mlevena junetina', 'Meso', 'GRAM', FALSE),
          ('Svinjski file', 'Meso', 'GRAM', FALSE),
          ('Slanina', 'Meso', 'GRAM', FALSE),
          ('Šunka', 'Meso', 'GRAM', FALSE),
          ('Losos', 'Riba', 'GRAM', FALSE),
          ('Tuna', 'Riba', 'GRAM', FALSE),
          ('Pastrmka', 'Riba', 'GRAM', FALSE),
          ('Oslić', 'Riba', 'GRAM', FALSE),
          ('Sardina', 'Riba', 'GRAM', FALSE),
          ('Mleko', 'Mlečni proizvodi', 'MILILITAR', FALSE),
          ('Jogurt', 'Mlečni proizvodi', 'MILILITAR', FALSE),
          ('Maslac', 'Mlečni proizvodi', 'GRAM', FALSE),
          ('Kisela pavlaka', 'Mlečni proizvodi', 'GRAM', FALSE),
          ('Pavlaka za kuvanje', 'Mlečni proizvodi', 'MILILITAR', FALSE),
          ('Mocarela', 'Mlečni proizvodi', 'GRAM', FALSE),
          ('Parmezan', 'Mlečni proizvodi', 'GRAM', FALSE),
          ('Pšenično brašno', 'Žitarice', 'GRAM', FALSE),
          ('Kukuruzno brašno', 'Žitarice', 'GRAM', FALSE),
          ('Pirinač', 'Žitarice', 'GRAM', FALSE),
          ('Ovsene pahuljice', 'Žitarice', 'GRAM', FALSE),
          ('Kus-kus', 'Žitarice', 'GRAM', FALSE),
          ('Testenina', 'Žitarice', 'GRAM', FALSE),
          ('So', 'Začini', 'KASICICA', TRUE),
          ('Crni biber', 'Začini', 'KASICICA', TRUE),
          ('Mlevena paprika', 'Začini', 'KASICICA', TRUE),
          ('Origano', 'Začini', 'KASICICA', TRUE),
          ('Bosiljak', 'Začini', 'KASICICA', TRUE),
          ('Peršun', 'Začini', 'GRAM', TRUE),
          ('Cimet', 'Začini', 'KASICICA', TRUE),
          ('Orah', 'Orašasti plodovi', 'GRAM', FALSE),
          ('Badem', 'Orašasti plodovi', 'GRAM', FALSE),
          ('Lešnik', 'Orašasti plodovi', 'GRAM', FALSE),
          ('Indijski orah', 'Orašasti plodovi', 'GRAM', FALSE),
          ('Pistać', 'Orašasti plodovi', 'GRAM', FALSE)
     ) AS podaci(naziv, kategorija, jedinica, bez_kolicine)
         JOIN kategorija_namirnice AS kategorija ON kategorija.naziv = podaci.kategorija
         CROSS JOIN prvi_unos
    ON CONFLICT (naziv) DO NOTHING;


-- T-19 Test korisnici, recepti, fotografije i ocene.
-- Svaka naredba radi samo dok oznaka T-19 ne postoji, a oznaka se upisuje poslednja, u istoj transakciji.
-- Test korisnici: marko, ana i jelena, lozinka za sve je lozinka123.
-- Datumi su relativni (NOW() minus broj dana), pa su ocene sveze u trenutku prvog pokretanja.
-- Pred KT2 obrisati bazu i ponovo pokrenuti server, da bi ocene opet bile iz poslednjih mesec dana.

-- Kategorija za namirnice koje ne spadaju u postojece kategorije (jaja, ulje, secer...)
INSERT INTO kategorija_namirnice (naziv, aktivan)
SELECT 'Ostalo', TRUE
    WHERE NOT EXISTS (SELECT 1 FROM pocetni_unosi WHERE oznaka = 'T-19')
ON CONFLICT (naziv) DO NOTHING;

-- Namirnice potrebne za test recepte, ukljucujuci jednu brendiranu (Vegeta)
INSERT INTO namirnica (
    naziv, vrsta, boja_teksta, podrazumevana_jedinica, dozvoljena_bez_kolicine, aktivan, kategorija_id
)
SELECT podaci.naziv, podaci.vrsta, podaci.boja, podaci.jedinica, podaci.bez_kolicine, TRUE, kategorija.id
FROM (VALUES
          ('Jaja', 'GENERICKA', NULL, 'KOMAD', FALSE, 'Ostalo'),
          ('Suncokretovo ulje', 'GENERICKA', NULL, 'MILILITAR', FALSE, 'Ostalo'),
          ('Maslinovo ulje', 'GENERICKA', NULL, 'MILILITAR', FALSE, 'Ostalo'),
          ('Šećer', 'GENERICKA', NULL, 'GRAM', FALSE, 'Ostalo'),
          ('Suvi kvasac', 'GENERICKA', NULL, 'GRAM', FALSE, 'Ostalo'),
          ('Prašak za pecivo', 'GENERICKA', NULL, 'GRAM', FALSE, 'Ostalo'),
          ('Voda', 'GENERICKA', NULL, 'MILILITAR', TRUE, 'Ostalo'),
          ('Celer', 'GENERICKA', NULL, 'GRAM', FALSE, 'Povrće'),
          ('Vegeta', 'BRENDIRANA', '#B3261E', 'KASICICA', TRUE, 'Začini')
     ) AS podaci(naziv, vrsta, boja, jedinica, bez_kolicine, kategorija)
         JOIN kategorija_namirnice AS kategorija ON kategorija.naziv = podaci.kategorija
WHERE NOT EXISTS (SELECT 1 FROM pocetni_unosi WHERE oznaka = 'T-19')
    ON CONFLICT (naziv) DO NOTHING;

-- Veze namirnica sa alergenima, iz kojih se racunaju alergeni recepta
INSERT INTO namirnica_alergen (namirnica_id, alergen_id)
SELECT namirnica.id, alergen.id
FROM (VALUES
          ('Pšenično brašno', 'Gluten'),
          ('Testenina', 'Gluten'),
          ('Ovsene pahuljice', 'Gluten'),
          ('Kus-kus', 'Gluten'),
          ('Jaja', 'Jaja'),
          ('Losos', 'Riba'),
          ('Tuna', 'Riba'),
          ('Pastrmka', 'Riba'),
          ('Oslić', 'Riba'),
          ('Sardina', 'Riba'),
          ('Mleko', 'Mleko'),
          ('Jogurt', 'Mleko'),
          ('Maslac', 'Mleko'),
          ('Kisela pavlaka', 'Mleko'),
          ('Pavlaka za kuvanje', 'Mleko'),
          ('Mocarela', 'Mleko'),
          ('Parmezan', 'Mleko'),
          ('Orah', 'Orašasti plodovi'),
          ('Badem', 'Orašasti plodovi'),
          ('Lešnik', 'Orašasti plodovi'),
          ('Indijski orah', 'Orašasti plodovi'),
          ('Pistać', 'Orašasti plodovi'),
          ('Celer', 'Celer'),
          ('Vegeta', 'Celer')
     ) AS podaci(namirnica, alergen)
         JOIN namirnica ON namirnica.naziv = podaci.namirnica
         JOIN alergen ON alergen.naziv = podaci.alergen
WHERE NOT EXISTS (SELECT 1 FROM pocetni_unosi WHERE oznaka = 'T-19')
    ON CONFLICT DO NOTHING;

-- Lokacije: regioni test korisnika (isti kao na registraciji) i Italija kao poreklo recepata
INSERT INTO lokacija (drzava, region, grad, geografska_sirina, geografska_duzina)
SELECT podaci.drzava, podaci.region, NULL, podaci.sirina, podaci.duzina
FROM (VALUES
          ('Srbija', 'Vojvodina', 45.2671, 19.8335),
          ('Srbija', 'Beograd', 44.8125, 20.4612),
          ('Srbija', 'Južna i Istočna Srbija', 43.3209, 21.8958),
          ('Italija', NULL, 41.9028, 12.4964)
     ) AS podaci(drzava, region, sirina, duzina)
WHERE NOT EXISTS (SELECT 1 FROM pocetni_unosi WHERE oznaka = 'T-19')
  AND NOT EXISTS (
    SELECT 1 FROM lokacija
    WHERE lokacija.drzava = podaci.drzava
      AND lokacija.region IS NOT DISTINCT FROM podaci.region
        AND lokacija.grad IS NULL
);

-- Test korisnici, svi aktivirani, lozinka lozinka123 (cuva se BCrypt hes)
INSERT INTO korisnik (
    korisnicko_ime, email, lozinka, uloga, aktiviran, biografija, datum_registracije, region_id
)
SELECT podaci.korisnicko_ime, podaci.email, podaci.lozinka, 'KORISNIK', TRUE, podaci.biografija,
       NOW() - INTERVAL '70 days',
    (SELECT MIN(lokacija.id) FROM lokacija
    WHERE lokacija.drzava = 'Srbija' AND lokacija.region = podaci.region AND lokacija.grad IS NULL)
FROM (VALUES
    ('marko', 'marko@recepti.test', '$2a$10$/W2RV9GIBBWqAMMrdma9IeY2XxsDlv1W4/y70QAfxERQUyMVFHhna',
    'Volim domaću kuhinju i recepte iz Vojvodine.', 'Vojvodina'),
    ('ana', 'ana@recepti.test', '$2a$10$MlW0z3h5PR5NpFQ2/dXpvOM8MjW5tGpMfI/r88r8EOt5igejjkUtK',
    'Najviše volim brze doručke i salate.', 'Beograd'),
    ('jelena', 'jelena@recepti.test', '$2a$10$kq6cixSuWqawRfjMhN7ZMOgWS0Xj9ZLth117bQ/qNv4rRPmmsysh2',
    'Pečem kolače vikendom i isprobavam italijanska jela.', 'Južna i Istočna Srbija')
    ) AS podaci(korisnicko_ime, email, lozinka, biografija, region)
WHERE NOT EXISTS (SELECT 1 FROM pocetni_unosi WHERE oznaka = 'T-19')
ON CONFLICT DO NOTHING;

-- Glavne fotografije recepata, fajlovi su u src/main/resources/static/slike
INSERT INTO fotografija (url, datum_postavljanja, uklonjena)
SELECT podaci.url, NOW() - podaci.dana * INTERVAL '1 day', FALSE
FROM (VALUES
    ('/slike/palacinke.jpg', 12),
    ('/slike/pileca-supa.jpg', 60),
    ('/slike/spagete-bolonjeze.jpg', 25),
    ('/slike/losos-krompir.jpg', 18),
    ('/slike/kaprese-salata.jpg', 8),
    ('/slike/pica-margarita.jpg', 5),
    ('/slike/proja.jpg', 3),
    ('/slike/pita-jabuke.jpg', 1)
    ) AS podaci(url, dana)
WHERE NOT EXISTS (SELECT 1 FROM pocetni_unosi WHERE oznaka = 'T-19');

-- Recepti, datum objave je pre zadatog broja dana, a region autora je trenutni region autora
INSERT INTO recept (
    naziv, broj_porcija, ukupno_vreme_pripreme_min, prica, datum_objave, uklonjen,
    autor_id, region_autora_id, poreklo_id, tip_jela_id, glavna_fotografija_id
)
SELECT podaci.naziv, podaci.porcije, podaci.vreme, podaci.prica, NOW() - podaci.dana * INTERVAL '1 day', FALSE,
    autor.id, autor.region_id,
    (SELECT MIN(lokacija.id) FROM lokacija
    WHERE lokacija.drzava = podaci.poreklo AND lokacija.region IS NULL AND lokacija.grad IS NULL),
    tip_jela.id,
    (SELECT MAX(fotografija.id) FROM fotografija WHERE fotografija.url = podaci.slika)
FROM (VALUES
    ('Palačinke', 'ana', 'Palačinke', 4, 30, 12, NULL, '/slike/palacinke.jpg',
    'Recept moje bake. Najlepše su sa domaćim džemom od šljiva.'),
    ('Pileća supa', 'marko', 'Supa', 4, 60, 60, NULL, '/slike/pileca-supa.jpg',
    'Supa koja se kod nas kuva svake nedelje.'),
    ('Špagete bolonjeze', 'marko', 'Testenina', 4, 45, 25, 'Italija', '/slike/spagete-bolonjeze.jpg', NULL),
    ('Losos sa krompirom', 'jelena', 'Jelo od ribe', 2, 40, 18, NULL, '/slike/losos-krompir.jpg', NULL),
    ('Kaprese salata', 'ana', 'Jelo od povrća', 2, 10, 8, 'Italija', '/slike/kaprese-salata.jpg', NULL),
    ('Pica margarita', 'jelena', 'Pica', 2, 90, 5, 'Italija', '/slike/pica-margarita.jpg',
    'Najjednostavnija pica, a i dalje najbolja.'),
    ('Proja', 'marko', 'Pekarski proizvod', 6, 50, 3, NULL, '/slike/proja.jpg', NULL),
    ('Pita sa jabukama', 'jelena', 'Kolač', 8, 75, 1, NULL, '/slike/pita-jabuke.jpg', NULL)
    ) AS podaci(naziv, autor, tip_jela, porcije, vreme, dana, poreklo, slika, prica)
    JOIN korisnik AS autor ON autor.korisnicko_ime = podaci.autor
    JOIN tip_jela ON tip_jela.naziv = podaci.tip_jela
WHERE NOT EXISTS (SELECT 1 FROM pocetni_unosi WHERE oznaka = 'T-19');

-- Tipovi obroka recepata
INSERT INTO recept_tip_obroka (recept_id, tip_obroka_id)
SELECT recept.id, tip_obroka.id
FROM (VALUES
          ('Palačinke', 'Doručak'),
          ('Palačinke', 'Deserti'),
          ('Pileća supa', 'Ručak'),
          ('Špagete bolonjeze', 'Ručak'),
          ('Špagete bolonjeze', 'Glavna jela'),
          ('Losos sa krompirom', 'Večera'),
          ('Losos sa krompirom', 'Glavna jela'),
          ('Kaprese salata', 'Predjela'),
          ('Kaprese salata', 'Salate'),
          ('Pica margarita', 'Večera'),
          ('Proja', 'Doručak'),
          ('Pita sa jabukama', 'Deserti')
     ) AS podaci(recept, tip)
         JOIN recept ON recept.naziv = podaci.recept
         JOIN korisnik AS autor ON autor.id = recept.autor_id AND autor.email LIKE '%@recepti.test'
         JOIN tip_obroka ON tip_obroka.naziv = podaci.tip
WHERE NOT EXISTS (SELECT 1 FROM pocetni_unosi WHERE oznaka = 'T-19');

-- Tipovi ishrane recepata
INSERT INTO recept_tip_ishrane (recept_id, tip_ishrane_id)
SELECT recept.id, tip_ishrane.id
FROM (VALUES
          ('Palačinke', 'Vegetarijanska'),
          ('Pileća supa', 'Mrsna'),
          ('Špagete bolonjeze', 'Mrsna'),
          ('Losos sa krompirom', 'Pesketarijanska'),
          ('Kaprese salata', 'Vegetarijanska'),
          ('Pica margarita', 'Vegetarijanska'),
          ('Proja', 'Vegetarijanska'),
          ('Pita sa jabukama', 'Vegetarijanska')
     ) AS podaci(recept, tip)
         JOIN recept ON recept.naziv = podaci.recept
         JOIN korisnik AS autor ON autor.id = recept.autor_id AND autor.email LIKE '%@recepti.test'
         JOIN tip_ishrane ON tip_ishrane.naziv = podaci.tip
WHERE NOT EXISTS (SELECT 1 FROM pocetni_unosi WHERE oznaka = 'T-19');

-- Sastojci, kolicina i merna jedinica su prazni kod namirnica "po ukusu"
INSERT INTO stavka_recepta (kolicina, merna_jedinica, recept_id, namirnica_id)
SELECT podaci.kolicina, podaci.jedinica, recept.id, namirnica.id
FROM (VALUES
          ('Palačinke', 'Pšenično brašno', 250, 'GRAM'),
          ('Palačinke', 'Mleko', 500, 'MILILITAR'),
          ('Palačinke', 'Jaja', 2, 'KOMAD'),
          ('Palačinke', 'Šećer', 20, 'GRAM'),
          ('Palačinke', 'Suncokretovo ulje', 50, 'MILILITAR'),
          ('Palačinke', 'So', NULL, NULL),
          ('Pileća supa', 'Pileći file', 400, 'GRAM'),
          ('Pileća supa', 'Šargarepa', 2, 'KOMAD'),
          ('Pileća supa', 'Crni luk', 1, 'KOMAD'),
          ('Pileća supa', 'Celer', 100, 'GRAM'),
          ('Pileća supa', 'Voda', 2, 'LITAR'),
          ('Pileća supa', 'Vegeta', 1, 'KASICICA'),
          ('Pileća supa', 'Peršun', NULL, NULL),
          ('Pileća supa', 'So', NULL, NULL),
          ('Špagete bolonjeze', 'Testenina', 400, 'GRAM'),
          ('Špagete bolonjeze', 'Mlevena junetina', 400, 'GRAM'),
          ('Špagete bolonjeze', 'Paradajz', 4, 'KOMAD'),
          ('Špagete bolonjeze', 'Crni luk', 1, 'KOMAD'),
          ('Špagete bolonjeze', 'Beli luk', 10, 'GRAM'),
          ('Špagete bolonjeze', 'Maslinovo ulje', 30, 'MILILITAR'),
          ('Špagete bolonjeze', 'Parmezan', 50, 'GRAM'),
          ('Špagete bolonjeze', 'So', NULL, NULL),
          ('Špagete bolonjeze', 'Crni biber', NULL, NULL),
          ('Losos sa krompirom', 'Losos', 300, 'GRAM'),
          ('Losos sa krompirom', 'Krompir', 500, 'GRAM'),
          ('Losos sa krompirom', 'Limun', 1, 'KOMAD'),
          ('Losos sa krompirom', 'Maslac', 30, 'GRAM'),
          ('Losos sa krompirom', 'Beli luk', 5, 'GRAM'),
          ('Losos sa krompirom', 'So', NULL, NULL),
          ('Losos sa krompirom', 'Crni biber', NULL, NULL),
          ('Kaprese salata', 'Paradajz', 2, 'KOMAD'),
          ('Kaprese salata', 'Mocarela', 125, 'GRAM'),
          ('Kaprese salata', 'Maslinovo ulje', 20, 'MILILITAR'),
          ('Kaprese salata', 'Bosiljak', NULL, NULL),
          ('Kaprese salata', 'So', NULL, NULL),
          ('Pica margarita', 'Pšenično brašno', 300, 'GRAM'),
          ('Pica margarita', 'Voda', 200, 'MILILITAR'),
          ('Pica margarita', 'Suvi kvasac', 7, 'GRAM'),
          ('Pica margarita', 'Maslinovo ulje', 20, 'MILILITAR'),
          ('Pica margarita', 'Paradajz', 3, 'KOMAD'),
          ('Pica margarita', 'Mocarela', 200, 'GRAM'),
          ('Pica margarita', 'Bosiljak', NULL, NULL),
          ('Pica margarita', 'Origano', NULL, NULL),
          ('Pica margarita', 'So', NULL, NULL),
          ('Proja', 'Kukuruzno brašno', 300, 'GRAM'),
          ('Proja', 'Jaja', 3, 'KOMAD'),
          ('Proja', 'Jogurt', 250, 'MILILITAR'),
          ('Proja', 'Suncokretovo ulje', 100, 'MILILITAR'),
          ('Proja', 'Prašak za pecivo', 10, 'GRAM'),
          ('Proja', 'So', NULL, NULL),
          ('Pita sa jabukama', 'Pšenično brašno', 400, 'GRAM'),
          ('Pita sa jabukama', 'Maslac', 200, 'GRAM'),
          ('Pita sa jabukama', 'Jaja', 2, 'KOMAD'),
          ('Pita sa jabukama', 'Šećer', 150, 'GRAM'),
          ('Pita sa jabukama', 'Jabuka', 6, 'KOMAD'),
          ('Pita sa jabukama', 'Cimet', 1, 'KASICICA'),
          ('Pita sa jabukama', 'Orah', 100, 'GRAM')
     ) AS podaci(recept, namirnica, kolicina, jedinica)
         JOIN recept ON recept.naziv = podaci.recept
         JOIN korisnik AS autor ON autor.id = recept.autor_id AND autor.email LIKE '%@recepti.test'
         JOIN namirnica ON namirnica.naziv = podaci.namirnica
WHERE NOT EXISTS (SELECT 1 FROM pocetni_unosi WHERE oznaka = 'T-19');

-- Koraci pripreme, trajanje je prazno za pripremu bez termicke obrade
INSERT INTO korak_pripreme (redni_broj, naslov, opis, tip_pripreme, trajanje_min, obrisan, recept_id)
SELECT podaci.redni_broj, podaci.naslov, podaci.opis, podaci.tip, podaci.trajanje, FALSE, recept.id
FROM (VALUES
          ('Palačinke', 1, 'Smesa', 'Umutiti jaja sa mlekom, pa dodati brašno, šećer i prstohvat soli i mešati dok smesa ne bude glatka.', 'OSTALO', 5),
          ('Palačinke', 2, 'Odmaranje smese', 'Ostaviti smesu da odstoji nekoliko minuta.', 'OSTALO', 5),
          ('Palačinke', 3, 'Pečenje', 'Zagrejati tiganj sa malo ulja, sipati tanak sloj smese i peći sa obe strane.', 'PRZENJE', 20),
          ('Pileća supa', 1, 'Priprema povrća', 'Oljuštiti i iseckati šargarepu, crni luk i celer.', 'BEZ_TERMICKE_OBRADE', NULL),
          ('Pileća supa', 2, 'Kuvanje', 'Meso i povrće staviti u hladnu vodu i kuvati na laganoj vatri.', 'KUVANJE', 50),
          ('Pileća supa', 3, 'Začinjavanje', 'Dodati Vegetu, so i seckani peršun i kuvati još nekoliko minuta.', 'KUVANJE', 5),
          ('Špagete bolonjeze', 1, 'Meso', 'Na maslinovom ulju propržiti crni i beli luk, dodati meso i pržiti dok ne promeni boju.', 'PRZENJE', 10),
          ('Špagete bolonjeze', 2, 'Sos', 'Dodati iseckan paradajz, začiniti solju i biberom i dinstati.', 'DINSTANJE', 20),
          ('Špagete bolonjeze', 3, 'Testenina', 'Skuvati testeninu u slanoj vodi prema uputstvu sa pakovanja.', 'KUVANJE', 10),
          ('Špagete bolonjeze', 4, 'Serviranje', 'Testeninu preliti sosom i posuti rendanim parmezanom.', 'BEZ_TERMICKE_OBRADE', NULL),
          ('Losos sa krompirom', 1, 'Krompir', 'Krompir iseći na kriške, posoliti i peći u rerni na 200 °C.', 'PECENJE', 25),
          ('Losos sa krompirom', 2, 'Losos', 'Losos posoliti i pobiberiti, pa ga peći na maslacu sa belim lukom sa obe strane.', 'PRZENJE', 10),
          ('Losos sa krompirom', 3, 'Serviranje', 'Poslužiti uz krompir i kriške limuna.', 'BEZ_TERMICKE_OBRADE', NULL),
          ('Kaprese salata', 1, 'Seckanje', 'Paradajz i mocarelu iseći na kolutove i ređati ih naizmenično.', 'BEZ_TERMICKE_OBRADE', NULL),
          ('Kaprese salata', 2, 'Začinjavanje', 'Dodati listove bosiljka, posoliti i preliti maslinovim uljem.', 'BEZ_TERMICKE_OBRADE', NULL),
          ('Pica margarita', 1, 'Testo', 'Pomešati brašno, kvasac, so, vodu i ulje i mesiti dok testo ne postane glatko.', 'OSTALO', 10),
          ('Pica margarita', 2, 'Dizanje testa', 'Pokriti testo i ostaviti ga na toplom da naraste.', 'OSTALO', 60),
          ('Pica margarita', 3, 'Pečenje', 'Razvući testo, premazati seckanim paradajzom, dodati mocarelu i origano i peći na 250 °C.', 'PECENJE', 15),
          ('Pica margarita', 4, 'Serviranje', 'Pre serviranja dodati sveže listove bosiljka.', 'BEZ_TERMICKE_OBRADE', NULL),
          ('Proja', 1, 'Smesa', 'Umutiti jaja, dodati jogurt i ulje, pa kukuruzno brašno, prašak za pecivo i so.', 'OSTALO', 10),
          ('Proja', 2, 'Pečenje', 'Smesu sipati u podmazan pleh i peći na 200 °C dok ne porumeni.', 'PECENJE', 40),
          ('Pita sa jabukama', 1, 'Testo', 'Od brašna, maslaca, jaja i polovine šećera umesiti glatko testo.', 'OSTALO', 15),
          ('Pita sa jabukama', 2, 'Fil', 'Jabuke izrendati i pomešati sa ostatkom šećera, cimetom i mlevenim orasima.', 'OSTALO', 10),
          ('Pita sa jabukama', 3, 'Pečenje', 'Polovinu testa razvući u pleh, preko staviti fil, pa drugu polovinu testa i peći na 180 °C.', 'PECENJE', 45)
     ) AS podaci(recept, redni_broj, naslov, opis, tip, trajanje)
         JOIN recept ON recept.naziv = podaci.recept
         JOIN korisnik AS autor ON autor.id = recept.autor_id AND autor.email LIKE '%@recepti.test'
WHERE NOT EXISTS (SELECT 1 FROM pocetni_unosi WHERE oznaka = 'T-19');

-- Ocene: niko ne ocenjuje svoj recept. Pileca supa ima samo stare ocene, pa nije medju popularnima.
INSERT INTO ocena (vrednost, datum, korisnik_id, recept_id)
SELECT podaci.vrednost, NOW() - podaci.dana * INTERVAL '1 day', korisnik.id, recept.id
FROM (VALUES
    ('Pica margarita', 'marko', 5, 4),
    ('Pica margarita', 'ana', 5, 2),
    ('Palačinke', 'marko', 5, 10),
    ('Palačinke', 'jelena', 4, 6),
    ('Špagete bolonjeze', 'ana', 4, 14),
    ('Špagete bolonjeze', 'jelena', 4, 9),
    ('Pita sa jabukama', 'marko', 4, 0.5),
    ('Losos sa krompirom', 'ana', 3, 15),
    ('Pileća supa', 'ana', 5, 55),
    ('Pileća supa', 'jelena', 5, 50)
    ) AS podaci(recept, korisnik, vrednost, dana)
    JOIN recept ON recept.naziv = podaci.recept
    JOIN korisnik AS autor ON autor.id = recept.autor_id AND autor.email LIKE '%@recepti.test'
    JOIN korisnik ON korisnik.korisnicko_ime = podaci.korisnik
WHERE NOT EXISTS (SELECT 1 FROM pocetni_unosi WHERE oznaka = 'T-19')
ON CONFLICT DO NOTHING;

-- Oznaka se upisuje poslednja, pa se ceo blok izvrsava samo pri prvom pokretanju
INSERT INTO pocetni_unosi (oznaka)
VALUES ('T-19')
    ON CONFLICT (oznaka) DO NOTHING;


-- T-27 Test evidencija namirnica za prezentaciju: namirnice koje marko ima kod kuce.
-- Soli namerno nema: na prezentaciji se So dodaje uzivo, pa se na pocetnoj pojavi Kaprese salata.
-- Rok trajanja je relativan (danas plus broj dana). Stavka se ne dodaje ako je marko vec ima.
INSERT INTO stavka_evidencije (
    kolicina, merna_jedinica, brend, rok_trajanja, obavestenje_poslato, vlasnik_id, namirnica_id
)
SELECT podaci.kolicina, podaci.jedinica, podaci.brend, CURRENT_DATE + podaci.dana, FALSE,
       korisnik.id, namirnica.id
FROM (VALUES
          ('Paradajz', 4, 'KOMAD', NULL, 6),
          ('Mocarela', 250, 'GRAM', NULL, 10),
          ('Maslinovo ulje', 500, 'MILILITAR', NULL, 300),
          ('Bosiljak', NULL, NULL, NULL, NULL),
          ('Mleko', 1, 'LITAR', 'Imlek', 4),
          ('Vegeta', NULL, NULL, NULL, NULL)
     ) AS podaci(namirnica, kolicina, jedinica, brend, dana)
         JOIN korisnik ON korisnik.korisnicko_ime = 'marko'
         JOIN namirnica ON namirnica.naziv = podaci.namirnica
WHERE NOT EXISTS (SELECT 1 FROM pocetni_unosi WHERE oznaka = 'T-27')
  AND NOT EXISTS (
    SELECT 1 FROM stavka_evidencije AS postojeca
    WHERE postojeca.vlasnik_id = korisnik.id AND postojeca.namirnica_id = namirnica.id);

-- Oznaka se upisuje poslednja, pa se blok izvrsava samo pri prvom pokretanju
INSERT INTO pocetni_unosi (oznaka)
VALUES ('T-27')
    ON CONFLICT (oznaka) DO NOTHING;

-- S2-09 Test komentari: diskusija na nekoliko recepata, sa odgovorima u vise nivoa.
-- Datumi su relativni (NOW() minus broj sati). Prvo se upisuju komentari, pa odgovori, pa odgovori na odgovore,
-- jer odgovor pronalazi roditelja po receptu i tekstu.
INSERT INTO komentar (tekst, datum_objave, datum_izmene, uklonjen, autor_id, recept_id, roditelj_id)
SELECT podaci.tekst, NOW() - podaci.sati * INTERVAL '1 hour', NULL, FALSE, korisnik.id, recept.id, NULL
FROM (VALUES
    ('Kaprese salata', 'marko', 'Odlično osveženje za leto, a gotovo je za deset minuta.', 70),
    ('Kaprese salata', 'jelena', 'Da li može i sa burratom umesto mocarele?', 30),
    ('Palačinke', 'marko', 'Probao sam sa malo mineralne vode u smesi, ispadnu baš tanke.', 100),
    ('Pica margarita', 'ana', 'Koliko dugo testo treba da odstoji?', 50),
    ('Pileća supa', 'jelena', 'Prava nedeljna supa, isto kao kod moje mame.', 20)
    ) AS podaci(recept, korisnik, tekst, sati)
    JOIN recept ON recept.naziv = podaci.recept
    JOIN korisnik AS autor ON autor.id = recept.autor_id AND autor.email LIKE '%@recepti.test'
    JOIN korisnik ON korisnik.korisnicko_ime = podaci.korisnik
WHERE NOT EXISTS (SELECT 1 FROM pocetni_unosi WHERE oznaka = 'S2-09');

-- Odgovori na komentare
INSERT INTO komentar (tekst, datum_objave, datum_izmene, uklonjen, autor_id, recept_id, roditelj_id)
SELECT podaci.tekst, NOW() - podaci.sati * INTERVAL '1 hour', NULL, FALSE, korisnik.id, recept.id, roditelj.id
FROM (VALUES
    ('Kaprese salata', 'ana', 'Odlično osveženje za leto, a gotovo je za deset minuta.',
    'Hvala! Najbolje je sa domaćim paradajzom.', 60),
    ('Kaprese salata', 'jelena', 'Odlično osveženje za leto, a gotovo je za deset minuta.',
    'Slažem se, pravila sam juče za goste.', 40),
    ('Kaprese salata', 'ana', 'Da li može i sa burratom umesto mocarele?',
    'Može, samo je dodaj na kraju da ostane kremasta.', 25),
    ('Palačinke', 'ana', 'Probao sam sa malo mineralne vode u smesi, ispadnu baš tanke.',
    'Moja baka je radila isto!', 90),
    ('Pica margarita', 'jelena', 'Koliko dugo testo treba da odstoji?',
    'Bar sat vremena na toplom, a najbolje preko noći u frižideru.', 45)
    ) AS podaci(recept, korisnik, roditelj, tekst, sati)
    JOIN recept ON recept.naziv = podaci.recept
    JOIN korisnik AS autor ON autor.id = recept.autor_id AND autor.email LIKE '%@recepti.test'
    JOIN korisnik ON korisnik.korisnicko_ime = podaci.korisnik
    JOIN komentar AS roditelj ON roditelj.id = (
    SELECT MIN(k.id) FROM komentar AS k WHERE k.recept_id = recept.id AND k.tekst = podaci.roditelj)
WHERE NOT EXISTS (SELECT 1 FROM pocetni_unosi WHERE oznaka = 'S2-09');

-- Odgovori na odgovore (treci nivo)
INSERT INTO komentar (tekst, datum_objave, datum_izmene, uklonjen, autor_id, recept_id, roditelj_id)
SELECT podaci.tekst, NOW() - podaci.sati * INTERVAL '1 hour', NULL, FALSE, korisnik.id, recept.id, roditelj.id
FROM (VALUES
    ('Kaprese salata', 'marko', 'Hvala! Najbolje je sa domaćim paradajzom.',
    'Imam ga u bašti, sledeći put probam sa njim.', 55),
    ('Pica margarita', 'ana', 'Bar sat vremena na toplom, a najbolje preko noći u frižideru.',
    'Hvala, probaću preko noći.', 44)
    ) AS podaci(recept, korisnik, roditelj, tekst, sati)
    JOIN recept ON recept.naziv = podaci.recept
    JOIN korisnik AS autor ON autor.id = recept.autor_id AND autor.email LIKE '%@recepti.test'
    JOIN korisnik ON korisnik.korisnicko_ime = podaci.korisnik
    JOIN komentar AS roditelj ON roditelj.id = (
    SELECT MIN(k.id) FROM komentar AS k WHERE k.recept_id = recept.id AND k.tekst = podaci.roditelj)
WHERE NOT EXISTS (SELECT 1 FROM pocetni_unosi WHERE oznaka = 'S2-09');

-- Oznaka se upisuje poslednja, pa se blok izvrsava samo pri prvom pokretanju
INSERT INTO pocetni_unosi (oznaka)
VALUES ('S2-09')
    ON CONFLICT (oznaka) DO NOTHING;

-- S2-10 Test podaci za diskusiju: korisnici milica i nikola, profilne slike, jos komentara i fotografije uz komentare.
-- Fajlovi su u src/main/resources/static/slike. Jelena namerno nema profilnu sliku, pa se kod nje prikazuje prvo slovo.
-- Datumi su relativni (NOW() minus broj sati) i uvek posle objave recepta (pita sa jabukama je objavljena pre jednog dana).
-- Prvo se upisuju komentari, pa odgovori, pa odgovori na odgovore, jer odgovor pronalazi roditelja po receptu i tekstu.

-- Novi test korisnici; lozinka je lozinka123, kao i za ostale test korisnike
INSERT INTO korisnik (
    korisnicko_ime, email, lozinka, uloga, aktiviran, biografija, datum_registracije, region_id
)
SELECT podaci.korisnicko_ime, podaci.email, '$2a$10$/W2RV9GIBBWqAMMrdma9IeY2XxsDlv1W4/y70QAfxERQUyMVFHhna',
       'KORISNIK', TRUE, podaci.biografija, NOW() - INTERVAL '40 days',
    (SELECT MIN(lokacija.id) FROM lokacija
    WHERE lokacija.drzava = 'Srbija' AND lokacija.region = podaci.region AND lokacija.grad IS NULL)
FROM (VALUES
    ('milica', 'milica@recepti.test', 'Kuvam za porodicu i volim brze recepte za radne dane.', 'Beograd'),
    ('nikola', 'nikola@recepti.test', 'Planinar koji vikendom eksperimentiše u kuhinji.', 'Južna i Istočna Srbija')
    ) AS podaci(korisnicko_ime, email, biografija, region)
WHERE NOT EXISTS (SELECT 1 FROM pocetni_unosi WHERE oznaka = 'S2-10')
ON CONFLICT DO NOTHING;

-- Fotografije: profilne slike i slike uz komentare (datum je isti kao datum komentara)
INSERT INTO fotografija (url, datum_postavljanja, uklonjena)
SELECT podaci.url, NOW() - podaci.sati * INTERVAL '1 hour', FALSE
FROM (VALUES
    ('/slike/profil-marko.jpg', 1500),
    ('/slike/profil-ana.jpg', 1500),
    ('/slike/profil-milica.jpg', 900),
    ('/slike/profil-nikola.jpg', 900),
    ('/slike/komentar-palacinke-1.jpg', 260),
    ('/slike/komentar-palacinke-2.jpg', 150),
    ('/slike/komentar-pileca-supa-1.jpg', 600),
    ('/slike/komentar-spagete-1.jpg', 500),
    ('/slike/komentar-spagete-2.jpg', 120),
    ('/slike/komentar-losos-1.jpg', 400),
    ('/slike/komentar-kaprese-2.jpg', 170),
    ('/slike/komentar-kaprese-1.jpg', 160),
    ('/slike/komentar-pica-1.jpg', 110),
    ('/slike/komentar-pica-2.jpg', 80),
    ('/slike/komentar-proja-1.jpg', 60),
    ('/slike/komentar-proja-2.jpg', 60),
    ('/slike/komentar-pita-jabuke-2.jpg', 20),
    ('/slike/komentar-pita-jabuke-1.jpg', 20)
    ) AS podaci(url, sati)
WHERE NOT EXISTS (SELECT 1 FROM pocetni_unosi WHERE oznaka = 'S2-10');

-- Profilne slike; ne menja se slika koju je korisnik vec sam postavio
UPDATE korisnik
SET profilna_slika_id = (
    SELECT MAX(fotografija.id) FROM fotografija
    WHERE fotografija.url = '/slike/profil-' || korisnik.korisnicko_ime || '.jpg')
WHERE korisnik.korisnicko_ime IN ('marko', 'ana', 'milica', 'nikola')
  AND korisnik.email LIKE '%@recepti.test'
  AND korisnik.profilna_slika_id IS NULL
  AND NOT EXISTS (SELECT 1 FROM pocetni_unosi WHERE oznaka = 'S2-10');

-- Komentari
INSERT INTO komentar (tekst, datum_objave, datum_izmene, uklonjen, autor_id, recept_id, roditelj_id)
SELECT podaci.tekst, NOW() - podaci.sati * INTERVAL '1 hour', NULL, FALSE, korisnik.id, recept.id, NULL
FROM (VALUES
    ('Palačinke', 'jelena', 'Napravila sam ih za doručak, deca su pojela sve za pet minuta!', 260),
    ('Palačinke', 'nikola', 'Koliko dugo smesa treba da odmori pre pečenja?', 200),
    ('Palačinke', 'milica', 'Najbolje su sa medom i malo šećera u prahu, preporučujem.', 150),
    ('Palačinke', 'marko', 'Treći put ih pravim po ovom receptu, nijednom se nisu zalepile za tiganj.', 40),
    ('Pileća supa', 'ana', 'Kuvala sam je kad sam bila prehlađena, prijala je kao lek.', 600),
    ('Pileća supa', 'milica', 'Da li može i sa ćurećim mesom?', 300),
    ('Pileća supa', 'nikola', 'Dodao sam malo đumbira, supa dobije lepu ljutkastu notu.', 90),
    ('Špagete bolonjeze', 'jelena', 'Sos sam krčkala dva sata kao što piše, vredelo je čekanja.', 500),
    ('Špagete bolonjeze', 'ana', 'Da li je bolja mlevena junetina ili mešano meso?', 420),
    ('Špagete bolonjeze', 'nikola', 'Pravio sam za društvo, svi su tražili recept.', 120),
    ('Špagete bolonjeze', 'milica', 'Malo sam smanjila so i dodala bosiljak, super ispadne.', 60),
    ('Losos sa krompirom', 'marko', 'Prvi put sam pravio losos i ispao je savršeno.', 400),
    ('Losos sa krompirom', 'milica', 'Koliko minuta u rerni ako je komad deblji?', 250),
    ('Losos sa krompirom', 'ana', 'Krompir sa ruzmarinom je hit, napravila sam duplu porciju.', 100),
    ('Kaprese salata', 'milica', 'Probala sam da dodam spanać i jaje, ispalo je kao pravi ručak.', 170),
    ('Kaprese salata', 'nikola', 'Da li može balzamiko krem umesto sirćeta?', 130),
    ('Kaprese salata', 'marko', 'Brza i laka salata, savršena posle treninga.', 20),
    ('Pica margarita', 'marko', 'Testo je ispalo mekano i vazdušasto, prvi put mi je uspelo.', 110),
    ('Pica margarita', 'nikola', 'Pekao sam na kamenu za picu na 250 stepeni, ivica je ispala kao iz picerije.', 80),
    ('Pica margarita', 'milica', 'Može li testo da se zamrzne?', 30),
    ('Proja', 'jelena', 'Pola smese sam ispekla u kalupu, a od druge polovine sam napravila projice.', 60),
    ('Proja', 'ana', 'Da li može bez sira, za posni dan?', 40),
    ('Proja', 'nikola', 'Uz kiselo mleko je ovo savršen doručak.', 15),
    ('Pita sa jabukama', 'ana', 'Evo kako je izgledalo pre i posle pečenja, cela kuća je mirisala na cimet.', 20),
    ('Pita sa jabukama', 'marko', 'Koju vrstu jabuka preporučuješ?', 12),
    ('Pita sa jabukama', 'milica', 'Stavila sam malo manje šećera i bila je taman.', 6)
    ) AS podaci(recept, korisnik, tekst, sati)
    JOIN recept ON recept.naziv = podaci.recept
    JOIN korisnik AS autor ON autor.id = recept.autor_id AND autor.email LIKE '%@recepti.test'
    JOIN korisnik ON korisnik.korisnicko_ime = podaci.korisnik
WHERE NOT EXISTS (SELECT 1 FROM pocetni_unosi WHERE oznaka = 'S2-10');

-- Odgovori na komentare
INSERT INTO komentar (tekst, datum_objave, datum_izmene, uklonjen, autor_id, recept_id, roditelj_id)
SELECT podaci.tekst, NOW() - podaci.sati * INTERVAL '1 hour', NULL, FALSE, korisnik.id, recept.id, roditelj.id
FROM (VALUES
    ('Palačinke', 'ana', 'Napravila sam ih za doručak, deca su pojela sve za pet minuta!',
    'Baš mi je drago! Sledeći put probaj sa domaćim džemom.', 250),
    ('Palačinke', 'ana', 'Koliko dugo smesa treba da odmori pre pečenja?',
    'Dovoljno je pola sata, a može i preko noći u frižideru.', 190),
    ('Palačinke', 'jelena', 'Najbolje su sa medom i malo šećera u prahu, preporučujem.',
    'Med je odlična ideja, probaću sledeći put.', 140),
    ('Pileća supa', 'marko', 'Kuvala sam je kad sam bila prehlađena, prijala je kao lek.',
    'Prava supa za zimu, drago mi je da je pomogla.', 590),
    ('Pileća supa', 'marko', 'Da li može i sa ćurećim mesom?',
    'Može, samo je kuvaj malo kraće jer je ćuretina mekša.', 290),
    ('Pileća supa', 'ana', 'Dodao sam malo đumbira, supa dobije lepu ljutkastu notu.',
    'Đumbir zvuči odlično, moram da probam.', 80),
    ('Špagete bolonjeze', 'marko', 'Da li je bolja mlevena junetina ili mešano meso?',
    'Ja uzimam mešano, sos bude sočniji.', 410),
    ('Špagete bolonjeze', 'jelena', 'Da li je bolja mlevena junetina ili mešano meso?',
    'Slažem se, sa mešanim mesom je mnogo bolje.', 400),
    ('Špagete bolonjeze', 'marko', 'Pravio sam za društvo, svi su tražili recept.',
    'Odlično izgleda! Drago mi je da se svima dopalo.', 110),
    ('Losos sa krompirom', 'jelena', 'Prvi put sam pravio losos i ispao je savršeno.',
    'Izgleda baš lepo, svaka čast!', 390),
    ('Losos sa krompirom', 'jelena', 'Koliko minuta u rerni ako je komad deblji?',
    'Za deblji komad dodaj još pet do sedam minuta, dok se lako ne odvaja viljuškom.', 240),
    ('Losos sa krompirom', 'nikola', 'Krompir sa ruzmarinom je hit, napravila sam duplu porciju.',
    'I kod nas je krompir nestao prvi.', 90),
    ('Kaprese salata', 'jelena', 'Probala sam da dodam spanać i jaje, ispalo je kao pravi ručak.',
    'A ja sam napravila varijantu sa fetom i krastavcem, isto je odlična.', 160),
    ('Kaprese salata', 'ana', 'Probala sam da dodam spanać i jaje, ispalo je kao pravi ručak.',
    'Sa jajetom nisam nikad probala, sledeći put obavezno.', 155),
    ('Kaprese salata', 'ana', 'Da li može balzamiko krem umesto sirćeta?',
    'Može, krem je čak i bolji jer se lepo hvata za paradajz.', 120),
    ('Pica margarita', 'jelena', 'Pekao sam na kamenu za picu na 250 stepeni, ivica je ispala kao iz picerije.',
    'Ovo izgleda kao prava napuljska pica!', 70),
    ('Pica margarita', 'ana', 'Pekao sam na kamenu za picu na 250 stepeni, ivica je ispala kao iz picerije.',
    'Gde si kupio kamen? I ja razmišljam da ga uzmem.', 65),
    ('Pica margarita', 'jelena', 'Može li testo da se zamrzne?',
    'Može, zamrzni ga posle prvog dizanja i odmrzavaj u frižideru.', 25),
    ('Proja', 'marko', 'Pola smese sam ispekla u kalupu, a od druge polovine sam napravila projice.',
    'Projice su odlična ideja, idealne su za užinu.', 50),
    ('Proja', 'marko', 'Da li može bez sira, za posni dan?',
    'Može, samo dodaj malo više mineralne vode da ne bude suva.', 35),
    ('Proja', 'milica', 'Uz kiselo mleko je ovo savršen doručak.',
    'Kod nas isto, proja i kiselo mleko su obavezni vikendom.', 10),
    ('Pita sa jabukama', 'jelena', 'Evo kako je izgledalo pre i posle pečenja, cela kuća je mirisala na cimet.',
    'Prelepo izgleda, baš mi je drago!', 18),
    ('Pita sa jabukama', 'nikola', 'Evo kako je izgledalo pre i posle pečenja, cela kuća je mirisala na cimet.',
    'Moram ovo da probam, izgleda neodoljivo.', 16),
    ('Pita sa jabukama', 'jelena', 'Koju vrstu jabuka preporučuješ?',
    'Najbolje su kiselkaste, na primer ajdared ili greni smit.', 10)
    ) AS podaci(recept, korisnik, roditelj, tekst, sati)
    JOIN recept ON recept.naziv = podaci.recept
    JOIN korisnik AS autor ON autor.id = recept.autor_id AND autor.email LIKE '%@recepti.test'
    JOIN korisnik ON korisnik.korisnicko_ime = podaci.korisnik
    JOIN komentar AS roditelj ON roditelj.id = (
    SELECT MIN(k.id) FROM komentar AS k WHERE k.recept_id = recept.id AND k.tekst = podaci.roditelj)
WHERE NOT EXISTS (SELECT 1 FROM pocetni_unosi WHERE oznaka = 'S2-10');

-- Odgovori na odgovore (treci nivo)
INSERT INTO komentar (tekst, datum_objave, datum_izmene, uklonjen, autor_id, recept_id, roditelj_id)
SELECT podaci.tekst, NOW() - podaci.sati * INTERVAL '1 hour', NULL, FALSE, korisnik.id, recept.id, roditelj.id
FROM (VALUES
    ('Palačinke', 'nikola', 'Dovoljno je pola sata, a može i preko noći u frižideru.',
    'Hvala, ostaviću je preko noći pa ujutru pečem.', 180),
    ('Špagete bolonjeze', 'ana', 'Ja uzimam mešano, sos bude sočniji.',
    'Hvala obojici, kupujem mešano za vikend.', 380),
    ('Pica margarita', 'nikola', 'Gde si kupio kamen? I ja razmišljam da ga uzmem.',
    'U prodavnici kućnih aparata, nije skup, a razlika je ogromna.', 60)
    ) AS podaci(recept, korisnik, roditelj, tekst, sati)
    JOIN recept ON recept.naziv = podaci.recept
    JOIN korisnik AS autor ON autor.id = recept.autor_id AND autor.email LIKE '%@recepti.test'
    JOIN korisnik ON korisnik.korisnicko_ime = podaci.korisnik
    JOIN komentar AS roditelj ON roditelj.id = (
    SELECT MIN(k.id) FROM komentar AS k WHERE k.recept_id = recept.id AND k.tekst = podaci.roditelj)
WHERE NOT EXISTS (SELECT 1 FROM pocetni_unosi WHERE oznaka = 'S2-10');

-- Fotografije uz komentare; komentar se pronalazi po receptu i tekstu
UPDATE fotografija
SET komentar_id = komentar.id
    FROM (VALUES
    ('/slike/komentar-palacinke-1.jpg', 'Palačinke',
    'Napravila sam ih za doručak, deca su pojela sve za pet minuta!'),
    ('/slike/komentar-palacinke-2.jpg', 'Palačinke',
    'Najbolje su sa medom i malo šećera u prahu, preporučujem.'),
    ('/slike/komentar-pileca-supa-1.jpg', 'Pileća supa',
    'Kuvala sam je kad sam bila prehlađena, prijala je kao lek.'),
    ('/slike/komentar-spagete-1.jpg', 'Špagete bolonjeze',
    'Sos sam krčkala dva sata kao što piše, vredelo je čekanja.'),
    ('/slike/komentar-spagete-2.jpg', 'Špagete bolonjeze',
    'Pravio sam za društvo, svi su tražili recept.'),
    ('/slike/komentar-losos-1.jpg', 'Losos sa krompirom',
    'Prvi put sam pravio losos i ispao je savršeno.'),
    ('/slike/komentar-kaprese-2.jpg', 'Kaprese salata',
    'Probala sam da dodam spanać i jaje, ispalo je kao pravi ručak.'),
    ('/slike/komentar-kaprese-1.jpg', 'Kaprese salata',
    'A ja sam napravila varijantu sa fetom i krastavcem, isto je odlična.'),
    ('/slike/komentar-pica-1.jpg', 'Pica margarita',
    'Testo je ispalo mekano i vazdušasto, prvi put mi je uspelo.'),
    ('/slike/komentar-pica-2.jpg', 'Pica margarita',
    'Pekao sam na kamenu za picu na 250 stepeni, ivica je ispala kao iz picerije.'),
    ('/slike/komentar-proja-1.jpg', 'Proja',
    'Pola smese sam ispekla u kalupu, a od druge polovine sam napravila projice.'),
    ('/slike/komentar-proja-2.jpg', 'Proja',
    'Pola smese sam ispekla u kalupu, a od druge polovine sam napravila projice.'),
    ('/slike/komentar-pita-jabuke-2.jpg', 'Pita sa jabukama',
    'Evo kako je izgledalo pre i posle pečenja, cela kuća je mirisala na cimet.'),
    ('/slike/komentar-pita-jabuke-1.jpg', 'Pita sa jabukama',
    'Evo kako je izgledalo pre i posle pečenja, cela kuća je mirisala na cimet.')
    ) AS podaci(url, recept, tekst)
    JOIN recept ON recept.naziv = podaci.recept
    JOIN korisnik AS autor ON autor.id = recept.autor_id AND autor.email LIKE '%@recepti.test'
    JOIN komentar ON komentar.id = (
    SELECT MIN(k.id) FROM komentar AS k WHERE k.recept_id = recept.id AND k.tekst = podaci.tekst)
WHERE fotografija.url = podaci.url
  AND fotografija.komentar_id IS NULL
  AND NOT EXISTS (SELECT 1 FROM pocetni_unosi WHERE oznaka = 'S2-10');

-- Oznaka se upisuje poslednja, pa se ceo blok izvrsava samo pri prvom pokretanju
INSERT INTO pocetni_unosi (oznaka)
VALUES ('S2-10')
    ON CONFLICT (oznaka) DO NOTHING;

-- S2-13 Test prijave za pregled prijava (administrator): prijave recepta, komentara i fotografija, vecina aktivnih.
-- Sadrzaj je iz blokova T-19, S2-09 i S2-10; prijava je uvek posle objave prijavljenog sadrzaja.
-- O aktivnim prijavama se odlucuje uzivo (S2-14), zato nijedna nije prihvacena.

-- Prijave recepata
INSERT INTO prijava (razlog, datum_podnosenja, status, razlog_odbijanja, datum_obrade,
                     podnosilac_id, prijavljen_recept_id, prijavljen_komentar_id, prijavljena_fotografija_id)
SELECT podaci.razlog, NOW() - podaci.sati * INTERVAL '1 hour', podaci.status, podaci.razlog_odbijanja,
    NOW() - podaci.sati_obrade * INTERVAL '1 hour', podnosilac.id, recept.id, NULL, NULL
FROM (VALUES
    ('ana', 'Proja', 'Recept je kopiran sa drugog sajta bez navođenja izvora.', 30, 'NOVA', NULL, NULL),
    ('nikola', 'Palačinke', 'Isti recept postoji na drugom sajtu.', 250, 'ODBIJENA',
    'Recept je originalan, autorka je navela da je to recept njene bake.', 230)
    ) AS podaci(podnosilac, recept, razlog, sati, status, razlog_odbijanja, sati_obrade)
    JOIN recept ON recept.naziv = podaci.recept
    JOIN korisnik AS autor ON autor.id = recept.autor_id AND autor.email LIKE '%@recepti.test'
    JOIN korisnik AS podnosilac ON podnosilac.korisnicko_ime = podaci.podnosilac
WHERE NOT EXISTS (SELECT 1 FROM pocetni_unosi WHERE oznaka = 'S2-13');

-- Prijave komentara; komentar se pronalazi po receptu i tekstu
INSERT INTO prijava (razlog, datum_podnosenja, status, razlog_odbijanja, datum_obrade,
                     podnosilac_id, prijavljen_recept_id, prijavljen_komentar_id, prijavljena_fotografija_id)
SELECT podaci.razlog, NOW() - podaci.sati * INTERVAL '1 hour', podaci.status, NULL, NULL,
    podnosilac.id, NULL, komentar.id, NULL
FROM (VALUES
    ('milica', 'Pica margarita', 'U prodavnici kućnih aparata, nije skup, a razlika je ogromna.',
    'Komentar liči na reklamu.', 40, 'NOVA'),
    ('ana', 'Špagete bolonjeze', 'Malo sam smanjila so i dodala bosiljak, super ispadne.',
    'Greškom sam prijavila.', 20, 'POVUCENA')
    ) AS podaci(podnosilac, recept, tekst, razlog, sati, status)
    JOIN recept ON recept.naziv = podaci.recept
    JOIN korisnik AS autor ON autor.id = recept.autor_id AND autor.email LIKE '%@recepti.test'
    JOIN korisnik AS podnosilac ON podnosilac.korisnicko_ime = podaci.podnosilac
    JOIN komentar ON komentar.id = (
    SELECT MIN(k.id) FROM komentar AS k WHERE k.recept_id = recept.id AND k.tekst = podaci.tekst)
WHERE NOT EXISTS (SELECT 1 FROM pocetni_unosi WHERE oznaka = 'S2-13');

-- Prijave fotografija (uz komentar i glavna fotografija recepta); fotografija se pronalazi po putanji
INSERT INTO prijava (razlog, datum_podnosenja, status, razlog_odbijanja, datum_obrade,
                     podnosilac_id, prijavljen_recept_id, prijavljen_komentar_id, prijavljena_fotografija_id)
SELECT podaci.razlog, NOW() - podaci.sati * INTERVAL '1 hour', 'NOVA', NULL, NULL,
    podnosilac.id, NULL, NULL, fotografija.id
FROM (VALUES
    ('marko', '/slike/komentar-kaprese-1.jpg', 'Na slici nije kaprese salata, nego potpuno drugo jelo.', 100),
    ('ana', '/slike/komentar-spagete-2.jpg', 'Na slici su špagete iz restorana, a ne domaće.', 50),
    ('nikola', '/slike/spagete-bolonjeze.jpg', 'Fotografija je preuzeta sa interneta, nije autorova.', 200)
    ) AS podaci(podnosilac, url, razlog, sati)
    JOIN korisnik AS podnosilac ON podnosilac.korisnicko_ime = podaci.podnosilac
    JOIN fotografija ON fotografija.id = (SELECT MAX(f.id) FROM fotografija AS f WHERE f.url = podaci.url)
WHERE NOT EXISTS (SELECT 1 FROM pocetni_unosi WHERE oznaka = 'S2-13');

-- Oznaka se upisuje poslednja, pa se ceo blok izvrsava samo pri prvom pokretanju
INSERT INTO pocetni_unosi (oznaka)
VALUES ('S2-13')
    ON CONFLICT (oznaka) DO NOTHING;

-- S2-02 Test recepti za filtere pretrage (S2-02) i alergene (S2-03).
-- Pokrivaju sve tipove jela, sve tipove pripreme, vremena na granicama (59, 60, 61, 120 min, 1,5 h, 4 h, 8 h),
-- recept sa vise tipova obroka, recept ciji je jedini korak grilovanja logicki obrisan i jedan uklonjen recept.
-- Tip obroka Pica namerno nema nijedan recept, da se vidi poruka kad nista ne odgovara filterima.
-- Fotografije su test slike sa nazivom recepta (static/slike/s202-*.jpg); mogu se zameniti pravim slikama istog imena.
-- Recepti se pronalaze po nazivu i autoru. Datumi su relativni (NOW() minus broj dana).

-- Namirnice za nove recepte, medju njima i namirnice sa alergenima koje do sada nijedan recept nije imao
INSERT INTO namirnica (
    naziv, vrsta, boja_teksta, podrazumevana_jedinica, dozvoljena_bez_kolicine, aktivan, kategorija_id
)
SELECT podaci.naziv, 'GENERICKA', NULL, podaci.jedinica, podaci.bez_kolicine, TRUE, kategorija.id
FROM (VALUES
          ('Hleb', 'GRAM', FALSE, 'Žitarice'),
          ('Pasulj', 'GRAM', FALSE, 'Povrće'),
          ('Leblebija', 'GRAM', FALSE, 'Povrće'),
          ('Pečurke', 'GRAM', FALSE, 'Povrće'),
          ('Spanać', 'GRAM', FALSE, 'Povrće'),
          ('Patlidžan', 'KOMAD', FALSE, 'Povrće'),
          ('Juneće meso', 'GRAM', FALSE, 'Meso'),
          ('Lignje', 'GRAM', FALSE, 'Riba'),
          ('Kozice', 'GRAM', FALSE, 'Riba'),
          ('Feta sir', 'GRAM', FALSE, 'Mlečni proizvodi'),
          ('Senf', 'KASICICA', FALSE, 'Začini'),
          ('Susam', 'GRAM', FALSE, 'Začini'),
          ('Tahini', 'GRAM', FALSE, 'Ostalo'),
          ('Tofu', 'GRAM', FALSE, 'Ostalo'),
          ('Soja sos', 'MILILITAR', FALSE, 'Ostalo'),
          ('Crno vino', 'MILILITAR', FALSE, 'Ostalo'),
          ('Kakao', 'GRAM', FALSE, 'Ostalo'),
          ('Kikiriki', 'GRAM', FALSE, 'Ostalo'),
          ('Med', 'GRAM', FALSE, 'Ostalo')
     ) AS podaci(naziv, jedinica, bez_kolicine, kategorija)
         JOIN kategorija_namirnice AS kategorija ON kategorija.naziv = podaci.kategorija
WHERE NOT EXISTS (SELECT 1 FROM pocetni_unosi WHERE oznaka = 'S2-02')
    ON CONFLICT (naziv) DO NOTHING;

-- Veze novih namirnica sa alergenima
INSERT INTO namirnica_alergen (namirnica_id, alergen_id)
SELECT namirnica.id, alergen.id
FROM (VALUES
          ('Hleb', 'Gluten'),
          ('Senf', 'Slačica'),
          ('Susam', 'Susam'),
          ('Tahini', 'Susam'),
          ('Tofu', 'Soja'),
          ('Soja sos', 'Soja'),
          ('Soja sos', 'Gluten'),
          ('Crno vino', 'Sumpor-dioksid i sulfiti'),
          ('Lignje', 'Mekušci'),
          ('Kozice', 'Ljuskari'),
          ('Feta sir', 'Mleko'),
          ('Kikiriki', 'Kikiriki')
     ) AS podaci(namirnica, alergen)
         JOIN namirnica ON namirnica.naziv = podaci.namirnica
         JOIN alergen ON alergen.naziv = podaci.alergen
WHERE NOT EXISTS (SELECT 1 FROM pocetni_unosi WHERE oznaka = 'S2-02')
    ON CONFLICT DO NOTHING;

-- Glavne fotografije, datum je isti kao datum objave recepta
INSERT INTO fotografija (url, datum_postavljanja, uklonjena)
SELECT podaci.url, NOW() - podaci.dana * INTERVAL '1 day', FALSE
FROM (VALUES
    ('/slike/s202-omlet.jpg', 0.3),
    ('/slike/s202-kajgana.jpg', 1.5),
    ('/slike/s202-tost.jpg', 2.5),
    ('/slike/s202-humus.jpg', 3),
    ('/slike/s202-prebranac.jpg', 4),
    ('/slike/s202-gulas.jpg', 5),
    ('/slike/s202-pileca-corba.jpg', 6),
    ('/slike/s202-krem-supa.jpg', 7),
    ('/slike/s202-riblja-corba.jpg', 9),
    ('/slike/s202-pastrmka.jpg', 10),
    ('/slike/s202-lignje.jpg', 11),
    ('/slike/s202-rizoto-kozice.jpg', 12),
    ('/slike/s202-rizoto-pecurke.jpg', 13),
    ('/slike/s202-piletina.jpg', 14),
    ('/slike/s202-cufte.jpg', 15),
    ('/slike/s202-tofu.jpg', 16),
    ('/slike/s202-povrce-na-pari.jpg', 17),
    ('/slike/s202-paprike.jpg', 18),
    ('/slike/s202-grcka-salata.jpg', 19),
    ('/slike/s202-burger.jpg', 20),
    ('/slike/s202-pica-pecurke.jpg', 21),
    ('/slike/s202-testenina-spanac.jpg', 22),
    ('/slike/s202-kukuruzni-hleb.jpg', 23),
    ('/slike/s202-kiselo-testo.jpg', 24),
    ('/slike/s202-torta.jpg', 26),
    ('/slike/s202-posne-kocke.jpg', 28),
    ('/slike/s202-slane-palacinke.jpg', 30),
    ('/slike/s202-djuvec.jpg', 35),
    ('/slike/s202-tost-med.jpg', 2)
    ) AS podaci(url, dana)
WHERE NOT EXISTS (SELECT 1 FROM pocetni_unosi WHERE oznaka = 'S2-02');

-- Recepti; poslednji je uklonjen (logicki obrisan)
INSERT INTO recept (
    naziv, broj_porcija, ukupno_vreme_pripreme_min, prica, datum_objave, uklonjen,
    autor_id, region_autora_id, poreklo_id, tip_jela_id, glavna_fotografija_id
)
SELECT podaci.naziv, podaci.porcije, podaci.vreme, podaci.prica, NOW() - podaci.dana * INTERVAL '1 day',
    podaci.uklonjen, autor.id, autor.region_id,
    (SELECT MIN(lokacija.id) FROM lokacija
    WHERE lokacija.drzava = podaci.poreklo AND lokacija.region IS NULL AND lokacija.grad IS NULL),
    tip_jela.id,
    (SELECT MAX(fotografija.id) FROM fotografija WHERE fotografija.url = podaci.slika)
FROM (VALUES
    ('Omlet sa povrćem', 'nikola', 'Jelo od povrća', 1, 15, 0.3, NULL, '/slike/s202-omlet.jpg', FALSE, 'Brz omlet koji jedem i za doručak i za večeru.'),
    ('Kajgana sa slaninom', 'marko', 'Jelo od mesa', 2, 10, 1.5, NULL, '/slike/s202-kajgana.jpg', FALSE, NULL),
    ('Tost sendvič sa šunkom i senfom', 'milica', 'Sendvič', 1, 5, 2.5, NULL, '/slike/s202-tost.jpg', FALSE, NULL),
    ('Humus sa susamom', 'ana', 'Jelo od povrća', 4, 20, 3, NULL, '/slike/s202-humus.jpg', FALSE, NULL),
    ('Pasulj prebranac', 'marko', 'Jelo od povrća', 6, 180, 4, NULL, '/slike/s202-prebranac.jpg', FALSE, 'Posno jelo koje se kod nas sprema petkom.'),
    ('Gulaš sa crnim vinom', 'nikola', 'Jelo od mesa', 4, 120, 5, NULL, '/slike/s202-gulas.jpg', FALSE, NULL),
    ('Pileća čorba', 'milica', 'Čorba', 4, 61, 6, NULL, '/slike/s202-pileca-corba.jpg', FALSE, NULL),
    ('Krem supa od tikvica', 'ana', 'Supa', 4, 59, 7, NULL, '/slike/s202-krem-supa.jpg', FALSE, NULL),
    ('Riblja čorba', 'jelena', 'Čorba', 6, 150, 9, NULL, '/slike/s202-riblja-corba.jpg', FALSE, NULL),
    ('Pastrmka na žaru', 'nikola', 'Jelo od ribe', 2, 35, 10, NULL, '/slike/s202-pastrmka.jpg', FALSE, NULL),
    ('Pohovane lignje', 'milica', 'Jelo od ribe', 3, 30, 11, NULL, '/slike/s202-lignje.jpg', FALSE, NULL),
    ('Rižoto sa kozicama', 'jelena', 'Rižoto', 2, 45, 12, 'Italija', '/slike/s202-rizoto-kozice.jpg', FALSE, NULL),
    ('Rižoto sa pečurkama', 'ana', 'Rižoto', 2, 40, 13, 'Italija', '/slike/s202-rizoto-pecurke.jpg', FALSE, NULL),
    ('Pohovana piletina', 'marko', 'Jelo od mesa', 4, 50, 14, NULL, '/slike/s202-piletina.jpg', FALSE, NULL),
    ('Ćufte u paradajz sosu', 'jelena', 'Jelo od mesa', 4, 90, 15, NULL, '/slike/s202-cufte.jpg', FALSE, NULL),
    ('Tofu sa povrćem i soja sosom', 'nikola', 'Jelo od povrća', 2, 25, 16, NULL, '/slike/s202-tofu.jpg', FALSE, NULL),
    ('Povrće na pari', 'ana', 'Jelo od povrća', 2, 20, 17, NULL, '/slike/s202-povrce-na-pari.jpg', FALSE, NULL),
    ('Pečene paprike', 'milica', 'Jelo od povrća', 4, 60, 18, NULL, '/slike/s202-paprike.jpg', FALSE, 'Ranije sam ih pekla na roštilju, a sada u rerni, pa sam taj korak obrisala.'),
    ('Grčka salata', 'jelena', 'Jelo od povrća', 2, 10, 19, NULL, '/slike/s202-grcka-salata.jpg', FALSE, NULL),
    ('Burger sa sirom', 'marko', 'Burger', 2, 30, 20, NULL, '/slike/s202-burger.jpg', FALSE, NULL),
    ('Pica sa pečurkama', 'nikola', 'Pica', 2, 240, 21, 'Italija', '/slike/s202-pica-pecurke.jpg', FALSE, NULL),
    ('Testenina sa spanaćem', 'ana', 'Testenina', 2, 20, 22, NULL, '/slike/s202-testenina-spanac.jpg', FALSE, NULL),
    ('Kukuruzni hleb 100% bez pšenice', 'marko', 'Pekarski proizvod', 8, 70, 23, NULL, '/slike/s202-kukuruzni-hleb.jpg', FALSE, 'Hleb bez pšeničnog brašna, za drugaricu koja ne jede gluten.'),
    ('Hleb sa kiselim testom', 'jelena', 'Pekarski proizvod', 10, 480, 24, NULL, '/slike/s202-kiselo-testo.jpg', FALSE, NULL),
    ('Čokoladna torta sa lešnicima', 'jelena', 'Torta', 12, 150, 26, NULL, '/slike/s202-torta.jpg', FALSE, NULL),
    ('Posne kocke sa kikirikijem', 'milica', 'Kolač', 16, 45, 28, NULL, '/slike/s202-posne-kocke.jpg', FALSE, NULL),
    ('Slane palačinke sa šunkom', 'nikola', 'Palačinke', 4, 40, 30, NULL, '/slike/s202-slane-palacinke.jpg', FALSE, NULL),
    ('Đuveč', 'marko', 'Jelo od povrća', 6, 100, 35, NULL, '/slike/s202-djuvec.jpg', FALSE, NULL),
    ('Tost sa medom', 'ana', 'Sendvič', 1, 5, 2, NULL, '/slike/s202-tost-med.jpg', TRUE, NULL)
    ) AS podaci(naziv, autor, tip_jela, porcije, vreme, dana, poreklo, slika, uklonjen, prica)
    JOIN korisnik AS autor ON autor.korisnicko_ime = podaci.autor AND autor.email LIKE '%@recepti.test'
    JOIN tip_jela ON tip_jela.naziv = podaci.tip_jela
WHERE NOT EXISTS (SELECT 1 FROM pocetni_unosi WHERE oznaka = 'S2-02');

-- Tipovi obroka recepata (Omlet sa povrcem ima cetiri, za proveru da se recept ne ponavlja u rezultatu)
INSERT INTO recept_tip_obroka (recept_id, tip_obroka_id)
SELECT recept.id, tip_obroka.id
FROM (VALUES
          ('Omlet sa povrćem', 'nikola', 'Doručak'),
          ('Omlet sa povrćem', 'nikola', 'Ručak'),
          ('Omlet sa povrćem', 'nikola', 'Večera'),
          ('Omlet sa povrćem', 'nikola', 'Predjela'),
          ('Kajgana sa slaninom', 'marko', 'Doručak'),
          ('Tost sendvič sa šunkom i senfom', 'milica', 'Doručak'),
          ('Tost sendvič sa šunkom i senfom', 'milica', 'Večera'),
          ('Humus sa susamom', 'ana', 'Predjela'),
          ('Pasulj prebranac', 'marko', 'Ručak'),
          ('Pasulj prebranac', 'marko', 'Glavna jela'),
          ('Gulaš sa crnim vinom', 'nikola', 'Ručak'),
          ('Gulaš sa crnim vinom', 'nikola', 'Glavna jela'),
          ('Pileća čorba', 'milica', 'Ručak'),
          ('Krem supa od tikvica', 'ana', 'Ručak'),
          ('Krem supa od tikvica', 'ana', 'Predjela'),
          ('Riblja čorba', 'jelena', 'Ručak'),
          ('Pastrmka na žaru', 'nikola', 'Ručak'),
          ('Pastrmka na žaru', 'nikola', 'Večera'),
          ('Pastrmka na žaru', 'nikola', 'Glavna jela'),
          ('Pohovane lignje', 'milica', 'Večera'),
          ('Pohovane lignje', 'milica', 'Predjela'),
          ('Rižoto sa kozicama', 'jelena', 'Večera'),
          ('Rižoto sa kozicama', 'jelena', 'Glavna jela'),
          ('Rižoto sa pečurkama', 'ana', 'Ručak'),
          ('Rižoto sa pečurkama', 'ana', 'Večera'),
          ('Pohovana piletina', 'marko', 'Ručak'),
          ('Pohovana piletina', 'marko', 'Glavna jela'),
          ('Ćufte u paradajz sosu', 'jelena', 'Ručak'),
          ('Ćufte u paradajz sosu', 'jelena', 'Glavna jela'),
          ('Tofu sa povrćem i soja sosom', 'nikola', 'Ručak'),
          ('Tofu sa povrćem i soja sosom', 'nikola', 'Večera'),
          ('Tofu sa povrćem i soja sosom', 'nikola', 'Glavna jela'),
          ('Povrće na pari', 'ana', 'Ručak'),
          ('Povrće na pari', 'ana', 'Večera'),
          ('Pečene paprike', 'milica', 'Predjela'),
          ('Pečene paprike', 'milica', 'Salate'),
          ('Grčka salata', 'jelena', 'Salate'),
          ('Grčka salata', 'jelena', 'Predjela'),
          ('Burger sa sirom', 'marko', 'Ručak'),
          ('Burger sa sirom', 'marko', 'Večera'),
          ('Burger sa sirom', 'marko', 'Glavna jela'),
          ('Pica sa pečurkama', 'nikola', 'Večera'),
          ('Testenina sa spanaćem', 'ana', 'Ručak'),
          ('Testenina sa spanaćem', 'ana', 'Večera'),
          ('Kukuruzni hleb 100% bez pšenice', 'marko', 'Doručak'),
          ('Hleb sa kiselim testom', 'jelena', 'Doručak'),
          ('Hleb sa kiselim testom', 'jelena', 'Ručak'),
          ('Čokoladna torta sa lešnicima', 'jelena', 'Deserti'),
          ('Posne kocke sa kikirikijem', 'milica', 'Deserti'),
          ('Slane palačinke sa šunkom', 'nikola', 'Večera'),
          ('Slane palačinke sa šunkom', 'nikola', 'Glavna jela'),
          ('Đuveč', 'marko', 'Ručak'),
          ('Đuveč', 'marko', 'Glavna jela'),
          ('Tost sa medom', 'ana', 'Doručak')
     ) AS podaci(recept, autor, tip)
         JOIN korisnik AS autor ON autor.korisnicko_ime = podaci.autor AND autor.email LIKE '%@recepti.test'
         JOIN recept ON recept.naziv = podaci.recept AND recept.autor_id = autor.id
         JOIN tip_obroka ON tip_obroka.naziv = podaci.tip
WHERE NOT EXISTS (SELECT 1 FROM pocetni_unosi WHERE oznaka = 'S2-02');

-- Tipovi ishrane recepata
INSERT INTO recept_tip_ishrane (recept_id, tip_ishrane_id)
SELECT recept.id, tip_ishrane.id
FROM (VALUES
          ('Omlet sa povrćem', 'nikola', 'Vegetarijanska'),
          ('Omlet sa povrćem', 'nikola', 'Hrono'),
          ('Kajgana sa slaninom', 'marko', 'Mrsna'),
          ('Tost sendvič sa šunkom i senfom', 'milica', 'Mrsna'),
          ('Humus sa susamom', 'ana', 'Veganska'),
          ('Humus sa susamom', 'ana', 'Posna'),
          ('Pasulj prebranac', 'marko', 'Posna'),
          ('Pasulj prebranac', 'marko', 'Veganska'),
          ('Gulaš sa crnim vinom', 'nikola', 'Mrsna'),
          ('Pileća čorba', 'milica', 'Mrsna'),
          ('Krem supa od tikvica', 'ana', 'Vegetarijanska'),
          ('Riblja čorba', 'jelena', 'Pesketarijanska'),
          ('Riblja čorba', 'jelena', 'Posna'),
          ('Pastrmka na žaru', 'nikola', 'Pesketarijanska'),
          ('Pastrmka na žaru', 'nikola', 'Hrono'),
          ('Pohovane lignje', 'milica', 'Pesketarijanska'),
          ('Rižoto sa kozicama', 'jelena', 'Pesketarijanska'),
          ('Rižoto sa pečurkama', 'ana', 'Vegetarijanska'),
          ('Pohovana piletina', 'marko', 'Mrsna'),
          ('Ćufte u paradajz sosu', 'jelena', 'Mrsna'),
          ('Tofu sa povrćem i soja sosom', 'nikola', 'Veganska'),
          ('Tofu sa povrćem i soja sosom', 'nikola', 'Posna'),
          ('Povrće na pari', 'ana', 'Veganska'),
          ('Povrće na pari', 'ana', 'Posna'),
          ('Povrće na pari', 'ana', 'Hrono'),
          ('Pečene paprike', 'milica', 'Veganska'),
          ('Pečene paprike', 'milica', 'Posna'),
          ('Grčka salata', 'jelena', 'Vegetarijanska'),
          ('Burger sa sirom', 'marko', 'Mrsna'),
          ('Pica sa pečurkama', 'nikola', 'Vegetarijanska'),
          ('Testenina sa spanaćem', 'ana', 'Vegetarijanska'),
          ('Kukuruzni hleb 100% bez pšenice', 'marko', 'Vegetarijanska'),
          ('Hleb sa kiselim testom', 'jelena', 'Veganska'),
          ('Hleb sa kiselim testom', 'jelena', 'Posna'),
          ('Čokoladna torta sa lešnicima', 'jelena', 'Vegetarijanska'),
          ('Posne kocke sa kikirikijem', 'milica', 'Posna'),
          ('Posne kocke sa kikirikijem', 'milica', 'Veganska'),
          ('Slane palačinke sa šunkom', 'nikola', 'Mrsna'),
          ('Đuveč', 'marko', 'Posna'),
          ('Đuveč', 'marko', 'Veganska'),
          ('Tost sa medom', 'ana', 'Vegetarijanska')
     ) AS podaci(recept, autor, tip)
         JOIN korisnik AS autor ON autor.korisnicko_ime = podaci.autor AND autor.email LIKE '%@recepti.test'
         JOIN recept ON recept.naziv = podaci.recept AND recept.autor_id = autor.id
         JOIN tip_ishrane ON tip_ishrane.naziv = podaci.tip
WHERE NOT EXISTS (SELECT 1 FROM pocetni_unosi WHERE oznaka = 'S2-02');

-- Sastojci, kolicina i merna jedinica su prazni kod namirnica "po ukusu"
INSERT INTO stavka_recepta (kolicina, merna_jedinica, recept_id, namirnica_id)
SELECT podaci.kolicina, podaci.jedinica, recept.id, namirnica.id
FROM (VALUES
          ('Omlet sa povrćem', 'nikola', 'Jaja', 3, 'KOMAD'),
          ('Omlet sa povrćem', 'nikola', 'Paprika', 1, 'KOMAD'),
          ('Omlet sa povrćem', 'nikola', 'Paradajz', 1, 'KOMAD'),
          ('Omlet sa povrćem', 'nikola', 'Crni luk', 1, 'KOMAD'),
          ('Omlet sa povrćem', 'nikola', 'Suncokretovo ulje', 10, 'MILILITAR'),
          ('Omlet sa povrćem', 'nikola', 'So', NULL, NULL),
          ('Kajgana sa slaninom', 'marko', 'Jaja', 4, 'KOMAD'),
          ('Kajgana sa slaninom', 'marko', 'Slanina', 100, 'GRAM'),
          ('Kajgana sa slaninom', 'marko', 'So', NULL, NULL),
          ('Kajgana sa slaninom', 'marko', 'Crni biber', NULL, NULL),
          ('Tost sendvič sa šunkom i senfom', 'milica', 'Hleb', 80, 'GRAM'),
          ('Tost sendvič sa šunkom i senfom', 'milica', 'Šunka', 50, 'GRAM'),
          ('Tost sendvič sa šunkom i senfom', 'milica', 'Mocarela', 40, 'GRAM'),
          ('Tost sendvič sa šunkom i senfom', 'milica', 'Senf', 1, 'KASICICA'),
          ('Humus sa susamom', 'ana', 'Leblebija', 400, 'GRAM'),
          ('Humus sa susamom', 'ana', 'Tahini', 60, 'GRAM'),
          ('Humus sa susamom', 'ana', 'Limun', 1, 'KOMAD'),
          ('Humus sa susamom', 'ana', 'Beli luk', 5, 'GRAM'),
          ('Humus sa susamom', 'ana', 'Maslinovo ulje', 30, 'MILILITAR'),
          ('Humus sa susamom', 'ana', 'So', NULL, NULL),
          ('Pasulj prebranac', 'marko', 'Pasulj', 500, 'GRAM'),
          ('Pasulj prebranac', 'marko', 'Crni luk', 3, 'KOMAD'),
          ('Pasulj prebranac', 'marko', 'Suncokretovo ulje', 100, 'MILILITAR'),
          ('Pasulj prebranac', 'marko', 'Mlevena paprika', 2, 'KASICICA'),
          ('Pasulj prebranac', 'marko', 'So', NULL, NULL),
          ('Gulaš sa crnim vinom', 'nikola', 'Juneće meso', 800, 'GRAM'),
          ('Gulaš sa crnim vinom', 'nikola', 'Crni luk', 3, 'KOMAD'),
          ('Gulaš sa crnim vinom', 'nikola', 'Crno vino', 200, 'MILILITAR'),
          ('Gulaš sa crnim vinom', 'nikola', 'Paprika', 2, 'KOMAD'),
          ('Gulaš sa crnim vinom', 'nikola', 'Mlevena paprika', 1, 'KASICICA'),
          ('Gulaš sa crnim vinom', 'nikola', 'So', NULL, NULL),
          ('Pileća čorba', 'milica', 'Pileći file', 400, 'GRAM'),
          ('Pileća čorba', 'milica', 'Šargarepa', 2, 'KOMAD'),
          ('Pileća čorba', 'milica', 'Krompir', 300, 'GRAM'),
          ('Pileća čorba', 'milica', 'Celer', 50, 'GRAM'),
          ('Pileća čorba', 'milica', 'Pavlaka za kuvanje', 100, 'MILILITAR'),
          ('Pileća čorba', 'milica', 'So', NULL, NULL),
          ('Krem supa od tikvica', 'ana', 'Tikvica', 3, 'KOMAD'),
          ('Krem supa od tikvica', 'ana', 'Krompir', 200, 'GRAM'),
          ('Krem supa od tikvica', 'ana', 'Crni luk', 1, 'KOMAD'),
          ('Krem supa od tikvica', 'ana', 'Pavlaka za kuvanje', 100, 'MILILITAR'),
          ('Krem supa od tikvica', 'ana', 'So', NULL, NULL),
          ('Riblja čorba', 'jelena', 'Pastrmka', 1000, 'GRAM'),
          ('Riblja čorba', 'jelena', 'Crni luk', 4, 'KOMAD'),
          ('Riblja čorba', 'jelena', 'Paradajz', 2, 'KOMAD'),
          ('Riblja čorba', 'jelena', 'Mlevena paprika', 2, 'KASICICA'),
          ('Riblja čorba', 'jelena', 'So', NULL, NULL),
          ('Pastrmka na žaru', 'nikola', 'Pastrmka', 500, 'GRAM'),
          ('Pastrmka na žaru', 'nikola', 'Limun', 1, 'KOMAD'),
          ('Pastrmka na žaru', 'nikola', 'Maslinovo ulje', 20, 'MILILITAR'),
          ('Pastrmka na žaru', 'nikola', 'Beli luk', 5, 'GRAM'),
          ('Pastrmka na žaru', 'nikola', 'So', NULL, NULL),
          ('Pohovane lignje', 'milica', 'Lignje', 500, 'GRAM'),
          ('Pohovane lignje', 'milica', 'Pšenično brašno', 100, 'GRAM'),
          ('Pohovane lignje', 'milica', 'Jaja', 2, 'KOMAD'),
          ('Pohovane lignje', 'milica', 'Suncokretovo ulje', 300, 'MILILITAR'),
          ('Pohovane lignje', 'milica', 'Limun', 1, 'KOMAD'),
          ('Pohovane lignje', 'milica', 'So', NULL, NULL),
          ('Rižoto sa kozicama', 'jelena', 'Pirinač', 200, 'GRAM'),
          ('Rižoto sa kozicama', 'jelena', 'Kozice', 250, 'GRAM'),
          ('Rižoto sa kozicama', 'jelena', 'Crni luk', 1, 'KOMAD'),
          ('Rižoto sa kozicama', 'jelena', 'Beli luk', 5, 'GRAM'),
          ('Rižoto sa kozicama', 'jelena', 'Maslac', 30, 'GRAM'),
          ('Rižoto sa kozicama', 'jelena', 'Parmezan', 40, 'GRAM'),
          ('Rižoto sa kozicama', 'jelena', 'So', NULL, NULL),
          ('Rižoto sa pečurkama', 'ana', 'Pirinač', 200, 'GRAM'),
          ('Rižoto sa pečurkama', 'ana', 'Pečurke', 300, 'GRAM'),
          ('Rižoto sa pečurkama', 'ana', 'Crni luk', 1, 'KOMAD'),
          ('Rižoto sa pečurkama', 'ana', 'Maslac', 30, 'GRAM'),
          ('Rižoto sa pečurkama', 'ana', 'Parmezan', 40, 'GRAM'),
          ('Rižoto sa pečurkama', 'ana', 'Vegeta', 1, 'KASICICA'),
          ('Pohovana piletina', 'marko', 'Pileći file', 600, 'GRAM'),
          ('Pohovana piletina', 'marko', 'Jaja', 2, 'KOMAD'),
          ('Pohovana piletina', 'marko', 'Pšenično brašno', 100, 'GRAM'),
          ('Pohovana piletina', 'marko', 'Suncokretovo ulje', 300, 'MILILITAR'),
          ('Pohovana piletina', 'marko', 'So', NULL, NULL),
          ('Ćufte u paradajz sosu', 'jelena', 'Mlevena junetina', 500, 'GRAM'),
          ('Ćufte u paradajz sosu', 'jelena', 'Pirinač', 50, 'GRAM'),
          ('Ćufte u paradajz sosu', 'jelena', 'Jaja', 1, 'KOMAD'),
          ('Ćufte u paradajz sosu', 'jelena', 'Paradajz', 5, 'KOMAD'),
          ('Ćufte u paradajz sosu', 'jelena', 'Crni luk', 1, 'KOMAD'),
          ('Ćufte u paradajz sosu', 'jelena', 'So', NULL, NULL),
          ('Tofu sa povrćem i soja sosom', 'nikola', 'Tofu', 300, 'GRAM'),
          ('Tofu sa povrćem i soja sosom', 'nikola', 'Soja sos', 30, 'MILILITAR'),
          ('Tofu sa povrćem i soja sosom', 'nikola', 'Šargarepa', 1, 'KOMAD'),
          ('Tofu sa povrćem i soja sosom', 'nikola', 'Paprika', 1, 'KOMAD'),
          ('Tofu sa povrćem i soja sosom', 'nikola', 'Tikvica', 1, 'KOMAD'),
          ('Tofu sa povrćem i soja sosom', 'nikola', 'Susam', 10, 'GRAM'),
          ('Povrće na pari', 'ana', 'Šargarepa', 2, 'KOMAD'),
          ('Povrće na pari', 'ana', 'Tikvica', 1, 'KOMAD'),
          ('Povrće na pari', 'ana', 'Krompir', 200, 'GRAM'),
          ('Povrće na pari', 'ana', 'Maslinovo ulje', 15, 'MILILITAR'),
          ('Povrće na pari', 'ana', 'So', NULL, NULL),
          ('Pečene paprike', 'milica', 'Paprika', 8, 'KOMAD'),
          ('Pečene paprike', 'milica', 'Beli luk', 10, 'GRAM'),
          ('Pečene paprike', 'milica', 'Maslinovo ulje', 40, 'MILILITAR'),
          ('Pečene paprike', 'milica', 'So', NULL, NULL),
          ('Grčka salata', 'jelena', 'Paradajz', 2, 'KOMAD'),
          ('Grčka salata', 'jelena', 'Krastavac', 1, 'KOMAD'),
          ('Grčka salata', 'jelena', 'Crni luk', 1, 'KOMAD'),
          ('Grčka salata', 'jelena', 'Feta sir', 100, 'GRAM'),
          ('Grčka salata', 'jelena', 'Maslinovo ulje', 20, 'MILILITAR'),
          ('Grčka salata', 'jelena', 'Origano', NULL, NULL),
          ('Burger sa sirom', 'marko', 'Mlevena junetina', 300, 'GRAM'),
          ('Burger sa sirom', 'marko', 'Hleb', 150, 'GRAM'),
          ('Burger sa sirom', 'marko', 'Mocarela', 60, 'GRAM'),
          ('Burger sa sirom', 'marko', 'Paradajz', 1, 'KOMAD'),
          ('Burger sa sirom', 'marko', 'Senf', 1, 'KASICICA'),
          ('Burger sa sirom', 'marko', 'So', NULL, NULL),
          ('Pica sa pečurkama', 'nikola', 'Pšenično brašno', 300, 'GRAM'),
          ('Pica sa pečurkama', 'nikola', 'Voda', 200, 'MILILITAR'),
          ('Pica sa pečurkama', 'nikola', 'Suvi kvasac', 3, 'GRAM'),
          ('Pica sa pečurkama', 'nikola', 'Pečurke', 200, 'GRAM'),
          ('Pica sa pečurkama', 'nikola', 'Mocarela', 200, 'GRAM'),
          ('Pica sa pečurkama', 'nikola', 'Paradajz', 3, 'KOMAD'),
          ('Pica sa pečurkama', 'nikola', 'Origano', NULL, NULL),
          ('Testenina sa spanaćem', 'ana', 'Testenina', 250, 'GRAM'),
          ('Testenina sa spanaćem', 'ana', 'Spanać', 200, 'GRAM'),
          ('Testenina sa spanaćem', 'ana', 'Beli luk', 10, 'GRAM'),
          ('Testenina sa spanaćem', 'ana', 'Maslinovo ulje', 30, 'MILILITAR'),
          ('Testenina sa spanaćem', 'ana', 'Parmezan', 30, 'GRAM'),
          ('Testenina sa spanaćem', 'ana', 'So', NULL, NULL),
          ('Kukuruzni hleb 100% bez pšenice', 'marko', 'Kukuruzno brašno', 400, 'GRAM'),
          ('Kukuruzni hleb 100% bez pšenice', 'marko', 'Jogurt', 300, 'MILILITAR'),
          ('Kukuruzni hleb 100% bez pšenice', 'marko', 'Jaja', 2, 'KOMAD'),
          ('Kukuruzni hleb 100% bez pšenice', 'marko', 'Prašak za pecivo', 10, 'GRAM'),
          ('Kukuruzni hleb 100% bez pšenice', 'marko', 'Suncokretovo ulje', 50, 'MILILITAR'),
          ('Kukuruzni hleb 100% bez pšenice', 'marko', 'So', NULL, NULL),
          ('Hleb sa kiselim testom', 'jelena', 'Pšenično brašno', 500, 'GRAM'),
          ('Hleb sa kiselim testom', 'jelena', 'Voda', 350, 'MILILITAR'),
          ('Hleb sa kiselim testom', 'jelena', 'So', NULL, NULL),
          ('Čokoladna torta sa lešnicima', 'jelena', 'Pšenično brašno', 200, 'GRAM'),
          ('Čokoladna torta sa lešnicima', 'jelena', 'Jaja', 6, 'KOMAD'),
          ('Čokoladna torta sa lešnicima', 'jelena', 'Šećer', 250, 'GRAM'),
          ('Čokoladna torta sa lešnicima', 'jelena', 'Maslac', 200, 'GRAM'),
          ('Čokoladna torta sa lešnicima', 'jelena', 'Kakao', 50, 'GRAM'),
          ('Čokoladna torta sa lešnicima', 'jelena', 'Lešnik', 150, 'GRAM'),
          ('Posne kocke sa kikirikijem', 'milica', 'Pšenično brašno', 300, 'GRAM'),
          ('Posne kocke sa kikirikijem', 'milica', 'Šećer', 200, 'GRAM'),
          ('Posne kocke sa kikirikijem', 'milica', 'Suncokretovo ulje', 100, 'MILILITAR'),
          ('Posne kocke sa kikirikijem', 'milica', 'Voda', 250, 'MILILITAR'),
          ('Posne kocke sa kikirikijem', 'milica', 'Kikiriki', 100, 'GRAM'),
          ('Posne kocke sa kikirikijem', 'milica', 'Kakao', 30, 'GRAM'),
          ('Slane palačinke sa šunkom', 'nikola', 'Pšenično brašno', 250, 'GRAM'),
          ('Slane palačinke sa šunkom', 'nikola', 'Mleko', 500, 'MILILITAR'),
          ('Slane palačinke sa šunkom', 'nikola', 'Jaja', 2, 'KOMAD'),
          ('Slane palačinke sa šunkom', 'nikola', 'Šunka', 200, 'GRAM'),
          ('Slane palačinke sa šunkom', 'nikola', 'Mocarela', 150, 'GRAM'),
          ('Slane palačinke sa šunkom', 'nikola', 'Suncokretovo ulje', 30, 'MILILITAR'),
          ('Đuveč', 'marko', 'Pirinač', 200, 'GRAM'),
          ('Đuveč', 'marko', 'Paprika', 3, 'KOMAD'),
          ('Đuveč', 'marko', 'Paradajz', 4, 'KOMAD'),
          ('Đuveč', 'marko', 'Tikvica', 1, 'KOMAD'),
          ('Đuveč', 'marko', 'Patlidžan', 1, 'KOMAD'),
          ('Đuveč', 'marko', 'Crni luk', 2, 'KOMAD'),
          ('Đuveč', 'marko', 'Suncokretovo ulje', 80, 'MILILITAR'),
          ('Đuveč', 'marko', 'Vegeta', 1, 'KASICICA'),
          ('Tost sa medom', 'ana', 'Hleb', 60, 'GRAM'),
          ('Tost sa medom', 'ana', 'Med', 20, 'GRAM')
     ) AS podaci(recept, autor, namirnica, kolicina, jedinica)
         JOIN korisnik AS autor ON autor.korisnicko_ime = podaci.autor AND autor.email LIKE '%@recepti.test'
         JOIN recept ON recept.naziv = podaci.recept AND recept.autor_id = autor.id
         JOIN namirnica ON namirnica.naziv = podaci.namirnica
WHERE NOT EXISTS (SELECT 1 FROM pocetni_unosi WHERE oznaka = 'S2-02');

-- Koraci pripreme; kod Pecenih paprika je stari korak grilovanja logicki obrisan (posle izmene recepta)
INSERT INTO korak_pripreme (redni_broj, naslov, opis, tip_pripreme, trajanje_min, obrisan, recept_id)
SELECT podaci.redni_broj, podaci.naslov, podaci.opis, podaci.tip, podaci.trajanje, podaci.obrisan, recept.id
FROM (VALUES
          ('Omlet sa povrćem', 'nikola', 1, 'Seckanje', 'Papriku, paradajz i luk iseći na sitne kockice.', 'BEZ_TERMICKE_OBRADE', NULL, FALSE),
          ('Omlet sa povrćem', 'nikola', 2, 'Prženje', 'Povrće kratko propržiti, preliti umućenim jajima i peći dok omlet ne stegne.', 'PRZENJE', 10, FALSE),
          ('Kajgana sa slaninom', 'marko', 1, 'Slanina', 'Slaninu iseći na trakice i propržiti u tiganju.', 'PRZENJE', 5, FALSE),
          ('Kajgana sa slaninom', 'marko', 2, 'Jaja', 'Dodati umućena jaja i mešati dok se ne stegnu.', 'PRZENJE', 3, FALSE),
          ('Tost sendvič sa šunkom i senfom', 'milica', 1, 'Slaganje', 'Hleb premazati senfom i složiti šunku i mocarelu.', 'BEZ_TERMICKE_OBRADE', NULL, FALSE),
          ('Tost sendvič sa šunkom i senfom', 'milica', 2, 'Tost', 'Sendvič peći u tosteru ili na grill tiganju dok sir ne omekša.', 'GRILOVANJE', 4, FALSE),
          ('Humus sa susamom', 'ana', 1, 'Blendanje', 'Kuvanu leblebiju izblendati sa tahinijem, limunovim sokom i belim lukom.', 'BEZ_TERMICKE_OBRADE', NULL, FALSE),
          ('Humus sa susamom', 'ana', 2, 'Serviranje', 'Posoliti i preliti maslinovim uljem.', 'BEZ_TERMICKE_OBRADE', NULL, FALSE),
          ('Pasulj prebranac', 'marko', 1, 'Kuvanje pasulja', 'Pasulj potopljen preko noći kuvati dok ne omekša.', 'KUVANJE', 90, FALSE),
          ('Pasulj prebranac', 'marko', 2, 'Luk', 'Crni luk iseći na rebarca i dinstati na ulju, pa dodati mlevenu papriku.', 'DINSTANJE', 20, FALSE),
          ('Pasulj prebranac', 'marko', 3, 'Pečenje', 'Pasulj i luk slagati u slojevima u tepsiju i peći u rerni.', 'PECENJE', 60, FALSE),
          ('Gulaš sa crnim vinom', 'nikola', 1, 'Meso', 'Meso iseći na kocke i propržiti sa svih strana.', 'PRZENJE', 10, FALSE),
          ('Gulaš sa crnim vinom', 'nikola', 2, 'Dinstanje', 'Dodati luk, papriku i vino i dinstati poklopljeno na laganoj vatri.', 'DINSTANJE', 100, FALSE),
          ('Gulaš sa crnim vinom', 'nikola', 3, 'Završno kuvanje', 'Doliti vode po potrebi i kuvati dok sos ne postane gust.', 'KUVANJE', 10, FALSE),
          ('Pileća čorba', 'milica', 1, 'Povrće', 'Povrće oljuštiti i iseći na kockice.', 'BEZ_TERMICKE_OBRADE', NULL, FALSE),
          ('Pileća čorba', 'milica', 2, 'Kuvanje', 'Meso i povrće kuvati u slanoj vodi.', 'KUVANJE', 45, FALSE),
          ('Pileća čorba', 'milica', 3, 'Zapržavanje', 'Dodati pavlaku i kuvati još par minuta.', 'KUVANJE', 5, FALSE),
          ('Krem supa od tikvica', 'ana', 1, 'Dinstanje', 'Luk i tikvice dinstati nekoliko minuta.', 'DINSTANJE', 10, FALSE),
          ('Krem supa od tikvica', 'ana', 2, 'Kuvanje', 'Dodati krompir i vodu i kuvati dok povrće ne omekša.', 'KUVANJE', 25, FALSE),
          ('Krem supa od tikvica', 'ana', 3, 'Blendanje', 'Izblendati i umešati pavlaku.', 'BEZ_TERMICKE_OBRADE', NULL, FALSE),
          ('Riblja čorba', 'jelena', 1, 'Osnova', 'Luk iseći i kuvati u vodi dok se ne raspadne.', 'KUVANJE', 60, FALSE),
          ('Riblja čorba', 'jelena', 2, 'Riba', 'Dodati ribu, paradajz i papriku i kuvati bez mešanja.', 'KUVANJE', 60, FALSE),
          ('Pastrmka na žaru', 'nikola', 1, 'Mariniranje', 'Ribu premazati uljem, belim lukom i limunom i ostaviti da odstoji.', 'BEZ_TERMICKE_OBRADE', NULL, FALSE),
          ('Pastrmka na žaru', 'nikola', 2, 'Žar', 'Peći na roštilju sa obe strane.', 'GRILOVANJE', 20, FALSE),
          ('Pohovane lignje', 'milica', 1, 'Pohovanje', 'Kolutove lignji uvaljati u brašno, pa u jaja.', 'POHOVANJE', 5, FALSE),
          ('Pohovane lignje', 'milica', 2, 'Prženje', 'Pržiti u vrelom ulju dok ne porumene.', 'PRZENJE', 10, FALSE),
          ('Rižoto sa kozicama', 'jelena', 1, 'Luk', 'Luk i beli luk dinstati na maslacu.', 'DINSTANJE', 5, FALSE),
          ('Rižoto sa kozicama', 'jelena', 2, 'Pirinač', 'Dodati pirinač i postepeno dolivati vodu uz mešanje.', 'KUVANJE', 25, FALSE),
          ('Rižoto sa kozicama', 'jelena', 3, 'Kozice', 'Na kraju dodati kozice i parmezan.', 'KUVANJE', 5, FALSE),
          ('Rižoto sa pečurkama', 'ana', 1, 'Pečurke', 'Luk i pečurke dinstati na maslacu.', 'DINSTANJE', 10, FALSE),
          ('Rižoto sa pečurkama', 'ana', 2, 'Pirinač', 'Dodati pirinač i Vegetu i kuvati uz dolivanje vode.', 'KUVANJE', 25, FALSE),
          ('Pohovana piletina', 'marko', 1, 'Pohovanje', 'Iseći file na šnicle i uvaljati u brašno, pa u jaja.', 'POHOVANJE', 10, FALSE),
          ('Pohovana piletina', 'marko', 2, 'Prženje', 'Pržiti u ulju sa obe strane.', 'PRZENJE', 20, FALSE),
          ('Ćufte u paradajz sosu', 'jelena', 1, 'Ćufte', 'Meso pomešati sa pirinčem, jajetom i lukom i oblikovati ćufte.', 'OSTALO', 15, FALSE),
          ('Ćufte u paradajz sosu', 'jelena', 2, 'Sos', 'Ćufte kuvati u paradajz sosu.', 'KUVANJE', 60, FALSE),
          ('Tofu sa povrćem i soja sosom', 'nikola', 1, 'Tofu', 'Tofu iseći na kocke i propržiti.', 'PRZENJE', 8, FALSE),
          ('Tofu sa povrćem i soja sosom', 'nikola', 2, 'Šargarepa', 'Šargarepu kuvati na pari da ostane hrskava.', 'KUVANJE_NA_PARI', 7, FALSE),
          ('Tofu sa povrćem i soja sosom', 'nikola', 3, 'Povrće', 'Dodati papriku, tikvicu i soja sos i dinstati.', 'DINSTANJE', 8, FALSE),
          ('Povrće na pari', 'ana', 1, 'Kuvanje na pari', 'Povrće iseći i kuvati na pari.', 'KUVANJE_NA_PARI', 15, FALSE),
          ('Povrće na pari', 'ana', 2, 'Začinjavanje', 'Posoliti i preliti maslinovim uljem.', 'BEZ_TERMICKE_OBRADE', NULL, FALSE),
          ('Pečene paprike', 'milica', 1, 'Grilovanje', 'Paprike peći na roštilju dok kožica ne pocrni.', 'GRILOVANJE', 20, TRUE),
          ('Pečene paprike', 'milica', 1, 'Pečenje', 'Paprike peći u rerni na 220 °C dok kožica ne pocrni.', 'PECENJE', 40, FALSE),
          ('Pečene paprike', 'milica', 2, 'Ljuštenje', 'Oljuštiti paprike i preliti uljem sa belim lukom.', 'BEZ_TERMICKE_OBRADE', NULL, FALSE),
          ('Grčka salata', 'jelena', 1, 'Seckanje', 'Povrće iseći na krupne komade i dodati feta sir.', 'BEZ_TERMICKE_OBRADE', NULL, FALSE),
          ('Grčka salata', 'jelena', 2, 'Začinjavanje', 'Preliti maslinovim uljem i posuti origanom.', 'BEZ_TERMICKE_OBRADE', NULL, FALSE),
          ('Burger sa sirom', 'marko', 1, 'Pljeskavice', 'Meso posoliti i oblikovati dve pljeskavice.', 'BEZ_TERMICKE_OBRADE', NULL, FALSE),
          ('Burger sa sirom', 'marko', 2, 'Roštilj', 'Peći na roštilju, a pred kraj staviti sir da se otopi.', 'GRILOVANJE', 12, FALSE),
          ('Burger sa sirom', 'marko', 3, 'Slaganje', 'Složiti burger sa paradajzom i senfom.', 'BEZ_TERMICKE_OBRADE', NULL, FALSE),
          ('Pica sa pečurkama', 'nikola', 1, 'Testo', 'Umesiti testo od brašna, vode i malo kvasca.', 'OSTALO', 10, FALSE),
          ('Pica sa pečurkama', 'nikola', 2, 'Dugo dizanje', 'Testo ostaviti da polako naraste nekoliko sati.', 'OSTALO', 210, FALSE),
          ('Pica sa pečurkama', 'nikola', 3, 'Pečenje', 'Razvući testo, dodati paradajz, mocarelu i pečurke i peći na 250 °C.', 'PECENJE', 15, FALSE),
          ('Testenina sa spanaćem', 'ana', 1, 'Testenina', 'Skuvati testeninu u slanoj vodi.', 'KUVANJE', 10, FALSE),
          ('Testenina sa spanaćem', 'ana', 2, 'Spanać', 'Spanać i beli luk dinstati na maslinovom ulju i pomešati sa testeninom.', 'DINSTANJE', 5, FALSE),
          ('Kukuruzni hleb 100% bez pšenice', 'marko', 1, 'Smesa', 'Pomešati sve sastojke u glatku smesu.', 'OSTALO', 10, FALSE),
          ('Kukuruzni hleb 100% bez pšenice', 'marko', 2, 'Pečenje', 'Peći u kalupu na 190 °C.', 'PECENJE', 50, FALSE),
          ('Hleb sa kiselim testom', 'jelena', 1, 'Mešenje', 'Brašno, vodu, kiselo testo i so umesiti u lepljivo testo.', 'OSTALO', 15, FALSE),
          ('Hleb sa kiselim testom', 'jelena', 2, 'Fermentacija', 'Testo ostaviti preko noći da fermentiše.', 'OSTALO', 420, FALSE),
          ('Hleb sa kiselim testom', 'jelena', 3, 'Pečenje', 'Peći u zagrejanoj posudi na 240 °C.', 'PECENJE', 45, FALSE),
          ('Čokoladna torta sa lešnicima', 'jelena', 1, 'Kore', 'Umutiti jaja sa šećerom, dodati brašno, kakao i mlevene lešnike.', 'OSTALO', 15, FALSE),
          ('Čokoladna torta sa lešnicima', 'jelena', 2, 'Pečenje', 'Peći kore na 180 °C.', 'PECENJE', 35, FALSE),
          ('Čokoladna torta sa lešnicima', 'jelena', 3, 'Fil i hlađenje', 'Kore filovati kremom od maslaca i kakaoa i ostaviti tortu da se ohladi.', 'OSTALO', 60, FALSE),
          ('Posne kocke sa kikirikijem', 'milica', 1, 'Smesa', 'Pomešati brašno, šećer, kakao, ulje i vodu.', 'OSTALO', 10, FALSE),
          ('Posne kocke sa kikirikijem', 'milica', 2, 'Pečenje', 'Posuti seckanim kikirikijem i peći na 180 °C.', 'PECENJE', 25, FALSE),
          ('Slane palačinke sa šunkom', 'nikola', 1, 'Smesa', 'Napraviti smesu za palačinke.', 'OSTALO', 10, FALSE),
          ('Slane palačinke sa šunkom', 'nikola', 2, 'Prženje', 'Ispeći tanke palačinke u tiganju.', 'PRZENJE', 20, FALSE),
          ('Slane palačinke sa šunkom', 'nikola', 3, 'Zapečeno', 'Napuniti šunkom i sirom, urolati i zapeći u rerni.', 'PECENJE', 10, FALSE),
          ('Đuveč', 'marko', 1, 'Povrće', 'Luk i povrće dinstati na ulju.', 'DINSTANJE', 20, FALSE),
          ('Đuveč', 'marko', 2, 'Pečenje', 'Dodati pirinač i vodu i peći u rerni dok pirinač ne omekša.', 'PECENJE', 70, FALSE),
          ('Tost sa medom', 'ana', 1, 'Tost', 'Hleb tostirati i premazati medom.', 'GRILOVANJE', 3, FALSE)
     ) AS podaci(recept, autor, redni_broj, naslov, opis, tip, trajanje, obrisan)
         JOIN korisnik AS autor ON autor.korisnicko_ime = podaci.autor AND autor.email LIKE '%@recepti.test'
         JOIN recept ON recept.naziv = podaci.recept AND recept.autor_id = autor.id
WHERE NOT EXISTS (SELECT 1 FROM pocetni_unosi WHERE oznaka = 'S2-02');

-- Ocene: niko ne ocenjuje svoj recept
INSERT INTO ocena (vrednost, datum, korisnik_id, recept_id)
SELECT podaci.vrednost, NOW() - podaci.dana * INTERVAL '1 day', korisnik.id, recept.id
FROM (VALUES
    ('Omlet sa povrćem', 'nikola', 'ana', 5, 0.2),
    ('Omlet sa povrćem', 'nikola', 'marko', 4, 0.1),
    ('Gulaš sa crnim vinom', 'nikola', 'marko', 5, 3),
    ('Gulaš sa crnim vinom', 'nikola', 'jelena', 5, 2),
    ('Gulaš sa crnim vinom', 'nikola', 'milica', 4, 1),
    ('Pasulj prebranac', 'marko', 'nikola', 5, 2),
    ('Pasulj prebranac', 'marko', 'ana', 4, 1),
    ('Rižoto sa kozicama', 'jelena', 'ana', 5, 10),
    ('Rižoto sa kozicama', 'jelena', 'nikola', 3, 8),
    ('Humus sa susamom', 'ana', 'milica', 4, 1),
    ('Tofu sa povrćem i soja sosom', 'nikola', 'ana', 2, 12),
    ('Čokoladna torta sa lešnicima', 'jelena', 'marko', 5, 20),
    ('Čokoladna torta sa lešnicima', 'jelena', 'ana', 5, 18),
    ('Čokoladna torta sa lešnicima', 'jelena', 'nikola', 5, 15),
    ('Burger sa sirom', 'marko', 'nikola', 4, 15),
    ('Pohovane lignje', 'milica', 'jelena', 3, 9)
    ) AS podaci(recept, autor, korisnik, vrednost, dana)
    JOIN korisnik AS autor ON autor.korisnicko_ime = podaci.autor AND autor.email LIKE '%@recepti.test'
    JOIN recept ON recept.naziv = podaci.recept AND recept.autor_id = autor.id
    JOIN korisnik ON korisnik.korisnicko_ime = podaci.korisnik
WHERE NOT EXISTS (SELECT 1 FROM pocetni_unosi WHERE oznaka = 'S2-02')
ON CONFLICT DO NOTHING;

-- Oznaka se upisuje poslednja, pa se ceo blok izvrsava samo pri prvom pokretanju
INSERT INTO pocetni_unosi (oznaka)
VALUES ('S2-02')
    ON CONFLICT (oznaka) DO NOTHING;

COMMIT;