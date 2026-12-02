package pe.edu.utp.divisas.mercado;

import java.time.LocalDate;

public record TasaPorFechaResponse(String fuente, String nombreFuente, String frecuencia, LocalDate fechaSolicitada,
                                   boolean exacta, boolean actualizado, TasaResponse tasa) {
}
