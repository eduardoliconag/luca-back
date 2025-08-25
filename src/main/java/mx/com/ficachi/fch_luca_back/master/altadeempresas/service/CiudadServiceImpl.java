package mx.com.ficachi.fch_luca_back.master.altadeempresas.service;

import mx.com.ficachi.fch_luca_back.master.altadeempresas.repositories.CiudadRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

@Service
public class CiudadServiceImpl implements CiudadService{


    private final CiudadRepository ciudadRepo;

    public CiudadServiceImpl(CiudadRepository ciudadRepo) {
        this.ciudadRepo = ciudadRepo;
    }

    /**
     * Extraemos todas las ciudades que pertenezcan al estado dado, junto al municipio
     *  seleccionado y que contenga la cadena de la variable nombre a su columna 'nombre_ciudad'.
     * @param idEst Identificador del estado a consultar.
     * @param idMun Identificador del municipio a consultar.
     * @param nombre Cadena para filtrar lista.
     * @param pagina Lista de ciudades.
     */
    @Override
    public List<Map<String, Object>> obtenerListCiudad(Integer idEst, Integer idMun, String nombre, int pagina) {
        Pageable pageable = PageRequest.of(pagina,15);
        if(idEst!= null && idEst == 0) idEst = null;
        if(idMun != null && idMun == 0) idMun = null;
        return ciudadRepo.obtenerListaCiudad(idEst, idMun, nombre, pageable).getContent();
    }
}
