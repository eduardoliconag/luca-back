package mx.com.ficachi.fch_luca_back.inquilino.informacionadicional.services;

import mx.com.ficachi.fch_luca_back.master.seleccionempresa.utilities.RespuestaAPI;
import org.json.JSONObject;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.io.InputStream;
import java.util.List;
import java.util.Map;

public interface ArchivoService {

    List<Map<String,Object>> obtenerArchivosByElementos(int elementos, int pagina);

    JSONObject subirArchivo(InputStream inputStream, String name, Integer carpeta) throws IOException;

    void eliminarArchivo(String name);

    RespuestaAPI<Void> obtenerRespuesta (String estatus);
}