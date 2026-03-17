package mx.com.ficachi.fch_luca_back.master.altadeempresas.service;

import mx.com.ficachi.fch_luca_back.master.altadeempresas.entities.Persona;
import mx.com.ficachi.fch_luca_back.master.altadeempresas.entities.TipoRegimen;
import mx.com.ficachi.fch_luca_back.master.altadeempresas.repositories.PersonaRepository;
import mx.com.ficachi.fch_luca_back.master.multitenant.models.entities.TenantContext;
import mx.com.ficachi.fch_luca_back.master.seleccionempresa.utilities.ComDatosGen;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.logging.Level;
import java.util.logging.Logger;

import static mx.com.ficachi.fch_luca_back.master.seleccionempresa.utilities.Constantes.*;

@Service
public class PersonaServiceImpl implements PersonaService{

    private final PersonaRepository personaRepository;
    Logger logger = Logger.getLogger(PersonaServiceImpl.class.getName());

    public PersonaServiceImpl(PersonaRepository personaRepository) {
        this.personaRepository = personaRepository;
    }


    //Comprueba que el rfc sea válido y devuelve el mensaje correspondiente
    @Override
    public Object comprobarPersona(Persona persona, boolean isFisica) {
        Map<String, Object> body = new HashMap<>();

        int largo = isFisica ? 13 : 12;
        try {
            if(persona.getRfc() == null || persona.getRfc().isEmpty()) {
                body.put(PERSONA_RFC, CODIGO_VACIO);
                return body;
            }
            if (persona.getRfc().trim().length() != largo || !ComDatosGen.comprobarRfc(persona.getRfc().toUpperCase())) {
                body.put(PERSONA_RFC, CODIGO_SNFORMATO);
                return body;
            }
            if( personaRepository.existsPorRfc(persona.getRfc().trim()) > 0) return CODIGO_EXISTENTE;

            body.put(PERSONA_RFC, CODIGO_EXITO);

            return body;
        }catch ( Exception e ){
            logger.log(Level.SEVERE, e.getMessage(), e);
            body.put(PERSONA_RFC, CODIGO_VACIO);
            return body;
        }
    }
    //Guarda una persona obteniendo asi también el tipo de persona que se está guardando
    @Override
    public void guardarPersona(Persona persona, String tipo){
        persona.setTipo(tipo);
        persona.setRfc(persona.getRfc().toUpperCase());
        TenantContext.regresarAGeneral();
        personaRepository.save(persona);
        TenantContext.regresarALastTenant();

    }

    //Guarda una persona
    @Override
    public void guardarPersona(Persona persona) {
        TenantContext.regresarAGeneral();
        personaRepository.save(persona);
        TenantContext.regresarALastTenant();
    }

    //Se encarga de hacer una relación entre una persona y un tipo regimen
    @Override
    public void asignarTipoRegimen(Persona persona, TipoRegimen tipoRegimen) {
        personaRepository.asignariTipoRegimen(tipoRegimen.getIdTipoRegimen(), persona.getIdPersona());

    }

    //Busca una persona por su id
    @Override
    public Optional<Persona> buscarPorId(Long idPersona) {
        return Optional.ofNullable(personaRepository.findPorIdPersona(idPersona));
    }


    //Obtiene el ID de una persona a partir de su nombre comercial
    @Override
    public Long obtenerIdPersona(String nombreComercial){
        return personaRepository.findPorNombreComercial( nombreComercial ).getIdPersona();
    }

    /**
     * Permite comprobar un RFC
     * @param rfc recibe el RFC al comprobar
     * @return devuelve un 0 cuando el RFC es correcto, recibe 1 cuando la cadena es nula y recibe 2 no cumple
     * con el patron, 3 el rfc ya existe
     */
    @Override
    public int comprobarRfc (String rfc ) {

        if(rfc.isEmpty()) return CODIGO_VACIO;
        if(!ComDatosGen.comprobarRfc(rfc)) return CODIGO_SNFORMATO;
        if( personaRepository.existsPorRfc(rfc) > 0) return CODIGO_EXISTENTE;

        return CODIGO_EXITO;
    }
}