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

@Service
public class PersonaServiceImpl implements PersonaService{
    @Autowired
    PersonaRepository personaRepository;



    @Override
    public int comprobarPersona( Persona persona ) {
        try {
            if (ComDatosGen.comprobarRfc(persona.getRfc())) {
                    return 0;//paso con éxito
            }return 1; //el rfc no cumple con el patron
        }catch ( Exception e ){
            return 5; //error al enviar rfc
        }
    }
    @Override
    public void guardarPersona(Persona persona){
        personaRepository.save(persona);
    }

    @Override
    public void asignarTipoRegimen(Persona persona, TipoRegimen tipoRegimen) {
        personaRepository.asignariTipoRegimen(tipoRegimen.getIdTipoRegimen(), persona.getIdPersona());

    }

    @Override
    public Long obtenerIdPersona(String nombreComercial){
        return personaRepository.findByNombreComercial( nombreComercial ).getIdPersona();
    }

    /**
     * Permite comprobar un RFC
     * @param rfc recibe el RFC al comprobar
     * @return devuelve un 0 cuando el RFC cumple con el patron
     */
    @Override
    public int comprobarRfc (String rfc ) {
        return (ComDatosGen.comprobarRfc(rfc))? 0:1;
    }

}
