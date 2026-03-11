package mx.com.ficachi.fch_luca_back.master.seleccionempresa.controllers;

import mx.com.ficachi.fch_luca_back.master.altadeempresas.repositories.MoralRepository;
import mx.com.ficachi.fch_luca_back.master.login.services.SessionService;
import mx.com.ficachi.fch_luca_back.master.multitenant.models.entities.TenantContext;
import mx.com.ficachi.fch_luca_back.master.multitenant.services.TenantService;
import mx.com.ficachi.fch_luca_back.master.seleccionempresa.services.EmpresaService;
import mx.com.ficachi.fch_luca_back.master.seleccionempresa.utilities.RespuestaAPI;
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
    private final MoralRepository moralRepository;
    private final TenantService tenantService;
    private final SessionService sessionService;

    Logger logger = Logger.getLogger(EmpresaController.class.getName());

    public EmpresaController(EmpresaService empresaService, TenantService tenantService, SessionService sessionService,
                             MoralRepository moralRepository) {
        this.empresaService = empresaService;
        this.tenantService = tenantService;
        this.sessionService = sessionService;
        this.moralRepository = moralRepository;
    }


    /**
     * Regresa una lista de empresas
     * @param filtro Cadena para filtrar los resultados.
     * @return retorna una lista con el nombre y la url relacionadas con el correo si es encuentra el usuario si no, una manda un BAD_REQUEST
     */
    @GetMapping ("/obtener-empresas")
    ResponseEntity<?> obtenerEmpresas(@RequestParam String filtro, @RequestParam int pagina){
        tenantService.changeTenant("fch_luca_general");
        String correo =  TenantContext.getCurrentUser();
        if(filtro != null && moralRepository.esMoral(filtro) == 0){
            filtro = filtro.replace(" ", "");
        }
        List<Map<String,Object>> listaEmpresas = empresaService.obtenerEmpresas(filtro, correo, pagina);
        return ResponseEntity.ok().body(listaEmpresas);
    }

    /**
     * Este metodo sirve para obtener los años subsecuentes de la fecha de inicio
     * @param url Busca la fecha de operación con base en la url de la empresa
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
     * operación del mismo, si no retorna la lista de meses completos.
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
            // Asegura que validaciones de empresa/usuario se hagan contra la BD general.
            tenantService.changeTenant("fch_luca_general");
            Map<String, Object> body = empresaService.validarUrl(urltemp.getString(CADENA_URL));

            if(body.get(KEY_ESTATUS).equals(CODIGO_EXITO)){
                tenantService.changeTenant(urltemp.getString(CADENA_URL));
                sessionService.registerZonaHoraria(TenantContext.getCurrentUser(),
                        empresaService.obtenerZonaHoraria(urltemp.getString(CADENA_URL)));
                body.put("Tenant", TenantContext.getCurrentTenant());
                body.put("User", TenantContext.getCurrentUser());
                body.put("RFC", TenantContext.getCurrentRfc());
                return ResponseEntity.ok(new RespuestaAPI<>(CODIGO_EXITO, null, body));
            }
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(new RespuestaAPI<>(CODIGO_ERRORINESPERADO, MENSAJE_ERRORINESPERADO, body));
        }catch (Exception e){
            logger.log(Level.SEVERE, "Error al seleccionar empresa. user={0}, tenant={1}, detalle={2}",
                    new Object[]{TenantContext.getCurrentUser(), TenantContext.getCurrentTenant(), e.getMessage()});
            return ResponseEntity.badRequest().body(new RespuestaAPI<>(CODIGO_ERRORINESPERADO, e.getMessage(), null));
        }
    }

    /**
     * Encargado de obtener los permisos de un usuario por medio de su id_usuario_general.
     */
    @GetMapping ("/obtener-permisos")
    public ResponseEntity<?> obtenerPermisos(){
        try{
            Map<String,Object> body = sessionService.getPermisosRedis(TenantContext.getCurrentUser());
            return ResponseEntity.ok().body(body);
        }catch (Exception e){
            logger.log(Level.SEVERE,e.getMessage(),e);
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(e.getMessage());
        }
    }
}