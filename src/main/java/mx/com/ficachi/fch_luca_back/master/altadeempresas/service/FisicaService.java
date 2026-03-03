package mx.com.ficachi.fch_luca_back.master.altadeempresas.service;

import mx.com.ficachi.fch_luca_back.master.altadeempresas.entities.Fisica;
import mx.com.ficachi.fch_luca_back.master.altadeempresas.entities.Persona;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public interface FisicaService {
    Object comprobarFisica(Fisica fisica) ;
    void guardarFisica(Fisica fisica, Persona persona);
    void actualizarFisica(Fisica fisica);
    Integer comprobarNombre ( String nombre );
    Optional<Fisica> buscarPorId (Long id);

}
