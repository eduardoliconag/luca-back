package mx.com.ficachi.fch_luca_back.inquilino.almacendigital.services.identificaciondexml;

import com.fasterxml.jackson.core.JsonProcessingException;
import jakarta.servlet.http.HttpServletRequest;
import mx.com.ficachi.fch_luca_back.commons.dto.Paginacion;
import mx.com.ficachi.fch_luca_back.inquilino.almacendigital.entities.dtos.IdentificacionXMLConsulta;
import mx.com.ficachi.fch_luca_back.inquilino.almacendigital.entities.dtos.VerificacionMasivaRequestDTO;
import org.json.JSONObject;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Service;

import java.io.ByteArrayInputStream;
import java.util.List;
import java.util.Map;

@Service
public interface DetallesXMLService {
    Page<IdentificacionXMLConsulta> obtenerDetallesXML(String filtros, HttpServletRequest request) throws JsonProcessingException;

    Paginacion<IdentificacionXMLConsulta>  obtenerDetallesXMLPaginado(String filtros, HttpServletRequest request) throws JsonProcessingException;

    List<Map<String, Object>> preprocesamientoCFDI(String filtro);

    String armarNombreExcel(String periodo, String ejercicio);

    ByteArrayInputStream comprimirArchivosExcel(List<ByteArrayInputStream> archivos, String nombreBase);

    Map<String, Object> mostrarDetallesXML(long idDetalleXML, String filtro);

    String descargarXML(Integer idDetalleXML);

    Map<String, Object> obtenerDatosXML(Long idDetalleXML);

    Map<String, Object> cambiarStatusXML(Long idXMLCambiarEstatus, Integer estatusXML, String periodo, String ejercicio,  HttpServletRequest request);

    Map<String, Object> asignarCentroCostos(Long idDetalleXML, Long idCentroCostos, boolean asignarTodos, boolean esDato, boolean confirmar);

    public Map<String, Object> verificarExistenciaCentroCostos(Long id, Boolean esFactura, Long idCentroCosto);

    Map<String, Object> getFacturaConProductoPaginado(Long idDatoXML, Integer pagina, String filtroProducto);

    Map<String, Object> getDetalleFacturaPaginado(Long idDetalleXML, boolean izquierda, boolean derecha, boolean reembolso);

    Map<String, Object> getDetalleFacturaPaginadoV2(List<Long> idFacturas);

    Map<String, Object> obtenerEstadisticas(String periodo, String ejercicio);

    Map<String, Object> verificarFacturasMasivamente(VerificacionMasivaRequestDTO payload, HttpServletRequest request);

    Map<String, Object> guardadoAutomatico();

    Map<String, Object> finalizar();

    Map<String, Object> descartarCambios();

}
