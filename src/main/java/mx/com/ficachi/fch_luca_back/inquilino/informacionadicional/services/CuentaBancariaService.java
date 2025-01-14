package mx.com.ficachi.fch_luca_back.inquilino.informacionadicional.services;

import java.util.List;
import java.util.Map;

public interface CuentaBancariaService {

    Map<String, Object> darDeAltaCuentaBancaria(String alias, String cuenta, Long id, boolean isEmpresa);

    List<Map<String,Object>> obtenerCuentasBancarias(String fAlias, String fBanco, String fCuenta, int pagina, int elementos);
}