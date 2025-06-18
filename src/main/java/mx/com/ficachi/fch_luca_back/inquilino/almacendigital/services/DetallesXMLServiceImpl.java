package mx.com.ficachi.fch_luca_back.inquilino.almacendigital.services;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import mx.com.ficachi.fch_luca_back.inquilino.almacendigital.repositories.DetallesXMLRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.Map;

@Service
public class DetallesXMLServiceImpl implements DetallesXMLService {

    private final DetallesXMLRepository detallesXMLRepository;

    @Autowired
    public DetallesXMLServiceImpl(DetallesXMLRepository detallesXMLRepository) {
        this.detallesXMLRepository = detallesXMLRepository;
    }

    public Page<Map<String, Object>> obtenerDetallesXML(String filtros) throws JsonProcessingException {
        ObjectMapper mapper = new ObjectMapper();
        Map<String, Object> filtrosMap = mapper.readValue(filtros, new TypeReference<Map<String, Object>>() {});

        String fecha = (String) filtrosMap.get("fecha");
        String emisor = (String) filtrosMap.get("emisor");
        String uso = (String) filtrosMap.get("uso");
        String tipo = (String) filtrosMap.get("tipo");
        String metodo = (String) filtrosMap.get("metodo");
        Integer formaPago = (Integer) filtrosMap.get("formaPago");
        String producto = (String) filtrosMap.get("nombre");
        Integer centro = (Integer) filtrosMap.get("centro");
        Integer estatus =  filtrosMap.get("estatus") != null ? (Integer) filtrosMap.get("estatus") : 1;
        Integer page = (Integer) filtrosMap.get("page") != null ? (Integer) filtrosMap.get("page") : 0;

        Pageable pageable = PageRequest.of(page, 30);
        return detallesXMLRepository.obtenerDetallesXML(fecha, emisor, uso, tipo, metodo, formaPago, producto, centro, estatus, pageable);
    }

}
