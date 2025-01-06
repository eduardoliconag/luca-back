package mx.com.ficachi.fch_luca_back.master.informacionadicional.services;

import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

@Service
public interface ArchivoService {

    List<Map<String,Object>> obtenerArchivosByElementos(int elementos, int pagina);

}