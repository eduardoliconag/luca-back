package mx.com.ficachi.fch_luca_back.master.altadeempresas.service;

import mx.com.ficachi.fch_luca_back.master.altadeempresas.entities.RegimenFiscal;
import mx.com.ficachi.fch_luca_back.master.altadeempresas.entities.TipoRegimen;
import mx.com.ficachi.fch_luca_back.master.altadeempresas.repositories.TipoRegimenRepository;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

@Service
public class TipoRegimenServiceImpl implements TipoRegimenService{

    private final TipoRegimenRepository tipoRegimenRepository;

    public TipoRegimenServiceImpl(TipoRegimenRepository tipoRegimenRepository) {
        this.tipoRegimenRepository = tipoRegimenRepository;
    }

    @Override
    public List<Map<String, Object>> obtenerPorFisica(String busqueda, int numeroDePagina) {
        Pageable pageable = PageRequest.of(numeroDePagina,20);
            return tipoRegimenRepository.buscarFisica(busqueda, pageable).getContent();
    }
    @Override
    public List<Map<String, Object>> obtenerPorMoral(String busqueda, int numeroDePagina) {
        Pageable pageable = PageRequest.of(numeroDePagina,20);
        return tipoRegimenRepository.buscarMoral(busqueda, pageable).getContent();
    }

    @Override
    public TipoRegimen findByIdTipoRegimen(Long idTipoRegimen) {
        return tipoRegimenRepository.findPorIdTipoRegimen(idTipoRegimen);
    }

    @Override
    public Object existeTipoRegimen(RegimenFiscal regimenFiscal) {
        if(regimenFiscal != null) {
            Long idTipoRegimen = regimenFiscal.getIdTipoRegimen();
                if (tipoRegimenRepository.existeTipoRegimen(idTipoRegimen) > 0) {
                    return "Correcto";
                }return 2; // el tipo de regimen no existe
        }return "Campo requerido no capturado, y/o no se cumple con el formato correcto";//Tipo regimen es nulo
    }

    public Integer obtenerIdTipoRegimen(String regimenFiscal) {
        return tipoRegimenRepository.obtenerIdTipoRegimen(Integer.parseInt(regimenFiscal));
    }


}
