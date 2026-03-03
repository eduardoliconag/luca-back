package mx.com.ficachi.fch_luca_back.master.altadeempresas.service;

import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

@Service
public interface EstadoService {

    List<Map<String,Object>> obtenerListEstado (String nombre, int pagina);

}