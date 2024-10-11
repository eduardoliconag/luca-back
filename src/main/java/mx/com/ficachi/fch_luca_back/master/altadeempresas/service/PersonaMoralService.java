package mx.com.ficachi.fch_luca_back.master.altadeempresas.service;

import com.fasterxml.jackson.databind.JsonNode;
import org.springframework.stereotype.Service;

@Service
public interface PersonaMoralService {
    public int comprobarAltaPersonaMoral( Long idPersona, int idRegimenSocietario, String razonSocial );
    public int darDeAltaMoralNodo ( Long idPersona, JsonNode jsonNode );
    public int darDeAltaPersonaMoral ( Long idPersona, String request );
}
