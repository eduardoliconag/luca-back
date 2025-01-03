package mx.com.ficachi.fch_luca_back.master.altadeempresas.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import mx.com.ficachi.fch_luca_back.master.altadeempresas.entities.*;
import mx.com.ficachi.fch_luca_back.master.altadeempresas.permisos.PermisosJson;
import mx.com.ficachi.fch_luca_back.master.altadeempresas.service.*;
import mx.com.ficachi.fch_luca_back.master.login.entities.Usuario;
import mx.com.ficachi.fch_luca_back.master.login.services.UsuarioService;
import mx.com.ficachi.fch_luca_back.master.multitenant.services.TenantService;
import mx.com.ficachi.fch_luca_back.master.seleccionempresa.entities.Empresa;
import mx.com.ficachi.fch_luca_back.master.seleccionempresa.services.EmpresaService;
import mx.com.ficachi.fch_luca_back.master.seleccionempresa.utilities.ComDatosGen;
import org.json.JSONArray;
import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.Map;
import java.util.logging.Level;
import java.util.logging.Logger;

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
    @Autowired
    private final TenantService tenantService;
    @Autowired
    private final PaisService paisServ;
    @Autowired
    private final EstadoService estadoServ;
    @Autowired
    private final MunicipioService municipioServ;
    @Autowired
    private final CiudadService ciudadServ;
    @Autowired
    private final AcentamientoService acentamientoServ;

    Logger logger = Logger.getLogger(DarDeAltaController.class.getName());

    public DarDeAltaController(MoralService moralService, FisicaService fisicaService, PersonaService personaService,
                               GrupoService grupoService, EmpresaService empresaService,
                               TipoRegimenService tipoRegimenService, RegimenFiscalService regimenFiscalService,
                               UsuarioService usuarioService, UsuarioEmpresaService usuarioEmpresaService,
                               CreacionBDServiceImpl creacionBDServiceImpl, ClienteService clienteService,
                               RegimenSocietarioService regimenSocietarioService, TenantService tenantService,
                               PaisService paisServ, EstadoService estadoServ, MunicipioService municipioServ, CiudadService ciudadServ, AcentamientoService acentamientoServ) {
        this.moralService = moralService;
        this.fisicaService = fisicaService;
        this.personaService = personaService;
        this.grupoService = grupoService;
        this.empresaService = empresaService;
        this.regimenFiscalService = regimenFiscalService;
        this.tipoRegimenService = tipoRegimenService;
        this.usuarioService = usuarioService;
        this.usuarioEmpresaService = usuarioEmpresaService;
        this.creacionBDServiceImpl = creacionBDServiceImpl;
        this.clienteService = clienteService;
        this.regimenSocietarioService = regimenSocietarioService;
        this.tenantService = tenantService;
        this.paisServ = paisServ;
        this.estadoServ = estadoServ;
        this.municipioServ = municipioServ;
        this.ciudadServ = ciudadServ;
        this.acentamientoServ = acentamientoServ;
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
     * @return devuelve una respuesta del estado de cada campo ingresado:
     * 1 esta vacio
     * 2 no es un patron valido
     * 3 el valor no existe
     *
     * Estado; Guardado con éxito, Error al guardar los datos(Algun dato no es correcto),
     * Error inesperado al guardar los datos(Ocurrio una excepcion).
     */
    @PostMapping("/dar-de-alta-moral")
    public ResponseEntity<?> darDeAltaMoral(@RequestBody String request) {
        JSONObject body = new JSONObject();
        Persona persona;
        Moral moral;
        Grupo grupo;
        Empresa empresa;
        Domicilio domicilio;
        Cliente cliente;
        RegimenFiscal regimenFiscal;
        JSONObject jsonObject = new JSONObject(request); //Prepara un objeto Json que transforma un String
        ObjectMapper oM = new ObjectMapper();//es el encargado de leer el JSON y tranformarlo en objetos
        try {

            //Se asigna el contenido del json a cada entidad correspondiente
            persona = oM.readValue(jsonObject.getJSONObject("persona").toString(), Persona.class);
            moral = oM.readValue(jsonObject.getJSONObject("moral").toString(), Moral.class);
            grupo = grupoService.buscarPorNombre(oM.readTree(request).get("grupo").get("nombre_grupo").asText());
            empresa = oM.readValue(jsonObject.getJSONObject("empresa").toString(),Empresa.class);
            domicilio = oM.readValue(jsonObject.getJSONObject("domicilio").toString(), Domicilio.class);
            cliente = oM.readValue(jsonObject.getJSONObject("cliente").toString(),Cliente.class); // ahora recibe el cliente en el postman
            regimenFiscal = oM.readValue(jsonObject.getJSONObject("regimen_fiscal").toString(),RegimenFiscal.class);
            body = new JSONObject(empresaService.comprobarEmpresa(persona, moral, cliente, grupo, domicilio, empresa, false));
            if(empresaService.verificarCorrecto(body)) {
                empresaService.guardarEmpresa(persona, moral, empresa, cliente, grupo, domicilio, regimenFiscal,request);
                body.put("Estado",0);
                tenantService.changeTenant("fch_luca_general");
                return ResponseEntity.ok().body(body.toMap());
            }
            body.put("Estado", 5);
            //Se hace el cambio a fch luca general y asegurar que no haya error en el mismo
            return ResponseEntity.badRequest().body(body.toMap());
        } catch (Exception e) {
            logger.log(Level.SEVERE,e.getMessage(),e);
            body.put("Estado",e.getMessage());
            return ResponseEntity.badRequest().body(body.toMap());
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
     * @return devuelve una respuesta del estado de cada campo ingresado:
     * 1 esta vacio
     * 2 no es un patron valido
     * 3 el valor no existe
     *
     * Estado; Guardado con éxito, Error al guardar los datos(Algun dato no es correcto),
     * Error inesperado al guardar los datos(Ocurrio una excepcion).
     */
    @PostMapping("/dar-de-alta-fisica")
    public ResponseEntity<?> darDeAltaFisica(@RequestBody String request) {
        JSONObject body = new JSONObject();
        Persona persona;
        Fisica fisica;
        Grupo grupo;
        Empresa empresa;
        Domicilio domicilio;
        Cliente cliente;
        JSONObject jsonObject = new JSONObject(request);
        ObjectMapper oM = new ObjectMapper();
        try {
            persona = oM.readValue(jsonObject.getJSONObject("persona").toString(), Persona.class);
            fisica = oM.readValue(jsonObject.getJSONObject("fisica").toString(), Fisica.class);
            grupo = grupoService.buscarPorNombre(oM.readTree(request).get("grupo").get("nombre_grupo").asText());
            empresa = oM.readValue(jsonObject.getJSONObject("empresa").toString(),Empresa.class);
            domicilio = oM.readValue(jsonObject.getJSONObject("domicilio").toString(), Domicilio.class);
            cliente = oM.readValue(jsonObject.getJSONObject("cliente").toString(),Cliente.class); // ahora recibe el cliente en el postman
            body = new JSONObject(empresaService.comprobarEmpresa(persona, fisica, cliente, grupo, domicilio, empresa));
            if(empresaService.verificarCorrecto(body)) {
                empresaService.guardarEmpresa(persona, fisica, empresa, cliente, grupo, domicilio, request);
                body.put("Estado", 0);
                tenantService.changeTenant("fch_luca_general");
                return ResponseEntity.ok().body(body.toMap());
            }
                body.put("Estado", 5);
                return ResponseEntity.badRequest().body(body.toMap());
        } catch (Exception e) {
            logger.log(Level.SEVERE,e.getMessage(),e);
            body.put("Estado",e.getMessage());
            return ResponseEntity.badRequest().body(body.toMap());
        }

    }

    /**
     * Permite obtener los grupos que le corresponden a un correo
     * @param busqueda el correo del usuario con el que se buscaran los grupos
     * @param estatus Define el estatus que deben tener los grupos que se van a mostrar.
     * @param elementos Define la cantidad de elementos que contiene cada pagina.
     * @return retorna una lista de grupos
     */
    @GetMapping ("/obtener-grupos")
    public ResponseEntity <?> obtenerGrupos(@RequestParam String busqueda,
                                            @RequestParam int estatus,
                                            @RequestParam int pagina,
                                            @RequestParam int elementos) {
        return ResponseEntity.ok().body(grupoService.obtenerGrupos(busqueda, estatus, pagina, elementos));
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
        int res = personaService.comprobarRfc(rfc.toUpperCase());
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
        return ResponseEntity.badRequest().body(4);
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
    @GetMapping("/comprobar-fechas")
    public ResponseEntity<?> comprobarFechas(
            @RequestParam("fechaOperacion") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fechaOperacion,
            @RequestParam("fechaUso") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fechaUso) {

        Empresa empresa = new Empresa();
        empresa.setFechaOperacion(fechaOperacion);
        empresa.setFechaUso(fechaUso);

        Object res = empresaService.comprobarFechas(empresa);

        if (res instanceof Number && (Integer) res == 0) {
            return ResponseEntity.ok().body(res);
        } else {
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
            logger.log(Level.SEVERE,e.getMessage(),e);
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    /**
     * Comprueba que el grupo coincida con los patrones establecidos y lo guarda
     * @param request pide el nombre del grupo el cuál comprueba que este bien
     * @return regresa un mensaje ya sea de error o de que el nombre es correcto, con el contenido de la respuesta
     * 0 si pasa de manera correcta
     * 3 si ya existe ese nombre
     * 2 si el grupo no coincide con el patron
     * 1 si el nombre esta vacio o tiene solo espacios en blanco
     */
    @PostMapping ("/guardar-grupo")
    ResponseEntity <?> guardarGrupo(@RequestBody String request){
        JSONObject jsonObject = new JSONObject(request);
        String nombre = jsonObject.get("nombre").toString().trim();
        Grupo grupo = new Grupo();
        Map<String, Object> body = new HashMap<String, Object>();
        int res = grupoService.comprobarCreacionGrupo(nombre);
        if( res == 0) {
            grupo.setNombreGrupo(nombre);
            grupoService.guardarGrupo(grupo);
            body.put("correcto",0);
            return ResponseEntity.ok().body(body);
        }
        body.put("error",res);
        return ResponseEntity.badRequest().body(body);
    }

    /**
     * Recibe una plantilla de los permisos
     * @param tipo es el tipod de usuario; cliente, colaborador y fabrica.
     * @return retorne una plantilla de los permisos dependiendo de la plantilla
     */
    @GetMapping("/obtener-permisos")
    public ResponseEntity <?> guardarPermisos (@RequestParam String tipo){
        PermisosJson permisosJson = new PermisosJson();
        JSONArray  jsonObject = new JSONArray();
        // Asegúrate de transformar la cadena JSON a un objeto Map para el formato correcto

        Map<String, Object> body = new HashMap<>();

        // El tipo puede ser cliente, colaborador o fabrica, por lo que manejamos el tipo para cada uno.
        if (tipo.equalsIgnoreCase("Fabrica")) {
            jsonObject = new JSONArray (permisosJson.getFabrica());
        }else if(tipo.equalsIgnoreCase("colaborador") || tipo.equalsIgnoreCase("Cliente")) {
            jsonObject = new JSONArray (permisosJson.getPredeterminado());
        }

        // Devuelve la respuesta con el cuerpo configurado
        return ResponseEntity.ok().body(jsonObject.toList());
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
        JSONArray jsonObjectTemp;
        Usuario usuario;
        JSONObject permisosObject;
        Object respuesta;
        Map <String, Object> body;
        ObjectMapper objectMapper = new ObjectMapper();
        JSONObject jsonObject = new JSONObject(datos);
        try {
            jsonObjectTemp = jsonObject.getJSONObject("usuario").getJSONArray("permisos");
            jsonObject.getJSONObject("usuario").remove("permisos");
            usuario=objectMapper.readValue(jsonObject.get("usuario").toString(), Usuario.class);
            permisosObject = new JSONObject();
            permisosObject.put("permisos", jsonObjectTemp);
            usuario.setPermisos(permisosObject.toString());
            body = new HashMap<String, Object>();
            respuesta = usuarioService.guardarUsuario(usuario);
            body.put("Estado",respuesta);
            return (respuesta instanceof Integer && (Integer) respuesta == 0)? ResponseEntity.ok().body(body):
                    ResponseEntity.badRequest().body(body);
        }catch (Exception e){
            logger.log(Level.SEVERE,e.getMessage(), e);
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    /**
     * Obtiene una lista de clientes.
     * @param nombre El nombre por el cual se desea buscar.
     * @return Devuelve una lista paginada de usuarios.
     */
    @GetMapping ("/obtener-clientes")
    public ResponseEntity<?> obtenerClientes (@RequestParam String nombre, @RequestParam int pagina){
        return ResponseEntity.ok().body(clienteService.buscarClientePorNombre(nombre,pagina));
    }

    /**
     * Da de alta un cliente.
     * @param request Contiene los parametros nombre, correo y encargado con los que se desea guardar al cliente
     * @return Si es correcto retorna el nombre del cliente, su id, su correo y encargado, así mantiene los nombres con
     * el formato correcto.
     */
    @PostMapping ("/alta-cliente")
    public ResponseEntity<?> darDeAltaCliente (@RequestBody String request){
        JSONObject jsonObject = new JSONObject(request);
        try {
            String nombre = jsonObject.get("nombre").toString().trim().replaceAll("\\s{2,}", " ");
            String correo = jsonObject.get("correo").toString();
            String encargado = jsonObject.get("encargado").toString().trim().replaceAll("\\s{2,}", " ");
            Map<String,Object> respuesta = clienteService.darDeAltaCliente(nombre, correo, encargado, null);
            return (respuesta.get("estado") instanceof Integer && (Integer) respuesta.get("estado") == 0) ?
                 ResponseEntity.ok().body(respuesta) : ResponseEntity.badRequest().body(respuesta);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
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
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    /**
     * obtiene los campos de una empresa
     * @return retorna los campos relacionados a la tabla empresa
     */
    @GetMapping ("/obtener-empresa")
    public ResponseEntity<?> obtenerEmpresa(@RequestParam Long idEmpresa){
        try{
            Map<String,Object> empresa = empresaService.obtenerAltaEmpresa(idEmpresa);
            if(!empresa.isEmpty()) {
                return ResponseEntity.ok().body(empresaService.obtenerAltaEmpresa(idEmpresa));
            }
            Map<String,Object> body = new HashMap<String,Object>();
            body.put("error",4);
            return ResponseEntity.badRequest().body(body);
        }catch (Exception e){
            logger.log(Level.SEVERE,e.getMessage(),e);
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    /**
     *Actualiza una empresa que existe pero esta inactiva
     * @param request recibe la información de la empresa a actualizar
     * @return retorna una respuesta respecto al estado de la actualización
     */
    @PutMapping ("/actualizar-empresa-inactiva")
    public ResponseEntity<?> actualizarEmpresaInactiva(@RequestBody String request){

        return ResponseEntity.ok().body(empresaService.actualizarEmpresa(request));
    }

    /**
     * Obtiene usuarios relacionados a la información ingresada
     * @param nombre el nombre por el cual se desea buscar
     * @param correo el correo por el cual se desea buscar
     * @param idCliente la empresa a la que pertenece el usuario
     * @param pagina pagina la busqueda
     * @return retorna una lista de usuarios paginada
     */
    @GetMapping ("/obtener-usuario")
    public ResponseEntity<?> obtenerUsuario(
            @RequestParam String nombre, @RequestParam String correo,Long idCliente, @RequestParam int pagina){
        return ResponseEntity.ok().body(usuarioService.obtenerUsuario(nombre, correo,idCliente, pagina).getContent());
    }

    /**
     * Permite obtener los paises que contengan la cadena nombre.
     * @param nombre Cadena que se usa como filtro.
     * @return retorna una lista de paises.
     */
    @GetMapping ("/obtener-paises")
    public ResponseEntity <?> obtenerListaPaises(@RequestParam String nombre,
                                            @RequestParam int pagina) {
        return ResponseEntity.ok().body(paisServ.obtenerListPais(nombre, pagina));
    }

    /**
     * Permite obtener los estados que contengan la cadena nombre.
     * @param nombre Cadena que se usa como filtro.
     * @return retorna una lista de estados.
     */
    @GetMapping ("/obtener-estados")
    public ResponseEntity <?> obtenerListaEstados(@RequestParam String nombre,
                                                 @RequestParam int pagina) {
        return ResponseEntity.ok().body(estadoServ.obtenerListEstado(nombre, pagina));
    }

    /**
     * Permite obtener los municipios del estado dado y que contengan la cadena nombre.
     * @param id Identificador del estado.
     * @param nombre Cadena que se usa como filtro.
     * @return retorna una lista de estados.
     */
    @GetMapping ("/obtener-municipios")
    public ResponseEntity <?> obtenerListaMunicipios(@RequestParam Long id,
                                                     @RequestParam String nombre,
                                                  @RequestParam int pagina) {
        return ResponseEntity.ok().body(municipioServ.obtenerListMunicipio(id, nombre, pagina));
    }

    /**
     * Permite obtener las ciduades del estado y municipio dado, que además contenga la cadena nombre.
     * @param idEst Identificador del estado.
     * @param idMun Identificador del municipio.
     * @param nombre Cadena que se usa como filtro.
     * @return retorna una lista de ciudades.
     */
    @GetMapping ("/obtener-ciudades")
    public ResponseEntity <?> obtenerListaCiudades(@RequestParam Long idEst,
                                                     @RequestParam Long idMun,
                                                     @RequestParam String nombre,
                                                     @RequestParam int pagina) {
        return ResponseEntity.ok().body(ciudadServ.obtenerListCiudad(idEst, idMun, nombre, pagina));
    }

    /**
     * Permite obtener los acentamientos del estado, municipio y ciudad dada, que además contengan la cadena nombre.
     * @param idEst Identificador del estado.
     * @param idMun Identificador del municipio.
     * @param idCiu Identificador de la ciudad.
     * @param nombre Cadena que se usa como filtro.
     * @return retorna una lista de acentamientos.
     */
    @GetMapping ("/obtener-acentamientos")
    public ResponseEntity <?> obtenerListaAcentamientos(@RequestParam Long idEst,
                                                   @RequestParam Long idMun,
                                                   @RequestParam Long idCiu,
                                                   @RequestParam String nombre,
                                                   @RequestParam int pagina) {
        return ResponseEntity.ok().body(acentamientoServ.obtenerListAcentamiento(idEst, idMun, idCiu, nombre, pagina));
    }

    /**
     * Permite eliminar al usuarioEmpresa haciendo uso de su identificador.
     * @param idUsuario - Identificador del usuario.
     */
    @DeleteMapping("/eliminar-usuario")
    public ResponseEntity<?> eliminarUsuarioEmpresaMedianteId(@RequestParam Long idUsuario) {
//        try {
//            return ResponseEntity.ok().body(usuarioEmpresaService.eliminarUsuarioEmpresa(idUsuario));
//        } catch (Exception e) {
//            logger.log(Level.SEVERE, e.getMessage(), e);
//            return ResponseEntity.badRequest().body(e.getMessage());
//        }
        return ResponseEntity.badRequest().body(5);
    }

    /**
     * En caso de existir devuelve información del grupo.
     * @param idGrupo Identificador del grupo a obtener.
     */
    @GetMapping ("/obtener-grupo")
    public ResponseEntity<?> obtenerGrupo(@RequestParam Long idGrupo){
        Object body = grupoService.obtenerGrupo(idGrupo);

        if(!body.toString().contains("Estado")){
            return ResponseEntity.ok().body(body);
        }
        return ResponseEntity.badRequest().body(body);
    }

    /**
     * Permite editar el nombre de un grupo existente.
     * @param request Contiene los datos necesarios para realizar la edición.
     */
    @PutMapping ("/editar-grupo")
    public ResponseEntity<?> editarGrupo(@RequestBody String request){
        Map<String, Object> body = grupoService.editarGrupo(request);

        if(body.get("Estado").equals(0)){
            return ResponseEntity.ok().body(body);
        }
        return ResponseEntity.badRequest().body(body);
    }

    /**
     * Permite actualizar el estatus de un grupo ya sea a 1 o 0 según corresponda.
     * @param request Contiene los datos necesarios para realizar la edición.
     */
    @PutMapping ("/actualizar-estatus-grupo")
    public ResponseEntity<?> actualizarEstatusGrupo(@RequestBody String request){
        Map<String, Object> body = grupoService.actualizarEstatusGrupo(request);

        if(body.get("Estado").equals(0)){
            return ResponseEntity.ok().body(body);
        }
        return ResponseEntity.badRequest().body(body);
    }
}