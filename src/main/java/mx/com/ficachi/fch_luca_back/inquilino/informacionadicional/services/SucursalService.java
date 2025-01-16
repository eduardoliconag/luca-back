package mx.com.ficachi.fch_luca_back.inquilino.informacionadicional.services;

import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

@Service
public interface SucursalService {
    Map<String, Object> darDeAltaSucursal(String trim, String codigo);

    List<Map<String,Object>> obtenerSucursales(String fNombre, String fCodigo, int pagina, int elementos);
}