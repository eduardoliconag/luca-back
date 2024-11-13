package mx.com.ficachi.fch_luca_back.master.altadeempresas.service;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import mx.com.ficachi.fch_luca_back.master.altadeempresas.entities.CentroDeCosto;
import mx.com.ficachi.fch_luca_back.master.altadeempresas.entities.Persona;
import mx.com.ficachi.fch_luca_back.master.altadeempresas.entities.RegimenFiscal;
import mx.com.ficachi.fch_luca_back.master.altadeempresas.repositories.RegimenFiscalRepository;
import mx.com.ficachi.fch_luca_back.master.altadeempresas.repositories.TipoRegimenRepository;
import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

@Service
public class RegimenFiscalServiceImpl implements RegimenFiscalService {

    @Autowired
    RegimenFiscalRepository regimenFiscalRepository;
    @Autowired
    TipoRegimenRepository tipoRegimenRepository;

    @Override
    public void guardarRegimenFiscal(RegimenFiscal regimenFiscal, Persona persona) {
        regimenFiscal.setIdPersona(persona.getIdPersona());
        regimenFiscalRepository.save(regimenFiscal);
    }

    @Override
    public void guardarRegimenFiscal(RegimenFiscal regimenFiscal) {
        regimenFiscalRepository.save(regimenFiscal);
    }

    @Override
    public void guardarListaRegimenFiscal(List<RegimenFiscal> listaRegimenFiscal) {
        regimenFiscalRepository.saveAll(listaRegimenFiscal);
    }
    @Override
    public void guardarListaRegimenFiscal(String busqueda, Persona persona){
        try {
            ObjectMapper objectMapper = new ObjectMapper();
            JSONObject jsonObject = new JSONObject(busqueda);
            List<Long> idTipoRegimen = objectMapper.readValue(
                    jsonObject.getJSONArray("id_tipo_regimen").toString(),
                    new TypeReference<List<Long>>() {}
            );

            idTipoRegimen.forEach(id -> {
                RegimenFiscal regimenFiscal = new RegimenFiscal();
                regimenFiscal.setIdTipoRegimen(id);
                regimenFiscal.setIdPersona(persona.getIdPersona());
                regimenFiscalRepository.save(regimenFiscal);
            });
        }catch ( Exception e){
        }
    }

    @Override
    public void guardarJsonRegimenFiscal(List<RegimenFiscal> regimenFiscal , Persona persona){
        guardarListaRegimenFiscal(guardarIdPersonaLista(regimenFiscal,persona.getIdPersona()));
    }

    @Override
    public List<RegimenFiscal> guardarIdPersonaLista(List<RegimenFiscal> objetos, Long idPersona) {
        for (RegimenFiscal objeto : objetos) {
            objeto.setIdPersona(idPersona); // Establece el nombre para cada objeto
        }
        return objetos;
    }

    @Override
    public Optional<RegimenFiscal> buscarPorIdRegimenFiscal(Long idRegimenFiscal) {
        return regimenFiscalRepository.findByIdRegimenFiscal(idRegimenFiscal);
    }

    @Override
    public void borrarRegimen(RegimenFiscal regimeneFiscal) {
        regimenFiscalRepository.delete(regimeneFiscal);
    }

    @Override
    public void borrarListaRegimenFiscal(List<RegimenFiscal> listaRegimenFiscal) {
        regimenFiscalRepository.deleteAll(listaRegimenFiscal);
    }

    @Override
    public List<RegimenFiscal> obtenerPorIds(List<Long> listaRegimenesFiscales) {
        return regimenFiscalRepository.obtenerPorListaDeIds(listaRegimenesFiscales);
    }


}
