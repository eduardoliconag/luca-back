package mx.com.ficachi.fch_luca_back.inquilino.informacionadicional.services;

import com.fasterxml.jackson.core.JsonProcessingException;

import java.util.List;
import java.util.Map;

public interface CuentaBancariaService {

    Map<String, Object> darDeAltaCuentaBancaria(String alias, String cuenta, Long id, boolean isEmpresa);

    List<Map<String,Object>> obtenerCuentasBancarias(String fAlias, String fBanco, String fCuenta, int pagina, int elementos);

    Map<String, Object> obtenerCuentaBancaria(Long idCuenta) throws JsonProcessingException;

    Map<String, Object> actualizarCuentaBancaria(Long id, String trim, String trim1, Long idBanco, boolean isEmpresa);

    Map<String, Object> eliminarCuentaBancaria(Long id);
}