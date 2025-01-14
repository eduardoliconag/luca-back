package mx.com.ficachi.fch_luca_back.inquilino.informacionadicional.services;

import mx.com.ficachi.fch_luca_back.inquilino.informacionadicional.entities.CuentaBancaria;
import mx.com.ficachi.fch_luca_back.inquilino.informacionadicional.repositories.BancoEmpresaRepository;
import mx.com.ficachi.fch_luca_back.inquilino.informacionadicional.repositories.CuentaBancariaRepository;
import mx.com.ficachi.fch_luca_back.master.seleccionempresa.utilities.ComDatosGen;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class CuentaBancariaServiceImpl implements CuentaBancariaService {

    @Autowired
    CuentaBancariaRepository cuentaBancariaRepo;
    @Autowired
    BancoEmpresaRepository bancoEmpresaRepo;

    /**
     * Primero valida todos los datos recibidos, en caso que ninguno falle se crea y sube a la BD actual una cuenta
     *  bancaria con los datos proporcionados.
     * @param alias Cadena que se le asignara como alias a la cuenta bancaria.
     * @param cuenta Número de cuenta que se le asignara a la cuenta bancaria.
     * @param id Identificador del Banco o BancoEmpresa que se le asignara a la cuenta bancaria.
     * @param isEmpresa Define si el ID recibido es de un BancoEmprea o un Banco.
     */
    @Override
    public Map<String, Object> darDeAltaCuentaBancaria(String alias, String cuenta, Long id, boolean isEmpresa) {
        Map<String, Object> resultado = new HashMap<>();
        resultado.put("Estado", 5);

        resultado.put("Alias", ComDatosGen.comprobarCadenasAlfY7Simb(alias));
        resultado.put("Cuenta", ComDatosGen.comprobarCuentaBancaria(cuenta));
        resultado.put("ID", isEmpresa ? bancoEmpresaRepo.existPorIDBancoEmpresa(id) :
                bancoEmpresaRepo.existPorIDBanco(id));
        if(resultado.get("Alias").equals(0)){
            resultado.put("Alias", cuentaBancariaRepo.existPorAlias(alias));
        }
        if(resultado.get("Cuenta").equals(0)){
            resultado.put("Cuenta", cuentaBancariaRepo.existPorNCuenta(cuenta));
        }
        if(resultado.get("Alias").equals(0) && resultado.get("Cuenta").equals(0) && resultado.get("ID").equals(0)){
            CuentaBancaria nueva = new CuentaBancaria();
            if(isEmpresa){
                nueva.setIdBancoEmpresa(id);
            } else {
                nueva.setIdBanco(id);
            }
            nueva.setAlias(alias);
            nueva.setCuenta(cuenta);
            cuentaBancariaRepo.save(nueva);
            resultado.put("Estado", 0);
        }

        return resultado;
    }

    @Override
    public List<Map<String, Object>> obtenerCuentasBancarias(String fAlias, String fBanco, String fCuenta, int pagina, int elementos) {
        Pageable pageable = PageRequest.of(pagina, elementos);
        return cuentaBancariaRepo.obtenerCuentasBan(fAlias, fBanco, fCuenta, pageable).getContent();
    }

}