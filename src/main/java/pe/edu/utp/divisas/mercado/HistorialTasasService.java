package pe.edu.utp.divisas.mercado;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class HistorialTasasService {

    private final TasaHistoricaRepository repository;

    public HistorialTasasService(TasaHistoricaRepository repository) {
        this.repository = repository;
    }

    // Inserta las tasas nuevas y corrige las que ya existian para esa fuente y fecha. Devuelve cuantas cambiaron.
    @Transactional
    public int guardar(List<TasaOficial> tasas) {
        if (tasas.isEmpty()) {
            return 0;
        }
        FuenteTasa fuente = tasas.get(0).fuente();
        LocalDate desde = tasas.stream().map(TasaOficial::fecha).min(LocalDate::compareTo).orElseThrow();
        LocalDate hasta = tasas.stream().map(TasaOficial::fecha).max(LocalDate::compareTo).orElseThrow();
        Map<LocalDate, TasaHistorica> existentes = new HashMap<>();
        repository.findByFuenteAndFechaBetweenOrderByFechaAsc(fuente, desde, hasta)
                .forEach(t -> existentes.put(t.getFecha(), t));
        int cambios = 0;
        for (TasaOficial tasa : tasas) {
            TasaHistorica actual = existentes.get(tasa.fecha());
            if (actual == null) {
                existentes.put(tasa.fecha(), repository.save(new TasaHistorica(tasa)));
                cambios++;
            } else if (actual.actualizar(tasa)) {
                cambios++;
            }
        }
        return cambios;
    }

    @Transactional(readOnly = true)
    public List<TasaOficial> consultar(FuenteTasa fuente, RangoFechas rango) {
        return repository.findByFuenteAndFechaBetweenOrderByFechaAsc(fuente, rango.desde(), rango.hasta()).stream()
                .map(TasaHistorica::aTasaOficial)
                .toList();
    }

    @Transactional(readOnly = true)
    public Optional<TasaOficial> ultima(FuenteTasa fuente) {
        return repository.findFirstByFuenteOrderByFechaDesc(fuente).map(TasaHistorica::aTasaOficial);
    }

    @Transactional(readOnly = true)
    public Optional<TasaOficial> ultimaHasta(FuenteTasa fuente, LocalDate fecha) {
        return repository.findFirstByFuenteAndFechaLessThanEqualOrderByFechaDesc(fuente, fecha)
                .map(TasaHistorica::aTasaOficial);
    }
}
