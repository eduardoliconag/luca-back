package mx.com.ficachi.fch_luca_back.master.altadeempresas.service;

import com.fasterxml.jackson.databind.JsonNode;
import org.springframework.stereotype.Service;

@Service
public interface PersonaFisicaService {
    public int comprobarAltaPersonaFisica( Long idPersona, String nombre, String nombres, String primer_apellido, String segundo_apellido );
    public int darDeAltaFisicaNodo( Long idPersona, JsonNode personaFisica );
    public int darDeAltaPersonaFisica( Long idPersona, String request );
}
