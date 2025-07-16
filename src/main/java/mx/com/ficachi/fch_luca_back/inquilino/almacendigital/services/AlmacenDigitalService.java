package mx.com.ficachi.fch_luca_back.inquilino.almacendigital.services;

import org.json.JSONObject;
import org.springframework.stereotype.Service;

import java.util.Map;

@Service
public interface AlmacenDigitalService {
    Map<String, Object> validarFiltrosCFDIs(JSONObject jsonFiltros);
    Map<String, Object> obtenerCentrosDeCostosYSucursales();
}