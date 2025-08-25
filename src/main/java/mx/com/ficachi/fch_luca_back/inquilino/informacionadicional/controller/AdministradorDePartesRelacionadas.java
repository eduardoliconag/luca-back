package mx.com.ficachi.fch_luca_back.inquilino.informacionadicional.controller;

import mx.com.ficachi.fch_luca_back.inquilino.informacionadicional.services.ParteRelacionadaService;
import mx.com.ficachi.fch_luca_back.master.altadeempresas.permisos.ConsultaDePermisos;
import org.json.JSONException;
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
@RequestMapping( "/fch-luca/parte-relacionada" )
public class AdministradorDePartesRelacionadas {

    private final ParteRelacionadaService parteRelacionadaServ;
    private final ConsultaDePermisos consultaDePermisos;
    Logger logger = Logger.getLogger(AdministradorDePartesRelacionadas.class.getName());
    @Autowired
    public AdministradorDePartesRelacionadas(ParteRelacionadaService parteRelacionadaServ,
                                             ConsultaDePermisos consultaDePermisos) {
        this.parteRelacionadaServ = parteRelacionadaServ;
        this.consultaDePermisos = consultaDePermisos;
    }

    /**
     * Permite dar de alta una parte relacionada usando los datos dados.
     * @param datos Información necesaria que se validará para el alta.
     */
    @PostMapping("/alta-parte-relacionada")
    public ResponseEntity<?> altaParteRelacionada(@RequestBody String datos) {
        boolean permisoAcceso = consultaDePermisos.permisoAccesoConsulta(CADENA_CONFIGURACION, CADENA_PARTES_RELACIONADAS, CADENA_CREAR);
        if(!permisoAcceso){
            Map<String, Object> body = new HashMap<>();
            body.put(KEY_ESTATUS, CODIGO_SNPERMISOS);
            body.put(KEY_MENSAJE, MENSAJE_ERROR_PERMISOS);
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(body);
        }
        Map<String, Object> body = new HashMap<>();
        try {
            JSONObject json = new JSONObject(datos);
            String tip = json.getString("tipo").toLowerCase();
            String rfc = json.getString("rfc").trim().toUpperCase();

            if (tip.equals("f")) {
                String nombre = json.getString("nombre").trim();
                String nombres = json.isNull(CADENA_NOMBRES) || json.getString(CADENA_NOMBRES).isBlank() ? null :
                        json.getString(CADENA_NOMBRES).trim();
                String primerA = json.getString("primerA").trim();
                String segundoA = json.isNull(CADENA_SEGUNDO_A) || json.getString(CADENA_SEGUNDO_A).isBlank() ? null :
                        json.getString(CADENA_SEGUNDO_A).trim();
                body = parteRelacionadaServ.darDeAltaParteRelacionadaFisica(nombre, nombres, primerA, segundoA, rfc);
            } else {
                Long idRS = json.getLong("idRS");
                String razonS = json.getString("razonS").trim();
                body = parteRelacionadaServ.darDeAltaParteRelacionadaMoral(idRS, razonS, rfc);
            }
        } catch (JSONException e){
            body.put(CADENA_ESTADO, 5);
            return ResponseEntity.badRequest().body(body);
        }
        if(body.get(CADENA_ESTADO).equals(0)){
            return ResponseEntity.ok(body);
        }
        return ResponseEntity.badRequest().body(body);
    }

    /**
     * Permite obtener una lista con las partes relacionadas pertenecientes a la empresa acutal.
     * @param nombre Cadena que se compara con los nombres para filtrar los resultados.
     * @param rfc Cadena que se compara con los rfc de las demás partes para filtrar los resultados.
     * @param elementos Número de elementos por pagina.
     */
    @GetMapping("/obtener-partes-relacionadas")
    public ResponseEntity<?> obtenerPartesRelacionadas(@RequestParam String nombre, @RequestParam String rfc,
                                           @RequestParam int pagina, @RequestParam int elementos) {
        return ResponseEntity.ok().body(parteRelacionadaServ.obtenerPartesRelacionadas(nombre, rfc, pagina, elementos));
    }

    /**
     * Retorna la información de una parte relacionada por medio de su identificador.
     * @param id Identificador de la parte relacionada a consultar.
     */
    @GetMapping ("/obtener-parte-relacionada")
    public ResponseEntity<?> obtenerParteRelacionada(@RequestParam Long id){
        try{
            Map<String,Object> parteR = parteRelacionadaServ.obtenerParteRelacionada(id);

            if(!parteR.isEmpty()) {
                return ResponseEntity.ok().body(parteR);
            }
            Map<String,Object> body = new HashMap<>();

            body.put(CADENA_ESTADO,4);
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(body);
        }catch (Exception e){
            logger.log(Level.SEVERE,e.getMessage(),e);
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    /**
     * Permite editar una parte relacionada.
     * @param datos Información necesaria para hacer la actualización.
     */
    @PostMapping("/actualizar-parte-relacionada")
    public ResponseEntity<?> editarParteRelacionada(@RequestBody String datos) {
        boolean permisoAcceso = consultaDePermisos.permisoAccesoConsulta(CADENA_CONFIGURACION, CADENA_PARTES_RELACIONADAS, CADENA_EDITAR);
        if(!permisoAcceso){
            Map<String, Object> body = new HashMap<>();
            body.put(KEY_ESTATUS, CODIGO_SNPERMISOS);
            body.put(KEY_MENSAJE, MENSAJE_ERROR_PERMISOS);
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(body);
        }
        JSONObject json = new JSONObject(datos);

        Map<String, Object> body = parteRelacionadaServ.actualizarParteRelacionada(json);
        if(body.get(CADENA_ESTADO).equals(0)){
            return ResponseEntity.ok(body);
        }
        return ResponseEntity.badRequest().body(body);
    }

    /**
     * Permite eliminar una parte relacionada.
     *  @param request Cadena que contiene el identificador de la parte relacionada a eliminar.
     */
    @DeleteMapping("/eliminar-parte-relacionada")
    public ResponseEntity<?> eliminarParteRelacionada(@RequestBody String request) {
        boolean permisoAcceso = consultaDePermisos.permisoAccesoConsulta(CADENA_CONFIGURACION, CADENA_PARTES_RELACIONADAS, CADENA_ELIMINAR);
        if(!permisoAcceso){
            Map<String, Object> body = new HashMap<>();
            body.put(KEY_ESTATUS, CODIGO_SNPERMISOS);
            body.put(KEY_MENSAJE, MENSAJE_ERROR_PERMISOS);
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(body);
        }
        JSONObject json = new JSONObject(request);
        Long id = json.getLong("id");
        Map<String, Object> body = parteRelacionadaServ.eliminarParteRelacionada(id);
        if(body.get(CADENA_ESTADO).equals(0)){
            return ResponseEntity.ok(body);
        }
        return ResponseEntity.badRequest().body(body);
    }

}