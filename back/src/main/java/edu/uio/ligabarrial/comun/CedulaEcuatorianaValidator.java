package edu.uio.ligabarrial.comun;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

/**
 * Algoritmo de la cédula ecuatoriana (módulo 10):
 *   1. Los 2 primeros dígitos son la provincia: 01 a 24, o 30 (ecuatorianos en el exterior).
 *   2. El tercer dígito es menor que 6 (persona natural).
 *   3. Los 9 primeros dígitos se multiplican por 2,1,2,1,2,1,2,1,2; si un producto pasa de 9 se le resta 9.
 *   4. Se suman; el verificador es (10 - suma % 10) % 10 y debe ser igual al décimo dígito.
 */
public class CedulaEcuatorianaValidator implements ConstraintValidator<CedulaEcuatoriana, String> {

    @Override
    public boolean isValid(String cedula, ConstraintValidatorContext context) {
        if (cedula == null || !cedula.matches("\\d{10}")) {
            return true; // de vacío y formato se encargan @NotBlank y @Pattern
        }
        return esValida(cedula);
    }

    public static boolean esValida(String cedula) {
        int provincia = Integer.parseInt(cedula.substring(0, 2));
        if (!((provincia >= 1 && provincia <= 24) || provincia == 30)) {
            return false;
        }
        if (cedula.charAt(2) - '0' >= 6) {
            return false;
        }
        int suma = 0;
        for (int i = 0; i < 9; i++) {
            int producto = (cedula.charAt(i) - '0') * (i % 2 == 0 ? 2 : 1);
            suma += producto > 9 ? producto - 9 : producto;
        }
        int verificador = (10 - suma % 10) % 10;
        return verificador == cedula.charAt(9) - '0';
    }
}
