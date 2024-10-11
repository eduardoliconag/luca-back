package mx.com.ficachi.fch_luca_back.master.altadeempresas.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import mx.com.ficachi.fch_luca_back.master.altadeempresas.entities.Persona;
import mx.com.ficachi.fch_luca_back.master.altadeempresas.repositories.PersonaRepository;
import mx.com.ficachi.fch_luca_back.master.seleccionempresa.utilities.ComDatosGen;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class PersonaServiceImpl implements PersonaService{
    @Autowired
    PersonaRepository personaRepository;

    @Override
    public int darDeAltaPersona( String tipo, String rfc, String nombreComercial, Integer estatus ) {
        try {
            if (ComDatosGen.comprobarRfc(rfc)) {
                Persona persona = new Persona();
                persona.setRfc(rfc);
                if (nombreComercial != null) {
                    persona.setNombreComercial(nombreComercial);
                    if( estatus == 1 || estatus == 0) {
                        persona.setEstatus(estatus);
                        if( tipo.equals("moral") || tipo.equals("fisica")) {
                            persona.setTipo( tipo );
                            personaRepository.save(persona);
                            return 0;//paso con éxito
                        }return 4;//moral esta en minusculas
                    }return 3;// error con el estatus
                }return 2; //El nombre comercial es nulo
            }return 1; //el rfc no cumple con el patron
        }catch ( Exception e ){
            return 5; //error al enviar rfc
        }
    }

    @Override
    public int darDeAltaPersonaNodo( String tipo, JsonNode persona ) {
        return darDeAltaPersona( tipo,
                persona.get( "rfc" ).asText(),
                persona.get( "nombre-comercial" ).asText(),
                persona.get( "estatus" ).asInt());
    }

    @Override
    public int darDeAltaPersona( String tipo, String request ) {
        try {
            ObjectMapper objectMapper = new ObjectMapper();
            JsonNode jsonNode = objectMapper.readTree( request );
            JsonNode persona = jsonNode.get( "persona" );
            if( permitirUnNombreComercial( persona.get( "nombre-comercial" ).asText() ) == 0 ){
                return darDeAltaPersonaNodo( tipo, persona );
            }return -2;
        }catch ( Exception e ){
            return -1;
        }
    }

    @Override
    public Long obtenerIdPersona(String nombreComercial){
        return personaRepository.findByNombreComercial( nombreComercial ).getIdPersona();
    }
    @Override
    public int permitirUnNombreComercial( String nombreComercial ){
        return (personaRepository.countByNombreComercial( nombreComercial ) > 0 )? -1 : 0;
    }

}
