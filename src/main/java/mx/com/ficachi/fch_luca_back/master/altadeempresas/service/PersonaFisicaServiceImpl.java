package mx.com.ficachi.fch_luca_back.master.altadeempresas.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import mx.com.ficachi.fch_luca_back.master.altadeempresas.entities.PersonaFisica;
import mx.com.ficachi.fch_luca_back.master.altadeempresas.repositories.PersonaFisicaRepository;
import mx.com.ficachi.fch_luca_back.master.seleccionempresa.utilities.ComDatosGen;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class PersonaFisicaServiceImpl implements PersonaFisicaService{

    @Autowired
    PersonaFisicaRepository personaFisicaRepository;

    @Override
    public int comprobarAltaPersonaFisica( Long idPersona, String nombre,
                                           String nombres, String primer_apellido, String segundo_apellido ) {
        if( nombre != null ){
            if( ComDatosGen.comprobarCadenase( nombres ) ) {
                if ( primer_apellido != null ) {
                    if(ComDatosGen.comprobarCadenase( segundo_apellido )) {
                        if ( idPersona != null ) {
                            PersonaFisica personaFisica = new PersonaFisica( idPersona, nombre, nombres, primer_apellido, segundo_apellido );
                            personaFisicaRepository.save( personaFisica );
                            return 0; //Se guardo exitosament
                        }return 11;//La razonSocial es nula
                    }return 10;//El segundo apellido no es una cadena valida
                }return 9;//primer apellido esta vacio
            }return 7; //Nombres no es una cadena valida
        }return 6; //El nombre es nulo
    }

    @Override
    public int darDeAltaFisicaNodo( Long idPersona, JsonNode personaFisica ) {
        return comprobarAltaPersonaFisica( idPersona,
                personaFisica.get( "nombre" ).asText(),
                personaFisica.get( "nombres" ).asText(),
                personaFisica.get( "primer-apellido" ).asText(),
                personaFisica.get( "segundo-apellido" ).asText() );
    }

    @Override
    public int darDeAltaPersonaFisica(Long idPersona, String request) {
        try{
            ObjectMapper objectMapper = new ObjectMapper();
            JsonNode jsonNode = objectMapper.readTree( request );
            JsonNode personaFisica = jsonNode.get( "fisica" );
            return darDeAltaFisicaNodo( idPersona, personaFisica );
        }catch ( Exception e ){
            return -1;
        }
    }
}
