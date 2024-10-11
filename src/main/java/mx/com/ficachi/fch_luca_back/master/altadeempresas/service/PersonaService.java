package mx.com.ficachi.fch_luca_back.master.altadeempresas.service;

import com.fasterxml.jackson.databind.JsonNode;
import org.springframework.stereotype.Service;

@Service
public interface PersonaService {
    public int darDeAltaPersona ( String tipo, String rfc,  String nombreComercial, Integer estatus );
    public int darDeAltaPersonaNodo ( String tipo, JsonNode jsonNode );
    public int darDeAltaPersona( String tipo, String request );
    public Long obtenerIdPersona ( String nombreComercial );
    public int permitirUnNombreComercial( String nombreComercial );
}
