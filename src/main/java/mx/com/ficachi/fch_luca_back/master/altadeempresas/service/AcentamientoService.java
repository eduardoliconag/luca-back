package mx.com.ficachi.fch_luca_back.master.altadeempresas.service;

import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

@Service
public interface AcentamientoService {

    List<Map<String,Object>> obtenerListAcentamiento (Integer idEst, Integer idMun, Integer idCiu, String nombre, int pagina);

}