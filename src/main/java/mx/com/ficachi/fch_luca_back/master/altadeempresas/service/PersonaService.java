package mx.com.ficachi.fch_luca_back.master.altadeempresas.service;

import mx.com.ficachi.fch_luca_back.master.altadeempresas.entities.Persona;
import mx.com.ficachi.fch_luca_back.master.altadeempresas.entities.TipoRegimen;
import org.springframework.stereotype.Service;

@Service
public interface PersonaService {

    public Object comprobarPersona( Persona persona );
    public Long obtenerIdPersona ( String nombreComercial );
    public int comprobarRfc (String rfc );
    public void guardarPersona(Persona persona, String tipo);
    public void asignarTipoRegimen(Persona persona, TipoRegimen tipoRegimen);

}
