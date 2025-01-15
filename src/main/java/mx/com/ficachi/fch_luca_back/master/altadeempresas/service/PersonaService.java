package mx.com.ficachi.fch_luca_back.master.altadeempresas.service;

import mx.com.ficachi.fch_luca_back.master.altadeempresas.entities.Persona;
import mx.com.ficachi.fch_luca_back.master.altadeempresas.entities.TipoRegimen;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public interface PersonaService {

    Object comprobarPersona( Persona persona, boolean isFisica);
    Long obtenerIdPersona ( String nombreComercial );
    int comprobarRfc (String rfc );
    void guardarPersona(Persona persona, String tipo);
    void guardarPersona (Persona persona);
    void asignarTipoRegimen(Persona persona, TipoRegimen tipoRegimen);
    Optional<Persona> buscarPorId(Long idPersona);

}
