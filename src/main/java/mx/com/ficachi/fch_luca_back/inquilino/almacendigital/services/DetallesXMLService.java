package mx.com.ficachi.fch_luca_back.inquilino.almacendigital.services;

import com.fasterxml.jackson.core.JsonProcessingException;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Service;

import java.util.Map;

@Service
public interface DetallesXMLService {
    Page<Map<String, Object>> obtenerDetallesXML(String filtros) throws JsonProcessingException;
}
