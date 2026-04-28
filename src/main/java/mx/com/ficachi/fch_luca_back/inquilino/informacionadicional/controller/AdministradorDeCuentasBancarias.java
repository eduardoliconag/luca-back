package mx.com.ficachi.fch_luca_back.inquilino.informacionadicional.controller;

import mx.com.ficachi.fch_luca_back.inquilino.informacionadicional.services.BancoEmpresaService;
import mx.com.ficachi.fch_luca_back.inquilino.informacionadicional.services.BancoService;
import mx.com.ficachi.fch_luca_back.inquilino.informacionadicional.services.CuentaBancariaService;
import mx.com.ficachi.fch_luca_back.commons.security.permisos.ConsultaDePermisos;
import mx.com.ficachi.fch_luca_back.master.seleccionempresa.utilities.RespuestaAPI;
import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;
import java.util.logging.Level;
import java.util.logging.Logger;

import static mx.com.ficachi.fch_luca_back.master.seleccionempresa.utilities.Constantes.*;

@RestController
@RequestMapping( "/fch-luca/cuenta-bancaria" )
public class AdministradorDeCuentasBancarias {

    private final BancoService bancoServ;
    private final BancoEmpresaService bancoEmpresaServ;
    private final CuentaBancariaService cuentaBancariaServ;
    private final ConsultaDePermisos consultaDePermisos;

    Logger logger = Logger.getLogger(AdministradorDeCuentasBancarias.class.getName());

    @Autowired
    public AdministradorDeCuentasBancarias(BancoService bancoServ, BancoEmpresaService bancoEmpresaServ,
                                           CuentaBancariaService cuentaBancariaServ,
                                           ConsultaDePermisos consultaDePermisos) {
        this.bancoServ = bancoServ;
        this.bancoEmpresaServ = bancoEmpresaServ;
        this.cuentaBancariaServ = cuentaBancariaServ;
        this.consultaDePermisos = consultaDePermisos;
    }

    /**
     * Permite obtener una lista con los bancos oficiales y los bancos pertenecientes a la empresa acutal.
     * @param filtro Cadena que se compara con los nombres de los bancos para filtrar los resultados.
     */
    @GetMapping("/obtener-bancos")
    public ResponseEntity<?> obtenerBancos(@RequestParam String filtro,
                                             @RequestParam int pagina) {
        return ResponseEntity.ok().body(bancoServ.obtenerFusionDeBancos(filtro, pagina));
    }

    /**
     * Permite crear un nuevo Banco de la empresa.
     * @param datos Cadena que contiene los datos necesarios para crear un Banco Empresa.
     */
    @PostMapping("/alta-banco-empresa")
    public ResponseEntity<?> altaBancoEmpresa(@RequestBody String datos) {
        boolean permisoAcceso = consultaDePermisos.permisoAccesoConsulta(CADENA_CONFIGURACION, "bancoEmpresa", CADENA_CREAR);
        if(!permisoAcceso){
            Map<String, Object> body = new HashMap<>();
            body.put(KEY_ESTATUS, CODIGO_SNPERMISOS);
            body.put(KEY_MENSAJE, MENSAJE_ERROR_PERMISOS);
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(body);
        }

        JSONObject json = new JSONObject(datos);
        String nombre = json.getString("nombre");
        String razon = json.getString("razon");
        Map<String, Object> body = bancoEmpresaServ.darDeAltaBancoEmpresa(nombre.trim(), razon.trim());
        if(body.get(CADENA_ESTADO).equals(0)){
            return ResponseEntity.ok(body);
        }
        return ResponseEntity.badRequest().body(body);
    }

    /**
     * Permite crear una nueva Cuenta Bancaria.
     * @param datos Cadena que contiene los datos necesarios para crear una Cuenta Bancaria.
     */
    @PostMapping("/alta-cuenta-bancaria")
    public ResponseEntity<?> altaCuentaBancaria(@RequestBody String datos) {
        boolean permisoAcceso = consultaDePermisos.permisoAccesoConsulta(CADENA_CONFIGURACION, CADENA_CUENTAS_BANCARIAS, CADENA_CREAR);
        if(!permisoAcceso){
            Map<String, Object> body = new HashMap<>();
            body.put(KEY_ESTATUS, CODIGO_SNPERMISOS);
            body.put(KEY_MENSAJE, MENSAJE_ERROR_PERMISOS);
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(body);
        }
        JSONObject json = new JSONObject(datos);
        String alias = json.getString("alias");
        String cuenta = json.getString("cuenta");
        Long id = json.getLong("idBanco");
        boolean isEmpresa = json.getInt("custom") == 1;
        Map<String, Object> body = cuentaBancariaServ.darDeAltaCuentaBancaria(alias.trim(), cuenta.trim(), id, isEmpresa);

        if(body.get(CADENA_ESTADO).equals(0)){
            return ResponseEntity.ok(body);
        }
        return ResponseEntity.badRequest().body(body);
    }

