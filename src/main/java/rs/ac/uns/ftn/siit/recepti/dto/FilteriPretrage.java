package rs.ac.uns.ftn.siit.recepti.dto;

import rs.ac.uns.ftn.siit.recepti.model.enums.TipPripreme;

import java.util.List;

//Uslovi pretrage iz adrese, npr. ?naziv=pica&tipJela=1&tipJela=3&vremeOd=10&vremeDo=60 (S2-01, S2-02).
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
        Integer vremeDo) {

    public FilteriPretrage {
        tipJela = tipJela == null ? List.of() : tipJela;
        tipObroka = tipObroka == null ? List.of() : tipObroka;
        tipIshrane = tipIshrane == null ? List.of() : tipIshrane;
        tipPripreme = tipPripreme == null ? List.of() : tipPripreme;
    }
}