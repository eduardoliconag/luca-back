package mx.com.ficachi.fch_luca_back.inquilino.informacionadicional.services;

import com.fasterxml.jackson.core.JsonProcessingException;
import mx.com.ficachi.fch_luca_back.inquilino.informacionadicional.entities.CuentaBancaria;
import mx.com.ficachi.fch_luca_back.inquilino.informacionadicional.repositories.BancoEmpresaRepository;
import mx.com.ficachi.fch_luca_back.inquilino.informacionadicional.repositories.CuentaBancariaRepository;
import mx.com.ficachi.fch_luca_back.master.seleccionempresa.utilities.ComDatosGen;
import mx.com.ficachi.fch_luca_back.master.seleccionempresa.utilities.RespuestaAPI;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.*;

import static mx.com.ficachi.fch_luca_back.master.seleccionempresa.utilities.Constantes.*;

@Service
public class CuentaBancariaServiceImpl implements CuentaBancariaService {

    private final CuentaBancariaRepository cuentaBancariaRepo;
    private final BancoEmpresaRepository bancoEmpresaRepo;

    public CuentaBancariaServiceImpl(@Autowired CuentaBancariaRepository cuentaBancariaRepo, @Autowired BancoEmpresaRepository bancoEmpresaRepo) {
        this.cuentaBancariaRepo = cuentaBancariaRepo;
        this.bancoEmpresaRepo = bancoEmpresaRepo;
    }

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
        resultado.put(CADENA_ESTADO, 5);

