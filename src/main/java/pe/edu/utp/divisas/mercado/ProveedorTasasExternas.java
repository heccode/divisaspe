package pe.edu.utp.divisas.mercado;

import java.util.List;

public interface ProveedorTasasExternas {

    // Tasas publicadas por la fuente en el rango, en orden cronologico. Lanza ProveedorNoDisponibleException si no responde.
    List<TasaOficial> consultarSerie(FuenteTasa fuente, RangoFechas rango);
}
