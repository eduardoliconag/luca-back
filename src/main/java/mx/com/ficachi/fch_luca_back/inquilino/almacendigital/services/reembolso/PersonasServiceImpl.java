package mx.com.ficachi.fch_luca_back.inquilino.almacendigital.services.reembolso;

import mx.com.ficachi.fch_luca_back.inquilino.almacendigital.entities.dtos.PersonaDTO;
import mx.com.ficachi.fch_luca_back.commons.dto.Paginacion;
import mx.com.ficachi.fch_luca_back.inquilino.almacendigital.entities.Personas;
import mx.com.ficachi.fch_luca_back.inquilino.almacendigital.repositories.reembolso.PersonasRepository;
import mx.com.ficachi.fch_luca_back.inquilino.almacendigital.services.reembolso.validators.PersonaValidator;
import mx.com.ficachi.fch_luca_back.master.seleccionempresa.utilities.RespuestaAPI;
import org.jetbrains.annotations.NotNull;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;

import static mx.com.ficachi.fch_luca_back.master.seleccionempresa.utilities.Constantes.*;

@Service
public class PersonasServiceImpl implements PersonasService {

    private final PersonaValidator personaValidator;
    private final PersonasRepository personasRepository;

    public PersonasServiceImpl(PersonaValidator personaValidator,
                               PersonasRepository personasRepository){
        this.personaValidator = personaValidator;
        this.personasRepository = personasRepository;
    }

    public Paginacion<PersonaDTO.PersonaReturn> obtenerEmisores(String filtro, int page) {
        PageRequest pageable = PageRequest.of(page, 30);
        Page<Personas> personas = personasRepository.obtenerPersonasPorNombre(filtro, pageable);

        Page<PersonaDTO.PersonaReturn> personaReturns = personas.map(p -> {
            PersonaDTO.PersonaReturn personaReturn = new PersonaDTO.PersonaReturn();
            personaReturn.setIdPersona(p.getIdPersona());
            personaReturn.setEmisor(obtenerEmisor(p));
            personaReturn.setRfc(p.getRfc());
            return personaReturn;
        });
        return Paginacion.paginacion(personaReturns);
    }

    @Override
    public RespuestaAPI<PersonaDTO.PersonaReturn> altaPersona(PersonaDTO nuevaPersona) {
        RespuestaAPI<PersonaDTO.PersonaReturn> respuesta = personaValidator.validarNuevaPersona(nuevaPersona);
        if (respuesta.getEstatus() != 0) return respuesta;

        Personas persona = personaMapper(nuevaPersona);
        personasRepository.save(persona);

        String emisor = obtenerEmisor(persona);
        PersonaDTO.PersonaReturn datosPersona = new PersonaDTO.PersonaReturn();
        datosPersona.setIdPersona(persona.getIdPersona());
        datosPersona.setEmisor(emisor);
        datosPersona.setRfc(persona.getRfc());
        return new RespuestaAPI<>(0, MENSAJE_EXITO, datosPersona);
    }

    private static @NotNull String obtenerEmisor(Personas persona) {
        String emisor = persona.getRazonSocial();
        if(emisor == null) {
            StringBuilder emisorBuilder = new StringBuilder();
            String dato;
            emisorBuilder.append(persona.getNombre() + " ");
            dato = persona.getNombres() != null ? persona.getNombres() + " " : "";
            emisorBuilder.append(dato);
            emisorBuilder.append(persona.getPrimerApellido());
            dato = persona.getSegundoApellido() != null ? " " + persona.getSegundoApellido() : "";
            emisorBuilder.append(dato);
            emisor = emisorBuilder.toString();
        }
        return emisor;
    }

    private static @NotNull Personas personaMapper(PersonaDTO nuevaPersona) {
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
        return persona;
    }
}
