package rs.ac.uns.ftn.siit.recepti.dto;

import rs.ac.uns.ftn.siit.recepti.model.enums.TipNotifikacije;

import java.time.LocalDateTime;

public record NotifikacijaOdgovor(Long id, String naslov, String poruka, LocalDateTime vremeKreiranja,
                                boolean procitana, TipNotifikacije tip, Long idSadrzaja) {
}