        resultado.put(CUENTABANCARIA_ALIAS_CAPITAL, cuentaBancariaRepo.existPorAlias(alias));
        resultado.put(CUENTABANCARIA_CUENTA_CAPITAL, cuentaBancariaRepo.existPorNCuenta(cuenta));
        altaCuentaBancaria(alias, cuenta, id, isEmpresa, resultado, null);
        return resultado;
    }

    /**
     * Method compartido para dar de alta o actualizar una cuenta bancaria despues de cumplir unos filtros.
     * @param alias Alias a asignar.
     * @param cuenta Cuenta a asignar.
     * @param idBanco Identificador del banco a asignar.
     * @param isEmpresa Indicador del tipo de banco.
     * @param resultado Almacena el resultado de las validaciones hechas y por hacer.
     * @param idCuenta En caso de ser para actualizar una cuenta bancaria es necesario ingresar aqui su identificador.
     */
    private void altaCuentaBancaria(String alias, String cuenta, Long idBanco, boolean isEmpresa,
                                    Map<String, Object> resultado, Long idCuenta) {
        resultado.put("ID", isEmpresa ? bancoEmpresaRepo.existPorIDBancoEmpresa(idBanco) :
                bancoEmpresaRepo.existPorIDBanco(idBanco));
        if(resultado.get(CUENTABANCARIA_ALIAS_CAPITAL).equals(0)){
            resultado.put(CUENTABANCARIA_ALIAS_CAPITAL.trim(), ComDatosGen.comprobarCadenasAlfY8Simb(alias));
        }
        if(resultado.get(CUENTABANCARIA_CUENTA_CAPITAL).equals(0)){
            resultado.put(CUENTABANCARIA_CUENTA_CAPITAL, ComDatosGen.comprobarCuentaBancaria(cuenta));
        }
        if(resultado.get(CUENTABANCARIA_ALIAS_CAPITAL).equals(0) && resultado.get(CUENTABANCARIA_CUENTA_CAPITAL).equals(0) && resultado.get("ID").equals(0)){
            CuentaBancaria nueva = new CuentaBancaria();
            if(idCuenta != null){
                nueva = cuentaBancariaRepo.findPorIdCuenta(idCuenta).get();
            }
            if(isEmpresa){
                nueva.setIdBancoEmpresa(idBanco);
                nueva.setIdBanco(null);
            } else {
                nueva.setIdBanco(idBanco);
                nueva.setIdBancoEmpresa(null);
            }
            nueva.setAlias(alias);
            nueva.setCuenta(cuenta);
            cuentaBancariaRepo.save(nueva);
            resultado.put(CADENA_ESTADO, 0);
        }
    }

    /**
     * Extraemos todas las cuentas bancarias que cumplan con los filtro asignados.
     * @param fAlias Cadena para filtrar por alias.
     * @param fBanco Cadena para filtrar por nombre de banco.
     * @param fCuenta Cadena para filtrar por número de cuenta.
     * @param elementos Número de elementos que habrá por pagina.
     */
    @Override
    public List<Map<String, Object>> obtenerCuentasBancarias(String fAlias, String fBanco, String fCuenta, int pagina, int elementos) {
        Pageable pageable = PageRequest.of(pagina, elementos);
        return cuentaBancariaRepo.obtenerCuentasBan(fAlias, fBanco, fCuenta, pageable).getContent();
    }

    /**
     * Extraemos una cuenta bancaria de la BD por medio del identificador dado.
     * @param idCuenta Identificador de la cuenta bancaria a buscar.
     */
    @Override
    public Map<String, Object> obtenerCuentaBancaria(Long idCuenta) throws JsonProcessingException {

        Optional<CuentaBancaria> cuentaBOptional = cuentaBancariaRepo.findPorIdCuenta(idCuenta);

        if(!cuentaBOptional.isPresent()){
            return Collections.emptyMap();
        }

        CuentaBancaria original = cuentaBOptional.get();
        Map<String,Object> resultado = new HashMap<>();

        resultado.put(CUENTABANCARIA_ALIAS_CAPITAL, original.getAlias());
        resultado.put("CuentaBancaria", original.getCuenta());
        if(original.getIdBanco() != null){
            resultado.put("Banco", bancoEmpresaRepo.getNombreBanco(original.getIdBanco()));
            resultado.put("IdBanco", original.getIdBanco());
            resultado.put("Custom", 0);
        } else {
            resultado.put("Banco", bancoEmpresaRepo.getNombreBancoEmpresa(original.getIdBancoEmpresa()));
            resultado.put("IdBanco", original.getIdBancoEmpresa());
            resultado.put("Custom", 1);
        }

        return resultado;
    }

    /**
     * Reutilizando otro Method más algunas validaciones extra se encarga de actualizar la cuenta bancaria.
     * @param id Identificador de la cuenta bancaria a actualizar.
     * @param alias Alias a asignar.
     * @param cuenta Cuenta a asignar.
     * @param idBanco Identificador del banco a asignar.
     * @param isEmpresa Indica si el banco seleccionado es normal o de empresa.
     */
    @Override
    public Map<String, Object> actualizarCuentaBancaria(Long id, String alias, String cuenta, Long idBanco, boolean isEmpresa) {
        Map<String, Object> resultado = new HashMap<>();
        Optional<CuentaBancaria> cuentaBOptional = cuentaBancariaRepo.findPorIdCuenta(id);

        if(!cuentaBOptional.isPresent()){
            resultado.put(CADENA_ESTADO, 4);
            return resultado;
        }

        resultado.put(CADENA_ESTADO, 5);
        resultado.put(CUENTABANCARIA_ALIAS_CAPITAL, cuentaBOptional.get().getAlias().equals(alias) ? 0 :
                cuentaBancariaRepo.existPorAlias(alias));
        resultado.put(CUENTABANCARIA_CUENTA_CAPITAL, cuentaBOptional.get().getCuenta().equals(cuenta) ? 0 :
                cuentaBancariaRepo.existPorNCuenta(cuenta));
        altaCuentaBancaria(alias, cuenta, idBanco, isEmpresa, resultado, id);
        return resultado;
    }

    /**
     * Encargado de comprobar que la cuenta bancaria exista para luego eliminarla.
     * @param id Identificador de la cuenta bancaria a eliminar.
     */
    @Override
    public RespuestaAPI<Void> eliminarCuentaBancaria(Long id) {
        Optional<CuentaBancaria> cuentaBOptional = cuentaBancariaRepo.findPorIdCuenta(id);

        if (cuentaBOptional.isEmpty()) {
            return new RespuestaAPI<>(4, "La cuenta bancaria no existe", null);
        }

        if(cuentaBancariaRepo.cuentaBancariaEnUso(id) > 1){
            return new RespuestaAPI<>(3, "La cuenta bancaria ya se encuentra en uso", null);
        }

        cuentaBancariaRepo.eliminarCuentaBancariaPorId(id);
        return new RespuestaAPI<>("La cuenta bancaria se ha eliminado con éxito", null);

    }

}