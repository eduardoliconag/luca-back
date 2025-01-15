package mx.com.ficachi.fch_luca_back.master.altadeempresas.service;

import mx.com.ficachi.fch_luca_back.master.altadeempresas.entities.Persona;
import mx.com.ficachi.fch_luca_back.master.altadeempresas.entities.TipoRegimen;
import mx.com.ficachi.fch_luca_back.master.altadeempresas.repositories.PersonaRepository;
import mx.com.ficachi.fch_luca_back.master.multitenant.models.entities.TenantContext;
import mx.com.ficachi.fch_luca_back.master.seleccionempresa.utilities.ComDatosGen;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

@Service
public class PersonaServiceImpl implements PersonaService{
    @Autowired
    PersonaRepository personaRepository;



    //Comprueba que el rfc sea valido y devuelve el mensaje correspondiente
    @Override
    public Object comprobarPersona( Persona persona, boolean isFisica) {
        Map<String, Object> body = new HashMap<>();
        body.put("rfc",2);
        int largo = isFisica ? 13 : 12;
        try {
            if(persona.getRfc() == null && (persona.getRfc().isEmpty())) {
                body.replace("rfc", 1);// el rfc es nulo
                return body;
            }
            if (persona.getRfc().trim().length() != largo || !ComDatosGen.comprobarRfc(persona.getRfc().toUpperCase())) {
                body.replace("rfc", 2);
                return body;
            }
            body.replace("rfc", 0);

            return body;//paso con éxito

        }catch ( Exception e ){
            return e.getMessage(); //error al enviar rfc
        }
    }
    //Guarda una persona obteniendo asi tambien el tipo de persona que se esta guardando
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


    //Obtiene el id de una persona a partir de su nombre comercial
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
        if(rfc.isEmpty()) {
            return 1;
        } //la cadena es nula

        else if(!ComDatosGen.comprobarRfc(rfc)) {
            return 2;
        }//la cadena coincide con el patron

        else if( personaRepository.existsPorRfc(rfc) > 0){
            return 3;//ya existe un RFC con este nombre
        }
        return 0;//la cadena paso correctamente
    }

}
