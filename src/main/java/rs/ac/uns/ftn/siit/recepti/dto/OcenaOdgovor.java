package rs.ac.uns.ftn.siit.recepti.dto;

//Ocena prijavljenog korisnika (null ako jos nije ocenio) i trenutna prosecna ocena i broj ocena recepta (S2-08)
public record OcenaOdgovor(Integer mojaOcena, double prosecnaOcena, long brojOcena) {
}