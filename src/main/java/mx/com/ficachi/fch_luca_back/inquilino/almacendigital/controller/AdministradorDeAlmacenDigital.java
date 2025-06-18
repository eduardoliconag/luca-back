package mx.com.ficachi.fch_luca_back.inquilino.almacendigital.controller;

import mx.com.ficachi.fch_luca_back.inquilino.almacendigital.services.AlmacenDigitalService;
import mx.com.ficachi.fch_luca_back.inquilino.almacendigital.services.DetallesXMLService;
import org.json.JSONObject;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Collections;
import java.util.Map;
import java.util.logging.Level;
import java.util.logging.Logger;

import static mx.com.ficachi.fch_luca_back.master.seleccionempresa.utilities.Constantes.*;

@RestController
@RequestMapping( "/fch-luca/almacen-digital" )
public class AdministradorDeAlmacenDigital {

    private final AlmacenDigitalService almacenDigitalServ;
    private final DetallesXMLService detallesXMLService;

    Logger logger = Logger.getLogger(AdministradorDeAlmacenDigital.class.getName());

    public AdministradorDeAlmacenDigital(AlmacenDigitalService almacenDigitalServ, DetallesXMLService detallesXMLService) {
        this.almacenDigitalServ = almacenDigitalServ;
        this.detallesXMLService = detallesXMLService;
    }

    @GetMapping("/obtener-lista-xml")
    public ResponseEntity<?> obtenerXmls(@RequestBody String filtros) {

        try {
            JSONObject jsonFiltros = new JSONObject(filtros);
            Map<String, Object> resultado = almacenDigitalServ.validarFiltrosCFDIs(jsonFiltros);

            if(resultado.get(KEY_ESTATUS).equals(CODIGO_EXITO) && !resultado.containsKey(KEY_ERROR)){

                return ResponseEntity.ok().body(detallesXMLService.obtenerDetallesXML(filtros).getContent());
            }

            return ResponseEntity.badRequest().body(resultado);
        } catch (Exception e){
            logger.log(Level.SEVERE,e.getMessage(), e);
            return ResponseEntity.badRequest().body(Map.of(KEY_ESTATUS, CODIGO_ERRORINESPERADO, KEY_ERROR,
                    e.getMessage(), KEY_RESULTADO, Collections.emptyList()));
        }
    }



}