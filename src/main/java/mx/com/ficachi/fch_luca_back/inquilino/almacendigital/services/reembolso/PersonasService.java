package mx.com.ficachi.fch_luca_back.inquilino.almacendigital.services.reembolso;

import mx.com.ficachi.fch_luca_back.inquilino.almacendigital.entities.dtos.PersonaDTO;
import mx.com.ficachi.fch_luca_back.master.seleccionempresa.utilities.RespuestaAPI;

public interface PersonasService {

    RespuestaAPI<PersonaDTO.PersonaReturn> altaPersona(PersonaDTO nuevaPersona);
}
