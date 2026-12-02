package pe.edu.utp.divisas.mercado;

public record TasaVigente(FuenteTasa fuente, TasaOficial tasa, Origen origen, long antiguedadDias,
                          boolean desactualizada, String aviso) {

    public enum Origen {
        PROVEEDOR,
        ALMACENADA,
        NO_DISPONIBLE
    }

    public boolean disponible() {
        return tasa != null;
    }
}
