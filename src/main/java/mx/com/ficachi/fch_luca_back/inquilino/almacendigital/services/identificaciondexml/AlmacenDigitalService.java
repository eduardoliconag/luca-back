package mx.com.ficachi.fch_luca_back.inquilino.almacendigital.services.identificaciondexml;

import org.json.JSONObject;
import org.springframework.stereotype.Service;

import java.util.Map;

@Service
public interface AlmacenDigitalService {
    Map<String, Object> validarFiltrosCFDIs(JSONObject jsonFiltros);
}