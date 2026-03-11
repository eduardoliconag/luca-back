package mx.com.ficachi.fch_luca_back.inquilino.almacendigital.services.reembolso;

import mx.com.ficachi.fch_luca_back.commons.dto.Paginacion;
import mx.com.ficachi.fch_luca_back.inquilino.almacendigital.entities.dtos.PersonaDTO;
import mx.com.ficachi.fch_luca_back.master.seleccionempresa.utilities.RespuestaAPI;

public interface PersonasService {

    Paginacion<PersonaDTO.PersonaReturn> obtenerEmisores(String nombre, String rfc, int page);

    RespuestaAPI<PersonaDTO.PersonaReturn> altaPersona(PersonaDTO nuevaPersona);
}
