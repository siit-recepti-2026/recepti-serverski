package rs.ac.uns.ftn.siit.recepti.validation;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

//Pravila za lozinku na jednom mestu: koriste ih registracija, promena i reset lozinke.
//BCrypt uzima u obzir najvise 72 bajta, zato je to gornja granica.
@NotBlank(message = "Lozinka je obavezna")
@Size(min = 8, max = 72, message = "Lozinka mora imati od 8 do 72 karaktera")
@Pattern(regexp = "^(?=.*\\p{L})(?=.*\\d).+$", message = "Lozinka mora sadrzati bar jedno slovo i bar jedan broj")
@Constraint(validatedBy = {})
@Target({ElementType.FIELD, ElementType.PARAMETER, ElementType.METHOD})
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface IspravnaLozinka {

    String message() default "Lozinka nije ispravna";

    Class<?>[] groups() default {};

    Class<? extends Payload>[] payload() default {};
}
