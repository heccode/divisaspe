package pe.edu.utp.divisas.cotizaciones;

import pe.edu.utp.divisas.mercado.TipoCambio;

// Tasa oficial con la que se calcula una oferta o cotizacion, junto con su procedencia y frescura.
public record ReferenciaCambiaria(TipoCambio oficial, String origenDato, boolean desactualizada, String aviso) {
}
