package pe.edu.utp.divisas.pagos;

public record DatosInstruccion(String referencia, String beneficiario, String banco, String cuenta, String cci,
                               String concepto) {
}
