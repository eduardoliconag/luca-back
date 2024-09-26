package mx.com.ficachi.fch_luca_back.master.seleccionempresa.controllers;

import mx.com.ficachi.fch_luca_back.master.seleccionempresa.entities.Empresa;
import mx.com.ficachi.fch_luca_back.master.seleccionempresa.repositories.EmpresaRespository;
import mx.com.ficachi.fch_luca_back.master.seleccionempresa.services.EmpresaService;
import org.json.simple.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpMessage;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import javax.swing.text.html.parser.Entity;
import java.util.HashMap;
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
        List<Map<String,Object>> status = empresaService.existeCorreo(correo);
        if(!status.isEmpty() ) {
            return ResponseEntity.ok().body(status);
        }else{
            return ResponseEntity.badRequest().body(HttpStatus.BAD_REQUEST);
        }
    }


}
