package pe.edu.utp.divisas.mercado;

import java.time.LocalDate;
import java.util.List;

public record HistorialTasasResponse(String fuente, String nombreFuente, String frecuencia, LocalDate desde,
                                     LocalDate hasta, int cantidad, boolean actualizado, String aviso,
                                     List<TasaResponse> tasas) {
}
