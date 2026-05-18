package mx.com.ficachi.fch_luca_back.inquilino.almacendigital.controllers.registrodepago;
import static mx.com.ficachi.fch_luca_back.master.seleccionempresa.utilities.Constantes.*;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import mx.com.ficachi.fch_luca_back.inquilino.almacendigital.entities.dtos.GuardadoRegistroPagoDTO;
import mx.com.ficachi.fch_luca_back.inquilino.almacendigital.services.registrodepago.RegistroPagoService;
import mx.com.ficachi.fch_luca_back.inquilino.almacendigital.utilities.PeticionHTTP;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.logging.Level;
import java.util.logging.Logger;



@RestController
@RequestMapping("/fch-luca/almacen-digital/registro-pago")
public class AdministradorDeRegistroPago {

    private final RegistroPagoService registroPagoService;
    private final PeticionHTTP peticionHTTP;

    private static final String ESTATUS = "estatus";

    Logger logger = Logger.getLogger(AdministradorDeRegistroPago.class.getName());

    public AdministradorDeRegistroPago(RegistroPagoService registroPagoService,
                                       PeticionHTTP peticionHTTP) {
        this.registroPagoService = registroPagoService;
        this.peticionHTTP = peticionHTTP;
    }

    /**
     * Metodo el cual obtiene la lista paginada de los XML que se usaran en Registro de Pago
     * @param filtros Es un map con los filtros para la busqueda
     * @return retorna la lista
     */
    @Tag(name = "obtener-pagos")
    @Operation(
            summary = "Devuelve la lista principal de Registro de Pago",
            description = "Recibe un JSON serializado dentro de un String con filtros como ejercicio, periodo, estatus y page",
            requestBody = @io.swagger.v3.oas.annotations.parameters.RequestBody(
                    required = true,
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(
                                    type = "string",
                                    example = "{\"emisor\":null,\"uso\":null,\"forma\":null,\"page\":0}"
                            )
                    )
            )
    )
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


    /**
     * Devuelve un page de las cuentas bancarias del usuario
     * @param page numero de pagina
     * @return cuentas bancarias
     */
    @Tag(name = "obtener-cuentas-bancarias")
    @Operation(
            summary = "Devuelve la lista de Cuentas Bancarias ",
            description = "Consulta que no tiene ",
            parameters = {
                    @Parameter(name = "page", description = "Página de resultados", example = "0")
            }
    )
    @GetMapping("/obtener-cuentas-bancarias")
    public ResponseEntity<?> obtenerCuentasBancarias(@RequestParam("page") Integer page) {
        logger.log(Level.INFO, "/obtener-cuentas-bancarias");
        try {
            return ResponseEntity.ok().body(registroPagoService.obtenerCuentasBancarias(page));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of(KEY_ERROR, e.getMessage()));
        }
    }


    /**
     * Guarda los cambios realizados en el cliente, se recibe un JSON con secciones, permitiendo estructurar correctamente cada accion
     * Hay 4 acciones en total en el sub-modulo:
     * 1. Alta de abono
     * 2. Cambio de cuenta bancaria
     * 3. Cambio de estatus
     * 4. Vinculacion de cfdis
     * @param guardadoRegistroPagoDTO Mapeado especial para el guardado del sub-modulo
     * @return mapa multiestado que devuelve el estado de cada accion
     */
    @Tag(name = "guardar-cambios")

    @PostMapping("/guardar-cambios")
    public ResponseEntity<Map<String, Object>> guardarCambios(@RequestBody GuardadoRegistroPagoDTO guardadoRegistroPagoDTO, HttpServletRequest request) {
        logger.log(Level.INFO, "/guardar-cambios");
        if (guardadoRegistroPagoDTO == null)
            return ResponseEntity.status(HttpStatus.NOT_ACCEPTABLE).body(MAP_ERROR_VACIO);
        try {
            Map<String, Object> respuesta = registroPagoService.guardarCambios(guardadoRegistroPagoDTO);
            respuesta = registroPagoService.calcularSaldo(respuesta);

            int contadorErrores = 0;
            boolean existeError = false;
            for (Object valor : respuesta.values()) {
                if (valor instanceof Map) {
                    @SuppressWarnings("unchecked")
                    Map<String, Object> detalle = (Map<String, Object>) valor;
                    Integer estatus = (Integer) detalle.get(ESTATUS);
                    if (estatus != null && estatus != 0) {
                        existeError = true;
                        contadorErrores++;
                    }
                }
            }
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

    /**
     * Vinculacion de cfdis
     * Vincula un XML con un abono y elimina el abono existente
     * @param vinculacionDTO Mapeado de los datos a vincular
     * @return mapa multiestado que devuelve el estado de cada accion
     */
    @Tag(name = "vincular-xml")
    @PostMapping("/vincular-xml")
    public ResponseEntity<Map<String, Object>> vincular(@RequestBody GuardadoRegistroPagoDTO.VinculacionDTO vinculacionDTO, HttpServletRequest request) {
        logger.log(Level.INFO, "/vincular-xml");

        if (vinculacionDTO == null)
            return ResponseEntity.status(HttpStatus.NOT_ACCEPTABLE).body(MAP_ERROR_VACIO);

        try {
            Map<String, Object> respuesta = registroPagoService.vincularXML(vinculacionDTO);
            respuesta = registroPagoService.calcularSaldo(respuesta);

            int contadorErrores = 0;
            boolean existeError = false;
            for (Object valor : respuesta.values()) {
                if (valor instanceof Map) {
                    @SuppressWarnings("unchecked")
                    Map<String, Object> detalle = (Map<String, Object>) valor;
                    Integer estatus = (Integer) detalle.get(ESTATUS);
                    if (estatus != null && estatus != 0) {
                        existeError = true;
                        contadorErrores++;
                    }
                }
            }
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

    /**
     * Vinculacion de cfdis
     * Vincula un XML con un abono y elimina el abono existente
     * @param altaAbonoDTO Mapeado especial para el guardado del sub-modulo
     * @return mapa multiestado que devuelve el estado de cada accion
     */
    @Tag(name = "guardar-abono")
    @PostMapping("/guardar-abono")
    public ResponseEntity<Map<String, Object>> guardarAbono(@RequestBody GuardadoRegistroPagoDTO.AltaAbonoDTO altaAbonoDTO, HttpServletRequest request) {
        logger.log(Level.INFO, "/guardar-abono");
        if (altaAbonoDTO == null)
            return ResponseEntity.status(HttpStatus.NOT_ACCEPTABLE).body(MAP_ERROR_VACIO);
        try {
            Map<String, Object> respuesta = registroPagoService.altaAbono(altaAbonoDTO);
            respuesta = registroPagoService.calcularSaldo(respuesta);

            int contadorErrores = 0;
            boolean existeError = false;
            for (Object valor : respuesta.values()) {
                if (valor instanceof Map) {
                    @SuppressWarnings("unchecked")
                    Map<String, Object> detalle = (Map<String, Object>) valor;
                    Integer estatus = (Integer) detalle.get(ESTATUS);
                    if (estatus != null && estatus != 0) {
                        existeError = true;
                        contadorErrores++;
                    }
                }
            }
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

    /**
     * Guarda la relacion entre XML y la cuenta bancaria
     * @param cambioCuentaDTO Mapeado de los datos para el cambio de cuenta
     * @return mapa multiestado que devuelve el estado de cada accion
     */
    @Tag(name = "guardar-cuenta-bancaria")
    @PostMapping("/guardar-cuenta-bancaria")
    public ResponseEntity<Map<String, Object>> cambiarCuentaBancaria(@RequestBody GuardadoRegistroPagoDTO.CambioCuentaDTO cambioCuentaDTO, HttpServletRequest request) {
        logger.log(Level.INFO, "/guardar-cuenta-bancaria");
        if (cambioCuentaDTO == null)
            return ResponseEntity.status(HttpStatus.NOT_ACCEPTABLE).body(MAP_ERROR_VACIO);
        try {
            Map<String, Object> respuesta = registroPagoService.guardarCuentaBancaria(cambioCuentaDTO);
            respuesta = registroPagoService.calcularSaldo(respuesta);

            int contadorErrores = 0;
            boolean existeError = false;
            for (Object valor : respuesta.values()) {
                if (valor instanceof Map) {
                    @SuppressWarnings("unchecked")
                    Map<String, Object> detalle = (Map<String, Object>) valor;
                    Integer estatus = (Integer) detalle.get(ESTATUS);
                    if (estatus != null && estatus != 0) {
                        existeError = true;
                        contadorErrores++;
                    }
                }
            }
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

    /**
     * Elimina la relacion entre XML y la cuenta bancaria
     * @param cambioCuentaDTO Mapeado de los datos para limpiar la cuenta
     * @return mapa multiestado que devuelve el estado de cada accion
     */
    @Tag(name = "limpiar-cuentas-bancarias")
    @PostMapping("/limpiar-cuentas-bancarias")
    public ResponseEntity<Map<String, Object>> cambiarCuentaBancaria(@RequestBody List<GuardadoRegistroPagoDTO.CambioCuentaDTO> cambioCuentaDTO, HttpServletRequest request) {
        logger.log(Level.INFO, "/guardar-cuenta-bancaria");
        if (cambioCuentaDTO == null)
            return ResponseEntity.status(HttpStatus.NOT_ACCEPTABLE).body(MAP_ERROR_VACIO);
        try {
            Map<String, Object> respuesta = registroPagoService.limpiarCuentasBancarias(cambioCuentaDTO);
            respuesta = registroPagoService.calcularSaldo(respuesta);

            int contadorErrores = 0;
            boolean existeError = false;
            for (Object valor : respuesta.values()) {
                if (valor instanceof Map) {
                    @SuppressWarnings("unchecked")
                    Map<String, Object> detalle = (Map<String, Object>) valor;
                    Integer estatus = (Integer) detalle.get(ESTATUS);
                    if (estatus != null && estatus != 0) {
                        existeError = true;
                        contadorErrores++;
                    }
                }
            }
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

    /**
     * Guarda la relacion entre XML y la cuenta bancaria
     * @param cambioEstatusDTO Mapeado de los datos para el cambio de cuenta
     * @return mapa multiestado que devuelve el estado de cada accion
     */
    @Tag(name = "cambiar-estatus")
    @PostMapping("/cambiar-estatus")
    public ResponseEntity<Map<String, Object>> cambiarEstatus(@RequestBody GuardadoRegistroPagoDTO.CambioEstatusDTO cambioEstatusDTO, HttpServletRequest request) {
        logger.log(Level.INFO, "/cambiar-estatus");
        if (cambioEstatusDTO == null)
            return ResponseEntity.status(HttpStatus.NOT_ACCEPTABLE).body(MAP_ERROR_VACIO);
        try {
            Map<String, Object> respuesta = registroPagoService.cambiarEstatusXML(cambioEstatusDTO);
            respuesta = registroPagoService.calcularSaldo(respuesta);

            int contadorErrores = 0;
            boolean existeError = false;
            for (Object valor : respuesta.values()) {
                if (valor instanceof Map) {
                    @SuppressWarnings("unchecked")
                    Map<String, Object> detalle = (Map<String, Object>) valor;
                    Integer estatus = (Integer) detalle.get(ESTATUS);
                    if (estatus != null && estatus != 0) {
                        existeError = true;
                        contadorErrores++;
                    }
                }
            }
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

    /**
     * Metodo para eliminar un abono bajo demanda, al ser eliminacion confirmada, se borra directamente de la DB
     * @param idRegistroPago id del abono a eliminar
     * @return Mapa de estados
     */
    @Tag(name = "eliminar-abono")
    @DeleteMapping("/eliminar-abono")
    public ResponseEntity<?> eliminarAbono(@RequestParam("id_registro_pago") Long idRegistroPago) {
        logger.log(Level.INFO, "/eliminar-abono");
        return peticionHTTP.ejecutarPeticionHttp(() -> registroPagoService.eliminarAbono(idRegistroPago));

    }

























}