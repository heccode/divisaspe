package pe.edu.utp.divisas.mercado;

import java.time.Clock;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import org.springframework.stereotype.Service;

@Service
public class FrescuraTasasService {

    private final MercadoProperties propiedades;
    private final Clock reloj;

    public FrescuraTasasService(MercadoProperties propiedades, Clock reloj) {
        this.propiedades = propiedades;
        this.reloj = reloj;
    }

    public LocalDate hoy() {
        return LocalDate.now(reloj);
    }

    public long antiguedadDias(LocalDate fechaReferencia) {
        return Math.max(0, ChronoUnit.DAYS.between(fechaReferencia, hoy()));
    }

    public int umbralDias(FuenteTasa fuente) {
        return fuente == FuenteTasa.BCRP ? propiedades.frescura().bcrpDias() : propiedades.frescura().tesoroDias();
    }

    public boolean desactualizada(FuenteTasa fuente, LocalDate fechaReferencia) {
        return antiguedadDias(fechaReferencia) > umbralDias(fuente);
    }

    public boolean sirveComoRespaldo(FuenteTasa fuente, LocalDate fechaReferencia) {
        int maximo = fuente == FuenteTasa.BCRP ? propiedades.respaldo().bcrpDias() : propiedades.respaldo().tesoroDias();
        return antiguedadDias(fechaReferencia) <= maximo;
    }
}
