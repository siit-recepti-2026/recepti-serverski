package rs.ac.uns.ftn.siit.recepti.dto;

import rs.ac.uns.ftn.siit.recepti.model.Fotografija;

//id sacuvane fotografije (za povezivanje sa profilom, receptom ili komentarom) i putanja bez adrese servera
public record SlikaOdgovor(Long id, String url) {

    public static SlikaOdgovor od(Fotografija fotografija) {
        return new SlikaOdgovor(fotografija.getId(), fotografija.getUrl());
    }
}
