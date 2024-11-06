package mx.com.ficachi.fch_luca_back.master.altadeempresas.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import mx.com.ficachi.fch_luca_back.master.altadeempresas.entities.Persona;
import mx.com.ficachi.fch_luca_back.master.altadeempresas.entities.TipoRegimen;
import mx.com.ficachi.fch_luca_back.master.altadeempresas.repositories.PersonaRepository;
import mx.com.ficachi.fch_luca_back.master.seleccionempresa.utilities.ComDatosGen;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

@Service
public class PersonaServiceImpl implements PersonaService{
    @Autowired
    PersonaRepository personaRepository;



    @Override
    public Object comprobarPersona( Persona persona ) {
        try {
            if(persona.getRfc() != null && !(persona.getRfc().isEmpty())) {
                if (ComDatosGen.comprobarRfc(persona.getRfc().toUpperCase())) {
                    if (personaRepository.rfcExistente(persona.getRfc()) < 1) { // comprueba si existe en la tabla persona y empresa
                        return "Correcto";//paso con éxito
                    }return "Dato existente";//el rfc ya existe
                }return "Campo requerido no capturado, y/o no se cumple con el formato correcto"; //el rfc no cumple con el patron
            }return "Campo requerido no capturado, y/o no se cumple con el formato correcto";// el rfc es nulo
        }catch ( Exception e ){
            return e.getMessage(); //error al enviar rfc
        }
    }
    @Override
    public void guardarPersona(Persona persona, String tipo){
        persona.setTipo(tipo);
        persona.setRfc(persona.getRfc().toUpperCase());
        personaRepository.save(persona);
    }

    @Override
    public void guardarPersona(Persona persona) {
        personaRepository.save(persona);
    }

    @Override
    public void asignarTipoRegimen(Persona persona, TipoRegimen tipoRegimen) {
        personaRepository.asignariTipoRegimen(tipoRegimen.getIdTipoRegimen(), persona.getIdPersona());

    }

    @Override
    public Optional<Persona> buscarPorId(Long idPersona) {
        return Optional.ofNullable(personaRepository.findByIdPersona(idPersona));
    }

    @Override
    public Long obtenerIdPersona(String nombreComercial){
        return personaRepository.findByNombreComercial( nombreComercial ).getIdPersona();
    }

    /**
     * Permite comprobar un RFC
     * @param rfc recibe el RFC al comprobar
     * @return devuelve un 0 cuando el RFC es correcto, recibe 1 cuando la cadena es nula y recibe 2 no cumple
     * con el patro
     */
    @Override
    public int comprobarRfc (String rfc ) {
        if(!rfc.isEmpty()) {
            if (ComDatosGen.comprobarRfc(rfc)) {
                return 0;//la cadena paso correctamente
            }return 2;//la cadena coincide con el patron
        }return 1; //la cadena es nula
    }

}
