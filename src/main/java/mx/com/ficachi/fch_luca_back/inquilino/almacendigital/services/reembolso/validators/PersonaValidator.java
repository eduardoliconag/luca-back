package mx.com.ficachi.fch_luca_back.inquilino.almacendigital.services.reembolso.validators;

import mx.com.ficachi.fch_luca_back.inquilino.almacendigital.entities.dtos.PersonaDTO;
import mx.com.ficachi.fch_luca_back.inquilino.almacendigital.repositories.reembolso.PersonasRepository;
import mx.com.ficachi.fch_luca_back.master.seleccionempresa.utilities.ComDatosGen;
import mx.com.ficachi.fch_luca_back.master.seleccionempresa.utilities.RespuestaAPI;
import org.springframework.stereotype.Component;
import org.springframework.stereotype.Service;

import static mx.com.ficachi.fch_luca_back.master.seleccionempresa.utilities.Constantes.*;
import static mx.com.ficachi.fch_luca_back.master.seleccionempresa.utilities.Constantes.CODIGO_EXISTENTE;
import static mx.com.ficachi.fch_luca_back.master.seleccionempresa.utilities.Constantes.CODIGO_EXITO;
import static mx.com.ficachi.fch_luca_back.master.seleccionempresa.utilities.Constantes.CODIGO_SNFORMATO;
import static mx.com.ficachi.fch_luca_back.master.seleccionempresa.utilities.Constantes.CODIGO_VACIO;

@Service
public class PersonaValidator {

    private static final String RFC_GENERICO = "XAXX010101000";
    private final PersonasRepository personasRepository;

    public PersonaValidator(PersonasRepository personasRepository){
        this.personasRepository = personasRepository;
    }

    public RespuestaAPI<PersonaDTO.PersonaReturn> validarNuevaPersona(PersonaDTO nuevaPersona) {
        if(nuevaPersona == null){
            return new RespuestaAPI<>(1, String.format(MENSAJE_ERROR_CAMPO_VACIO, "formulario"), null);
        }
        if(Boolean.TRUE.equals(nuevaPersona.getEsFisica())){
            boolean nombreVacio = nuevaPersona.getNombre() == null || nuevaPersona.getNombre().isBlank();
            boolean primerApellidoVacio = nuevaPersona.getPrimerApellido() == null || nuevaPersona.getPrimerApellido().isBlank();
            if(nombreVacio || primerApellidoVacio){
                return new RespuestaAPI<>(1, String.format(MENSAJE_ERROR_CAMPO_VACIO, "nombre o el primer apellido"), null);
            }
        }else{
            if(nuevaPersona.getRazonSocial() == null || nuevaPersona.getRazonSocial().isEmpty()){
                return new RespuestaAPI<>(String.format(MENSAJE_ERROR_CAMPO_VACIO, "campo de Razón Social"), null);
            }
        }

        if(Boolean.TRUE.equals(nuevaPersona.getRfcGenerico())){
            nuevaPersona.setRfc(RFC_GENERICO);
            return new RespuestaAPI<>(null, null);
        }

        if(nuevaPersona.getRfc() != null){
            int rfcValido = comprobarRfc(nuevaPersona.getRfc());
            if(rfcValido != 0){
                return new RespuestaAPI<>(CODIGO_EXISTENTE, MENSAJE_EXISTENTE, null);
            }
        }
        return new RespuestaAPI<>(null, null);
    }

    public int comprobarRfc (String rfc ) {

        if(rfc.isEmpty()) return CODIGO_VACIO;
        if(!ComDatosGen.comprobarRfc(rfc)) return CODIGO_SNFORMATO;
        if( personasRepository.existsPorRfc(rfc) > 0) return CODIGO_EXISTENTE;

        return CODIGO_EXITO;
    }
}
