package mx.com.ficachi.fch_luca_back.master.altadeempresas.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import mx.com.ficachi.fch_luca_back.master.altadeempresas.entities.Moral;
import mx.com.ficachi.fch_luca_back.master.altadeempresas.repositories.MoralRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class MoralServiceImpl implements MoralService {

    @Autowired
    MoralRepository moralRepository;

    @Override
    public int comprobarMoral(Moral moral) {
        if (moral.getRazonSocial() != null) {
            if (moral.getIdRegimenSocietario() > 0) {
                return 0; //Se guardo exitosament
            }return 2; // Regimen menor que 0
        }return 1; //La razon Social se encuentra vacia
    }
    @Override
    public void guardarMoral(Moral moral){
        moralRepository.save(moral);
    }
}
