package mx.com.ficachi.fch_luca_back.inquilino.almacendigital.services.registrodepago;

import com.fasterxml.jackson.core.JsonProcessingException;
import jakarta.servlet.http.HttpServletRequest;
import mx.com.ficachi.fch_luca_back.inquilino.almacendigital.entities.DTOs.GuardadoRegistroPagoDTO;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

@Service
public interface RegistroPagoService {

    List<Map<String, Object>> obtenerListaXML(String filtros, HttpServletRequest request) throws JsonProcessingException;


    Map<String, Object> obtenerCuentasBancarias(int page);

    Map<String, Object> guardarCambios(GuardadoRegistroPagoDTO guardadoRegistroPagoDTO);

    Map<String, Object> eliminarAbono (Long id_registro_pago);
}
