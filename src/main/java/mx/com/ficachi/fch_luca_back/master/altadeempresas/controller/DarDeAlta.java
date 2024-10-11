package mx.com.ficachi.fch_luca_back.master.altadeempresas.controller;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import mx.com.ficachi.fch_luca_back.master.altadeempresas.service.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping ( "/fch-luca/alta-empresas" )
public class DarDeAlta {

    @Autowired
    private final PersonaMoralService personaMoralService;
    @Autowired
    private final PersonaFisicaService personaFisicaService;
    @Autowired
    private final PersonaService personaService;
    @Autowired
    private final GrupoEmpresaService grupoEmpresaService;

    public DarDeAlta(PersonaMoralService personaMoralService, PersonaFisicaService personaFisicaService, PersonaService personaService, GrupoEmpresaService grupoEmpresaService) {
        this.personaMoralService = personaMoralService;
        this.personaFisicaService = personaFisicaService;
        this.personaService = personaService;
        this.grupoEmpresaService = grupoEmpresaService;
    }

    @PostMapping("/darDeAltaMoral")
    public ResponseEntity<?> darDeAltaMoral(@RequestBody String request) {
        Integer res = null;
        Integer res2 = null;
        try {
            ObjectMapper objectMapper = new ObjectMapper();
            res = personaService.darDeAltaPersona("moral", request);
            if( res == 0 ){
                res2 = personaMoralService.darDeAltaPersonaMoral(
                        personaService.obtenerIdPersona(
                                objectMapper.readTree(request).get("persona").get("nombre-comercial").asText()),
                        request);
            }
        } catch ( Exception e ) {
            return ResponseEntity.badRequest().body("No se guardo correctamente persona: " + res + "\n" + "moral: " + res2 + "\n" + e);
        }

        if ( res == 0 && res2 == 0 ) {
            return ResponseEntity.ok().body("Se guardo con éxito");
        } else {
            return ResponseEntity.badRequest().body("No se guardo correctamente \npersona: " + res + "\nmoral:" + res2 +"\n");
        }
    }

    @PostMapping("/darDeAltaFisica")
    public ResponseEntity<?> darDeAltaFisica(@RequestBody String request) {
        Integer res = null;
        Integer res2 = null;
        try {
            ObjectMapper objectMapper = new ObjectMapper();
            res = personaService.darDeAltaPersona("fisica", request);
            if( res == 0 ){
                res2 = personaFisicaService.darDeAltaPersonaFisica(
                        personaService.obtenerIdPersona(
                                objectMapper.readTree(request).get("persona").get("nombre-comercial").asText()),
                        request);
            }
        } catch (Exception e) {
            return ResponseEntity.badRequest().body( "Error inesperado No se guardo correctamente persona: " + res + "\n" +
                    "fisica: " + res2 + "\n" + e );
        }

        if (res == 0 && res2 == 0) {
            return ResponseEntity.ok().body("Se guardo con éxito");
        } else {
            return ResponseEntity.badRequest().body( "Error tipo de datos no se guardo correctamente \npersona: "
                    + res + "\n" + "fisica:" + res2 +"\n");
        }
    }

    @PostMapping("/darDeAltaGrupo")
    public ResponseEntity<?> darDeAltaGrupo(@RequestParam String nombreGrupo, @RequestParam int estatus) {
        int res = 0;
        try {
            res = grupoEmpresaService.darDeAltaGrupo(nombreGrupo, estatus);
            if( res == 0 ) {
                return ResponseEntity.ok().body("Se guardo con éxito");
            }return ResponseEntity.badRequest().body("No se guardo correctamente "+res+"\n");
        }catch (Exception e) {
            return ResponseEntity.badRequest().body("No se guardo correctamente "+res+"\n"+e);
        }
    }

    @GetMapping("/obtenerGrupo")
    public ResponseEntity <?> obtnerGrupo ( @RequestParam Long idCliente ){
        List<Map<String, Object>> grupo = new ArrayList<Map<String, Object>>();
        grupo = grupoEmpresaService.obtenerUnGrupoDeUnaEmpresa( idCliente );
        return ( !grupo.isEmpty() )?ResponseEntity.ok().body( grupo ) : ResponseEntity.badRequest().body( "Error al consultar los grupos" );
    }
}
