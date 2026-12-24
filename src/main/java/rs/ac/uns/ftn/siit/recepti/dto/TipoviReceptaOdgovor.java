package rs.ac.uns.ftn.siit.recepti.dto;

import java.util.List;

//Sve tri liste tipova odjednom, da forma za recept ne bi slala tri zahteva
public record TipoviReceptaOdgovor(
        List<TipOdgovor> tipoviJela,
        List<TipOdgovor> tipoviObroka,
        List<TipOdgovor> tipoviIshrane) {
}
