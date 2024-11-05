package mx.com.ficachi.fch_luca_back.master.altadeempresas.controller;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.databind.ObjectMapper;
import mx.com.ficachi.fch_luca_back.master.altadeempresas.entities.*;
import mx.com.ficachi.fch_luca_back.master.altadeempresas.permisos.PermisosJson;
import mx.com.ficachi.fch_luca_back.master.altadeempresas.service.*;
import mx.com.ficachi.fch_luca_back.master.login.entities.Usuario;
import mx.com.ficachi.fch_luca_back.master.login.services.UsuarioService;
import mx.com.ficachi.fch_luca_back.master.seleccionempresa.entities.Empresa;
import mx.com.ficachi.fch_luca_back.master.seleccionempresa.services.EmpresaService;
import mx.com.ficachi.fch_luca_back.master.seleccionempresa.utilities.ComDatosGen;
import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.logging.Level;
import java.util.logging.Logger;
import java.util.stream.Stream;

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
    @Autowired
    private final UsuarioService usuarioService;
    @Autowired
    private final UsuarioEmpresaService usuarioEmpresaService;
    @Autowired
    private final CreacionBDServiceImpl creacionBDServiceImpl;
    @Autowired
    private final ClienteService clienteService;
    @Autowired
    private final RegimenSocietarioService regimenSocietarioService;

    Logger logger = Logger.getLogger(DarDeAltaController.class.getName());

    public DarDeAltaController(MoralService moralService, FisicaService fisicaService, PersonaService personaService, GrupoService grupoService, EmpresaService empresaService, TipoRegimenService tipoRegimenService, RegimenFiscalService regimenFiscalService, TipoRegimenService tipoRegimenSerivice, UsuarioService usuarioService, UsuarioEmpresaService usuarioEmpresaService, CreacionBDServiceImpl creacionBDServiceImpl, ClienteService clienteService, RegimenSocietarioService regimenSocietarioService) {
        this.moralService = moralService;
        this.fisicaService = fisicaService;
        this.personaService = personaService;
        this.grupoService = grupoService;
        this.empresaService = empresaService;
        this.regimenFiscalService = regimenFiscalService;
        this.tipoRegimenService = tipoRegimenSerivice;
        this.usuarioService = usuarioService;
        this.usuarioEmpresaService = usuarioEmpresaService;
        this.creacionBDServiceImpl = creacionBDServiceImpl;
        this.clienteService = clienteService;
        this.regimenSocietarioService = regimenSocietarioService;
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
     * @return devuelve un lista de respuestas respecto a acada entidad involucrada, un mensaje
     * del estado del guardado (error, correcto), y manda el numero 1 si el usuario ya existe 2 si ya existe y esta
     * inactivo (esto para ofrecerle al usuario la opción de activar dicha empresa)
     */
    @PostMapping("/dar-de-alta-moral")
    public ResponseEntity<?> darDeAltaMoral(@RequestBody String request) {
        Map<String,Object> body = new HashMap<String,Object>();
        try {
            JSONObject jsonObject = new JSONObject(request); //Prepara un objeto Json que transforma un String
            ObjectMapper objectMapper = new ObjectMapper();//es el encargado de leer el JSON y tranformarlo en objetos
            Persona persona = objectMapper.readValue(
                    jsonObject.getJSONObject("persona").toString(), Persona.class);
            Moral moral = objectMapper.readValue(jsonObject.getJSONObject("moral").toString(), Moral.class);
            Grupo grupo = grupoService.buscarGrupoPorNombreGrupo(
                    objectMapper.readTree(request).get("grupo").get("nombreGrupo").asText());
            Empresa empresa = objectMapper.readValue(jsonObject.getJSONObject("empresa").toString(),Empresa.class);
            Cliente cliente = objectMapper.readValue(jsonObject.getJSONObject("cliente").toString(),Cliente.class); // ahora recibe el cliente en el postman
            RegimenFiscal regimenFiscal = objectMapper.readValue(
                    jsonObject.getJSONObject("regimenFiscal").toString(),RegimenFiscal.class);
            body.put("Existente",0);
            body.put("persona",personaService.comprobarPersona(persona));
            body.put("moral",moralService.comprobarMoral (moral));
            body.put("grupo",grupoService.comprobarGrupo(grupo));
            body.put("fechas",empresaService.comprobarFechas(empresa));
            if(Stream.of("persona", "moral", "grupo", "fechas")
                    .allMatch(key -> {
                        Object value = body.get(key);
                        return value instanceof String && "Correcto".equals(value);
                    })) {
                personaService.guardarPersona(persona, "moral");//Guarda en la tabla personas
                moralService.guardarMoral(moral, persona); //guarda los valores que son cadenas con una mayúscula al inicio de cada palabra
                empresaService.guardarEmpresa(empresa,cliente,persona);//guarda en la tabla empresas
                grupoService.asignarGrupoEmpresa(grupo,empresa);//guarda en la tabla grupos_empresas
                regimenFiscalService.guardarRegimenFiscal(regimenFiscal,persona);//guarda en la tabla de regimenes_fiscales
                usuarioEmpresaService.guardarArrayUsuarios(request,
                        empresaService.buscarPorUrl(empresa.getUrl()).getIdEmpresa());
                creacionBDServiceImpl.createDatabase(empresa.getUrl(), request);
                body.put("Estado","Guardado con éxito");
                return ResponseEntity.ok().body(body);
            }
            body.put("Estado", "Error al guardar los datos");
            if ( empresaService.obtenerEstatus( persona, moral ) == 0 ){
                    if( body.get( "persona" ).equals("Dato existente") ||
                            body.get( "moral" ).equals( "Dato existente" )) {
                        body.put("Existente", 2);
                }
            }else if(body.get("persona").equals("Dato existente") ||
                    body.get("moral").equals("Dato existente")) {
                body.put("Existente", 1);
            }
            return ResponseEntity.badRequest().body(body);
        } catch (Exception e) {
            logger.log(Level.SEVERE,e.getMessage(),e);
            body.put("Estado","Error inesperado al guardar los datos");
            return ResponseEntity.badRequest().body(body);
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
     * @return devuelve un lista de respuestas respecto a acada entidad involucrada, un mensaje
     * del estado del guardado (error, correcto), y manda el numero 1 si el usuario ya existe
     */
    @PostMapping("/dar-de-alta-fisica")
    public ResponseEntity<?> darDeAltaFisica(@RequestBody String request) {
        Map<String,Object> body = new HashMap<String,Object>();
        try {
            JSONObject jsonObject = new JSONObject(request);
            ObjectMapper objectMapper = new ObjectMapper();
            Persona persona = objectMapper.readValue(jsonObject.getJSONObject("persona").toString(), Persona.class);
            Fisica fisica = objectMapper.readValue(jsonObject.getJSONObject("fisica").toString(), Fisica.class);
            Grupo grupo = grupoService.buscarGrupoPorNombreGrupo(
                    objectMapper.readTree(request).get("grupo").get("nombreGrupo").asText());
            Empresa empresa = objectMapper.readValue(jsonObject.getJSONObject("empresa").toString(),Empresa.class);
            Cliente cliente = objectMapper.readValue(jsonObject.getJSONObject("cliente").toString(),Cliente.class); // ahora recibe el cliente en el postman
            body.put("Existente",0);
            body.put("persona",personaService.comprobarPersona(persona));
            body.put("fisica",fisicaService.comprobarFisica (fisica));
            body.put("grupo",grupoService.comprobarGrupo(grupo));
            body.put("fechas",empresaService.comprobarFechas(empresa));
            if(Stream.of("persona", "fisica", "grupo", "fechas")
                    .allMatch(key -> {
                        Object value = body.get(key);
                        return value instanceof String && "Correcto".equals(value);
                    })) {
                personaService.guardarPersona(persona, "fisica");
                fisicaService.guardarFisica(fisica, persona);
                empresaService.guardarEmpresa(empresa, cliente, persona);
                grupoService.asignarGrupoEmpresa(grupo, empresa);
                regimenFiscalService.guardarListaRegimenFiscal(request, persona);
                usuarioEmpresaService.guardarArrayUsuarios(request,
                        empresaService.buscarPorUrl(empresa.getUrl()).getIdEmpresa());
                creacionBDServiceImpl.createDatabase(empresa.getUrl(), request);
                body.put("Estado", "Guardado con éxito");
                return ResponseEntity.ok().body(body);
            }
                body.put("Estado", "Error al guardar los datos");
                Object personaObj = body.get("persona");
                Object fisicaObj = body.get("fisica");
                if (empresaService.obtenerEstatus(persona, fisica) == 0 ){
                        if(personaObj.equals("Dato existente")) {
                            body.put("Existente", 2);
                        }

                }else if(body.get("persona").equals("Dato existente")){
                            body.put("Existente", 1);
                }
                return ResponseEntity.badRequest().body(body);
        } catch (Exception e) {
            logger.log(Level.SEVERE,e.getMessage(),e);
            body.put("Estado","Error inesperado al guardar los datos");
            return ResponseEntity.badRequest().body(body);
        }

    }


    /**
     * Permite obtener los grupos que le corresponden a un correo
     * @param correo el correo del usuario con el que se buscaran los grupos
     * @return retorna una lista de grupos
     */
    @GetMapping ("/obtener-grupos")
    public ResponseEntity <?> obtenerGrupos(@RequestParam String correo, @RequestParam String busqueda,
                                            @RequestParam int pagina){
        List<Map<String, Object>> listagrupos = grupoService.obtenerGrupo(correo, busqueda, pagina);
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
     * regresa una lista de regimenes fiscales de una persona "moral" o "fisica" según se especifique
     * @param nombreRegimenFiscal busca mediante este nombre de los que se encuentran en la base de datos
     * @param tipo el tipo puede ser "moral" o puede ser "fisica" según que tipo de persona se trate de buscar
     * @return retorna los que hagan match con la entrada de no encontrarlo retorna una cadena vacía
     */
    @GetMapping ("/buscar-regimen-fiscal")
    public ResponseEntity<?> buscarRegimenFiscal (@RequestParam String nombreRegimenFiscal,
                                                           @RequestParam String tipo,
                                                  @RequestParam int pagina){
        if(tipo.equals("moral")){
            return ResponseEntity.ok().body(tipoRegimenService.obtenerPorMoral(nombreRegimenFiscal, pagina));
        }else if(tipo.equals("fisica")){
            return ResponseEntity.ok().body(tipoRegimenService.obtenerPorFisica(nombreRegimenFiscal,pagina));
        }
        return ResponseEntity.badRequest().body("El tipo de persona no esta bien escrito o no existe");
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
        return ComDatosGen.comprobarCadenas(cadena);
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
        Object res=empresaService.comprobarFechas(empresa);
        if(res instanceof Number && (Integer)res == 0) {
            return ResponseEntity.ok().body(res);
        }else{
            return ResponseEntity.badRequest().body(res);
        }
    }

    /**
     * Permite obtener una lista de usuarios
     * @param busqueda lo que se ingrese se buscara por correo o por nombre
     * @return regresa una lista de usuarios con: id_usuario_general, nombre_completo, correo y tipo_usuario
     */
    @GetMapping("/obtener-usuarios")
    public ResponseEntity<?> obtenerUsuarios(@RequestParam String busqueda, @RequestParam Long idCliente,
                                             @RequestParam int pagina){
        try{
            return ResponseEntity.ok().body(usuarioService.buscarPorNombreOPorCorreo(busqueda, idCliente, pagina));
        }catch (Exception e){
            return ResponseEntity.badRequest().body("No se pudo obtener ningun registro");
        }
    }

    /**
     * Comprueba que el grupo coincida con los patrones establecidos y lo guarda
     * @param nombreGrupo pide el nombre del grupo el cuál comprueba que este bien
     * @return regresa un mensaje ya sea de error o de que el nombre es correcto, con el contenido de la respuesta
     * 0 si pasa de manera correcta
     * 3 si ya existe ese nombre
     * 2 si el grupo no coincide con el patron
     * 1 si el nombre esta vacio o tiene solo espacios en blanco
     */
    @PostMapping ("/guardar-grupo")
    ResponseEntity <?> guardarGrupo(@RequestBody String request){
        JSONObject jsonObject = new JSONObject(request);
        String nombre = jsonObject.get("nombre-grupo").toString();
        Grupo grupo = new Grupo();
        Map<String, Object> body = new HashMap<String, Object>();
        int res = grupoService.comprobarCreacionGrupo(nombre);
        if( res == 0) {
            grupo.setNombreGrupo(nombre);
            grupoService.guardarGrupo(grupo);
            body.put("correcto","Se guardo correctamente");
            return ResponseEntity.ok().body(body);
        }
        body.put("error",res);
        return ResponseEntity.ok().body(body);
    }

    /**
     * Recibe una plantilla de los permisos
     * @param tipo es el tipod de usuario; cliente, colaborador y fabrica.
     * @return retorne una plantilla de los permisos dependiendo de la plantilla
     */
    @GetMapping("/obtener-permisos")
    public ResponseEntity <?> guardarPermisos (@RequestParam String tipo){
        PermisosJson permisosJson = new PermisosJson();
        Map <String,Object> body = new HashMap<String, Object>();
        if(tipo.equalsIgnoreCase("Cliente")) {
            JSONObject jsonObject = new JSONObject(permisosJson.getPredeterminado());
            body.put("permisos", jsonObject.toMap());
        }else if (tipo.equalsIgnoreCase("Colaborador")){
            JSONObject jsonObject = new JSONObject(permisosJson.getPredeterminado());
            body.put("permisos", jsonObject.toMap());
        }else if(tipo.equalsIgnoreCase("Fabrica")){
            JSONObject jsonObject = new JSONObject(permisosJson.getFabrica());
            body.put("configuracion", jsonObject.toMap());
        }
        return ResponseEntity.ok().body(body);
    }

    /**
     * Da de alta un usuario
     * @param datos datos relacionados al usuario como: nombre, nombres, pirmerApellido, segundoApellido, tipoUsuario,
     *              permisos.
     * @return retorna el estado de guardado del usuario mostrando un mensaje en String cuando se relaciona a un caso
     * de uso y un numero cuando se trate de un caso diferente
     */
    @PostMapping("/guardar-usuario")
    public ResponseEntity<?> guardarUsuario(@RequestBody String datos){
        try {
            ObjectMapper objectMapper = new ObjectMapper();
            JSONObject jsonObject = new JSONObject(datos);

            JSONObject jsonObjectTemp = jsonObject.getJSONObject("usuario").getJSONObject("permisos");
            jsonObject.getJSONObject("usuario").remove("permisos");

            Usuario usuario = new Usuario();
            usuario=objectMapper.readValue(jsonObject.get("usuario").toString(), Usuario.class);
            JSONObject permisosObject = new JSONObject();
            permisosObject.put("permisos", jsonObjectTemp);
            usuario.setPermisos(permisosObject.toString());

            usuario.setPermisos(permisosObject.toString());
            Map <String, Object> body = new HashMap<String, Object>();
            Object respuesta = usuarioService.guardarUsuario(usuario);
            body.put("Estado",respuesta);
            if(respuesta instanceof Integer && (Integer) respuesta == 0){
                return ResponseEntity.ok().body(body);
            }
            return ResponseEntity.badRequest().body(body);
        }catch (Exception e){
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    /**
     * Obtiene una lista de clientes
     * @param nombre el nombre por el cual se desea buscar
     * @return devuelve una lista paginada de usuarios
     */
    @GetMapping ("/obtener-clientes")
    public ResponseEntity<?> obtenerClientes (@RequestParam String nombre, @RequestParam int pagina){
        return ResponseEntity.ok().body(clienteService.buscarClientePorNombre(nombre,pagina,10).getContent());
    }

    /**
     * Da de alta un cliente
     * @param nombreCliente el nombre con el que se desea guardar al cliente
     * @return retorna una respuesta del estado de guardado del cliente; Dato existente, Campo no capturado,1 si no se
     * cumple con el patron
     */
    @PostMapping ("/alta-cliente")
    public ResponseEntity<?> darDeAltaCliente (@RequestParam String nombreCliente){
        Object respuesta = clienteService.darDeAltaCliente(nombreCliente);
        Map <String, Object> body =new HashMap<String, Object>();
        if(respuesta instanceof Integer && (Integer)respuesta == 0 ) {
            body.put("estado",respuesta);
            return ResponseEntity.ok().body(body);
        }
        body.put("estado",respuesta);
        return ResponseEntity.badRequest().body(body);
    }

    /**
     * Obtener un regimen societario
     * @param claveRegimen clave por el cuál se busca el regimen
     * @return retorna una lista de regimenes que hagan match con la busqueda de la clave del regimen
     */
    @GetMapping ("/obtener-regimen-societario")
    public ResponseEntity<?> obtenerRegimenSocietario(@RequestParam String claveRegimen, int pagina){
        try {
            return ResponseEntity.ok().body(regimenSocietarioService.buscarRegimenPorClave(claveRegimen, pagina));
        }catch (Exception e){
            Map <String, Object> body = new HashMap<String, Object>();
            body.put("error","error al guardar");
            return ResponseEntity.badRequest().body(body);
        }
    }

    /**
     * Activa una empresa
     * @return
     */
    @GetMapping ("/obtener-empresa")
    public ResponseEntity<?> activarAltaFisica(@RequestParam Long idEmpresa){
        try{
            Map<String,Object> empresa = empresaService.obtenerAltaEmpresa(idEmpresa);
            if(!empresa.isEmpty()) {
                return ResponseEntity.ok().body(empresaService.obtenerAltaEmpresa(idEmpresa));
            }
            Map<String,Object> body = new HashMap<String,Object>();
            body.put("error","no existe la empresa");
            return ResponseEntity.badRequest().body(body);
        }catch (Exception e){
            logger.log(Level.SEVERE,e.getMessage(),e);
            return ResponseEntity.badRequest().body("Error inesperado");
        }
    }

    /**
     *
     * @param request
     * @return
     */
    @PostMapping ("actualizar-empresa-inactiva")
    public ResponseEntity<?> actualizarEmpresaInactiva(@RequestBody String request){

        return ResponseEntity.ok().body(empresaService.actualizarEmpresa(request));
    }
}
