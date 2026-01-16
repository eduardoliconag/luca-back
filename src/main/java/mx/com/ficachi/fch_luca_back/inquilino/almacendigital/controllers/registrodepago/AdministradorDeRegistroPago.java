package mx.com.ficachi.fch_luca_back.inquilino.almacendigital.controllers.registrodepago;
import static mx.com.ficachi.fch_luca_back.master.seleccionempresa.utilities.Constantes.*;

import com.fasterxml.jackson.core.JsonProcessingException;
import jakarta.servlet.http.HttpServletRequest;
import mx.com.ficachi.fch_luca_back.inquilino.almacendigital.services.registrodepago.RegistroPagoService;
import mx.com.ficachi.fch_luca_back.inquilino.almacendigital.utilities.PeticionHTTP;
import mx.com.ficachi.fch_luca_back.master.altadeempresas.permisos.ConsultaDePermisos;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.logging.Level;
import java.util.logging.Logger;



@RestController
@RequestMapping("/fch-luca/almacen-digital/registro-pago")
public class AdministradorDeRegistroPago {

    private final RegistroPagoService registroPagoService;
    private final PeticionHTTP peticionHTTP;
    private final ConsultaDePermisos consultaDePermisos;

    Logger logger = Logger.getLogger(AdministradorDeRegistroPago.class.getName());

    public AdministradorDeRegistroPago(RegistroPagoService registroPagoService,
                                       PeticionHTTP peticionHTTP,
                                       ConsultaDePermisos consultaDePermisos) {
        this.registroPagoService = registroPagoService;
        this.peticionHTTP = peticionHTTP;
        this.consultaDePermisos = consultaDePermisos;
    }

    /**
     * Metodo el cual obtiene la lista paginada de los XML que se usaran en Registro de Pago
     * @param filtros Es un map con los filtros para la busqueda
     * @return retorna la lista
     */
    @PutMapping("/obtener-lista-xml")
    public ResponseEntity<?> obtenerXmls(@RequestBody String filtros, HttpServletRequest request) {
        logger.log(Level.INFO, "/obtener-lista-xml");
        if (filtros.isEmpty())
            return ResponseEntity.status(HttpStatus.NOT_ACCEPTABLE).body(MAP_ERROR_VACIO);
        try {
            return ResponseEntity.ok().body(registroPagoService.obtenerListaXML(filtros, request));
        } catch (Exception e) {
            logger.log(Level.SEVERE, e.getMessage(), e);
            return ResponseEntity.badRequest().body(Map.of(KEY_ESTATUS, CODIGO_ERRORINESPERADO, KEY_ERROR,
                    e.getMessage(), KEY_RESULTADO, Collections.emptyList()));
        }
    }

    @PostMapping("/cambiar-estatus-xml")
    public ResponseEntity<?> cambiarEstatusXML(@RequestBody Map<String, Object> json,
                                               HttpServletRequest request) {
    logger.log(Level.INFO, "/cambiar-estatus-xml");
        try {
            Long id = json.get("idXMLCambiarEstatus") == null ? null : Long.valueOf(json.get("idXMLCambiarEstatus").toString());
            Integer estatus = Integer.parseInt(json.get("estatus").toString());
            if (estatus >4 || estatus < 0) {
                return ResponseEntity.status(HttpStatus.FORBIDDEN).body(Map.of(
                        KEY_ESTATUS, CODIGO_SNFORMATO, KEY_MENSAJE, "El estatus debe de ser 0, 1, 2, 3 o 4"));
            }
//            String accion = "";
//            switch (estatus) {
//                case 0 -> accion = CADENA_CANCELAR;
//                case 1 -> accion = CADENA_VIGENTE;
//                case 2 -> accion = CADENA_DESCARTAR;
//                case 3 -> accion = CADENA_VERIFICAR;
//                case 4 -> accion = CADENA_DESCARTARYCANCELAR;
//            }
//            boolean permisoAcceso = consultaDePermisos.permisoAccesoConsultaAlmacenDigital(CADENA_ALMACENDIGITAL, CADENA_IDENTIFICACIONXML, accion);
//            if(!permisoAcceso){
//                Map<String, Object> body = new HashMap<>();
//                body.put(KEY_ESTATUS, CODIGO_SNPERMISOS);
//                body.put(KEY_MENSAJE, MENSAJE_ERROR_PERMISOS);
//                return ResponseEntity.status(HttpStatus.FORBIDDEN).body(body);
//            }
            return peticionHTTP.ejecutarPeticionHttp(() ->
                    registroPagoService.cambiarStatusRedis(id, estatus,request)
            );
        } catch (Exception e) {
            logger.log(Level.SEVERE, "Error en cambio de estatus masivo.", e);
            return ResponseEntity.badRequest().body(Map.of(KEY_ESTATUS, CODIGO_ERRORINESPERADO, KEY_MENSAJE,  "Fallo al castear", KEY_ERROR, e.getMessage()));
        }
    }


    @GetMapping("/obtener-cuentas-bancarias")
    public ResponseEntity<?> obtenerCuentasBancarias(@RequestParam("page") Integer page) {
        logger.log(Level.INFO, "/obtener-cuentas-bancarias");
        try {
            return ResponseEntity.ok().body(registroPagoService.obtenerCuentasBancarias(page));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of(KEY_ERROR, e.getMessage()));
        }
    }


    @PostMapping("/guardar-cambios")
    public ResponseEntity<?> guardarCambios(@RequestBody List<Map<String, Object>> cambios) {
        logger.log(Level.INFO, "/guardar-cambios");
        if (cambios.isEmpty())
            return ResponseEntity.status(HttpStatus.NOT_ACCEPTABLE).body(MAP_ERROR_VACIO);


        try {
            return peticionHTTP.ejecutarPeticionHttp(() -> registroPagoService.guardarCambios(cambios));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of(KEY_ERROR, e.getMessage()));
        }
    }

























}