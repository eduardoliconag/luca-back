package mx.com.ficachi.fch_luca_back.master.altadeempresas.controller;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import mx.com.ficachi.fch_luca_back.commons.security.dto.PermisosDTO;
import mx.com.ficachi.fch_luca_back.master.altadeempresas.entities.*;
import mx.com.ficachi.fch_luca_back.commons.security.permisos.ConsultaDePermisos;
import mx.com.ficachi.fch_luca_back.commons.security.permisos.PermisosJson;
import mx.com.ficachi.fch_luca_back.master.altadeempresas.service.*;
import mx.com.ficachi.fch_luca_back.master.login.entities.Usuario;
import mx.com.ficachi.fch_luca_back.master.login.entities.dto.NewUserDTO;
import mx.com.ficachi.fch_luca_back.master.login.services.UsuarioService;
import mx.com.ficachi.fch_luca_back.master.seleccionempresa.entities.Empresa;
import mx.com.ficachi.fch_luca_back.master.seleccionempresa.services.EmpresaService;
import mx.com.ficachi.fch_luca_back.master.seleccionempresa.utilities.ComDatosGen;
import org.json.JSONObject;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.Map;
import java.util.logging.Level;
import java.util.logging.Logger;

import static mx.com.ficachi.fch_luca_back.master.seleccionempresa.utilities.Constantes.*;

@RestController
@RequestMapping ( "/fch-luca/alta-empresas" )
public class DarDeAltaController {

    private final MoralService moralService;
    private final FisicaService fisicaService;
    private final PersonaService personaService;
    private final GrupoService grupoService;
    private final EmpresaService empresaService;
    private final TipoRegimenService tipoRegimenService;
    private final UsuarioService usuarioService;
    private final ClienteService clienteService;
    private final RegimenSocietarioService regimenSocietarioService;
    private final PaisService paisServ;
    private final EstadoService estadoServ;
    private final MunicipioService municipioServ;
    private final CiudadService ciudadServ;
    private final AcentamientoService acentamientoServ;
    private final ZonaHorariaService zonaHorariaServ;
    private final ConsultaDePermisos consultaDePermisos;
    private final UsuarioEmpresaService usuarioEmpresaService;

