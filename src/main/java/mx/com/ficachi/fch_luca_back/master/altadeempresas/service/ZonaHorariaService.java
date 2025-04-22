package mx.com.ficachi.fch_luca_back.master.altadeempresas.service;

import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

@Service
public interface ZonaHorariaService {
    boolean existeZona(String zonaHoraria);

    List<Map<String,Object>> obtenerZonas(String nombre, int elementos, int pagina);
}