    /**
     * Permite obtener las cuentas bancarias de la BD actual plicando diferentes filtros.
     * @param fAlias Cadena para filtrar los resultados por su alias.
     * @param fBanco Cadena para filtrar los resultados por el nombre del banco asignado.
     * @param fCuenta Cadena para filtrar los resultados por el número de cuenta.
     * @param elementos Define la cantidad de elementos que contiene cada pagina.
     * @return retorna una lista de cuentas bancarias.
     */
    @GetMapping ("/obtener-cuentas-bancarias")
    public ResponseEntity <?> obtenerCuentasBancarias(@RequestParam String fAlias,
                                            @RequestParam String fBanco, @RequestParam String fCuenta,
                                            @RequestParam int pagina, @RequestParam int elementos) {
        return ResponseEntity.ok().body(cuentaBancariaServ.obtenerCuentasBancarias(fAlias, fBanco, fCuenta, pagina,
                elementos));
    }

    /**
     * Retorna la información de una cuenta bancaria por medio de su identificador.
     * @param idCuenta Identificador de la cuenta a consultar.
     */
    @GetMapping ("/obtener-cuenta-bancaria")
    public ResponseEntity<?> obtenerCuentaBancaria(@RequestParam Long idCuenta){
        try{
            Map<String,Object> cuentaB = cuentaBancariaServ.obtenerCuentaBancaria(idCuenta);

            if(!cuentaB.isEmpty()) {
                return ResponseEntity.ok().body(cuentaB);
            }
            Map<String,Object> body = new HashMap<>();

            body.put(CADENA_ESTADO, CODIGO_SNCOINCIDENCIAS);
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(body);
        }catch (Exception e){
            logger.log(Level.SEVERE,e.getMessage(),e);
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    /**
     * Permite editar una cuenta bancaria.
     * @param datos Información necesaria para hacer la actualización.
     */
    @PostMapping("/actualizar-cuenta-bancaria")
    public ResponseEntity<?> editarCuentaBancaria(@RequestBody String datos) {
        boolean permisoAcceso = consultaDePermisos.permisoAccesoConsulta(CADENA_CONFIGURACION, CADENA_CUENTAS_BANCARIAS, CADENA_EDITAR);
        if(!permisoAcceso){
            Map<String, Object> body = new HashMap<>();
            body.put(KEY_ESTATUS, CODIGO_SNPERMISOS);
            body.put(KEY_MENSAJE, MENSAJE_ERROR_PERMISOS);
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(body);
        }
        JSONObject json = new JSONObject(datos);
        Long id = json.getLong("id");
        Long idBanco = json.optLong("idBanco", 0);

        if(idBanco == 0){
            idBanco = json.getJSONObject("banco").optLong("id");
        }

        boolean isEmpresa = json.optInt("custom", 0) == 1;
        String alias = json.getString("alias");
        String cuenta = json.getString("cuenta");
        Map<String, Object> body = cuentaBancariaServ.actualizarCuentaBancaria(id, alias.trim(),
                cuenta.trim(), idBanco, isEmpresa);
        if(body.get(CADENA_ESTADO).equals(0)){
            return ResponseEntity.ok(body);
        }
        return ResponseEntity.badRequest().body(body);
    }

    /**
     * Permite eliminar una cuenta bancaria.
     *  @param request Cadena que contiene el identificador de la cuenta bancaria a eliminar.
     */
    @DeleteMapping("/eliminar-cuenta-bancaria")
    public ResponseEntity<?> eliminarCuentaBancaria(@RequestBody String request) {
        RespuestaAPI<Void> respuesta;
        try {
            boolean permisoAcceso = consultaDePermisos.permisoAccesoConsulta(CADENA_CONFIGURACION, CADENA_CUENTAS_BANCARIAS, CADENA_ELIMINAR);
            if (!permisoAcceso) {
                Map<String, Object> body = new HashMap<>();
                body.put(KEY_ESTATUS, CODIGO_SNPERMISOS);
                body.put(KEY_MENSAJE, MENSAJE_ERROR_PERMISOS);
                return ResponseEntity.status(HttpStatus.FORBIDDEN).body(body);
            }
            JSONObject json = new JSONObject(request);
            Long id = json.getLong("id");
            respuesta = cuentaBancariaServ.eliminarCuentaBancaria(id);
            if (respuesta.getEstatus() == 0) {
                return ResponseEntity.ok(respuesta);
            }
            return ResponseEntity.badRequest().body(respuesta);
        }catch (IllegalArgumentException e){
            respuesta = new RespuestaAPI<>(5, String.format(MENSAJE_ERROR_NOCONTROLADO, e.getMessage()), null);
            throw new IllegalArgumentException (String.valueOf(respuesta));
        }
    }

}