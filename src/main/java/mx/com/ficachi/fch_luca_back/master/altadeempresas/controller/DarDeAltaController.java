package mx.com.ficachi.fch_luca_back.master.altadeempresas.controller;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import mx.com.ficachi.fch_luca_back.master.altadeempresas.entities.*;
import mx.com.ficachi.fch_luca_back.master.altadeempresas.service.*;
import mx.com.ficachi.fch_luca_back.master.seleccionempresa.entities.Empresa;
import mx.com.ficachi.fch_luca_back.master.seleccionempresa.services.EmpresaService;
import org.apache.coyote.Response;
import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping ( "/fch-luca/alta-empresas" )
public class DarDeAltaController {

    @Autowired
    private final MoralService moralService;
    @Autowired
    private final FisicaService fisicaService;
    @Autowired
    private final PersonaService personaService;
    @Autowired
    private final GrupoService grupoService;
    @Autowired
    private final EmpresaService empresaService;
    @Autowired
    private final RegimenFiscalService regimenFiscalService;

    public DarDeAltaController(MoralService moralService, FisicaService fisicaService, PersonaService personaService, GrupoService grupoService, EmpresaService empresaService, TipoRegimenService tipoRegimenService, RegimenFiscalService regimenFiscalService) {
        this.moralService = moralService;
        this.fisicaService = fisicaService;
        this.personaService = personaService;
        this.grupoService = grupoService;
        this.empresaService = empresaService;
        this.regimenFiscalService = regimenFiscalService;
    }


