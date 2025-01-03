package mx.com.ficachi.fch_luca_back.master.altadeempresas.service;

import mx.com.ficachi.fch_luca_back.master.altadeempresas.entities.Domicilio;
import org.springframework.stereotype.Service;

@Service
public interface DomicilioService {

    Object comprobarDomicilio(Domicilio domicilio) ;

    void guardarDomicilio(Domicilio domicilio);

    String corregirCadenas(String cadena, boolean canBNull);

}