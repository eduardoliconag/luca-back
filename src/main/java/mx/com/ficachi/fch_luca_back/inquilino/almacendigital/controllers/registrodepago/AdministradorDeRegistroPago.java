package mx.com.ficachi.fch_luca_back.inquilino.almacendigital.controllers.registrodepago;
import static mx.com.ficachi.fch_luca_back.master.seleccionempresa.utilities.Constantes.*;

import com.fasterxml.jackson.core.JsonProcessingException;
import jakarta.servlet.http.HttpServletRequest;
import mx.com.ficachi.fch_luca_back.inquilino.almacendigital.entities.GuardadoRegistroPagoDTO;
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
    @PutMapping("/obtener-pagos")
    public ResponseEntity<?> obtenerXmls(@RequestBody String filtros, HttpServletRequest request) {
        logger.log(Level.INFO, "/obtener-pagos");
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
    public ResponseEntity<?> guardarCambios(@RequestBody GuardadoRegistroPagoDTO guardadoRegistroPagoDTO, HttpServletRequest request) {
        logger.log(Level.INFO, "/guardar-cambios");
        if (guardadoRegistroPagoDTO == null)
            return ResponseEntity.status(HttpStatus.NOT_ACCEPTABLE).body(MAP_ERROR_VACIO);
        try {
            Map<String, Object> respuesta = registroPagoService.guardarCambios(guardadoRegistroPagoDTO);

            int contadorErrores = 0;
            boolean existeError = false;
            for (Object valor : respuesta.values()) {
                if (valor instanceof Map) {
                    @SuppressWarnings("unchecked")
                    Map<String, Object> detalle = (Map<String, Object>) valor;

                    Integer estatus = (Integer) detalle.get("estatus");

                    if (estatus != null && estatus != 0) {
                        existeError = true;
                        contadorErrores++;
                    }
                }
            }
            logger.log(Level.INFO, respuesta.toString());

            if (contadorErrores == 4){
                return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(respuesta);
            }
            if (existeError) {
                return ResponseEntity.status(HttpStatus.MULTI_STATUS).body(respuesta);
            } else {
                return ResponseEntity.ok().body(respuesta);
            }



        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of(KEY_ERROR, e.getMessage()));
        }
    }

























}