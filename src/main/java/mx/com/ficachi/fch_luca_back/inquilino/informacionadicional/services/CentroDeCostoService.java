package mx.com.ficachi.fch_luca_back.inquilino.informacionadicional.services;

import org.json.JSONObject;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

@Service
public interface CentroDeCostoService {

    List<Map<String, Object>> obtenerCentrosDeCostos();

    Map<String, Object> darDeAltaCentro(int sup, String nom);

    Map<String, Object> actualizarCentro(int id, String  nom);

    Map<String, Object> eliminarCentro(int id);
}