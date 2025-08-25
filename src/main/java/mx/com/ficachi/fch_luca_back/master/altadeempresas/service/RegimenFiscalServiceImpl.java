package mx.com.ficachi.fch_luca_back.master.altadeempresas.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.JsonMappingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import mx.com.ficachi.fch_luca_back.master.altadeempresas.entities.Persona;
import mx.com.ficachi.fch_luca_back.master.altadeempresas.entities.RegimenFiscal;
import mx.com.ficachi.fch_luca_back.master.altadeempresas.repositories.RegimenFiscalRepository;
import mx.com.ficachi.fch_luca_back.master.multitenant.models.entities.TenantContext;
import org.json.JSONObject;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

import static mx.com.ficachi.fch_luca_back.master.seleccionempresa.utilities.Constantes.TIPOREGIMEN_ID;

@Service
public class RegimenFiscalServiceImpl implements RegimenFiscalService {

    private final RegimenFiscalRepository regimenFiscalRepository;

    public RegimenFiscalServiceImpl(RegimenFiscalRepository regimenFiscalRepository) {
        this.regimenFiscalRepository = regimenFiscalRepository;
    }

    //Hace la relacion de una persona y el regimen fiscal
    @Override
    public void guardarRegimenFiscal(RegimenFiscal regimenFiscal, Persona persona) {
        regimenFiscal.setIdPersona(persona.getIdPersona());
        TenantContext.regresarAGeneral();
        regimenFiscalRepository.save(regimenFiscal);
        TenantContext.regresarALastTenant();
    }

    //Guarda un regimen fiscal
    @Override
    public void guardarRegimenFiscal(RegimenFiscal regimenFiscal) {
        TenantContext.regresarAGeneral();
        regimenFiscalRepository.save(regimenFiscal);
        TenantContext.regresarALastTenant();
    }

    //Guarda una lista de regimenes fiscales
    @Override
    public void guardarListaRegimenFiscal(List<RegimenFiscal> listaRegimenFiscal) {
        TenantContext.regresarAGeneral();
        regimenFiscalRepository.saveAll(listaRegimenFiscal);
        TenantContext.regresarALastTenant();
    }
    //guarda regimen fiscal, obteniendo también una persona para poder hacer la relación correctamente
    @Override
    public void guardarListaRegimenFiscal(String busqueda, Persona persona){
        try {
            ObjectMapper objectMapper = new ObjectMapper();
            JSONObject jsonObject = new JSONObject(busqueda);
            List<Long> idTipoRegimen = objectMapper.readValue(
                    jsonObject.getJSONArray(TIPOREGIMEN_ID).toString(),
                    new TypeReference<>() {
                    }
            );

            idTipoRegimen.forEach(id -> {
                RegimenFiscal regimenFiscal = new RegimenFiscal();
                regimenFiscal.setIdTipoRegimen(id);
                regimenFiscal.setIdPersona(persona.getIdPersona());
                TenantContext.regresarAGeneral();
                regimenFiscalRepository.save(regimenFiscal);
                TenantContext.regresarALastTenant();
            });
        } catch (JsonProcessingException e) {
            throw new IllegalArgumentException(e);
        }
    }
    //Guarda una lista de regimen fiscales en formato json, obteniendo una persona para poder hacer la relación correctamente
    @Override
    public void guardarJsonRegimenFiscal(List<RegimenFiscal> regimenFiscal , Persona persona){
        guardarListaRegimenFiscal(guardarIdPersonaLista(regimenFiscal,persona.getIdPersona()));
    }

    //Asigna una lista de regimen a una persona
    @Override
    public List<RegimenFiscal> guardarIdPersonaLista(List<RegimenFiscal> objetos, Long idPersona) {
        for (RegimenFiscal objeto : objetos) {
            objeto.setIdPersona(idPersona); // Establece el nombre para cada objeto
        }
        return objetos;
    }

    //Busca un regimen fiscal por su id
    @Override
    public Optional<RegimenFiscal> buscarPorIdRegimenFiscal(Long idRegimenFiscal) {
        return regimenFiscalRepository.findPorIdRegimenFiscal(idRegimenFiscal);
    }

    //Borra una entidad de regimen fiscal
    @Override
    public void borrarRegimen(RegimenFiscal regimeneFiscal) {
        regimenFiscalRepository.delete(regimeneFiscal);
    }

    //Borra una lista de entidades de regimen fiscal
    @Override
    public void borrarListaRegimenFiscal(List<Long> listaIdsTipoRegimen, Long idPersona) {
        regimenFiscalRepository.eliminarListaDeRegimenes(listaIdsTipoRegimen, idPersona);
    }

    //Obtiene una lista de regimenes fiscales por id
    @Override
    public List<RegimenFiscal> obtenerPorIds(List<Long> listaRegimenesFiscales) {
        return regimenFiscalRepository.obtenerPorListaDeIds(listaRegimenesFiscales);
    }


}
