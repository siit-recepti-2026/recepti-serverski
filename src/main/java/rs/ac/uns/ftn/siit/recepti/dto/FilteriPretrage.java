package rs.ac.uns.ftn.siit.recepti.dto;

import rs.ac.uns.ftn.siit.recepti.model.enums.TipPripreme;

import java.util.List;
import java.util.Objects;

//Uslovi pretrage iz adrese, npr. ?naziv=pica&tipJela=1&tipJela=3&vremeOd=10&vremeDo=60&bezAlergena=2 (S2-01 - S2-03).
//Spring sam popunjava rekord iz parametara istog imena; ponovljen parametar postaje lista.
//Unutar jedne liste vazi "bilo koji od izabranih", a izmedju razlicitih filtera "i".
public record FilteriPretrage(
        String naziv,
        List<Long> tipJela,
        List<Long> tipObroka,
        List<Long> tipIshrane,
        List<TipPripreme> tipPripreme,
        //Vreme pripreme u minutima; klijent pretvara sate u minute
        Integer vremeOd,
        Integer vremeDo,
        //Id-jevi alergena koje recept ne sme da sadrzi (S2-03)
        List<Long> bezAlergena) {

    public FilteriPretrage {
        tipJela = bezPraznih(tipJela);
        tipObroka = bezPraznih(tipObroka);
        tipIshrane = bezPraznih(tipIshrane);
        tipPripreme = bezPraznih(tipPripreme);
        bezAlergena = bezPraznih(bezAlergena);
    }

    //Parametar bez vrednosti (?tipJela=) Spring pretvara u listu sa null, pa bi upit trazio "id IN (null)" i
    //vratio prazan rezultat. Takve vrednosti (i ponovljeni id-jevi) se izbacuju, a filter bez vrednosti se ne primenjuje.
    private static <T> List<T> bezPraznih(List<T> vrednosti) {
        return vrednosti == null ? List.of() : vrednosti.stream().filter(Objects::nonNull).distinct().toList();
    }
}