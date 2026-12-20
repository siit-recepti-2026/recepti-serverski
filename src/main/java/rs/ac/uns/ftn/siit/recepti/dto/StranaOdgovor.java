package rs.ac.uns.ftn.siit.recepti.dto;

import org.springframework.data.domain.Page;

import java.util.List;

//Jedna strana rezultata: sadrzaj strane i podaci za paginaciju (S2-01).
//Sopstveni oblik umesto Spring-ovog Page, jer je JSON od Page nestabilan izmedju verzija.
public record StranaOdgovor<T>(List<T> sadrzaj, int strana, int velicina, long ukupno, int ukupnoStrana) {

    public static <T> StranaOdgovor<T> od(Page<?> strana, List<T> sadrzaj) {
        return new StranaOdgovor<>(sadrzaj, strana.getNumber(), strana.getSize(),
                strana.getTotalElements(), strana.getTotalPages());
    }
}