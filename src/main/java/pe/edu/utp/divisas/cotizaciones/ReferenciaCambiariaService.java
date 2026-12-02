package pe.edu.utp.divisas.cotizaciones;

import org.springframework.stereotype.Service;
import pe.edu.utp.divisas.integration.bcrp.BcrpUnavailableException;
import pe.edu.utp.divisas.mercado.FuenteTasa;
import pe.edu.utp.divisas.mercado.TasaOficialService;
import pe.edu.utp.divisas.mercado.TasaVigente;
import pe.edu.utp.divisas.mercado.TipoCambio;

// Fuente cambiaria de las ofertas y cotizaciones: la tasa vigente de BCRPData (o su respaldo almacenado).
@Service
public class ReferenciaCambiariaService {

    private final TasaOficialService tasaOficialService;

    public ReferenciaCambiariaService(TasaOficialService tasaOficialService) {
        this.tasaOficialService = tasaOficialService;
    }

    public ReferenciaCambiaria obtener() {
        TasaVigente vigente = tasaOficialService.vigente(FuenteTasa.BCRP);
        if (!vigente.disponible()) {
            throw new BcrpUnavailableException(vigente.aviso());
        }
        TipoCambio oficial = new TipoCambio(vigente.tasa().fecha(), vigente.tasa().compra(), vigente.tasa().venta(),
                FuenteTasa.BCRP.codigo());
        return new ReferenciaCambiaria(oficial, vigente.origen().name(), vigente.desactualizada(), vigente.aviso());
    }
}
