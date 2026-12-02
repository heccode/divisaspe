package pe.edu.utp.divisas.precios;

import java.math.BigDecimal;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pe.edu.utp.divisas.transversales.AuditoriaService;

@Service
public class PoliticaPreciosService implements ApplicationRunner {

    static final BigDecimal MARGEN_MAXIMO_PCT = BigDecimal.TEN;
    static final BigDecimal COMISION_MAXIMA_PCT = BigDecimal.valueOf(5);

    private final PoliticaPreciosRepository repository;
    private final PreciosProperties inicial;
    private final AuditoriaService auditoria;

    public PoliticaPreciosService(PoliticaPreciosRepository repository, PreciosProperties inicial,
                                  AuditoriaService auditoria) {
        this.repository = repository;
        this.inicial = inicial;
        this.auditoria = auditoria;
    }

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        if (repository.findFirstByOrderByIdAsc().isEmpty()) {
            ValoresPolitica valores = inicial.valores();
            validar(valores);
            repository.save(new PoliticaPrecios(valores, null));
        }
    }

    @Transactional(readOnly = true)
    public PoliticaPrecios vigente() {
        return repository.findFirstByOrderByIdAsc().orElseThrow(
                () -> new PoliticaPreciosInvalidaException("No hay una politica de precios configurada."));
    }

    @Transactional
    public PoliticaPrecios actualizar(ValoresPolitica valores, Long administradorId) {
        validar(valores);
        PoliticaPrecios politica = repository.findFirstByOrderByIdAsc().orElseGet(() -> new PoliticaPrecios(valores, administradorId));
        politica.aplicar(valores, administradorId);
        PoliticaPrecios guardada = repository.save(politica);
        auditoria.registrarEvento("POLITICA_PRECIOS_ACTUALIZADA", administradorId, valores.toString());
        return guardada;
    }

    static void validar(ValoresPolitica v) {
        topeMaximo("margenCompraPct", v.margenCompraPct(), MARGEN_MAXIMO_PCT);
        topeMaximo("margenVentaPct", v.margenVentaPct(), MARGEN_MAXIMO_PCT);
        topeMaximo("comisionPct", v.comisionPct(), COMISION_MAXIMA_PCT);
        rango("USD", v.limiteMinimoUsd(), v.limiteMaximoUsd(), v.comisionMinimaUsd());
        rango("PEN", v.limiteMinimoPen(), v.limiteMaximoPen(), v.comisionMinimaPen());
    }

    private static void topeMaximo(String campo, BigDecimal valor, BigDecimal maximo) {
        if (valor.signum() < 0 || valor.compareTo(maximo) > 0) {
            throw new PoliticaPreciosInvalidaException(campo + " debe estar entre 0 y " + maximo.toPlainString() + ".");
        }
    }

    // La comision minima debe quedar por debajo del monto minimo para que siempre quede un neto a convertir.
    private static void rango(String moneda, BigDecimal minimo, BigDecimal maximo, BigDecimal comisionMinima) {
        if (minimo.signum() <= 0 || maximo.compareTo(minimo) <= 0) {
            throw new PoliticaPreciosInvalidaException(
                    "El limite maximo en " + moneda + " debe ser mayor que el minimo, y el minimo mayor que cero.");
        }
        if (comisionMinima.compareTo(minimo) >= 0) {
            throw new PoliticaPreciosInvalidaException(
                    "La comision minima en " + moneda + " debe ser menor que el limite minimo de operacion.");
        }
    }
}
