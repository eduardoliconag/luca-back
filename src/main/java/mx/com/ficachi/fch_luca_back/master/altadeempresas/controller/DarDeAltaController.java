package mx.com.ficachi.fch_luca_back.master.altadeempresas.controller;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import mx.com.ficachi.fch_luca_back.master.altadeempresas.entities.*;
import mx.com.ficachi.fch_luca_back.master.altadeempresas.repositories.TipoRegimenRepository;
import mx.com.ficachi.fch_luca_back.master.altadeempresas.service.*;
import mx.com.ficachi.fch_luca_back.master.seleccionempresa.entities.Empresa;
import mx.com.ficachi.fch_luca_back.master.seleccionempresa.services.EmpresaService;
import mx.com.ficachi.fch_luca_back.master.seleccionempresa.utilities.ComDatosGen;
import org.apache.coyote.Response;
import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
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
    @Autowired
    private final TipoRegimenService tipoRegimenService;

    public DarDeAltaController(MoralService moralService, FisicaService fisicaService, PersonaService personaService, GrupoService grupoService, EmpresaService empresaService, TipoRegimenService tipoRegimenService, RegimenFiscalService regimenFiscalService, TipoRegimenService tipoRegimenSerivice) {
        this.moralService = moralService;
        this.fisicaService = fisicaService;
        this.personaService = personaService;
        this.grupoService = grupoService;
        this.empresaService = empresaService;
        this.regimenFiscalService = regimenFiscalService;
        this.tipoRegimenService = tipoRegimenSerivice;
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
        Integer res = null;//Estos "res" sirven para poder guardar si los valores tienen el formato correcto
        Integer res2 = null;
        Integer res3 = null;
        try {
            JSONObject jsonObject = new JSONObject(request); //Prepara un objeto Json que transforma un String
            ObjectMapper objectMapper = new ObjectMapper();//es el encargado de leer el JSON y tranformarlo en objetos
            Persona persona = objectMapper.readValue(
                    jsonObject.getJSONObject("persona").toString(), Persona.class);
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
                personaService.guardarPersona(persona);//Guarda en la tabla personas
                moralService.guardarMoral(moral, persona); //guarda los valores que son cadenas con una mayúscula al inicio de cada palabra
                empresaService.guardarEmpresa(empresa,correo,persona);//guarda en la tabla empresas
                grupoService.asignarGrupoEmpresa(grupo,empresa);//guarda en la tabla grupos_empresas
                regimenFiscalService.guardarRegimenFiscal(regimenFiscal,persona);//guarda en la tabla de regimenes_fiscales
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
                fisicaService.guardarFisica(fisica,persona);
                empresaService.guardarEmpresa(empresa,correo,persona);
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

    /**
     * verifica que la razon social este bien ingresada
     * @param razonSocial el nombre de la razón social a comparar y verificar que este correcta
     * @return retorna un int con el estado de la comparación, siendo 0 que paso correctamente, siendo 1
     * que el valor esta vacio, 2 que no coincide con el patrón
     */
    @GetMapping ("/comprobar-razon-social")
    public ResponseEntity<?> comprobarRazonSocial(@RequestParam String razonSocial){
        int res = moralService.comprobarRazonSocial(razonSocial);
        return(res == 0) ? ResponseEntity.ok().body(res)
        : ResponseEntity.badRequest().body(res);
    }

    /**
     * verifica que el nombre este bien ingresado
     * @param rfc el rfc de la persona a comparar y verificar que este correcto
     * @return retorna un int con el estado de la comparación, siendo 0 que paso correctamente, 1 que la cadena es nula,
     * 2 que no coincide con el patron
     */
    @GetMapping("/comprobar-rfc")
    public ResponseEntity<?> comprobarRfc(@RequestParam String rfc){
        int res = personaService.comprobarRfc(rfc);
        return(res == 0) ? ResponseEntity.ok().body(res)
                : ResponseEntity.badRequest().body(res);
    }

    /**
     * regresa una lista de regimenes fiscales de una persona moral
     * @param nombreRegimenFiscal busca mediante este nombre de los que se encuentran en la base de datos
     * @return retorna los que hagan match con la entrada de no encontrarlo retorna una cadena vacia
     */
    @GetMapping ("/buscar-regimen-fiscal-fisica")
    public List <Map <String,Object>> buscarRegimenFiscal (@RequestParam String nombreRegimenFiscal){
        return tipoRegimenService.obtenerPorFisica(nombreRegimenFiscal);
    }

    /**
     * regresa una lista de regimenes fiscales de una persona moral
     * @param nombreRegimenFiscal busca mediante este nombre de los que se encuentran en la base de datos
     * @return retorna los que hagan match con la entrada de no encontrarlo retorna una cadena vacia
     */
    @GetMapping ("/buscar-regimen-fiscal-moral")
    public List <Map <String,Object>> buscarRegimenFiscalMoral (@RequestParam String nombreRegimenFiscal){
        return tipoRegimenService.obtenerPorMoral(nombreRegimenFiscal);
    }

    /**
     * comprueba que el nombre de una persona es correcto
     * @param nombre el nombre a comprobar
     * @return retorna una respuesta de tipo entero, siendo 0 que fue un éxito, 1 si esta vacio, 2 si no coincide con
     * el patron
     */
    @GetMapping ("/comprobar-nombre")
    public ResponseEntity<?> comprobarNombre(@RequestParam String nombre){
        int res = fisicaService.comprobarNombre(nombre);
        return(res == 0) ? ResponseEntity.ok().body(res)
                : ResponseEntity.badRequest().body(res);
    }

    /**
     * comprueba las cadenas que se encuentran en los datos generales
     * @param cadena  la cadena que va a validar
     * @return regresa un numero con el valor del estado de la comparación, siendo 0 que paso con éxito,1 que el valor
     * es nulo, 2 que no coincide con el patron
     */
    @GetMapping ("/comprobar-cadenas-datosgenerales")
    public int comprobarNombres (String cadena){
         if (!cadena.isEmpty()){
             if (ComDatosGen.comprobarCadenas(cadena)){
                 return 0;
             }return 2;//el valor no coincide con el patron
         }return 1; //el valor es nulo
    }

    /**
     * comprueba que la fecha de operación y de uso esten correctamente declaradas
     * @param fechaOperacion la fecha de operación
     * @param fechaUso la fecha de uso
     * @return retorna un numero, con el estado de la comprobación,siendo 1 que la fecha de operacion es nulo, 2 que
     * la fecha de uso es nulo, y 3 que la fecha de inicio operación es posterior fecha de inicio de uso de la
     * aplicación y 0 que paso correctamente
     */
    @GetMapping ("/comprobar-fechas")
    public ResponseEntity<?> comprobarFechas(LocalDate fechaOperacion, LocalDate fechaUso){
        Empresa empresa = new Empresa();
        empresa.setFechaOperacion(fechaOperacion);
        empresa.setFechaUso(fechaUso);
        int res=empresaService.comprobarFechas(empresa);
        if(res== 0) {
            return ResponseEntity.ok().body(res);
        }else{
            return ResponseEntity.badRequest().body(res);
        }
    }


}
