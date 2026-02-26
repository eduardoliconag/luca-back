package mx.com.ficachi.fch_luca_back.inquilino.almacendigital.services.reembolso;

import mx.com.ficachi.fch_luca_back.inquilino.almacendigital.entities.dtos.PersonaDTO;
import mx.com.ficachi.fch_luca_back.inquilino.almacendigital.entities.Personas;
import mx.com.ficachi.fch_luca_back.inquilino.almacendigital.repositories.reembolso.PersonasRepository;
import mx.com.ficachi.fch_luca_back.master.seleccionempresa.utilities.ComDatosGen;
import mx.com.ficachi.fch_luca_back.master.seleccionempresa.utilities.RespuestaAPI;
import org.springframework.stereotype.Service;

import static mx.com.ficachi.fch_luca_back.master.seleccionempresa.utilities.Constantes.*;
import static mx.com.ficachi.fch_luca_back.master.seleccionempresa.utilities.Constantes.CODIGO_EXISTENTE;
import static mx.com.ficachi.fch_luca_back.master.seleccionempresa.utilities.Constantes.CODIGO_EXITO;
import static mx.com.ficachi.fch_luca_back.master.seleccionempresa.utilities.Constantes.CODIGO_SNFORMATO;

@Service
public class PersonasServiceImpl implements PersonasService {

    private final PersonasRepository personasRepository;

    public PersonasServiceImpl(PersonasRepository personasRepository){
        this.personasRepository = personasRepository;
    }

    private static final String RFC_GENERICO = "XAXX010101000";

    @Override
    public RespuestaAPI<Long> altaPersona(PersonaDTO nuevaPersona) {
        RespuestaAPI<Long> respuesta = validarNuevaPersona(nuevaPersona);
        if (respuesta.getEstatus() != 0) return respuesta;

        Personas persona = new Personas();
        String tipo = Boolean.TRUE.equals(nuevaPersona.getEsFisica()) ? "Física" : "Moral";
        persona.setTipo(tipo);
        persona.setRazonSocial(nuevaPersona.getRazonSocial());
        persona.setNombre(nuevaPersona.getNombre());
        persona.setNombres(nuevaPersona.getNombres());
        persona.setPrimerApellido(nuevaPersona.getPrimerApellido());
        persona.setSegundoApellido(nuevaPersona.getSegundoApellido());
        persona.setNombreComercial(nuevaPersona.getNombreComercial());
        persona.setRfc(nuevaPersona.getRfc());
        personasRepository.save(persona);

        return new RespuestaAPI<>(0, MENSAJE_EXITO, persona.getIdPersona());
    }


    private RespuestaAPI<Long> validarNuevaPersona(PersonaDTO nuevaPersona) {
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
