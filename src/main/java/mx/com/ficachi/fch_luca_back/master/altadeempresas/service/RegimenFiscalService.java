package mx.com.ficachi.fch_luca_back.master.altadeempresas.service;

import mx.com.ficachi.fch_luca_back.master.altadeempresas.entities.Persona;
import mx.com.ficachi.fch_luca_back.master.altadeempresas.entities.RegimenFiscal;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public interface RegimenFiscalService {
    void guardarRegimenFiscal(RegimenFiscal regimenFiscal, Persona persona);
    void guardarRegimenFiscal(RegimenFiscal regimenFiscal);
    void guardarListaRegimenFiscal(List<RegimenFiscal> listaRegimenFiscal);
    void guardarListaRegimenFiscal(String busqueda, Persona persona);
    void guardarJsonRegimenFiscal(List<RegimenFiscal> regimenFiscal , Persona persona);
    List<RegimenFiscal> guardarIdPersonaLista(List<RegimenFiscal> objetos, Long idPersona);
    Optional<RegimenFiscal> buscarPorIdRegimenFiscal(Long idRegimenFiscal);
    void borrarRegimen(RegimenFiscal regimeneFiscal);
    void borrarListaRegimenFiscal(List<Long> listaIdsTipoRegimen, Long idPersona);
    List<RegimenFiscal> obtenerPorIds(List<Long> listaRegimenesFiscales);
}
