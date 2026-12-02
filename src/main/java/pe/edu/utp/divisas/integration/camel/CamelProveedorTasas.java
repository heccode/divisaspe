package pe.edu.utp.divisas.integration.camel;

import java.util.List;
import org.apache.camel.CamelExecutionException;
import org.apache.camel.ProducerTemplate;
import org.springframework.stereotype.Component;
import pe.edu.utp.divisas.mercado.FuenteTasa;
import pe.edu.utp.divisas.mercado.ProveedorTasasExternas;
import pe.edu.utp.divisas.mercado.RangoFechas;
import pe.edu.utp.divisas.mercado.TasaOficial;

@Component
public class CamelProveedorTasas implements ProveedorTasasExternas {

    private final ProducerTemplate producerTemplate;

    public CamelProveedorTasas(ProducerTemplate producerTemplate) {
        this.producerTemplate = producerTemplate;
    }

    @Override
    @SuppressWarnings("unchecked")
    public List<TasaOficial> consultarSerie(FuenteTasa fuente, RangoFechas rango) {
        try {
            return producerTemplate.requestBodyAndHeader(TasasExternasRoute.ENDPOINT, rango,
                    TasasExternasRoute.CABECERA_FUENTE, fuente.name(), List.class);
        } catch (CamelExecutionException e) {
            if (e.getCause() instanceof RuntimeException causa) {
                throw causa;
            }
            throw e;
        }
    }
}
