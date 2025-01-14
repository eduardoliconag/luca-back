package mx.com.ficachi.fch_luca_back.inquilino.informacionadicional.services;

import java.util.Map;

public interface CuentaBancariaService {

    Map<String, Object> darDeAltaCuentaBancaria(String alias, String cuenta, Long id, boolean isEmpresa);

}