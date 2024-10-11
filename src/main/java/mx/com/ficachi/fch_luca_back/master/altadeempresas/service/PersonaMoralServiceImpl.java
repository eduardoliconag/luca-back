package mx.com.ficachi.fch_luca_back.master.altadeempresas.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import mx.com.ficachi.fch_luca_back.master.altadeempresas.entities.PersonaMoral;
import mx.com.ficachi.fch_luca_back.master.altadeempresas.repositories.PersonaMoralRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;

@Service
public class PersonaMoralServiceImpl implements PersonaMoralService {

    @Autowired
    PersonaMoralRepository personaMoralRepository;

    @Override
    public int comprobarAltaPersonaMoral(Long idPersona, int idRegimenSocietario, String razonSocial ) {
        if( razonSocial != null ) {
            if(idRegimenSocietario > 0) {
                if( idPersona != null ) {
                    PersonaMoral personaMoral = new PersonaMoral( idPersona, idRegimenSocietario, razonSocial );
                    personaMoralRepository.save( personaMoral );
                    return 0; //Se guardo exitosament
                }return 8;//La razonSocial es nula
            }return 7; // Regimen menor que 0
        }return 6; //La razon Social se encuentra vacia
    }

    @Override
    public int darDeAltaMoralNodo(Long idPersona, JsonNode personaMoral) {
        return comprobarAltaPersonaMoral(idPersona,
                personaMoral.get( "regimen-societario" ).asInt(),
                personaMoral.get( "razon-social" ).asText());

    }

    @Override
    public int darDeAltaPersonaMoral(Long idPersona, String request) {
        try{
            ObjectMapper objectMapper=new ObjectMapper();
            JsonNode jsonNode = objectMapper.readTree(request);
            JsonNode personaMoral = jsonNode.get("moral");
            return darDeAltaMoralNodo(idPersona, personaMoral);

        }catch ( Exception e ){
            return -1;
        }
    }
}
