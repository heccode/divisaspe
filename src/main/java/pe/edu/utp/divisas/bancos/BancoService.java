package pe.edu.utp.divisas.bancos;

import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class BancoService {

    private final BancoRepository bancos;

    public BancoService(BancoRepository bancos) {
        this.bancos = bancos;
    }

    @Transactional(readOnly = true)
    public List<BancoResponse> listarBancos() {
        return bancos.findAllByOrderByNombreAsc().stream().map(BancoService::aRespuesta).toList();
    }

    static BancoResponse aRespuesta(Banco b) {
        return new BancoResponse(b.getId(), b.getCodigo(), b.getNombre(), b.getPrefijoCci());
    }
}
