package pe.edu.utp.divisas.pagos;

// Contrato para confirmar con el banco o la pasarela que llego la transferencia de una orden.
public interface PasarelaTransferencias {

    ResultadoTransferencia confirmar(SolicitudTransferencia solicitud);
}
