package mx.com.ficachi.fch_luca_back.master.altadeempresas.service;

import mx.com.ficachi.fch_luca_back.master.altadeempresas.repositories.RegimenSocietarioRepository;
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

    /**
     * Metodo que verifica si existe un registro de un regimen societario por su ID
     * @param idRegimenSocietario el ID del regimen societario el cual se verificará su existencia
     * @return retorna true si existe el registro, false en caso contrario
     */
    @Override
    public boolean existeRegimenSocietario(Long idRegimenSocietario) {
        return regimenSocietarioRepository.existsPorIdRegimenSocietario(idRegimenSocietario) > 0;
    }

    /**
     * Metodo que verifica si existe un registro de un regimen societario por su clave
     * @param clave la clave del regimen societario el cual se verificará su existencia
     * @return retorna true si existe el registro, false en caso contrario
     */
    @Override
    public boolean existeRegimenClave(String clave) {
        return regimenSocietarioRepository.existsPorClave(clave) > 0;
    }

    /**
     * Metodo que permite buscar el regimen basándose en su clave
     * @param claveRegimen el filtro por el cual se buscará el regimen
     * @param pagina la página que el usuario verá
     * @return retorna una lista de regimenes que hagan match con la busqueda de la clave del regimen
     */
    @Override
    public List<Map<String, Object>> buscarRegimenPorClave(String claveRegimen, int pagina) {
        Pageable page = PageRequest.of(pagina,10);
        return regimenSocietarioRepository.obtenerRegimenSocietario(claveRegimen, page).getContent();
    }
}
