package mx.com.ficachi.fch_luca_back.master.seleccionempresa.controllers;

import mx.com.ficachi.fch_luca_back.master.login.entities.Usuario;
import mx.com.ficachi.fch_luca_back.master.login.repositories.UsuarioRepository;
import mx.com.ficachi.fch_luca_back.master.multitenant.config.DataSourceConfig;
import mx.com.ficachi.fch_luca_back.master.multitenant.config.TenantRoutingDataSource;
import mx.com.ficachi.fch_luca_back.master.multitenant.models.entities.TenantContext;
import mx.com.ficachi.fch_luca_back.master.multitenant.services.TenantService;
import mx.com.ficachi.fch_luca_back.master.seleccionempresa.services.EmpresaService;
import mx.com.ficachi.fch_luca_back.master.seleccionempresa.utilities.UsuarioActual;
import org.apache.coyote.Response;
import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpMessage;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import javax.sql.DataSource;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping( "/fch-luca")
public class EmpresaController {

    @Autowired
    EmpresaService empresaService;

    @Autowired
    private TenantService tenantService;

    @Autowired
    private UsuarioRepository consultaUsuario;

    @Autowired
    private UsuarioActual usuarioActual;


    /**
     * Regresa una lista de empresas
     * @param correo el correo del usuario del cuál planea buscarse las empresas
     * @return retorna una lista con el nombre y la url relacionadas al correo  si es encuentra el usuario sino,un manda un BAD_REQUEST
     */
    @GetMapping ("/obtener-empresas")
    ResponseEntity<?> obtenerEmpresas(@RequestParam String correo ){
        List<Map<String,Object>> status = empresaService.obtenerEmpresas(correo);
        return(!status.isEmpty() ) ? ResponseEntity.ok().body(status)
            : ResponseEntity.badRequest().body("No se encuentra el usuario");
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
    ResponseEntity<?> seleecionarEmpresa ( @RequestBody String url){

        try {
            JSONObject urltemp=new JSONObject(url);
            tenantService.changeTenant(urltemp.getString("url"));
            return ResponseEntity.ok().body("url a la que se va a conectar "+url);
        }catch (Exception e){
            return ResponseEntity.badRequest().body("No se pudo conectar");
        }
    }

}