    /**
     * Da de alta a una persona Moral
     *
     * @param request Pide un JSON con los siguientes datos:
     *                "persona":{"nombreComercial"}, (Str)
     *                "fisica":{"nombre","nombres","primerApellido","segundoApellido"}, (Str,Str,Str,Str)
     *                "grupo":{"nombreGrupo"}, (Str)
     *                "empresa":{"fechaOperacion","fechaUso"},(yyyy-mm-dd, yyyy-mm-dd)
     *                "regimenFiscal":{"idTipoRegimen"},(Integer)
     *                "usuario":{"correo"}(Usuario)
     *
     * @return envia un mensaje del estado de la alta, si se guarda correctamente mandará un "Se guardo con éxito"
     */
    @PostMapping("/dar-de-alta-moral")
    public ResponseEntity<?> darDeAltaMoral(@RequestBody String request) {
        Integer res = null;
        Integer res2 = null;
        Integer res3 = null;
        try {
            JSONObject jsonObject = new JSONObject(request);
            ObjectMapper objectMapper = new ObjectMapper();
            Persona persona = objectMapper.readValue(jsonObject.getJSONObject("persona").toString(), Persona.class);
            Moral moral = objectMapper.readValue(jsonObject.getJSONObject("moral").toString(), Moral.class);
            Grupo grupo = grupoService.buscarGrupoPorNombreGrupo(
                    objectMapper.readTree(request).get("grupo").get("nombreGrupo").asText());
            Empresa empresa = objectMapper.readValue(jsonObject.getJSONObject("empresa").toString(),Empresa.class);
            String correo = objectMapper.readTree(request).get("usuario").get("correo").asText();
            RegimenFiscal regimenFiscal = objectMapper.readValue(
                    jsonObject.getJSONObject("regimenFiscal").toString(),RegimenFiscal.class);
            res = personaService.comprobarPersona(persona);
            persona.setTipo("moral");
            res2 = moralService.comprobarMoral(moral);
            res3 = empresaService.comprobarFechas(empresa);
            if( res == 0 && res2 == 0 && res3 == 0 ) {
                personaService.guardarPersona(persona);
                moral.setIdPersona(persona.getIdPersona());
                moralService.guardarMoral(moral);
                empresa.setIdPersona(persona.getIdPersona());
                empresa.setIdCliente(empresaService.obtenerIdClientePorCorreo(correo));
                empresa.setUrl("fch-luca_"+persona.getRfc());
                empresaService.guardarEmpresa(empresa);
                grupoService.asignarGrupoEmpresa(grupo,empresa);
                regimenFiscalService.guardarRegimenFiscal(regimenFiscal,persona);
                return ResponseEntity.ok().body("Se guardo con éxito");
            }return ResponseEntity.badRequest().body("Error tipo de datos no se guardo correctamente\nres: " + res + "\n" +
                    "res2: " + res2 + "\nres3: "+res3+"\n");
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Error inesperado No se guardo correctamente persona: " + res + "\n" +
                    "res2: " + res2 + "\nres3: "+res3+"\n" + e);
        }
    }

    /**
     * Da de alta a una persona fisica
     *
     * @param request Pide un JSON con los siguientes datos:
     *                "persona":{"nombreComercial"}, (Str)
     *                "fisica":{"nombre","nombres","primerApellido","segundoApellido"}, (Str,Str,Str,Str)
     *                "grupo":{"nombreGrupo"}, (Str)
     *                "empresa":{"fechaOperacion","fechaUso"},(yyyy-mm-dd, yyyy-mm-dd)
     *                "regimenFiscal":{"idTipoRegimen"},(Integer)
     *                "usuario":{"correo"}(Usuario)
     *
     * @return envia un mensaje del estado de la alta, si se guarda correctamente mandará un "Se guardo con éxito"
     */
    @PostMapping("/dar-de-alta-fisica")
    public ResponseEntity<?> darDeAltaFisica(@RequestBody String request) {
        Integer res = null;
        Integer res2 = null;
        Integer res3 = null;
        try {
            JSONObject jsonObject = new JSONObject(request);
            ObjectMapper objectMapper = new ObjectMapper();
            Persona persona = objectMapper.readValue(jsonObject.getJSONObject("persona").toString(), Persona.class);
            Fisica fisica = objectMapper.readValue(jsonObject.getJSONObject("fisica").toString(), Fisica.class);
            Grupo grupo = grupoService.buscarGrupoPorNombreGrupo(
                    objectMapper.readTree(request).get("grupo").get("nombreGrupo").asText());
            Empresa empresa = objectMapper.readValue(jsonObject.getJSONObject("empresa").toString(),Empresa.class);
            String correo = objectMapper.readTree(request).get("usuario").get("correo").asText();
            RegimenFiscal regimenFiscal = objectMapper.readValue(
                    jsonObject.getJSONObject("regimenFiscal").toString(),RegimenFiscal.class);
            res = personaService.comprobarPersona(persona);
            persona.setTipo("fisica");
            res2 = fisicaService.comprobarFisica (fisica);
            res3 = empresaService.comprobarFechas(empresa);
            if( res == 0 && res2 == 0 && res3 == 0 ) {
                personaService.guardarPersona(persona);
                fisica.setIdPersona(persona.getIdPersona());
                fisicaService.guardarFisica(fisica);
                empresa.setIdPersona(persona.getIdPersona());
                empresa.setIdCliente(empresaService.obtenerIdClientePorCorreo(correo));
                empresa.setUrl("fch-luca_"+persona.getRfc());
                empresaService.guardarEmpresa(empresa);
                grupoService.asignarGrupoEmpresa(grupo,empresa);
                regimenFiscalService.guardarRegimenFiscal(regimenFiscal,persona);
                return ResponseEntity.ok().body("Se guardo con éxito");
            }return ResponseEntity.badRequest().body("Error tipo de datos no se guardo correctamente\nres: " + res + "\n" +
                    "res2: " + res2 + "\nres3: "+res3+"\n");
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Error inesperado No se guardo correctamente persona: " + res + "\n" +
                    "res2: " + res2 + "\nres3: "+res3+"\n" + e);
        }

    }

    /**
     * Comprueba que el grupo coincida con los patrones establecidos
     * @param nombreGrupo pide el nombre del grupo el cuál comprueba que este bien
     * @return regresa un mensaje ya sea de error o de que el nombre es correcto, con el contenido de la respuesta
     * 0 si pasa de manera correcta
     * 3 si ya existe ese nombre
     * 2 si el patron no coincide con el patron
     * 1 si el nombre esta vacio o tiene solo espacios en blanco
     */
    @GetMapping ("/comprobar-grupo")
    public ResponseEntity<?> comprobargrupo(@RequestParam String nombreGrupo) {
        int res = grupoService.comprobarGrupo(nombreGrupo);
        Map<String, Integer> body = new HashMap<String, Integer>();
            if (res == 0) {
                body.put("coorecto", res);
                return ResponseEntity.ok().body(body);
            }
            body.put("error",res);
            return ResponseEntity.badRequest().body(body);
    }

    /**
     * Permite obtener los grupos que le corresponden a un correo
     * @param correo el correo del usuario con el que se buscaran los grupos
     * @return retorna una lista de grupos
     */
    @GetMapping ("/obtener-grupos")
    public ResponseEntity <?> obtenerGrupos(@RequestParam String correo){
        List<Map<String, Object>> listagrupos = grupoService.obtenerGrupo(correo);
        return(listagrupos.isEmpty())?ResponseEntity.badRequest().body("No hay grupos")
                :ResponseEntity.ok().body(listagrupos);

    }


}
