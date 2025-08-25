package mx.com.ficachi.fch_luca_back.master.altadeempresas.service;

import mx.com.ficachi.fch_luca_back.master.altadeempresas.repositories.MunicipioRepository;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

@Service
public class MunicipioServiceImpl implements MunicipioService{

    private final MunicipioRepository municipioRepo;

    public MunicipioServiceImpl(MunicipioRepository municipioRepo) {
        this.municipioRepo = municipioRepo;
    }

    /**
     * Extraemos todos los municipios que pertenezcan al estado dado y
     *  contengan la cadena de la variable nombre en su columna 'nombre_municipio'.
     * @param id Identificador del estado a consultar.
     * @param nombre Cadena para filtrar lista.
     * @return Lista de municipios.
     */
    @Override
    public List<Map<String, Object>> obtenerListMunicipio(Integer id, String nombre, int pagina) {
        Pageable pageable = PageRequest.of(pagina,15);
        if(id != null && id == 0) id = null;
        return municipioRepo.obtenerListaMunicipio(id, nombre, pageable).getContent();
    }
}
