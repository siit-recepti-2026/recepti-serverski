package rs.ac.uns.ftn.siit.recepti.exception;

import lombok.Getter;

//Vrednost jednog polja nije prihvacena (npr. pogresna trenutna lozinka), vraca se HTTP 400
//sa porukom vezanom za to polje, pa je forma prikazuje ispod njega
@Getter
public class NeispravnoPoljeException extends RuntimeException {

    private final String polje;

    public NeispravnoPoljeException(String polje, String poruka) {
        super(poruka);
        this.polje = polje;
    }
}
