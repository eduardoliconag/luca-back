package mx.com.ficachi.fch_luca_back.master.seleccionempresa.controllers;

import mx.com.ficachi.fch_luca_back.master.login.repositories.UsuarioRepository;
import mx.com.ficachi.fch_luca_back.master.login.services.SessionService;
import mx.com.ficachi.fch_luca_back.master.login.services.UsuarioService;
import mx.com.ficachi.fch_luca_back.master.multitenant.models.entities.TenantContext;
import mx.com.ficachi.fch_luca_back.master.multitenant.services.TenantService;
import mx.com.ficachi.fch_luca_back.master.seleccionempresa.services.EmpresaService;
import org.json.JSONObject;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.logging.Level;
import java.util.logging.Logger;

import static mx.com.ficachi.fch_luca_back.master.seleccionempresa.utilities.Constantes.*;

@RestController
@RequestMapping( "/fch-luca")
public class EmpresaController {

    private final EmpresaService empresaService;

    private final UsuarioService usuarioServ;

    private final TenantService tenantService;

    private final UsuarioRepository consultaUsuario;

    private final SessionService sessionService;

    Logger logger = Logger.getLogger(EmpresaController.class.getName());

    public EmpresaController(EmpresaService empresaService, UsuarioService usuarioServ, TenantService tenantService,
                             UsuarioRepository consultaUsuario, SessionService sessionService) {
        this.empresaService = empresaService;
        this.usuarioServ = usuarioServ;
        this.tenantService = tenantService;
        this.consultaUsuario = consultaUsuario;
        this.sessionService = sessionService;
    }


    /**
     * Regresa una lista de empresas
     * @param filtro Cadena para filtrar los resultados.
     * @return retorna una lista con el nombre y la url relacionadas al correo  si es encuentra el usuario sino,un manda un BAD_REQUEST
     */
    @GetMapping ("/obtener-empresas")
    ResponseEntity<?> obtenerEmpresas(@RequestParam String filtro, @RequestParam int pagina){
        String correo =  TenantContext.getCurrentUser();
        return ResponseEntity.ok().body(empresaService.obtenerEmpresas(filtro, correo, pagina));
    }

    /**
     * Este metodo sirve para obtener los años subsecuentes de la fecha de inicio
     * @param url Busca la fecha de operacion en base a la url de la empresa
     * @return Retorna desde el año de Inicio hasta 4 años después de la fecha actual;
     */
    @GetMapping ("/obtener-operacion")
    ResponseEntity<?> obtenerOperacion ( @RequestParam String url ){
        List<Integer> fechas = empresaService.obtenerOperacion( url );
        return( fechas != null )? ResponseEntity.ok().body( fechas ) :
                ResponseEntity.badRequest().body(HttpStatus.BAD_REQUEST);
    }

    /**
     * Devuelve una lista de meses
     * @param url Sirve para obtener el año de operación
     * @param year Sirve para compararlo con el que se encuentra en la base de datos
     * @return Si el año es igual al de la base de datos entrega la lista de meses a partir del mes de fecha de
     * operación del mismo, sino retorna la lista de meses completos.
     */
    @GetMapping ( "/obtener-meses" )
    ResponseEntity<?> obtenerMeses ( @RequestParam String url, @RequestParam int year ){
        List< String > meses = empresaService.obtenerPeriodo( url, year );
        return ( !meses.isEmpty())? ResponseEntity.ok().body( meses ):
                ResponseEntity.badRequest().body( HttpStatus.BAD_REQUEST );
    }

    /**
     * Permite seleccionar la base de datos con respecto a la url de la empresa
     * @param url la url de la empresa con la que se pretende trabajar
     * @return regresa la respuesta respecto a la url con la que se planea trabajar
     */
    @PostMapping ( "/seleccionar-empresa" )
    ResponseEntity<?> selecionarEmpresa ( @RequestBody String url){

        try {
            JSONObject urltemp = new JSONObject(url);
            Map<String, Object> body = empresaService.validarUrl(urltemp.getString(CADENA_URL));

            if(body.get(KEY_ESTATUS).equals(CODIGO_EXITO)){
                tenantService.changeTenant(urltemp.getString(CADENA_URL));
                sessionService.registerZonaHoraria(TenantContext.getCurrentUser(),
                        empresaService.obtenerZonaHoraria(urltemp.getString(CADENA_URL)));
                return ResponseEntity.ok(body);
            }
            return ResponseEntity.badRequest().body(body);
        }catch (Exception e){
            return ResponseEntity.badRequest().body(CODIGO_ERRORINESPERADO);
        }
    }

    /**
     * Encargado de obtener los permisos de un usuario por medio de su id_usuario_general.
     */
    @GetMapping ("/obtener-permisos")
    public ResponseEntity<?> obtenerPermisos(){
        try{
            Map<String,Object> body = sessionService.getPermisosRedis(TenantContext.getCurrentUser());

            if(body.get(KEY_ESTATUS).equals(CODIGO_EXITO)) {
                return ResponseEntity.ok().body(body);
            }
            return ResponseEntity.badRequest().body(body);
        }catch (Exception e){
            logger.log(Level.SEVERE,e.getMessage(),e);
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

}