package mx.com.ficachi.fch_luca_back.master.altadeempresas.service;

import mx.com.ficachi.fch_luca_back.master.altadeempresas.entities.TipoRegimen;
import mx.com.ficachi.fch_luca_back.master.altadeempresas.repositories.TipoRegimenRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

@Service
public class TipoRegimenServiceImpl implements TipoRegimenService{

    @Autowired
    private TipoRegimenRepository tipoRegimenRepository;

    @Override
    public List<Map<String, Object>> obtenerPorFisica(String busqueda) {
            return tipoRegimenRepository.buscarFisica(busqueda);
    }
    @Override
    public List<Map<String, Object>> obtenerPorMoral(String busqueda) {
        return tipoRegimenRepository.buscarMoral(busqueda);
    }

    @Override
    public TipoRegimen findByIdTipoRegimen(Long idTipoRegimen) {
        return tipoRegimenRepository.findByIdTipoRegimen(idTipoRegimen);
    }
}
