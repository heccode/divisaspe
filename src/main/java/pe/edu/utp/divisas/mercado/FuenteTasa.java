package pe.edu.utp.divisas.mercado;

import java.util.Arrays;

public enum FuenteTasa {
    BCRP("BCRPData", "Banco Central de Reserva del Peru - TC Sistema bancario SBS (S/ por US$)",
            Frecuencia.DIARIA, true),
    TESORO_EEUU("US_TREASURY", "Departamento del Tesoro de EE. UU. - Treasury Reporting Rates of Exchange (Peru-Sol)",
            Frecuencia.TRIMESTRAL, false);

    public enum Frecuencia {
        DIARIA,
        TRIMESTRAL
    }

    private final String codigo;
    private final String nombre;
    private final Frecuencia frecuencia;
    private final boolean compraVenta;

    FuenteTasa(String codigo, String nombre, Frecuencia frecuencia, boolean compraVenta) {
        this.codigo = codigo;
        this.nombre = nombre;
        this.frecuencia = frecuencia;
        this.compraVenta = compraVenta;
    }

    public String codigo() {
        return codigo;
    }

    public String nombre() {
        return nombre;
    }

    public Frecuencia frecuencia() {
        return frecuencia;
    }

    public boolean publicaCompraVenta() {
        return compraVenta;
    }

    public static FuenteTasa desdeTexto(String texto) {
        if (texto == null || texto.isBlank()) {
            return BCRP;
        }
        String buscado = texto.trim();
        return Arrays.stream(values())
                .filter(f -> f.name().equalsIgnoreCase(buscado) || f.codigo.equalsIgnoreCase(buscado))
                .findFirst()
                .orElseThrow(() -> new FuenteDesconocidaException(
                        "Fuente desconocida: " + buscado + ". Valores permitidos: BCRPData, US_TREASURY."));
    }
}
