package pe.edu.utp.divisas.transversales;

import org.springframework.stereotype.Component;
import pe.edu.utp.divisas.divisas.InvalidConversionException;

@Component
public class ValidadorRuc {

    private static final int[] PESOS_RUC = {5, 4, 3, 2, 7, 6, 5, 4, 3, 2};

    public void validarRuc(String ruc) {
        if (ruc == null || !ruc.matches("\\d{11}")) {
            throw new InvalidConversionException("El RUC debe tener 11 dígitos numéricos.");
        }
        String prefijo = ruc.substring(0, 2);
        if (!prefijo.equals("10") && !prefijo.equals("15") && !prefijo.equals("17") && !prefijo.equals("20")) {
            throw new InvalidConversionException("El RUC tiene un prefijo no válido.");
        }
        // Digito verificador: suma ponderada de los 10 primeros digitos, modulo 11.
        int suma = 0;
        for (int i = 0; i < PESOS_RUC.length; i++) {
            suma += (ruc.charAt(i) - '0') * PESOS_RUC[i];
        }
        int verificador = (11 - suma % 11) % 10;
        if (verificador != ruc.charAt(10) - '0') {
            throw new InvalidConversionException("El dígito verificador del RUC no es válido.");
        }
    }
}
