package mx.com.ficachi.fch_luca_back.master.seleccionempresa.controllers;

import mx.com.ficachi.fch_luca_back.master.seleccionempresa.services.EmpresaService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpMessage;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping( "/fch-luca")
public class EmpresaController {

    @Autowired
    EmpresaService empresaService;

    /**
     * Regresa una lista de empresas
     * @param correo el correo del usuario del cuál planea buscarse las empresas
     * @return retorna una lista de empresa si se encuentra el usuario sino,un manda un BAD_REQUEST
     */
    @GetMapping ("/obtener-empresas")
    ResponseEntity<?> obtenerEmpresas(@RequestParam String correo ){
        List<Map<String,Object>> status = empresaService.obtenerEmpresas(correo);
        if(!status.isEmpty() ) {
            return ResponseEntity.ok().body(status);
        }else{
            return ResponseEntity.badRequest().body(HttpStatus.BAD_REQUEST);
        }
    }

    /**
     * Este metodo sirve para obtener los años subsecuentes de la fecha de inicio
     * @param url Busca la fecha de operacion en base a la url de la empresa
     * @return Retorna desde el año de Inicio hasta 4 años después de la fecha actual;
     */
    @GetMapping ("/obtener-operacion")
    ResponseEntity<?> obtenerOperacion (@RequestParam String url){
        List<Integer> fechas=new ArrayList<>();
        fechas=empresaService.obtenerOperacion(url);
        if( fechas != null ){
            return ResponseEntity.ok().body(fechas);
        }else{
            return ResponseEntity.badRequest().build();
        }

    }

    /**
     * Devuelve una lista de meses
     * @param url Sirve para obtener el año de operación
     * @param year Sirve para compararlo con el que se encuentra en la base de datos
     * @return Si el año es igual al de la base de datos entrega la lista de meses a partir del mes de fecha de
     * operación del mismo, sino retorna la lista de meses completos.
     */
    @GetMapping ("/obtener-meses")
    ResponseEntity<?> obtenerMeses (@RequestParam String url, @RequestParam int year){
        List< String > meses = empresaService.obtenerPeriodo(url, year);
        if(!meses.isEmpty()) {
            return ResponseEntity.ok().body(meses);
        }else{
            return ResponseEntity.badRequest().body(HttpStatus.BAD_REQUEST);
        }

    }


}
