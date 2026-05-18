package mx.com.ficachi.fch_luca_back.inquilino.almacendigital.services.registrodepago;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.node.ObjectNode;
import jakarta.servlet.http.HttpServletRequest;
import mx.com.ficachi.fch_luca_back.commons.dto.Paginacion;
import mx.com.ficachi.fch_luca_back.inquilino.almacendigital.entities.dtos.GuardadoRegistroPagoDTO;

import java.util.List;
import java.util.Map;

public interface RegistroPagoService {

    Paginacion<ObjectNode> obtenerListaXML(String filtros, HttpServletRequest request) throws JsonProcessingException;

    Map<String, Object> obtenerCuentasBancarias(int page);

    Map<String, Object> guardarCambios(GuardadoRegistroPagoDTO guardadoRegistroPagoDTO);

    Map<String, Object> vincularXML(GuardadoRegistroPagoDTO.VinculacionDTO  vinculacionDTO);

    Map<String, Object> altaAbono(GuardadoRegistroPagoDTO.AltaAbonoDTO altaAbonoDTO);

    Map<String, Object> guardarCuentaBancaria(GuardadoRegistroPagoDTO.CambioCuentaDTO cambioCuentaDTO);

    Map<String, Object> limpiarCuentasBancarias(List<GuardadoRegistroPagoDTO.CambioCuentaDTO> guardadoRegistroPagoDTO);

    Map<String, Object> cambiarEstatusXML(GuardadoRegistroPagoDTO.CambioEstatusDTO cambioEstatusDTO);

    Map<String, Object> calcularSaldo(Map<String, Object> respuesta);

    Map<String, Object> eliminarAbono (Long idRegistroPago);
}
