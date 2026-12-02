package pe.edu.utp.divisas.liquidacion;

// Contrato para entregar al cliente el importe de una orden pagada. Hoy lo cubre un adaptador simulado.
public interface ServicioDesembolsos {

    ResultadoDesembolso desembolsar(SolicitudDesembolso solicitud);
}
