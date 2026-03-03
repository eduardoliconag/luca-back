package mx.com.ficachi.fch_luca_back.master.altadeempresas.service;

import mx.com.ficachi.fch_luca_back.master.altadeempresas.entities.Moral;
import mx.com.ficachi.fch_luca_back.master.altadeempresas.entities.Persona;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public interface MoralService {
    void guardarMoral(Moral moral, Persona persona);
    void guardarMoral(Moral moral);
    public Object comprobarMoral(Moral moral);
    public int comprobarRazonSocial (String razonSocial);
    Optional<Moral> buscarPersonaMoral (Long idMoral);
}
