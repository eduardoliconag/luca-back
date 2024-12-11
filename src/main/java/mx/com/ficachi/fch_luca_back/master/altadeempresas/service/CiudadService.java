package mx.com.ficachi.fch_luca_back.master.altadeempresas.service;

import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

@Service
public interface CiudadService {

    List<Map<String,Object>> obtenerListCiudad (Long idEst, Long idMun, String nombre, int pagina);

}