package mx.com.ficachi.fch_luca_back.master.altadeempresas.service;

import mx.com.ficachi.fch_luca_back.master.altadeempresas.entities.Fisica;
import mx.com.ficachi.fch_luca_back.master.altadeempresas.entities.Persona;
import org.springframework.stereotype.Service;

@Service
public interface FisicaService {
    public int comprobarFisica(Fisica fisica) ;
    public void guardarFisica(Fisica fisica, Persona persona);
    public Integer comprobarNombre ( String nombre );
}
