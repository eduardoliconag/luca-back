package mx.com.ficachi.fch_luca_back.master.altadeempresas.service;

import mx.com.ficachi.fch_luca_back.master.altadeempresas.entities.Moral;
import org.springframework.stereotype.Service;

@Service
public interface MoralService {
    void guardarMoral(Moral moral);
    public int comprobarMoral(Moral moral);
}
