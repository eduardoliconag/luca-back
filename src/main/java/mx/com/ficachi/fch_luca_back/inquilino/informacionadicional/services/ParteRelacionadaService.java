package mx.com.ficachi.fch_luca_back.inquilino.informacionadicional.services;

import com.fasterxml.jackson.core.JsonProcessingException;
import org.json.JSONObject;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

@Service
public interface ParteRelacionadaService {

    Map<String, Object> darDeAltaParteRelacionadaFisica(String nombre, String nombres, String primerA, String segundoA, String rfc);

    Map<String, Object> darDeAltaParteRelacionadaMoral(Long idRS, String razonS, String rfc);

    List<Map<String,Object>> obtenerPartesRelacionadas(String nombre, String rfc, int pagina, int elementos);

    Map<String, Object> obtenerParteRelacionada(Long id) throws JsonProcessingException;

    Map<String, Object> actualizarParteRelacionada(JSONObject json);

    Map<String, Object> eliminarParteRelacionada(Long id);
}