    Logger logger = Logger.getLogger(DarDeAltaController.class.getName());
    public DarDeAltaController(MoralService moralService, FisicaService fisicaService, PersonaService personaService,
                               GrupoService grupoService, EmpresaService empresaService,
                               TipoRegimenService tipoRegimenService, UsuarioService usuarioService,
                               ClienteService clienteService, RegimenSocietarioService regimenSocietarioService,
                               PaisService paisServ, EstadoService estadoServ, MunicipioService municipioServ,
                               CiudadService ciudadServ, AcentamientoService acentamientoServ, ZonaHorariaService zonaHorariaServ,
                               ConsultaDePermisos consultaDePermisos, UsuarioEmpresaService usuarioEmpresaService) {
        this.moralService = moralService;
        this.fisicaService = fisicaService;
        this.personaService = personaService;
        this.grupoService = grupoService;
        this.empresaService = empresaService;
        this.tipoRegimenService = tipoRegimenService;
        this.usuarioService = usuarioService;
        this.clienteService = clienteService;
        this.regimenSocietarioService = regimenSocietarioService;
        this.paisServ = paisServ;
        this.estadoServ = estadoServ;
        this.municipioServ = municipioServ;
        this.ciudadServ = ciudadServ;
        this.acentamientoServ = acentamientoServ;
        this.zonaHorariaServ = zonaHorariaServ;
        this.consultaDePermisos = consultaDePermisos;
        this.usuarioEmpresaService = usuarioEmpresaService;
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
     * Estado; Guardado con éxito, Error al guardar los datos(Algun dato no es correcto),
     * Error inesperado al guardar los datos(Ocurrio una excepcion).
     */
    @Tag(name = "dar-de-alta-moral")
    @PostMapping("/dar-de-alta-moral")
    public ResponseEntity<?> darDeAltaMoral(@RequestBody String request) {
        boolean permisoAcceso = consultaDePermisos.permisoAccesoConsulta(CADENA_CONFIGURACION, CADENA_EMPRESAS, CADENA_CONSULTA);
        if(!permisoAcceso){
            Map<String, Object> body = new HashMap<>();
            body.put(KEY_ESTATUS, CODIGO_SNPERMISOS);
            body.put(KEY_MENSAJE, MENSAJE_ERROR_PERMISOS);
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(body);
        }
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
            persona = oM.readValue(jsonObject.getJSONObject(CADENA_PERSONA).toString(), Persona.class);
            moral = oM.readValue(jsonObject.getJSONObject(CADENA_MORAL).toString(), Moral.class);
            grupo = grupoService.buscarPorNombre(oM.readTree(request).get(CADENA_GRUPO).get(GRUPO_NOMBRE).asText());
            empresa = oM.readValue(jsonObject.getJSONObject(CADENA_EMPRESA).toString(),Empresa.class);
            domicilio = oM.readValue(jsonObject.getJSONObject(CADENA_DOMICILIO).toString(), Domicilio.class);
            cliente = oM.readValue(jsonObject.getJSONObject(CADENA_CLIENTE).toString(),Cliente.class); // ahora recibe el cliente en el postman
            regimenFiscal = oM.readValue(jsonObject.getJSONObject(TIPOREGIMEN_REGIMENFISCAL).toString(),RegimenFiscal.class);
            body = new JSONObject(empresaService.comprobarEmpresaMoral(persona, moral, cliente, grupo, domicilio, empresa, false));
            if(empresaService.verificarCorrecto(body)) {
                empresaService.guardarEmpresaMoral(persona, moral, empresa, cliente, grupo, domicilio, regimenFiscal,request);
                body.put(KEY_ESTATUS, CODIGO_EXITO);
                return ResponseEntity.ok().body(body.toMap());
            }
            body.put(KEY_ESTATUS, CODIGO_ERRORINESPERADO);
            //Se hace el cambio a fch luca general y asegurar que no haya error en el mismo
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(body.toMap());
        } catch (Exception e) {
            logger.log(Level.SEVERE,e.getMessage(),e);
            body.put(KEY_ESTATUS, CODIGO_ERRORINESPERADO);
            body.put(KEY_MENSAJE, e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(body.toMap());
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
     * Estado; Guardado con éxito, Error al guardar los datos(Algun dato no es correcto),
     * Error inesperado al guardar los datos(Ocurrio una excepcion).
     */
    @Tag(name = "dar-de-alta-fisica")
    @PostMapping("/dar-de-alta-fisica")
    public ResponseEntity<?> darDeAltaFisica(@RequestBody String request) {
        boolean permisoAcceso = consultaDePermisos.permisoAccesoConsulta(CADENA_CONFIGURACION, CADENA_EMPRESAS, CADENA_CONSULTA);
        if(!permisoAcceso){
            Map<String, Object> body = new HashMap<>();
            body.put(KEY_ESTATUS, CODIGO_SNPERMISOS);
            body.put(KEY_MENSAJE, MENSAJE_ERROR_PERMISOS);
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(body);
        }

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
            persona = oM.readValue(jsonObject.getJSONObject(CADENA_PERSONA).toString(), Persona.class);
            fisica = oM.readValue(jsonObject.getJSONObject(CADENA_FISICA).toString(), Fisica.class);
            grupo = grupoService.buscarPorNombre(oM.readTree(request).get(CADENA_GRUPO).get(GRUPO_NOMBRE).asText());
            empresa = oM.readValue(jsonObject.getJSONObject(CADENA_EMPRESA).toString(),Empresa.class);
            domicilio = oM.readValue(jsonObject.getJSONObject(CADENA_DOMICILIO).toString(), Domicilio.class);
            cliente = oM.readValue(jsonObject.getJSONObject(CADENA_CLIENTE).toString(),Cliente.class); // ahora recibe el cliente en el postman
            body = new JSONObject(empresaService.comprobarEmpresaFisica(persona, fisica, cliente, grupo, domicilio, empresa));
            if(empresaService.verificarCorrecto(body)) {
                empresaService.guardarEmpresaFisica(persona, fisica, empresa, cliente, grupo, domicilio, request);
                body.put(KEY_ESTATUS, CODIGO_EXITO);
                return ResponseEntity.ok().body(body.toMap());
            }
            body.put(KEY_ESTATUS, CODIGO_ERRORINESPERADO);
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(body.toMap());
        } catch (Exception e) {
            logger.log(Level.SEVERE, e.getMessage(), e);
            body.put(KEY_ESTATUS, CODIGO_ERRORINESPERADO);
            body.put(KEY_MENSAJE, e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(body.toMap());
        }

    }

    /**
     * Permite obtener los grupos que le corresponden a un correo
     * @param busqueda el correo del usuario con el que se buscaran los grupos
     * @param estatus Define el estatus que deben tener los grupos que se van a mostrar.
     * @param elementos Define la cantidad de elementos que contiene cada pagina.
     * @return retorna una lista de grupos
     */
    @Tag(name = "obtener-grupos")
    @GetMapping ("/obtener-grupos")
    public ResponseEntity <?> obtenerGrupos(@RequestParam String busqueda,
                                            @RequestParam int estatus,
                                            @RequestParam int pagina,
                                            @RequestParam int elementos) {
        boolean permisoAcceso = consultaDePermisos.permisoAccesoConsulta(CADENA_CONFIGURACION, CADENA_GRUPOS, CADENA_CONSULTA);
        if(!permisoAcceso){
            Map<String, Object> body = new HashMap<>();
            body.put(KEY_ESTATUS, CODIGO_SNPERMISOS);
            body.put(KEY_MENSAJE, MENSAJE_ERROR_PERMISOS);
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(body);
        }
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
    @Tag(name = "comprobar-rfc")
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
    @Tag(name = "buscar-regimen-fiscal")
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
    @Tag(name = "comprobar-nombre")
    @GetMapping ("/comprobar-nombre")
    public ResponseEntity<?> comprobarNombre(@RequestParam String nombre){

        int res = fisicaService.comprobarNombre(nombre);

        return(res == CODIGO_EXITO) ? ResponseEntity.ok().body(res) : ResponseEntity.badRequest().body(res);
    }

    /**
     * comprueba las cadenas que se encuentran en los datos generales
     * @param cadena  la cadena que va a validar
     * @return regresa un numero con el valor del estado de la comparación, siendo 0 que paso con éxito,1 que el valor
     * es nulo, 2 que no coincide con el patron
     */
    @Tag(name = "comprobar-cadenas-datosgenerales")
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
    @Tag(name = "comprobar-fechas")
    @GetMapping("/comprobar-fechas")
    public ResponseEntity<?> comprobarFechas(
            @RequestParam("fechaOperacion") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fechaOperacion,
            @RequestParam("fechaUso") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fechaUso) {

        Empresa empresa = new Empresa();
        empresa.setFechaOperacion(fechaOperacion);
        empresa.setFechaUso(fechaUso);

        HashMap res = (HashMap) empresaService.comprobarFechasEmpresa(empresa);

        if (res.get("fecha_uso").equals(0)) {
            return ResponseEntity.ok().body(res);
        } else {
            return ResponseEntity.badRequest().body(res);
        }
    }

    /**
     * Obtiene todos los usuarios relacionados a una empresa y permite filtrarlos.
     */
    @Tag(name = "obtener-usuarios")
    @GetMapping("/obtener-usuarios")
    public ResponseEntity<?> obtenerUsuarios(@RequestParam String nombre, @RequestParam String correo,
                                             @RequestParam int pagina, @RequestParam int elementos,
                                             @RequestParam Long idEmpresa){
        try{
            return ResponseEntity.ok().body(usuarioService.buscarPorNombreOPorCorreo(nombre, correo,
                    pagina, elementos, idEmpresa));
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
    @Tag(name = "guardar-grupo")
    @PostMapping ("/guardar-grupo")
    ResponseEntity <?> guardarGrupo(@RequestBody String request){
        boolean permisoAcceso = consultaDePermisos.permisoAccesoConsulta(CADENA_CONFIGURACION, CADENA_GRUPOS, CADENA_CREAR);
        if(!permisoAcceso){
            Map<String, Object> body = new HashMap<>();
            body.put(KEY_ESTATUS, CODIGO_SNPERMISOS);
            body.put(KEY_MENSAJE, MENSAJE_ERROR_PERMISOS);
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(body);
        }

        JSONObject jsonObject = new JSONObject(request);
        String nombre = jsonObject.get("nombre").toString().trim();
        Grupo grupo = new Grupo();
        Map<String, Object> body = new HashMap<>();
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
    @Tag(name = "obtener-permisos")
    @GetMapping("/obtener-permisos")
    public ResponseEntity <?> guardarPermisos (@RequestParam String tipo) throws JsonProcessingException {
        PermisosJson permisosJson = new PermisosJson();
        ObjectMapper objectMapper = new ObjectMapper();
        Map<Object, Object> permisos = new HashMap<>();
        // El tipo puede ser cliente, colaborador o fabrica, por lo que manejamos el tipo para cada uno.
        if (tipo.equalsIgnoreCase("Fabrica")) {
            permisos = objectMapper.readValue(permisosJson.getFabrica(), new TypeReference<>() {});
        }else if(tipo.equalsIgnoreCase("colaborador") || tipo.equalsIgnoreCase("Cliente")) {
            permisos = objectMapper.readValue(permisosJson.getPredeterminado(), new TypeReference<>() {});
        }

        // Devuelve la respuesta con el cuerpo configurado
        return ResponseEntity.ok().body(permisos);
    }

    /**
     Da de alta un usuario
     * @param datos datos relacionados al usuario comdo un mensaje en String cuando se relaciona a un caso
     *   de uso y un numero cuando se trate de un caso diferente
     * @return retorna el estado de guardado del usuario mostran
     */
    @Tag(name = "guardar-usuario")
    @PostMapping("/guardar-usuario")
    public ResponseEntity<?> guardarUsuario(@RequestBody NewUserDTO datos) throws JsonProcessingException {

        NewUserDTO.EmpresasDTO asignacionEmpresas;
        NewUserDTO.UsuarioDTO usuarioDTO;
        Usuario usuario = new Usuario();
        Map <String, Object> body = new HashMap<>();
        ObjectMapper objectMapper = new ObjectMapper();
        Object respuesta;
        Long idUsuario;
        try {
            usuarioDTO = datos.getUsuario();
            idUsuario = usuarioDTO.getIdUsuarioGeneral();
            asignacionEmpresas = usuarioDTO.getEmpresas();
            usuario.setIdUsuario(usuarioDTO.getIdUsuarioGeneral());
            usuario.setIdCliente(datos.getIdCliente());
            usuario.setNombre(usuarioDTO.getNombre());
            usuario.setNombres(usuarioDTO.getNombres());
            usuario.setPrimerApellido(usuarioDTO.getPrimerApellido());
            usuario.setSegundoApellido(usuarioDTO.getSegundoApellido());
            usuario.setCorreo(usuarioDTO.getCorreo());
            usuario.setTipoUsuario(usuarioDTO.getTipoUsuario());
            String permisos = objectMapper.writeValueAsString(usuarioDTO.getPermisos());
            usuario.setPermisos(permisos);

            body = new HashMap<>();
            if(idUsuario == null) {
                boolean permisoAcceso = consultaDePermisos.permisoAccesoConsulta(CADENA_CONFIGURACION, CADENA_USUARIOS, CADENA_CREAR);
                if(!permisoAcceso){
                    body.put(KEY_ESTATUS, CODIGO_SNPERMISOS);
                    body.put(KEY_MENSAJE, MENSAJE_ERROR_PERMISOS);
                    return ResponseEntity.status(HttpStatus.FORBIDDEN).body(body);
                }
                respuesta = usuarioService.guardarUsuario(usuario);
            }else{
                boolean permisoAcceso = consultaDePermisos.permisoAccesoConsulta(CADENA_CONFIGURACION, CADENA_USUARIOS, CADENA_EDITAR);
                if(!permisoAcceso){
                    body.put(KEY_ESTATUS, CODIGO_SNPERMISOS);
                    body.put(KEY_MENSAJE, MENSAJE_ERROR_PERMISOS);
                    return ResponseEntity.status(HttpStatus.FORBIDDEN).body(body);
                }
                respuesta = usuarioService.actualizarDatosUsuario(usuario);
            }

            if(respuesta.equals(CODIGO_EXITO)){

                if(idUsuario == null){
                    logger.log(Level.INFO, "Guardado de nuevo Usuario");
                    respuesta = usuarioEmpresaService.asignarEmpresas(asignacionEmpresas, usuario.getIdUsuario());

                }else {
                    logger.log(Level.INFO, "Actualizacion de Usuario con id: {}", idUsuario);
                    respuesta = usuarioEmpresaService.actualizarAsignacionEmpresas(idUsuario, asignacionEmpresas);
                }

            }

            body.put(KEY_ESTATUS,respuesta);
            return (respuesta instanceof Integer && (Integer) respuesta == 0)? ResponseEntity.ok().body(body):
                    ResponseEntity.status(HttpStatus.BAD_REQUEST).body(body);
        }catch (Exception e){
            logger.log(Level.SEVERE,e.getMessage(), e);
            body.put(KEY_ESTATUS, CODIGO_ERRORINESPERADO);
            body.put(KEY_MENSAJE, e.getMessage());
            return ResponseEntity.badRequest().body(body);
        }
    }

    /**
     * Obtiene una lista de clientes.
     * @param nombre El nombre por el cual se desea buscar.
     * @return Devuelve una lista paginada de usuarios.
     */
    @Tag(name ="obtener-clientes")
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
    @Tag(name = "alta-cliente")
    @PostMapping ("/alta-cliente")
    public ResponseEntity<?> darDeAltaCliente (@RequestBody String request){
        JSONObject jsonObject = new JSONObject(request);
        try {
            String nombre = jsonObject.get(CADENA_NOMBRE).toString().trim().replaceAll("\\s{2,}", " ");
            Map<String,Object> respuesta = clienteService.darDeAltaCliente(nombre, null);

            return (respuesta.get(KEY_ESTATUS) instanceof Integer && (Integer) respuesta.get(KEY_ESTATUS) == CODIGO_EXITO) ?
                 ResponseEntity.ok().body(respuesta) : ResponseEntity.status(HttpStatus.BAD_REQUEST).body(respuesta);
        } catch (Exception e) {
            throw new IllegalArgumentException(e);
        }
    }

    /**
     * Obtener un regimen societario
     * @param claveRegimen clave por el cual se busca el regimen
     * @return retorna una lista de regimenes que hagan match con la busqueda de la clave del regimen
     */
    @Tag(name = "obtener-regimen-societario")
    @GetMapping ("/obtener-regimen-societario")
    public ResponseEntity<?> obtenerRegimenSocietario(@RequestParam String claveRegimen, int pagina){
        try {
            return ResponseEntity.ok().body(regimenSocietarioService.buscarRegimenPorClave(claveRegimen, pagina));
        }catch (Exception e){
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    /**
     * Obtiene los campos de una empresa
     * @return retorna los campos relacionados con la tabla empresa
     */
    @Tag(name = "obtener-empresa")
    @GetMapping ("/obtener-empresa")
    public ResponseEntity<?> obtenerEmpresa(@RequestParam Long idEmpresa){
        Map<String,Object> body = new HashMap<>();
        try{
            Map<String,Object> empresa = empresaService.obtenerAltaEmpresa(idEmpresa);
            if(!empresa.isEmpty()) {
                return ResponseEntity.ok().body(empresa);
            }
            body.put(KEY_ESTATUS, CODIGO_SNCOINCIDENCIAS);
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(body);
        }catch (Exception e){
            logger.log(Level.SEVERE, e.getMessage(), e);
            body.put(KEY_ESTATUS, CODIGO_ERRORINESPERADO);
            body.put(KEY_MENSAJE, e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(e.getMessage());
        }
    }

    /**
     *Actualiza una empresa
     * @param request recibe la información de la empresa a actualizar
     * @return retorna una respuesta respecto al estado de la actualización
     */
    @Tag(name = "actualizar-empresa")
    @PutMapping ("/actualizar-empresa")
    public ResponseEntity<?> actualizarEmpresa(@RequestBody String request){
        boolean permisoAcceso = consultaDePermisos.permisoAccesoConsulta(CADENA_CONFIGURACION, CADENA_EMPRESAS, CADENA_EDITAR);
        if(!permisoAcceso){
            Map<String, Object> body = new HashMap<>();
            body.put(KEY_ESTATUS, CODIGO_SNPERMISOS);
            body.put(KEY_MENSAJE, MENSAJE_ERROR_PERMISOS);
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(body);
        }
        Map<String,Object> body = empresaService.guardarDatos(request);

        if(body.get(KEY_ESTATUS).equals(CODIGO_EXITO)){
            return ResponseEntity.ok().body(body);
        } else {
            return ResponseEntity.badRequest().body(body);
        }
    }

    /**
     * Encargado de obtener una lista de usuarios para rellenar una lista desplegable.
     */
    @Tag(name = "obtener-usuario")
    @GetMapping ("/obtener-usuario")
    public ResponseEntity<?> obtenerUsuario(
            @RequestParam String filtro, @RequestParam int pagina){
        return ResponseEntity.ok().body(usuarioService.obtenerUsuario(filtro, pagina).getContent());
    }

    /**
     * Permite obtener los paises que contengan la cadena nombre.
     * @param nombre Cadena que se usa como filtro.
     * @return retorna una lista de paises.
     */
    @Tag(name = "obtener-paises")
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
    @Tag(name = "obtener-estados")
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
    @Tag(name = "obtener-municipios")
    @GetMapping ("/obtener-municipios")
    public ResponseEntity <?> obtenerListaMunicipios(@RequestParam Integer id,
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
    @Tag(name = "obtener-ciudades")
    @GetMapping ("/obtener-ciudades")
    public ResponseEntity <?> obtenerListaCiudades(@RequestParam (required = false) Integer idEst,
                                                     @RequestParam (required = false) Integer idMun,
                                                     @RequestParam (required = false) String nombre,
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
    @Tag(name = "obtener-acentamientos")
    @GetMapping ("/obtener-acentamientos")
    public ResponseEntity <?> obtenerListaAcentamientos(@RequestParam Integer idEst,
                                                   @RequestParam Integer idMun,
                                                   @RequestParam Integer idCiu,
                                                   @RequestParam String nombre,
                                                   @RequestParam int pagina) {
        return ResponseEntity.ok().body(acentamientoServ.obtenerListAcentamiento(idEst, idMun, idCiu, nombre, pagina));
    }

    /**
     * En caso de existir devuelve información del grupo.
     * @param idGrupo Identificador del grupo a obtener.
     */
    @Tag(name = "obtener-grupo")
    @GetMapping ("/obtener-grupo")
    public ResponseEntity<?> obtenerGrupo(@RequestParam Long idGrupo){
        Map<String,Object> body = grupoService.obtenerGrupo(idGrupo);

        if(body.get(KEY_ESTATUS).equals(CODIGO_SNCOINCIDENCIAS)){
            return ResponseEntity.badRequest().body(body);
        }
        return ResponseEntity.ok().body(body);
    }

    /**
     * Permite editar el nombre de un grupo existente.
     * @param request Contiene los datos necesarios para realizar la edición.
     */
    @Tag(name = "editar-grupo")
    @PatchMapping("/editar-grupo")
    @Operation(
            summary = "editar nombre de grupo",
            description = "permite editar el nombre de un grupo existente."
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "el grupo ha sido editado correctamente",
                    content = @Content(mediaType = "application/json")),
            @ApiResponse(responseCode = "400", description = "hubo un error al editar el grupo",
                    content = @Content(mediaType = "application/json"))
    })
    public ResponseEntity<?> editarGrupo(@RequestBody String request){
        boolean permisoAcceso = consultaDePermisos.permisoAccesoConsulta(CADENA_CONFIGURACION, CADENA_GRUPOS, CADENA_EDITAR);
        if(!permisoAcceso){
            Map<String, Object> body = new HashMap<>();
            body.put(KEY_ESTATUS, CODIGO_SNPERMISOS);
            body.put(KEY_MENSAJE, MENSAJE_ERROR_PERMISOS);
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(body);
        }

        Map<String, Object> body = grupoService.editarGrupo(request);

        if(body.get(KEY_ESTATUS).equals(0)){
            return ResponseEntity.ok().body(body);
        }
        return ResponseEntity.badRequest().body(body);
    }

    /**
     * Permite actualizar el estatus de un grupo ya sea a 1 o 0 según corresponda.
     * @param request Contiene los datos necesarios para realizar la edición.
     */
    @Tag(name = "actualizar-estatus-grupo")
    @PutMapping ("/actualizar-estatus-grupo")
    public ResponseEntity<?> actualizarEstatusGrupo(@RequestBody String request){
        boolean permisoAcceso = consultaDePermisos.permisoAccesoConsulta(CADENA_CONFIGURACION, CADENA_GRUPOS, CADENA_ELIMINAR);
        if(!permisoAcceso){
            Map<String, Object> body = new HashMap<>();
            body.put(KEY_ESTATUS, CODIGO_SNPERMISOS);
            body.put(KEY_MENSAJE, MENSAJE_ERROR_PERMISOS);
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(body);
        }

        Map<String, Object> body = grupoService.actualizarEstatusGrupo(request);

        if(body.get(KEY_ESTATUS).equals(0)){
            return ResponseEntity.ok().body(body);
        }
        return ResponseEntity.badRequest().body(body);
    }

    /**
     * Permite obtener las zonas horarias que coinciden con el filtro.
     * @param filtro Cadena que funge como filtro.
     * @param elementos Define la cantidad de elementos que contiene cada página.
     * @param pagina Ubicación del solicitante en la paginación.
     */
    @Tag(name = "obtener-zonas-horarias")
    @GetMapping ("/obtener-zonas-horarias")
    public ResponseEntity <?> obtenerGrupos(@RequestParam String filtro,
                                            @RequestParam int pagina,
                                            @RequestParam int elementos) {
        return ResponseEntity.ok().body(zonaHorariaServ.obtenerZonas(filtro, elementos, pagina));
    }
}