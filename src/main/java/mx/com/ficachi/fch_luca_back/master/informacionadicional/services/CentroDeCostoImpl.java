package mx.com.ficachi.fch_luca_back.master.informacionadicional.services;

import mx.com.ficachi.fch_luca_back.master.informacionadicional.repositories.CentroDeCostoRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class CentroDeCostoImpl {

    @Autowired
    CentroDeCostoRepository centroDeCostoRepo;

}