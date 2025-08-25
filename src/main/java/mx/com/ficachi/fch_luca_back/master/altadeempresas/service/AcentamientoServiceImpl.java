package mx.com.ficachi.fch_luca_back.master.altadeempresas.service;

import mx.com.ficachi.fch_luca_back.master.altadeempresas.repositories.AcentamientoRepository;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

@Service
public class AcentamientoServiceImpl implements AcentamientoService{

    private final AcentamientoRepository acentamientoRepo;

    public AcentamientoServiceImpl(AcentamientoRepository acentamientoRepo) {
        this.acentamientoRepo = acentamientoRepo;
    }

    /**
     * Extraemos todos los acentamientos que pertenezcan al estado dado, al municipio dado,
     *  a la ciudad dada y contengan la cadena de la variable nombre en su columna 'nombre_acentamiento'.
     * @param idEst Identificador del estado a consultar.
     * @param idMun Identificador del municipio a consultar.
     * @param idCiu Identificador de la ciudad a consultar.
     * @param nombre Cadena para filtrar lista.
     * @return Lista de acentamientos.
     */
    @Override
    public List<Map<String, Object>> obtenerListAcentamiento(Integer idEst, Integer idMun, Integer idCiu, String nombre,
                                                             int pagina) {
        Pageable pageable = PageRequest.of(pagina,15);
        if(idEst!= null && idEst == 0) idEst = null;
        if(idMun != null && idMun == 0) idMun = null;
        if(idCiu != null && idCiu == 0) idCiu = null;
        return acentamientoRepo.obtenerListaAcentamiento(idEst, idMun, idCiu, nombre, pageable).getContent();
    }
}
