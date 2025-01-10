package mx.com.ficachi.fch_luca_back.inquilino.informacionadicional.services;

import mx.com.ficachi.fch_luca_back.inquilino.informacionadicional.repositories.CentroDeCostoRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

@Service
public class CentroDeCostoServiceImpl implements CentroDeCostoService{

    @Autowired
    CentroDeCostoRepository centroDeCostoRepo;

    /**
     * Obtenemos la lista completa de los centros de costos de la BD actual.
     */
    @Override
    public List<Map<String, Object>> obtenerCentrosDeCostos() {
        return centroDeCostoRepo.obtenerCentrosDeCostos();
    }
}