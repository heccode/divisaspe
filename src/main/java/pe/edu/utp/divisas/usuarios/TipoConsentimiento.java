package pe.edu.utp.divisas.usuarios;

public enum TipoConsentimiento {
    TERMINOS_Y_CONDICIONES("Términos y condiciones", true),
    POLITICA_PRIVACIDAD("Política de privacidad y tratamiento de datos", true),
    COMUNICACIONES_COMERCIALES("Comunicaciones comerciales", false);

    private final String titulo;
    private final boolean obligatorio;

    TipoConsentimiento(String titulo, boolean obligatorio) {
        this.titulo = titulo;
        this.obligatorio = obligatorio;
    }

    public String titulo() {
        return titulo;
    }

    public boolean obligatorio() {
        return obligatorio;
    }
}
