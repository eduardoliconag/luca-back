package mx.com.ficachi.fch_luca_back.inquilino.almacendigital.controllers.registrodepago;
import static mx.com.ficachi.fch_luca_back.master.seleccionempresa.utilities.Constantes.*;

import jakarta.servlet.http.HttpServletRequest;
import mx.com.ficachi.fch_luca_back.inquilino.almacendigital.services.registrodepago.RegistroPagoService;
import mx.com.ficachi.fch_luca_back.inquilino.almacendigital.utilities.PeticionHTTP;
import mx.com.ficachi.fch_luca_back.master.altadeempresas.permisos.ConsultaDePermisos;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Collections;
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




}
