package mx.com.ficachi.fch_luca_back.inquilino.informacionadicional.services;

import org.json.JSONObject;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.io.InputStream;
import java.util.List;
import java.util.Map;

@Service
public interface ArchivoService {

    List<Map<String,Object>> obtenerArchivosByElementos(int elementos, int pagina);

    JSONObject subirArchivo(InputStream inputStream, String name) throws IOException;

    void eliminarArchivo(String name);
}