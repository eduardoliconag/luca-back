package mx.com.ficachi.fch_luca_back.master.altadeempresas.service;

import mx.com.ficachi.fch_luca_back.master.altadeempresas.entities.RegimenFiscal;
import mx.com.ficachi.fch_luca_back.master.altadeempresas.entities.TipoRegimen;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

@Service
public interface TipoRegimenService {
    public List<Map<String, Object>> obtenerPorFisica(String busqueda, int numeroDePagina);
    public List<Map<String, Object>> obtenerPorMoral(String busqueda, int numeroDePagina);
    public TipoRegimen findByIdTipoRegimen(Long idTipoRegimen);
    Object existeTipoRegimen(RegimenFiscal regimenFiscal);

}
