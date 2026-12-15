package edu.uio.ligabarrial.comun;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Anotación propia de Bean Validation: la cédula debe ser ecuatoriana válida
 * (provincia 01-24 o 30, tercer dígito menor que 6 y dígito verificador con módulo 10).
 * Se usa junto a @Pattern("\\d{10}"): si no tiene 10 dígitos, ese mensaje ya lo da @Pattern.
 */
@Target({ElementType.FIELD, ElementType.RECORD_COMPONENT})
@Retention(RetentionPolicy.RUNTIME)
@Constraint(validatedBy = CedulaEcuatorianaValidator.class)
public @interface CedulaEcuatoriana {

    String message() default "La cédula no es una cédula ecuatoriana válida";

    Class<?>[] groups() default {};

    Class<? extends Payload>[] payload() default {};
}
