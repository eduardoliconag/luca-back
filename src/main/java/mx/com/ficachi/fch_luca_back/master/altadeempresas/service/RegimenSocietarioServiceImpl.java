package mx.com.ficachi.fch_luca_back.master.altadeempresas.service;

import mx.com.ficachi.fch_luca_back.master.altadeempresas.repositories.RegimenSocietarioRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

@Service
public class RegimenSocietarioServiceImpl implements RegimenSocietarioService{

    private final RegimenSocietarioRepository regimenSocietarioRepository;

    public RegimenSocietarioServiceImpl(RegimenSocietarioRepository regimenSocietarioRepository) {
        this.regimenSocietarioRepository = regimenSocietarioRepository;
    }

    @Override
    public boolean existeRegimenSocietario(Long idRegimenSocietario) {
        return regimenSocietarioRepository.existsPorIdRegimenSocietario(idRegimenSocietario) > 0;
    }

    @Override
    public boolean existeRegimenClave(String clave) {
        return regimenSocietarioRepository.existsPorClave(clave) > 0;
    }

    @Override
    public List<Map<String, Object>> buscarRegimenPorClave(String claveRegimen, int pagina) {
        Pageable page = PageRequest.of(pagina,10);
        return regimenSocietarioRepository.obtenerRegimenSocietario(claveRegimen, page).getContent();
    }
}
