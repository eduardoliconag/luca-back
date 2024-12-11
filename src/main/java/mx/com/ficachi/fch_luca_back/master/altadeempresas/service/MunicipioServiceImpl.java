package mx.com.ficachi.fch_luca_back.master.altadeempresas.service;

import mx.com.ficachi.fch_luca_back.master.altadeempresas.repositories.MunicipioRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

@Service
public class MunicipioServiceImpl implements MunicipioService{

    @Autowired
    MunicipioRepository municipioRepo;

    /**
     * Extraemos todos los municipios que pertenezcan al estado dado y
     *  contengan la cadena de la variable nombre en su columna 'nombre_municipio'.
     * @param id - Identificador del estado a consultar.
     * @param nombre - Cadena para filtrar lista.
     * @return Lista de municipios.
     */
    @Override
    public List<Map<String, Object>> obtenerListMunicipio(Long id, String nombre, int pagina) {
        Pageable pageable = PageRequest.of(pagina,10);
        return municipioRepo.obtenerListaMunicipio(id, nombre, pageable).getContent();
    }
}
