package mx.com.ficachi.fch_luca_back.inquilino.almacendigital.services;

import com.fasterxml.jackson.core.JsonProcessingException;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Service;

import java.io.ByteArrayInputStream;
import java.util.List;
import java.util.Map;

@Service
public interface DetallesXMLService {
    Page<Map<String, Object>> obtenerDetallesXML(String filtros) throws JsonProcessingException;

    List<Map<String, Object>> preprocesamientoCFDI(String filtro);

    String armarNombreExcel(String periodo, String ejercicio);

    ByteArrayInputStream comprimirArchivosExcel(List<ByteArrayInputStream> archivos, String nombreBase);

    int asignarCentrosDeCosto(long idDetalleXMl, long idCentroCosto);

    int descartarXML(long idDetalleXMl);

    int cambiarEstatusCancelacion(long idDetalleXMl);

    int mandarAMetodos (List<Map<String, Object>> detallesXML);

}
