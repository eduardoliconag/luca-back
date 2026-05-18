package mx.com.ficachi.fch_luca_back.master.seleccionempresa.services;

import org.springframework.beans.factory.annotation.Autowired;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import mx.com.ficachi.fch_luca_back.master.altadeempresas.entities.*;
import mx.com.ficachi.fch_luca_back.master.altadeempresas.repositories.DomicilioRepository;
import mx.com.ficachi.fch_luca_back.master.altadeempresas.repositories.RegimenSocietarioRepository;
import mx.com.ficachi.fch_luca_back.master.altadeempresas.repositories.TipoRegimenRepository;
import mx.com.ficachi.fch_luca_back.master.altadeempresas.repositories.UsuarioEmpresaRepository;
import mx.com.ficachi.fch_luca_back.master.altadeempresas.service.*;
import mx.com.ficachi.fch_luca_back.master.login.entities.Usuario;
import mx.com.ficachi.fch_luca_back.master.login.repositories.UsuarioRepository;
import mx.com.ficachi.fch_luca_back.master.multitenant.models.entities.TenantContext;
import mx.com.ficachi.fch_luca_back.master.seleccionempresa.entities.Empresa;
import mx.com.ficachi.fch_luca_back.master.seleccionempresa.repositories.EmpresaRepository;
import mx.com.ficachi.fch_luca_back.master.seleccionempresa.utilities.ComDatosGen;
import mx.com.ficachi.fch_luca_back.master.seleccionempresa.utilities.Fechas;
import mx.com.ficachi.fch_luca_back.master.login.services.SessionService;

import mx.com.ficachi.fch_luca_back.master.seleccionempresa.utilities.FilesPath;
import mx.com.ficachi.fch_luca_back.master.seleccionempresa.utilities.Listas;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.json.JSONArray;
import org.json.JSONObject;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.*;
import java.util.logging.Level;
import java.util.logging.Logger;

import static mx.com.ficachi.fch_luca_back.master.seleccionempresa.utilities.Constantes.*;

@Service
public class EmpresaServiceImpl implements EmpresaService{

    @Autowired
    private SessionService sessionService;

    private final EmpresaRepository empresaRepository;
    private final UsuarioRepository usuarioRepository;
    private final TipoRegimenRepository tipoRegimenRepo;
    private final RegimenSocietarioRepository regimenSocietarioRepo;
    private final PersonaService personaService;
    private final MoralService moralService;
    private final FisicaService fisicaService;
    private final GrupoEmpresaService grupoEmpresaService;
    private final RegimenFiscalService regimenFiscalService;
    private final UsuarioEmpresaService usuarioEmpresaService;
    private final GrupoService grupoService;
    private final CreacionBDService creacionBDService;
    private final DomicilioService domicilioService;
    private final ClienteService clienteServ;
    private final RegimenSocietarioService regimenSocServ;
    private final TipoRegimenService tipoRegimenServ;
    private final DomicilioRepository domicilioRepo;
    private final UsuarioEmpresaRepository usuarioEmpresaRepo;
    private final ZonaHorariaService zonaHorariaServ;

    Logger logger = Logger.getLogger(EmpresaServiceImpl.class.getName());

    public EmpresaServiceImpl(EmpresaRepository empresaRepository, UsuarioRepository usuarioRepository,
                              TipoRegimenRepository tipoRegimenRepo, RegimenSocietarioRepository regimenSocietarioRepo,
                              PersonaService personaService, MoralService moralService, FisicaService fisicaService,
                              GrupoEmpresaService grupoEmpresaService, RegimenFiscalService regimenFiscalService,
                              UsuarioEmpresaService usuarioEmpresaService, GrupoService grupoService,
                              CreacionBDService creacionBDService, DomicilioService domicilioService,
                              ClienteService clienteServ, RegimenSocietarioService regimenSocServ,
                              TipoRegimenService tipoRegimenServ, DomicilioRepository domicilioRepo,
                              UsuarioEmpresaRepository usuarioEmpresaRepo, ZonaHorariaService zonaHorariaServ) {
        this.empresaRepository = empresaRepository;
        this.usuarioRepository = usuarioRepository;
        this.tipoRegimenRepo = tipoRegimenRepo;
        this.regimenSocietarioRepo = regimenSocietarioRepo;
        this.personaService = personaService;
        this.moralService = moralService;
        this.fisicaService = fisicaService;
        this.grupoEmpresaService = grupoEmpresaService;
        this.regimenFiscalService = regimenFiscalService;
        this.usuarioEmpresaService = usuarioEmpresaService;
        this.grupoService = grupoService;
        this.creacionBDService = creacionBDService;
        this.domicilioService = domicilioService;
        this.clienteServ = clienteServ;
        this.regimenSocServ = regimenSocServ;
        this.tipoRegimenServ = tipoRegimenServ;
        this.domicilioRepo = domicilioRepo;
        this.usuarioEmpresaRepo = usuarioEmpresaRepo;
        this.zonaHorariaServ = zonaHorariaServ;
    }

    @Override
    public Empresa save(Empresa user) {
        TenantContext.regresarAGeneral();
        Empresa resultado = empresaRepository.save(user);
        TenantContext.regresarALastTenant();
        return resultado;
    }

    @Override
    public List<Map<String,Object>> obtenerEmpresas(String filtro, String correo, int pagina){
        Pageable pageable = PageRequest.of(pagina, 10);
        Optional<Usuario> usuario = usuarioRepository.findPorCorreo(correo);

        if(usuario.isEmpty()){
            return Collections.emptyList();
        }
        if(usuario.get().getTipoUsuario().equals(USUARIOGENERAL_TIPOUSUARIO_FABRICA)){
            return empresaRepository.obtenerEmpresasSNValidar(filtro, pageable).getContent();
        } else {
            return empresaRepository.obtenerEmpresasValidar(filtro, usuario.get().getIdUsuario(), pageable).getContent();
        }
    }

    //Obtiene una lista de años, desde el año de operación hasta cuatro años después de la fecha actual
    @Override
    public List<Integer> obtenerOperacion(String url){
        Optional<Empresa> empresa = empresaRepository.findPorUrl( url );
        List<Integer> fechas = new ArrayList<>();
        if( empresa.isPresent() ) {
            int operacion = empresa.get().getFechaOperacion().getYear();
            for ( int i = operacion; i <= LocalDate.now().getYear() + 4; i++ ) {
                fechas.add( i );
            }
           return fechas;
        }
        else{
            return Collections.emptyList();
        }
    }

    //Obtiene una lista de meses, si es igual al año de inicio solo retorna los meses subsecuentes al de inicio
    @Override
    public List<String> obtenerPeriodo ( String urlEmpresa , int year){
        Optional<Empresa> empresa = empresaRepository.findPorUrl( urlEmpresa );

        if( empresa.isPresent() ) {
            int mesInicio = empresa.get().getFechaOperacion().getMonthValue();

            if( year != empresa.get().getFechaOperacion().getYear()) mesInicio = 1;

            return Fechas.obtenerMesString( mesInicio );
        }
        return Collections.emptyList();
    }

    /**
     * Comprobamos que los datos sean validos y en caso de ser necesario actualizamos los actuales.
     * @param empresa Objeto que tiene los datos necesarios para hacer las validaciones.
     */
    @Override
    public Map<String, Object> comprobarEmpresa(Empresa empresa) {
        String encargado = empresa.getPersonaEncargada();
        String correo = empresa.getCorreoElectronico();
        Map<String, Object> body = new HashMap<>(comprobarFechasEmpresa(empresa));

        Optional<Empresa> empresaActual = empresaRepository.findPorIdEmpresa(empresa.getIdEmpresa());

        if(empresaActual.isPresent()){
            body.putAll(comprobarCorreoYEncargadoActualizacion(correo, encargado, empresaActual.get()));
        } else {
            body.putAll(comprobarCorreoYEncargado(correo, encargado));
            body.put(EMPRESA_ZONAHORARIA, comprobarZonaHoraria(empresa.getZonaHoraria()));
        }

        return body;
    }

    /**
     * Se encarga de verificar que la Zona Horaria asignada sea valida.
     * @param zonaHoraria Zona Horaria que se desea a asignar a la empresa.
     */
    private int comprobarZonaHoraria(String zonaHoraria) {
        if(zonaHoraria == null || zonaHoraria.isEmpty()){
            return CODIGO_EXITO;
        }

        if(!zonaHorariaServ.existeZona(zonaHoraria)){
            return CODIGO_SNCOINCIDENCIAS;
        }

        return CODIGO_EXITO;
    }

    /**
     * Se encarga de revisar si hubo modificaciones en los valores de empresa, en caso de que no se salta las validaciones.
     * @param correo Correo Electronico de la empresa.
     * @param encargado Nombre del encargado de la empresa.
     * @param empresa Empresa la cual se busca actualizar.
     */
    private Map<String, Integer> comprobarCorreoYEncargadoActualizacion(String correo, String encargado, Empresa empresa) {

        if(empresa.getPersonaEncargada().equals(encargado) && empresa.getCorreoElectronico().equals(correo)){
            return Map.of(CADENA_CORREOELECTRONICO, CODIGO_EXITO, EMPRESA_PERSONAENCARGADA, CODIGO_EXITO);
        } else {
            return comprobarCorreoYEncargado(correo, encargado);
        }
    }

    /**
     * Comprobamos las fechas.
     * @param empresa Objeto que tiene los datos a revisar.
     */
    @Override
    public Map<String, Object> comprobarFechasEmpresa(Empresa empresa) {
        Map<String, Object> body = new HashMap<>();

        if (empresa.getFechaOperacion() == null || empresa.getFechaUso() == null) {
            body.put(EMPRESA_FECHAOPERACION, CODIGO_VACIO);
            body.put(EMPRESA_FECHAUSO, CODIGO_VACIO);
            return body;
        }

        LocalDate fechaOperacion = empresa.getFechaOperacion();
        LocalDate fechaUso = empresa.getFechaUso();

        if (fechaOperacion.isAfter(fechaUso)) {
            body.put(EMPRESA_FECHAUSO, CODIGO_SNFORMATO);
            body.put(EMPRESA_FECHAOPERACION, CODIGO_SNFORMATO);
             // La fecha de inicio operación no debe ser posterior a la fecha de inicio de uso de la aplicación
        } else {
            body.put(EMPRESA_FECHAUSO, CODIGO_EXITO);
            body.put(EMPRESA_FECHAOPERACION, CODIGO_EXITO);// Fecha correcta
        }
        return body;
    }

    /**
     * Guarda una empresa
     * @param empresa la empresa la cuál se piensa guardar
     * @param cliente el cliente de un usuario al que corresponde para asignar el idCliente
     * @param persona la persona de la cuál piensa guardarse el idPersona
     */
    @Override
    public void guardarEmpresa (Empresa empresa, Cliente cliente, Persona persona){
        int numeroRFC = empresaRepository.repetidos(persona.getRfc());
        if(empresa.getZonaHoraria() == null || empresa.getZonaHoraria().isEmpty()){
            empresa.setZonaHoraria(FECHA_ZONA_MEXICO);
        }

        String url = CADENA_PRETENANT + persona.getRfc() + ((numeroRFC>0) ? CARACTER_GUION + numeroRFC : CARACTER_VACIO);
        empresa.setIdPersona(persona.getIdPersona());
        empresa.setIdCliente(cliente.getIdCliente());
        empresa.setUrl(url.toLowerCase());
        empresa.setEjercicioActivo(LocalDate.now().getYear());
        empresa.setPeriodoActivo(LocalDate.now().getMonthValue());
        TenantContext.regresarAGeneral();
        empresaRepository.save( empresa );
        TenantContext.regresarALastTenant();
    }

    /**
     * Busca una empresa por el url
     * @param url el url de la empresa de la cuál se busca
     * @return retorna la empresa si existe, null si no lo encuentra
     */
    @Override
    public Empresa buscarPorUrl(String url) {
        Optional<Empresa> empresa = empresaRepository.findPorUrl(url);

        return empresa.orElse(null);
    }

    /**
     * Sirve para obtener los datos de una empresa
     * @param idEmpresa el id de la empresa de la cuál se obtiene la información
     * @return retorna todos los campos del formulario alta-empresas;
     * fecha_uso, tipo, id_cliente, usuarios_generales, nombre_comercial, fecha_operación, id_empresa,
     * razon_social / (nombre, nombres, primer_apellido_segundo_apellido),
     * regimenes_fiscales, id_grupo_empresa,rfc, nombre_centro_costo,sucursales.
     */
    @Override
    public Map<String, Object> obtenerAltaEmpresa(Long idEmpresa) throws JsonProcessingException {

        Optional<Empresa> empresaOptional = empresaRepository.findPorIdEmpresa(idEmpresa);

        if (empresaOptional.isEmpty()) {
            return Collections.emptyMap();
        }

        Empresa empresa = empresaOptional.get();
        ObjectMapper objectMapper = new ObjectMapper();
        Optional<Persona> personaOptional = personaService.buscarPorId(empresa.getIdPersona());
        if (personaOptional.isEmpty()) {
            return Collections.emptyMap();
        }
        Map<String, Object> altaEmpresa = new HashMap<>();
        Persona persona = personaOptional.get();
        // Verifica que persona esté presente antes de continuar
        String tipo = persona.getTipo();

        if (CADENA_FISICA.equalsIgnoreCase(ComDatosGen.normalizarTexto(tipo))) {
            String jsonEmpresa = objectMapper.writeValueAsString(empresaRepository.obtenerAltaEmpresaFisica(idEmpresa));

            altaEmpresa.putAll(ordenarJsonEmpresa(jsonEmpresa));
            altaEmpresa.putAll(Listas.deStringAMap(altaEmpresa,
                    new ArrayList<>(List.of(TIPOREGIMEN_ID, USUARIOGENERAL_ID))));
            altaEmpresa.putAll(Listas.deStringAMapConvString(altaEmpresa,
                    new ArrayList<>(List.of(TIPOREGIMEN_REGIMENFISCAL))));
        } else if (tipo.equalsIgnoreCase(CADENA_MORAL)) {
            String jsonEmpresa = objectMapper.writeValueAsString(empresaRepository.obtenerAltaEmpresaMoral(idEmpresa));
            altaEmpresa.putAll(ordenarJsonEmpresa(jsonEmpresa));
            altaEmpresa.putAll(Listas.deStringAMap(altaEmpresa,
                    new ArrayList<>(List.of(USUARIOGENERAL_ID))));
        }
        return altaEmpresa;

    }
    /**
     * Ordena los datos de una empresa en un mapa
     * @param json json de la empresa
     * @return retorna un mapa con los datos de la empresa ordenados
     */
    @Override
    public Map<String,Object> ordenarJsonEmpresa (String json){
        try {
            JSONObject jsonObject = new JSONObject(json);
            ObjectMapper objectMapper = new ObjectMapper();
            Map<String, Object> empresaJson = new HashMap<>();
            GrupoEmpresa grupoEmpresa = objectMapper.readValue(json, GrupoEmpresa.class);
            Fisica fisica = objectMapper.readValue(json, Fisica.class);
            Moral moral = objectMapper.readValue(json, Moral.class);
            Persona persona = objectMapper.readValue(json, Persona.class);
            Empresa empresa = objectMapper.readValue(json, Empresa.class);
            Cliente cliente = objectMapper.readValue(json, Cliente.class);
            Domicilio domicilio = objectMapper.readValue(json, Domicilio.class);

            empresaJson.put(CADENA_GRUPOEMPRESA, grupoEmpresa);
            empresaJson.put(USUARIOGENERAL_ID, jsonObject.get(USUARIOGENERAL_ID));
            empresaJson.put(TIPOREGIMEN_REGIMENFISCAL,jsonObject.get(TIPOREGIMEN_REGIMENFISCAL));
            empresaJson.put(TIPOREGIMEN_ID, jsonObject.get(TIPOREGIMEN_ID));
            empresaJson.put(CADENA_PERSONA, persona);
            empresaJson.put(CADENA_EMPRESA, empresa);
            empresaJson.put(CADENA_CLIENTE, cliente);
            empresaJson.put(CADENA_DOMICILIO, domicilio);

            if(ComDatosGen.normalizarTexto(jsonObject.get(PERSONA_TIPO).toString()).equalsIgnoreCase(CADENA_FISICA)){
                empresaJson.put (CADENA_FISICA, fisica);
            }else if(ComDatosGen.normalizarTexto(jsonObject.get(PERSONA_TIPO).toString()).equalsIgnoreCase(CADENA_MORAL)){
                empresaJson.put (CADENA_MORAL, moral);
                empresaJson.put (CADENA_REGIMENSOCIETARIO,jsonObject.get(CADENA_CLAVE));
            }

            return empresaJson;
        } catch (Exception e) {
            logger.log(Level.SEVERE,e.getMessage(),e);
            return Collections.emptyMap();
        }
    }

    /**
     * guarda los datos de una emrpesa correspondiente
     * @param request el JSON con los datos de la empresa
     * @return retorna una lista de estados de la actualización de la empresa
     */
    @Override
    public Map<String, Object> guardarDatos(String request) {
        JSONObject body = new JSONObject();
        try {
            ObjectMapper objectMapper = new ObjectMapper();
            JSONObject jsonObject = new JSONObject(request);
            Long idEmpresa = jsonObject.getJSONObject(CADENA_EMPRESA).getLong(EMPRESA_ID);

            Map<String, Object> entidadesEmpresaTemp = obtenerEntidadesEmpresa(idEmpresa);
            Map<String, Object> entidadesEmpresa = Listas.deStringAMap(
                    entidadesEmpresaTemp, List.of(TIPOREGIMEN_ID, USUARIOGENERAL_ID));

            // Deserializar objetos desde el JSON
            Persona persona = objectMapper.readValue(jsonObject.getJSONObject(CADENA_PERSONA).toString(), Persona.class);
            Fisica fisica = (jsonObject.has(CADENA_FISICA)) ?
                    objectMapper.readValue(jsonObject.getJSONObject(CADENA_FISICA).toString(), Fisica.class) : null;
            Moral moral = (jsonObject.has(CADENA_MORAL)) ?
                    objectMapper.readValue(jsonObject.getJSONObject(CADENA_MORAL).toString(), Moral.class) : null;
            Empresa empresa = objectMapper.readValue(jsonObject.getJSONObject(CADENA_EMPRESA).toString(), Empresa.class);
            Grupo grupo = grupoService.buscarPorNombre(jsonObject.getJSONObject(CADENA_GRUPO).getString(GRUPO_NOMBRE));
            Domicilio domicilio = objectMapper.readValue(jsonObject.getJSONObject(CADENA_DOMICILIO).toString(),
                    Domicilio.class);
            Cliente cliente = objectMapper.readValue(jsonObject.getJSONObject(CADENA_CLIENTE).toString(), Cliente.class);
            List<Long> regimenesRegistrados = objectMapper.readValue(
                    jsonObject.getJSONArray(TIPOREGIMEN_ID).toString(), new TypeReference<>(){});

            if (fisica != null){
                body = new JSONObject(comprobarEmpresaFisica(persona, fisica, cliente, grupo, domicilio, empresa));
            } else {
                Optional<Moral> personaMoral = moralService.buscarPersonaMoral(moral.getIdMoral());

                if(personaMoral.isPresent()){
                    body = new JSONObject(comprobarEmpresaMoral(persona, moral, cliente, grupo, domicilio, empresa,
                            personaMoral.get().getRazonSocial().toLowerCase().
                                    equals(moral.getRazonSocial().toLowerCase().trim())));
                }


            }
            if(verificarCorrecto(body)) {
                // Actualizar entidades usando métodos separados para claridad
                actualizarPersona(entidadesEmpresa, persona);
                actualizarMoral(entidadesEmpresa, moral);
                actualizarFisica(entidadesEmpresa, fisica);
                actualizarGrupoEmpresa(entidadesEmpresa, empresa, grupo);
                actualizarRegimenesFiscales(entidadesEmpresa, regimenesRegistrados);
                actualizarCliente(cliente);
                empresa.setIdCliente(cliente.getIdCliente());
                actualizarEmpresa(entidadesEmpresa, empresa);
                actualizarUsuarioEmpresa(entidadesEmpresa, request);
                actualizarDomicilio(entidadesEmpresa, domicilio);
                body.put(KEY_ESTATUS, CODIGO_EXITO);
            } else {
                body.put(KEY_ESTATUS, CODIGO_ERRORINESPERADO);
            }
        } catch (Exception e) {
            logger.log(Level.SEVERE, e.getMessage(), e);
            body.put(KEY_ESTATUS, CODIGO_ERRORINESPERADO);
            body.put(KEY_MENSAJE, e.getMessage());
        }
        return body.toMap();
    }

    /**
     * Obtiene las entidades de una empresa
     * @param idEmpresa a partir de la id de la empresa, comienza la busqueda de las entidades guardadas en la base
     *                  de datos
     * @return retorna un map con todas las entidades
     */
    @Override
    public Map<String, Object> obtenerEntidadesEmpresa (Long idEmpresa){
        Optional<Empresa> empresa = empresaRepository.findPorIdEmpresa(idEmpresa);
        ObjectMapper objectMapper = new ObjectMapper();

        try{
            if(empresa.isPresent()) {
                Empresa empresaActual = empresa.get();
                String tipo = personaService.buscarPorId(empresaActual.getIdPersona()).get().getTipo();

                if(ComDatosGen.normalizarTexto(tipo).equalsIgnoreCase(CADENA_FISICA)) {
                    return ordenarJsonEmpresa(objectMapper.writeValueAsString(
                            empresaRepository.obtenerEntidadesEmpresaFisica(idEmpresa)));
                }else if( ComDatosGen.normalizarTexto(tipo).equalsIgnoreCase(CADENA_MORAL)){
                    return ordenarJsonEmpresa(objectMapper.writeValueAsString(
                            empresaRepository.obtenerEntidadesEmpresaMoral(idEmpresa)));
                }
                return Collections.emptyMap();
            }
            return Collections.emptyMap();
        }catch (Exception e){
            logger.log(Level.SEVERE, e.getMessage(), e);
            return Collections.emptyMap();
        }
    }

    /**
     * Actualiza una persona
     * @param entidadesEmpresa la lista de la cuál obtiene los datos restantes de la persona
     * @param persona toma el rfc, nombre comercial de la persona a guardar
     */
    @Override
    public void actualizarPersona(Map<String, Object> entidadesEmpresa, Persona persona) {
        entidadesEmpresa.computeIfPresent(CADENA_PERSONA, (key, valor) -> {
            Persona personaTemp = (Persona) valor;
            if (persona.getNombreComercial() != null) {
                personaTemp.setNombreComercial(persona.getNombreComercial().trim());
            }
            personaService.guardarPersona(personaTemp);
            return personaTemp;
        });
    }

    /**
     * Actualiza una persona moral
     * @param entidadesEmpresa la lista de la cuál obtiene los datos restantes de la moral
     * @param moral toma la razón social, id del regimen societario de la moral a guardar
     */
    @Override
    public void actualizarMoral(Map<String, Object> entidadesEmpresa, Moral moral) {
        if(moral != null ) {
            entidadesEmpresa.computeIfPresent(CADENA_MORAL, (key, valor) -> {
                Moral moralTemp = (Moral) valor;
                moralTemp.setRazonSocial(moral.getRazonSocial());
                moralTemp.setIdRegimenSocietario(moral.getIdRegimenSocietario());
                moralService.guardarMoral(moralTemp);
                return moralTemp;
            });
        }
    }

    /**
     * Actualiza una persona Fisica
     * @param entidadesEmpresa la lista de la cuál obtiene los datos restantes de la moral
     * @param fisica toma el nombre, nombres, primer apellido y segundo apellido para guardar a la persona fisica
     */
    @Override
    public void actualizarFisica(Map<String, Object> entidadesEmpresa, Fisica fisica) {
        if(fisica != null) {
            entidadesEmpresa.computeIfPresent(CADENA_FISICA, (key, valor) -> {
                Fisica fisicaTemp = fisicaService.buscarPorId(((Fisica) valor).getIdFisica()).get();
                fisicaTemp.setNombre(fisica.getNombre());
                fisicaTemp.setNombres(fisica.getNombres());
                fisicaTemp.setPrimerApellido(fisica.getPrimerApellido());
                fisicaTemp.setSegundoApellido(fisica.getSegundoApellido());
                fisicaService.actualizarFisica(fisicaTemp);
                return fisicaTemp;
            });
        }
    }

    /**
     * Actualiza la relacion que existe entre una empresa y un grupo
     * @param entidadesEmpresa entidad que utiliza para saber si ya pertenece a un grupo
     * @param grupo el grupo
     * @param empresa
     */
    @Override
    public void actualizarGrupoEmpresa(Map<String, Object> entidadesEmpresa, Empresa empresa, Grupo grupo) {
        entidadesEmpresa.computeIfPresent(CADENA_GRUPOEMPRESA, (key, valor) -> {
            GrupoEmpresa grupoEmpresaTemp = (GrupoEmpresa) valor;
            if(grupoEmpresaTemp.getIdGrupoEmpresa() != null && grupo == null){
                grupoEmpresaService.eliminarRelacion(empresa.getIdEmpresa());
            }else if(grupo != null){
                grupoEmpresaTemp.setIdGrupo(grupo.getIdGrupo());
                grupoEmpresaTemp.setIdEmpresa(empresa.getIdEmpresa());
                grupoEmpresaService.guardarGrupoEmpresa(grupoEmpresaTemp);
            }
            return grupoEmpresaTemp;
        });
    }

    @Override
    public void actualizarRegimenesFiscales(Map<String, Object> entidadesEmpresa, List<Long> idTipoRegimenNuevo) {

        entidadesEmpresa.computeIfPresent(TIPOREGIMEN_ID, (key, valor) -> {

            Empresa empresa = (Empresa)entidadesEmpresa.get(CADENA_EMPRESA);

            List<Long> idTipoRegimenRegistrado = ((List<?>) valor).stream()
                    .map(id -> ((Number) id).longValue()) // Convertimos cada elemento a Long
                    .toList();

            List<RegimenFiscal> regimenesNuevos = idTipoRegimenNuevo.stream()
                    .filter(idActual -> !idTipoRegimenRegistrado.contains(idActual))
                    .map(idTipoNuevo -> {
                        RegimenFiscal regimenFiscal = new RegimenFiscal();
                        regimenFiscal.setIdTipoRegimen(idTipoNuevo);
                        // Asigna el ID de persona basado en el primer elemento de la lista existente
                        regimenFiscal.setIdPersona(empresa.getIdPersona());
                        return regimenFiscal;
                    }).toList();

            List<Long> regimenesEliminar = idTipoRegimenRegistrado.stream()
                    .filter(idTipo -> !idTipoRegimenNuevo.contains(idTipo))
                    .toList();

            if(!regimenesEliminar.isEmpty()){
                regimenFiscalService.borrarListaRegimenFiscal(regimenesEliminar, empresa.getIdPersona());
            }
            regimenFiscalService.guardarListaRegimenFiscal(regimenesNuevos);

            return idTipoRegimenRegistrado; // Devolver la lista procesada
        });
    }

    @Override
    public void actualizarUsuarioEmpresa( Map<String, Object> entidadesEmpresa,String request) {
        try {
            JSONObject jsonObject = new JSONObject(request);
            Long idEmpresa = jsonObject.getJSONObject(CADENA_EMPRESA).getLong(EMPRESA_ID);
            ObjectMapper objectMapper = new ObjectMapper();
            List<Long> agregados = objectMapper.readValue(
                    jsonObject.getJSONObject(USUARIOEMPRESA_ID).getJSONArray(USUARIOEMPRESA_ARRAY_NAME_AGREGADOS)
                            .toString(), new TypeReference<>() {
                    });
            List<Long> eliminados = objectMapper.readValue(
                    jsonObject.getJSONObject(USUARIOEMPRESA_ID).getJSONArray(USUARIOEMPRESA_ARRAY_NAME_ELIMINADOS)
                            .toString(), new TypeReference<>() {
                    });

            List<UsuarioEmpresa> usuariosAgregados =
                    agregados.stream().map(valor -> {
                        UsuarioEmpresa nuevo = new UsuarioEmpresa();
                        nuevo.setIdEmpresa(idEmpresa);
                        nuevo.setIdUsuarioGeneral(valor);
                        return nuevo;
                    }).toList();
            List<UsuarioEmpresa> usuariosEliminados =
                    usuarioEmpresaService.findByIdUsuarioGeneral(eliminados).stream()
                            .filter(usuarioActual -> Objects.equals(usuarioActual.getIdEmpresa(), idEmpresa))
                            .toList();
            if(!usuariosAgregados.isEmpty()) {
                usuarioEmpresaService.guardarListaUsuariosEmpresa(usuariosAgregados);
            }
            if(!usuariosEliminados.isEmpty()) {
                usuarioEmpresaService.borrarListaUsuariosEmpresa(usuariosEliminados);
            }
        }catch (Exception e){
            logger.log(Level.SEVERE, e.getMessage(), e);
        }
    }


    @Override
    public void actualizarEmpresa(Map<String, Object> entidadesEmpresa, Empresa empresa) {
        entidadesEmpresa.computeIfPresent(CADENA_EMPRESA, (key, valor) -> {
            Empresa empresaTemp = (Empresa) valor;
            String llave = empresaRepository.obtenerRutaLlavePorId(empresa.getIdEmpresa());
            String cer = empresaRepository.obtenerRutaCertificadoPorId(empresa.getIdEmpresa());
            empresaTemp.setFechaOperacion(empresa.getFechaOperacion());
            empresaTemp.setFechaUso(empresa.getFechaUso());
            empresaTemp.setIdCliente(empresa.getIdCliente());
            empresaTemp.setCorreoElectronico(empresa.getCorreoElectronico());
            empresaTemp.setPersonaEncargada(empresa.getPersonaEncargada());
            empresaTemp.setZonaHoraria(empresa.getZonaHoraria());
            empresaTemp.setEjercicioActivo(LocalDate.now().getYear());
            empresaTemp.setPeriodoActivo(LocalDate.now().getMonthValue());
            empresaTemp.setEstatus(1);
            empresaTemp.setCertificadoDigital(cer);
            empresaTemp.setClavePrivada(llave);
            TenantContext.regresarAGeneral();
            empresaRepository.save(empresaTemp);
            TenantContext.regresarALastTenant();
            return empresaTemp;
        });
    }

    @Override
    public void actualizarDomicilio(Map<String, Object> entidadesEmpresa, Domicilio domicilio) {
        entidadesEmpresa.computeIfPresent(CADENA_DOMICILIO, (key, valor) -> {
            Domicilio domicilioTemp = (Domicilio) valor;

            domicilioTemp.setCalle(domicilioService.corregirCadenas(domicilio.getCalle(), false));
            domicilioTemp.setNoInterior(domicilioService.corregirCadenas(domicilio.getNoInterior(), true));
            domicilioTemp.setNoExterior(domicilioService.corregirCadenas(domicilio.getNoExterior(), false));
            domicilioTemp.setReferencia(domicilioService.corregirCadenas(domicilio.getReferencia(), true));
            domicilioTemp.setEntreEntre(domicilioService.corregirCadenas(domicilio.getEntreEntre(), true));
            domicilioTemp.setColoniaFraccionamiento(domicilioService.corregirCadenas(domicilio.
                    getColoniaFraccionamiento(), false));
            domicilioTemp.setCp(domicilioService.corregirCadenas(domicilio.getCp(), false));
            domicilioTemp.setCiudadPoblacionComunidad(domicilioService.corregirCadenas(domicilio.
                    getCiudadPoblacionComunidad(), false));
            domicilioTemp.setMunicipioDelegacion(domicilioService.corregirCadenas(domicilio.
                    getMunicipioDelegacion(), false));
            domicilioTemp.setEstado(domicilioService.corregirCadenas(domicilio.getEstado(), false));
            domicilioTemp.setPais(domicilioService.corregirCadenas(domicilio.getPais(), false));
            TenantContext.regresarAGeneral();
            domicilioRepo.save(domicilioTemp);
            TenantContext.regresarALastTenant();
            return domicilioTemp;
        });
    }

    @Override
    public void actualizarCliente(Cliente cliente) {
        clienteServ.darDeAltaCliente(cliente.getNombreCliente(), cliente.getIdCliente());
    }

    @Override
    public void guardarEmpresaMoral(Persona persona, Moral moral, Empresa empresa, Cliente cliente, Grupo grupo,
                                    Domicilio domicilio, RegimenFiscal regimenFiscal, String request){
        try {
            personaService.guardarPersona(persona, CADENA_MORAL);//Guarda en la tabla personas
            moralService.guardarMoral(moral, persona); //guarda los valores que son cadenas con una mayúscula al inicio de cada palabra
            guardarEmpresa(empresa, cliente, persona);//guarda en la tabla empresas
            clienteServ.darDeAltaCliente(CARACTER_VACIO, cliente.getIdCliente());
            grupoService.asignarGrupoEmpresa(grupo, empresa);//guarda en la tabla grupos_empresas
            regimenFiscalService.guardarRegimenFiscal(regimenFiscal, persona);//guarda en la tabla de regimenes_fiscales
            domicilio.setIdEmpresa(empresa.getIdEmpresa());
            domicilioService.guardarDomicilio(domicilio);
            String url = empresa.getUrl().toLowerCase();
            usuarioEmpresaService.guardarArrayUsuarios(request, buscarPorUrl(url).getIdEmpresa());
            creacionBDService.createDatabase(url);
            logger.log(Level.SEVERE, TENANTCONTEXT_CAMBIODETENANT_SAT);
            TenantContext.setCurrentTenant(url); // Esto se hace debido a que necesitamos conocer la empresa para poder subir correctamente las credenciales del SAT.
        }catch (Exception e){
            logger.log(Level.SEVERE, e.getMessage(), e);
        }
    }

    @Override
    public void guardarEmpresaFisica(Persona persona, Fisica fisica, Empresa empresa, Cliente cliente, Grupo grupo,
                                     Domicilio domicilio, String request) {
        try {
            personaService.guardarPersona(persona, CADENA_FISICA);
            fisicaService.guardarFisica(fisica, persona);
            guardarEmpresa(empresa, cliente, persona);
            clienteServ.darDeAltaCliente(CARACTER_VACIO, cliente.getIdCliente());
            grupoService.asignarGrupoEmpresa(grupo, empresa);
            regimenFiscalService.guardarListaRegimenFiscal(request, persona);
            domicilio.setIdEmpresa(empresa.getIdEmpresa());
            domicilioService.guardarDomicilio(domicilio);
            String url = empresa.getUrl().toLowerCase();
            usuarioEmpresaService.guardarArrayUsuarios(request,
                    buscarPorUrl(url).getIdEmpresa());
            creacionBDService.createDatabase(url);
            logger.log(Level.SEVERE, TENANTCONTEXT_CAMBIODETENANT_SAT);
            TenantContext.setCurrentTenant(url); // Esto se hace debido a que necesitamos conocer la empresa para poder subir correctamente las credenciales del SAT.
        }catch (Exception e){
            logger.log(Level.SEVERE, e.getMessage(), e);
        }
    }

    /**
     * Comprueba que todas las entidades que conforman una empresa sean correctas
     * @param persona persona relacionada a la empresa
     * @param fisica persona fisica relacionada a la empresa
     * @param grupo grupo al cuál fue asignado el usuario
     * @param domicilio domicilio a dar de alta.
     * @param empresa la empresa a dar de alta
     * @return entrega un JSON con las respuestas de cada entidad
     */
    @Override
    public String comprobarEmpresaFisica(Persona persona, Fisica fisica, Cliente cliente,
                                         Grupo grupo, Domicilio domicilio, Empresa empresa){
        JSONObject body = new JSONObject();

        if(persona.getRfc() != null){
            body.put(CADENA_PERSONA, personaService.comprobarPersona(persona, true));
        }
        body.put(CADENA_FISICA, fisicaService.comprobarFisica(fisica));
        body.put(CADENA_GRUPO, grupoService.comprobarGrupo(grupo));
        body.put(CADENA_DOMICILIO, domicilioService.comprobarDomicilio(domicilio));
        body.put(CADENA_EMPRESA, comprobarEmpresa(empresa));
        body.put(CADENA_CLIENTE, clienteServ.comprobarCliente(cliente.getIdCliente()));
        return body.toString();
    }

    /**
     * Comprueba que un json sea correcto
     * @param jsonObject un json con el estado de las entidades, donde comprueba que todos digan "correcto"
     * @return retorna verdadero si todos son true
     */
    @Override
    public boolean verificarCorrecto(JSONObject jsonObject) {
        for (String key : jsonObject.keySet()) {
            if (KEY_ESTATUS.equals(key)) {
                continue;
            }

            Object value = jsonObject.get(key);
            if (esInvalido(value)) {
                return false;
            }
        }
        return true;
    }

    private boolean esInvalido(Object value) {
        if (value == null) {
            return true;
        }

        if (value instanceof JSONObject jsonObject) {
            return !verificarCorrecto(jsonObject);
        }

        if (value instanceof JSONArray jsonArray) {
            return !validarJSONArray(jsonArray);
        }

        if (value instanceof Integer || value instanceof Long) {
            return !value.equals(CODIGO_EXITO);
        }

        return true;
    }

    private boolean validarJSONArray(JSONArray jsonArray) {
        for (Object obj : jsonArray) {
            if (esInvalido(obj)) {
                return false;
            }
        }
        return true;
    }

    /**
     * Validamos que exista la empresa que es dueña del id que obtenemos y luego validamos que el estatus sea 0
     *  (Inactivo) o 1 (Activo).
     * @param request Contiene todos los datos necesarios para hacer el cambio.
     */
    @Override
    public Map<String, Object> actualizarEstatusEmpresa(String request) {
        Map<String, Object> body = new HashMap<>();
        JSONObject json = new JSONObject(request);
        Long id = json.getLong("idEmpresa");
        int estatus = (int) json.getLong(KEY_ESTATUS);
        Optional<Empresa> empresa;

        empresa = empresaRepository.findPorIdEmpresa(id);

        if(empresa.isEmpty()){
            body.put(KEY_ESTATUS, CODIGO_SNCOINCIDENCIAS);
        } else if(estatus != 1 && estatus != 0) {
            body.put(KEY_ESTATUS, CODIGO_SNFORMATO);
        } else {
            empresa.get().setEstatus(estatus);
            TenantContext.regresarAGeneral();
            empresaRepository.save(empresa.get());
            TenantContext.regresarALastTenant();
            body.put(KEY_ESTATUS, CODIGO_EXITO);
        }
        return body;
    }

    /**
     * Revisamos que exista la url de la BD antes de movernos de tenant.
     * @param url Cadena perteneciente al nombre de una BD.
     */
    @Override
    public Map<String, Object> validarUrl(String url) {
        Map<String, Object> resultado = new HashMap<>();
        Optional<Empresa> empresa = empresaRepository.findPorUrl(url);
        Usuario current = usuarioRepository.findPorCorreo(TenantContext.getCurrentUser()).get();
        logger.log(Level.INFO, "Usuario actual: " + current.getCorreo());

        if(empresa.isPresent()){
            if(!current.getTipoUsuario().equals(USUARIOGENERAL_TIPOUSUARIO_FABRICA) &&
                    usuarioEmpresaRepo.existeRelacion(empresa.get().getIdEmpresa(), current.getIdUsuario()) == 0){
                resultado.put(KEY_ESTATUS, CODIGO_ERRORINESPERADO);
            } else {
                resultado.put(KEY_ESTATUS, CODIGO_EXITO);
            }
        } else {
            resultado.put(KEY_ESTATUS, CODIGO_SNCOINCIDENCIAS);
        }
        return resultado;
    }

    @Override
    public String comprobarEmpresaMoral(Persona persona, Moral moral, Cliente cliente,
                                        Grupo grupo, Domicilio domicilio, Empresa empresa, boolean sNCambio){
        JSONObject body = new JSONObject();
        if(persona.getRfc() != null){
            body.put(CADENA_PERSONA, personaService.comprobarPersona(persona, false));
        }
        body.put(CADENA_MORAL, sNCambio ? 0 : moralService.comprobarMoral (moral));
        body.put(CADENA_GRUPO, grupoService.comprobarGrupo(grupo));
        body.put(CADENA_DOMICILIO, domicilioService.comprobarDomicilio(domicilio));
        body.put(CADENA_EMPRESA, comprobarEmpresa(empresa));
        body.put(CADENA_CLIENTE, clienteServ.comprobarCliente(cliente.getIdCliente()));
        return body.toString();
    }

    /**
     * Retorna una lista con todas las empresas registradas que cumplan con los filtros.
     */
    @Override
    public Page<Map<String, Object>> obtenerEmpresasRegistradas(
            String nombre, String nombreComercial, String rfc, String nombreGrupo, int estatus, int numeroPagina) {
        int tamanopagina = (numeroPagina == 0 ) ? 50: 15;
        Pageable pageable = PageRequest.of(numeroPagina, tamanopagina);

        return empresaRepository.buscarEmpresas(nombre, nombreComercial, rfc, nombreGrupo, estatus, pageable);
    }

    public void exportarAExcel(String newFilePath) {
        // Obtener la lista de empresas desde el repositorio
        List<Map<String, Object>> empresas = empresaRepository.formatoExportar();

        // Ruta del archivo de plantilla
        String archivo =  FilesPath.ABSOLUTE_PATH + "IMP_Plantilla\\Formato_importar_Empresas(plantilla)" + EXTENSION_XLSX;

        try (FileInputStream fis = new FileInputStream(archivo);
             Workbook workbook = new XSSFWorkbook(fis)) {

            // Obtener la hoja "Empresas"
            Sheet empresasSheet = workbook.getSheet(PLANTILLA_NOMBREHOJA);

            // Verificar que la hoja "Empresas" existe
            if (empresasSheet == null) {
                throw new IllegalArgumentException(MENSAJE_ERROR_NOEXISTEHOJAPLANTILLA);
            }

            // Encontrar las columnas según los nombres de las cabeceras
            Row headerRow = empresasSheet.getRow(1);  // Asumiendo que la primera fila (índice 1) tiene los encabezados
            Map<String, Integer> columnIndexes = new HashMap<>();
            Map<String, CellStyle> columnStyles = new HashMap<>(); // Mapa para almacenar los estilos
            Row firstDataRow = empresasSheet.getRow(2);
            Cell dataCell = firstDataRow.getCell(1); // Columna B (índice 1)
            CellStyle estilo = dataCell.getCellStyle();            // Buscar cada columna por su nombre y guardar su índice y estilo

            for (int i = 0; i < headerRow.getLastCellNum(); i++) {
                Cell cell = headerRow.getCell(i);
                creacionDeFormatoExcel(cell, columnIndexes, i, columnStyles, estilo);
            }

            // Ahora que tenemos los índices de las columnas, comenzamos a insertar los valores de la lista de empresas
            // Empezamos desde la fila 2 (índice 2) y vaciamos las columnas correspondientes
            int rowNum = 2;  // Empezamos en la fila 3 (índice 2), asumiendo que la fila 1 es el encabezado
            for (Map<String, Object> empresa : empresas) {
                rowNum = llenadoDeHojaDeExel(empresa, empresasSheet, rowNum, columnIndexes, columnStyles);
            }

            guardarArchivoModificado(newFilePath, workbook);

        } catch (IOException e) {
            logger.log(Level.SEVERE,"Error: {}", e.getMessage());
        }
    }

    private void guardarArchivoModificado(String newFilePath, Workbook workbook) {
        // Guardar el archivo modificado con los datos insertados
        try (FileOutputStream fos = new FileOutputStream(newFilePath)) {
            workbook.write(fos);
            logger.log(Level.SEVERE, LOGGER_EXPORTACIONCORRECTA, newFilePath);
        } catch (IOException e) {
            logger.log(Level.SEVERE,LOGGER_ERROR_GUARDADODEEXPORTACION, e.getMessage());
        }
    }

    /**
     * Llena la plantilla que creamos anteriormente con los datos obtenidos de la consulta hecha a nuestra BD.
     * @param empresa Contiene la información de la BD.
     * @param empresasSheet Hoja de Excel donde se escribirán los datos.
     * @param rowNum Número de fila donde esbribirán los datos.
     * @param columnIndexes Número de columnas que existen.
     * @param columnStyles Estilos para cada columna.
     */
    private int llenadoDeHojaDeExel(Map<String, Object> empresa, Sheet empresasSheet, int rowNum,
                                    Map<String, Integer> columnIndexes, Map<String, CellStyle> columnStyles) {
        Row row = empresasSheet.getRow(rowNum);
        if (row == null) {
            row = empresasSheet.createRow(rowNum);
        }
        // Insertar los valores en las columnas correspondientes usando el índice
        setCellValueAndStyle(row, columnIndexes.get(TIPOREGIMEN_TIPO),
                String.valueOf(empresa.get(TIPOREGIMEN_TIPO)), columnStyles.get(TIPOREGIMEN_TIPO));
        String nombre = empresa.get(CADENA_NOMBRE) == null ? CARACTER_VACIO :
                empresa.get(CADENA_NOMBRE).toString();
        setCellValueAndStyle(row, columnIndexes.get(CADENA_NOMBRE),nombre, columnStyles.get(CADENA_NOMBRE));
        String nombres = empresa.get(CADENA_NOMBRES) == null ? CARACTER_VACIO :
                " "+ empresa.get(CADENA_NOMBRES).toString();
        setCellValueAndStyle(row, columnIndexes.get(CADENA_NOMBRES),nombres, columnStyles.get(CADENA_NOMBRES));
        String primerApellido =  empresa.get(CADENA_PRIMERAPELLIDO) == null ? CARACTER_VACIO :
                " " + empresa.get(CADENA_PRIMERAPELLIDO).toString();
        setCellValueAndStyle(row, columnIndexes.get(CADENA_PRIMERAPELLIDO),primerApellido, columnStyles.get(CADENA_PRIMERAPELLIDO));
        String segundoApellido = empresa.get(CADENA_SEGUNDOAPELLIDO) == null ? CARACTER_VACIO :
                " "+ empresa.get(CADENA_SEGUNDOAPELLIDO).toString();
        setCellValueAndStyle(row, columnIndexes.get(CADENA_SEGUNDOAPELLIDO),segundoApellido, columnStyles.get(CADENA_SEGUNDOAPELLIDO));
        setCellValueAndStyle(row, columnIndexes.get(CADENA_RAZON_SOCIAL),
                String.valueOf((empresa.get(CADENA_RAZON_SOCIAL) == null ) ? "" : empresa.get(CADENA_RAZON_SOCIAL)),
                columnStyles.get(CADENA_RAZON_SOCIAL));
        setCellValueAndStyle(row, columnIndexes.get(CADENA_REGIMEN_SOCIETARIO),
                String.valueOf((empresa.get(CADENA_REGIMEN_SOCIETARIO) == null ) ? "" : empresa.get(CADENA_REGIMEN_SOCIETARIO)),
                columnStyles.get(CADENA_REGIMEN_SOCIETARIO));
        setCellValueAndStyle(row, columnIndexes.get(PERSONA_NOMBRECOMERCIAL),
                String.valueOf((empresa.get(PERSONA_NOMBRECOMERCIAL) == null ) ?"": empresa.get(PERSONA_NOMBRECOMERCIAL)),
                columnStyles.get(PERSONA_NOMBRECOMERCIAL));
        setCellValueAndStyle(row, columnIndexes.get(PERSONA_RFC), String.valueOf(empresa.get(PERSONA_RFC)),
                columnStyles.get(PERSONA_RFC));
        setCellValueAndStyle(row, columnIndexes.get(GRUPO_NOMBRE),
                String.valueOf((empresa.get(GRUPO_NOMBRE)== null)? "": empresa.get(GRUPO_NOMBRE)),
                columnStyles.get(GRUPO_NOMBRE));
        String fechaOpForm = formatearFechaExportar(empresa.get(EMPRESA_FECHAOPERACION).toString());
        setCellValueAndStyle(row, columnIndexes.get(EMPRESA_FECHAOPERACION),
                fechaOpForm, columnStyles.get(EMPRESA_FECHAOPERACION));
        String fechaUsForm = formatearFechaExportar(empresa.get(EMPRESA_FECHAUSO).toString());
        setCellValueAndStyle(row, columnIndexes.get(EMPRESA_FECHAUSO),
                fechaUsForm, columnStyles.get(EMPRESA_FECHAUSO));
        setCellValueAndStyle(row, columnIndexes.get(TIPOREGIMEN_ID),
                String.valueOf(empresa.get(TIPOREGIMEN_ID)), columnStyles.get(TIPOREGIMEN_ID));
        setCellValueAndStyle(row, columnIndexes.get(DOMICILIO_PAIS),
                String.valueOf(empresa.get(DOMICILIO_PAIS)), columnStyles.get(DOMICILIO_PAIS));
        setCellValueAndStyle(row, columnIndexes.get(DOMICILIO_CP),
                String.valueOf(empresa.get(DOMICILIO_CP)), columnStyles.get(DOMICILIO_CP));
        setCellValueAndStyle(row, columnIndexes.get(DOMICILIO_ESTADO),
                String.valueOf(empresa.get(DOMICILIO_ESTADO)), columnStyles.get(DOMICILIO_ESTADO));
        setCellValueAndStyle(row, columnIndexes.get(DOMICILIO_MUNICIPIODELEGACION),
                String.valueOf(empresa.get(DOMICILIO_MUNICIPIODELEGACION)), columnStyles.get(DOMICILIO_MUNICIPIODELEGACION));
        setCellValueAndStyle(row, columnIndexes.get(DOMICILIO_CIUDADPOBLACIONCOMUNIDAD),
                String.valueOf(empresa.get(DOMICILIO_CIUDADPOBLACIONCOMUNIDAD)), columnStyles.get(DOMICILIO_CIUDADPOBLACIONCOMUNIDAD));
        setCellValueAndStyle(row, columnIndexes.get(DOMICILIO_COLONIAFRACCIONAMIENTO),
                String.valueOf(empresa.get(DOMICILIO_COLONIAFRACCIONAMIENTO)), columnStyles.get(DOMICILIO_COLONIAFRACCIONAMIENTO));
        setCellValueAndStyle(row, columnIndexes.get(DOMICILIO_CALLE),
                String.valueOf(empresa.get(DOMICILIO_CALLE)), columnStyles.get(DOMICILIO_CALLE));
        setCellValueAndStyle(row, columnIndexes.get(DOMICILIO_NOEXTERIOR),
                String.valueOf(empresa.get(DOMICILIO_NOEXTERIOR)), columnStyles.get(DOMICILIO_NOEXTERIOR));
        setCellValueAndStyle(row, columnIndexes.get(DOMICILIO_NOINTERIOR),
                String.valueOf(empresa.get(DOMICILIO_NOINTERIOR)), columnStyles.get(DOMICILIO_NOINTERIOR));
        setCellValueAndStyle(row, columnIndexes.get(DOMICILIO_ENTREENTRE),
                String.valueOf(empresa.get(DOMICILIO_ENTREENTRE)), columnStyles.get(DOMICILIO_ENTREENTRE));
        setCellValueAndStyle(row, columnIndexes.get(DOMICILIO_REFERENCIA),
                String.valueOf(empresa.get(DOMICILIO_REFERENCIA)), columnStyles.get(DOMICILIO_REFERENCIA));
        setCellValueAndStyle(row, columnIndexes.get(CLIENTE_NOMBRE),
                String.valueOf(empresa.get(CLIENTE_NOMBRE)), columnStyles.get(CLIENTE_NOMBRE));
        setCellValueAndStyle(row, columnIndexes.get(CADENA_CORREOELECTRONICO),
                String.valueOf(empresa.get(CADENA_CORREOELECTRONICO)), columnStyles.get(CADENA_CORREOELECTRONICO));
        setCellValueAndStyle(row, columnIndexes.get(EMPRESA_PERSONAENCARGADA),
                String.valueOf(empresa.get(EMPRESA_PERSONAENCARGADA)), columnStyles.get(EMPRESA_PERSONAENCARGADA));
        rowNum++;  // Pasar a la siguiente fila
        return rowNum;
    }

    /**
     * Se encarga de crear la base del archivo excel o en otras palabras el formato donde se pondrán los datos obtenidos
     *  de la BD.
     * @param cell Celda del encabezado.
     * @param columnIndexes Ubicación de cada columna.
     * @param i Ubicación de la celda.
     * @param columnStyles Estilos existente.
     * @param estilo Estilo para la columna.
     */
    private static void creacionDeFormatoExcel(Cell cell, Map<String, Integer> columnIndexes, int i,
                                               Map<String, CellStyle> columnStyles, CellStyle estilo) {
        if (cell != null) {
            String cellValue = cell.getStringCellValue().trim();
            switch (ComDatosGen.normalizarTexto(cellValue).toLowerCase()) {
                case PLANTILLA_NOMBRECOLUMNA_TIPODEEMPRESA:
                    columnIndexes.put(TIPOREGIMEN_TIPO, i);
                    columnStyles.put(TIPOREGIMEN_TIPO, estilo);
                    break;
                case PLANTILLA_NOMBRECOLUMNA_NOMBRE:
                    columnIndexes.put(CADENA_NOMBRE, i);
                    columnStyles.put(CADENA_NOMBRE, estilo);
                    break;
                case PLANTILLA_NOMBRECOLUMNA_NOMBRES:
                    columnIndexes.put(CADENA_NOMBRES, i);
                    columnStyles.put(CADENA_NOMBRES, estilo);
                    break;
                case PLANTILLA_NOMBRECOLUMNA_PAPELLIDO:
                    columnIndexes.put(CADENA_PRIMERAPELLIDO, i);
                    columnStyles.put(CADENA_PRIMERAPELLIDO, estilo);
                    break;
                case PLANTILLA_NOMBRECOLUMNA_SAPELLIDO:
                    columnIndexes.put(CADENA_SEGUNDOAPELLIDO, i);
                    columnStyles.put(CADENA_SEGUNDOAPELLIDO, estilo);
                    break;
                case PLANTILLA_NOMBRECOLUMNA_RAZONSOCIAL:
                    columnIndexes.put(CADENA_RAZON_SOCIAL, i);
                    columnStyles.put(CADENA_RAZON_SOCIAL, estilo);
                    break;
                case PLANTILLA_NOMBRECOLUMNA_REGIMENSOCIETARIO:
                    columnIndexes.put(CADENA_REGIMEN_SOCIETARIO, i);
                    columnStyles.put(CADENA_REGIMEN_SOCIETARIO, estilo);
                    break;
                case PLANTILLA_NOMBRECOLUMNA_NOMBRECOMERCIAL:
                    columnIndexes.put(PERSONA_NOMBRECOMERCIAL, i);
                    columnStyles.put(PERSONA_NOMBRECOMERCIAL, estilo);
                    break;
                case PERSONA_RFC:
                    columnIndexes.put(PERSONA_RFC, i);
                    columnStyles.put(PERSONA_RFC, estilo);
                    break;
                case CADENA_GRUPO:
                    columnIndexes.put(GRUPO_NOMBRE, i);
                    columnStyles.put(GRUPO_NOMBRE, estilo);
                    break;
                case PLANTILLA_NOMBRECOLUMNA_FECHADEINICDEOPERACIONDELAEMPRESA:
                    columnIndexes.put(EMPRESA_FECHAOPERACION, i);
                    columnStyles.put(EMPRESA_FECHAOPERACION, estilo);
                    break;
                case PLANTILLA_NOMBRECOLUMNA_FECHADEINICDEUSODELAAPLICACION:
                    columnIndexes.put(EMPRESA_FECHAUSO, i);
                    columnStyles.put(EMPRESA_FECHAUSO, estilo);
                    break;
                case PLANTILLA_NOMBRECOLUMNA_REGIMENFISCAL:
                    columnIndexes.put(TIPOREGIMEN_ID, i);
                    columnStyles.put(TIPOREGIMEN_ID, estilo);
                    break;
                case DOMICILIO_PAIS:
                    columnIndexes.put(DOMICILIO_PAIS, i);
                    columnStyles.put(DOMICILIO_PAIS, estilo);
                    break;
                case PLANTILLA_NOMBRECOLUMNA_CODPOSTAL:
                    columnIndexes.put(DOMICILIO_CP, i);
                    columnStyles.put(DOMICILIO_CP, estilo);
                    break;
                case DOMICILIO_ESTADO:
                    columnIndexes.put(DOMICILIO_ESTADO, i);
                    columnStyles.put(DOMICILIO_ESTADO, estilo);
                    break;
                case PLANTILLA_NOMBRECOLUMNA_MUNICIPIO:
                    columnIndexes.put(DOMICILIO_MUNICIPIODELEGACION, i);
                    columnStyles.put(DOMICILIO_MUNICIPIODELEGACION, estilo);
                    break;
                case PLANTILLA_NOMBRECOLUMNA_CIUDAD:
                    columnIndexes.put(DOMICILIO_CIUDADPOBLACIONCOMUNIDAD, i);
                    columnStyles.put(DOMICILIO_CIUDADPOBLACIONCOMUNIDAD, estilo);
                    break;
                case PLANTILLA_NOMBRECOLUMNA_FRACCIONAMIENTO:
                    columnIndexes.put(DOMICILIO_COLONIAFRACCIONAMIENTO, i);
                    columnStyles.put(DOMICILIO_COLONIAFRACCIONAMIENTO, estilo);
                    break;
                case PLANTILLA_NOMBRECOLUMNA_CALLEAVENIDA:
                    columnIndexes.put(DOMICILIO_CALLE, i);
                    columnStyles.put(DOMICILIO_CALLE, estilo);
                    break;
                case PLANTILLA_NOMBRECOLUMNA_NOEXTERIOR:
                    columnIndexes.put(DOMICILIO_NOEXTERIOR, i);
                    columnStyles.put(DOMICILIO_NOEXTERIOR, estilo);
                    break;
                case PLANTILLA_NOMBRECOLUMNA_NOINTERIOR:
                    columnIndexes.put(DOMICILIO_NOINTERIOR, i);
                    columnStyles.put(DOMICILIO_NOINTERIOR, estilo);
                    break;
                case PLANTILLA_NOMBRECOLUMNA_ENTRE:
                    columnIndexes.put(DOMICILIO_ENTREENTRE, i);
                    columnStyles.put(DOMICILIO_ENTREENTRE, estilo);
                    break;
                case DOMICILIO_REFERENCIA:
                    columnIndexes.put(DOMICILIO_REFERENCIA, i);
                    columnStyles.put(DOMICILIO_REFERENCIA, estilo);
                    break;
                case PLANTILLA_NOMBRECOLUMNA_NOMBRECLIENTE:
                    columnIndexes.put(CLIENTE_NOMBRE, i);
                    columnStyles.put(CLIENTE_NOMBRE, estilo);
                    break;
                case PLANTILLA_NOMBRECOLUMNA_CORREOELECTRONICO:
                    columnIndexes.put(CADENA_CORREOELECTRONICO, i);
                    columnStyles.put(CADENA_CORREOELECTRONICO, estilo);
                    break;
                case PLANTILLA_NOMBRECOLUMNA_PERSONAENCARGADA:
                    columnIndexes.put(EMPRESA_PERSONAENCARGADA, i);
                    columnStyles.put(EMPRESA_PERSONAENCARGADA, estilo);
                    break;
                default:
                    break;
            }
        }
    }

    // Method auxiliar para establecer el valor y estilo de una celda
    private void setCellValueAndStyle(Row row, Integer cellIndex, String value, CellStyle style) {
        Cell cell = row.createCell(cellIndex);
        cell.setCellValue(value);
        cell.setCellStyle(style);
    }

    /**
     * Method principal que se encarga de importar empresas a la BD.
     * @param inputStream Hoja de calculo que contiene la información necesaria para dar de alta empresas.
     */
    @Override
    public JSONObject leerDeExcel(InputStream inputStream) {
        JSONObject body = new JSONObject();
        List<String> celdasRequeridas = new ArrayList<>();
        List<String> celdasInvalidasTipoEmpresa = new ArrayList<>();
        List<String> celdasInvalidasNombre = new ArrayList<>();
        List<String> celdasInvalidasRazonS = new ArrayList<>();
        List<String> celdasInvalidasRegimenS = new ArrayList<>();
        List<String> celdasInvalidasRFC = new ArrayList<>();
        List<String> celdasInvalidasGrupo = new ArrayList<>();
        List<String> celdasInvalidasFechas = new ArrayList<>();
        List<String> celdasInvalidasRegimenF = new ArrayList<>();
        List<String> celdasInvalidasDomicilio = new ArrayList<>();
        List<String> celdasInvalidasCliente = new ArrayList<>();
        List<String> celdasInvalidasCorreoE = new ArrayList<>();
        //         List<String> celdasInvalidasCZonaHoraria = new ArrayList<>(); Lista donde se almacenan las celdas con zonas horarias incorrectas.

        try (Workbook workbook = new XSSFWorkbook(inputStream)) {
            Sheet sheet = workbook.getSheet(PLANTILLA_NOMBREHOJA);
            if (sheet == null || sheet.getLastRowNum() == 0) {
                body.put(KEY_ERROR, 1);
                return body;
            }

            for (int i = 2; i <= sheet.getLastRowNum(); i++) {
                Row row = sheet.getRow(i);
                if (validarFilaVacia(row)) continue;

                if(validarFila(row, celdasRequeridas, celdasInvalidasTipoEmpresa, celdasInvalidasNombre,
                        celdasInvalidasRazonS, celdasInvalidasRegimenS, celdasInvalidasRFC,
                        celdasInvalidasGrupo, celdasInvalidasFechas, celdasInvalidasRegimenF,
                        celdasInvalidasDomicilio, celdasInvalidasCliente, celdasInvalidasCorreoE)){ // Agregar la lista de zonas horarias.
                    prepararObjetosParaAltaExcel(row);
                }
            }

            body.put(CADENA_REQUERIDOS, celdasRequeridas.toString());
            body.put(CADENA_TIPOEMPRESA, celdasInvalidasTipoEmpresa.toString());
            body.put(CADENA_CAPITAL_NOMBRE, celdasInvalidasNombre.toString());
            body.put(CADENA_RAZONSOCIAL, celdasInvalidasRazonS.toString());
            body.put(CADENA_CAPITAL_REGIMENSOCIETARIO, celdasInvalidasRegimenS.toString());
            body.put(PERSONA_RFC.toUpperCase(), celdasInvalidasRFC.toString());
            body.put(CADENA_CAPITAL_GRUPO, celdasInvalidasGrupo.toString());
            body.put(CADENA_FECHAS, celdasInvalidasFechas.toString());
            body.put(CADENA_REGIMENFISCAL, celdasInvalidasRegimenF.toString());
            body.put(CADENA_CAPITAL_DOMICILIO, celdasInvalidasDomicilio.toString());
            body.put(CADENA_CAPITAL_CLIENTE, celdasInvalidasCliente.toString());
            body.put(CADENA_CORREOELECTRONICODUPLICADO, celdasInvalidasCorreoE.toString());
            // body.put("ZonasHorarias", celdasInvalidasCZonaHoraria.toString()); Aqui se muestran las zonas horarias invalidas.
        } catch (IOException e) {
            body.put(KEY_ERROR, MENSAJE_ERROR_PROCESADODEARCHIVO + e.getMessage());
        }

        return body;
    }

    /**
     * Method que solo se ejecuta si la fila que paso todos los filtros con exito.
     * @param fila Fila de la hoja de calculo que contiene toda la información necesaria.
     */
    private void prepararObjetosParaAltaExcel(Row fila) {
        String tipo = ComDatosGen.normalizarTexto(fila.getCell(1).getStringCellValue()).trim().toLowerCase();
        Persona persona = new Persona(tipo, fila.getCell(9).getStringCellValue().trim().toUpperCase(),
                fila.getCell(8).getStringCellValue().trim(), 1);
        Grupo grupo = new Grupo();
        String nombreGrupo = fila.getCell(10).getStringCellValue().trim();
        int comprobacionGrupo = grupoService.comprobarCreacionGrupo(nombreGrupo);

        if(comprobacionGrupo == 3){
           grupo = grupoService.buscarPorNombre(nombreGrupo);
        } else if(comprobacionGrupo == 0){
            grupo.setNombreGrupo(nombreGrupo);
            grupoService.guardarGrupo(grupo);
        } else {
            grupo = null;
        }
        Empresa empresa = new Empresa();
        DateTimeFormatter formatter = DateTimeFormatter.ISO_DATE;
        String fechaOpStr = fila.getCell(11).getStringCellValue().trim().toLowerCase();
        String fechaUStr = fila.getCell(12).getStringCellValue().trim().toLowerCase();

        empresa.setFechaOperacion(LocalDate.parse(convertToISODateFormat(fechaOpStr), formatter));
        empresa.setFechaUso(LocalDate.parse(convertToISODateFormat(fechaUStr), formatter));
        empresa.setPersonaEncargada(fila.getCell(27).getStringCellValue().trim());
        empresa.setCorreoElectronico(fila.getCell(26).getStringCellValue().trim().replaceAll("\\s{2,}", " "));
//        empresa.setZonaHoraria(fila.getCell(28).getStringCellValue().trim()); Descomentar y borrar la siguiente linea cuando ya venga la zona horaria en el Excel de importación.
        empresa.setZonaHoraria(FECHA_ZONA_MEXICO); // Zona horaria por default.
        Long idCliente = null;
        String nombreCliente = fila.getCell(25).getStringCellValue().trim().replaceAll("\\s{2,}", " ");
        Cliente cliente = clienteServ.extraerClientePorNombre(nombreCliente);

        if(cliente != null){
            idCliente = cliente.getIdCliente();
        }
        clienteServ.darDeAltaCliente(nombreCliente, idCliente);
        cliente = clienteServ.extraerClientePorNombre(nombreCliente);
        Domicilio domicilio = new Domicilio(fila.getCell(14).getStringCellValue().trim(),
                fila.getCell(15).getStringCellValue().trim(), fila.getCell(16).getStringCellValue().trim(),
                fila.getCell(17).getStringCellValue().trim(), fila.getCell(18).getStringCellValue().trim(),
                fila.getCell(19).getStringCellValue().trim(), fila.getCell(20).getStringCellValue().trim(),
                fila.getCell(21).getStringCellValue().trim(), fila.getCell(22).getStringCellValue().trim(),
                fila.getCell(23).getStringCellValue().trim(), fila.getCell(24).getStringCellValue().trim()
        );

        String request = "";
        List<String> list = Arrays.asList(fila.getCell(13).getStringCellValue().trim().split(",\\s*"));
        String codigoRF = fila.getCell(13).getStringCellValue().trim();
        StringBuilder regimenesBuilder = new StringBuilder();

        list.forEach(codigo -> {
            String regimen = tipoRegimenRepo.findPorRegimenFiscal(codigo).getIdTipoRegimen().toString();
            regimenesBuilder.append(regimen).append(", ");
        });
        regimenesBuilder.setLength(regimenesBuilder.length() - 2);
        String regimenes = regimenesBuilder.toString();

        if(tipo.equals(CADENA_FISICA)){
            Fisica fisica = new Fisica(null, fila.getCell(2).getStringCellValue().trim(),
                    fila.getCell(3).getStringCellValue().trim(),
                    fila.getCell(4).getStringCellValue().trim(), fila.getCell(5).getStringCellValue().trim());
            request = "{\"id_tipo_regimen\":[" + regimenes + "]}";
            guardarEmpresaFisica(persona, fisica, empresa, cliente, grupo, domicilio, request);
        } else {
            RegimenFiscal regimenFiscal = new RegimenFiscal(tipoRegimenRepo.findPorRegimenFiscal(codigoRF).getIdTipoRegimen());
            Long idRegimenS = regimenSocietarioRepo.findPorClave(fila.getCell(7).getStringCellValue().trim()).getIdRegimenSocietario();
            Moral moral = new Moral(null, idRegimenS, fila.getCell(6).getStringCellValue().trim());
            guardarEmpresaMoral(persona, moral, empresa, cliente, grupo, domicilio, regimenFiscal, "{}");
        }
    }

    /**
     * Sin considerar la primer columna que indica el número de la fila, revisamos que la fila no se encuentre vacia.
     * @param row Fila a examinar.
     * @return
     * <li>True - Es una fila vacia.</li>
     * <li>False - No es una fila vacia.</li>
     */
    private boolean validarFilaVacia(Row row) {
        for (int j = 1; j < row.getLastCellNum(); j++) {
            Cell cell = row.getCell(j);
            if (cell != null && !cell.toString().isBlank()) {
                return false;
            }
        }
        return true;
    }

    /**
     * Validaciones a las filas de la hoja de calculo para determinar si son aptas para dar de alta su empresa o
     *  no.
     * @param row Fila a validar.
     * @param lists Conjunto de listas que almacenan cada validación que fallo.
     */
    private boolean validarFila(Row row, List<String>... lists) {
        boolean valido = true;
        Long n = Long.valueOf((long) row.getCell(0).getNumericCellValue());
        List<String> auxiliarRequeridas = validarCeldasRequeridas(row, n);
        String auxiliarTipoEmpresa = validarCeldasTipoEmpresa(row.getCell(1).getStringCellValue(), n);
        String auxiliarRFC = validarCeldasRFC(row.getCell(9).getStringCellValue(), n);
        String auxiliarGrupo = validarCeldasGrupo(row.getCell(10).getStringCellValue(), n);
        List<String> auxiliarFecha = validarCeldasFecha(row.getCell(11), row.getCell(12), n);
        String auxiliarRegimenF = validarCeldasRegimenF(row.getCell(13).getStringCellValue(), n, auxiliarTipoEmpresa);
        List<String> auxiliarDomicilio = validarCeldasDomicilio(new Domicilio(row.getCell(14).getStringCellValue(),
                row.getCell(15).getStringCellValue(), row.getCell(16).getStringCellValue(),
                row.getCell(17).getStringCellValue(), row.getCell(18).getStringCellValue(),
                row.getCell(19).getStringCellValue(), row.getCell(20).getStringCellValue(),
                row.getCell(21).getStringCellValue(), row.getCell(22).getStringCellValue(),
                row.getCell(23).getStringCellValue(), row.getCell(24).getStringCellValue()
                ), n);
        List<String> auxiliarCliente = validarCeldasCliente(row, false, n);
        List<String> auxiliarCorreoE = validarCeldasCliente(row, true, n);
        // Aqui va el auxiliar del listado de zonas horarias.

        if (!auxiliarRequeridas.isEmpty()){
            lists[0].addAll(auxiliarRequeridas);
            valido = false;
        }

        if (auxiliarTipoEmpresa.contains("B")){
            lists[1].add(auxiliarTipoEmpresa);
            valido = false;
        }
        if(auxiliarTipoEmpresa.equals(CADENA_FISICA)){
            List<String> auxiliarNombre = validarCeldasNombre(row.getCell(2).getStringCellValue(),
                    row.getCell(3).getStringCellValue(), row.getCell(4).getStringCellValue(),
                    row.getCell(5).getStringCellValue(), n);

            if (!auxiliarNombre.isEmpty()){
                lists[2].addAll(auxiliarNombre);
                valido = false;
            }
        } else if (auxiliarTipoEmpresa.equals(CADENA_MORAL)){
            String auxiliarRazonS = validarCeldasRazonS(row.getCell(6).getStringCellValue(), n);
            String auxiliarRegimenS = validarCeldasRegimenS(row.getCell(7).getStringCellValue(), n);

            if (auxiliarRazonS != null){
                lists[3].add(auxiliarRazonS);
                valido = false;
            }
            if (auxiliarRegimenS != null){
                lists[4].add(auxiliarRegimenS);
                valido = false;
            }
        }
        if (auxiliarRFC != null){
            lists[5].add(auxiliarRFC);
            valido = false;
        }
        if (auxiliarGrupo != null){
            lists[6].add(auxiliarGrupo);
            valido = false;
        }
        if (!auxiliarFecha.isEmpty()){
            lists[7].addAll(auxiliarFecha);
            valido = false;
        }
        if (auxiliarRegimenF != null){
            lists[8].add(auxiliarRegimenF);
            valido = false;
        }
        if (!auxiliarDomicilio.isEmpty()){
            lists[9].addAll(auxiliarDomicilio);
            valido = false;
        }
        if (!auxiliarCliente.isEmpty()){
            lists[10].addAll(auxiliarCliente);
            valido = false;
        }
        if (!auxiliarCorreoE.isEmpty()){
            lists[11].addAll(auxiliarCorreoE);
            valido = false;
        }
        return valido;
    }

    /**
     * Validamos que todas las celdas requeridas contenga algun dato dentro de ellas.
     * @param fila Contiene todos los datos de una fila de la tabla.
     * @param n Posición de la fila.
     */
    private List<String> validarCeldasRequeridas(Row fila, Long n){
        List<String> celdasInvalidas = new ArrayList<>();

        if(!fila.getCell(1).getStringCellValue().isBlank()){
            if(ComDatosGen.normalizarTexto(fila.getCell(1).getStringCellValue()).toLowerCase().trim().equals(CADENA_MORAL)){
                if(fila.getCell(6).getStringCellValue().isBlank()){
                    celdasInvalidas.add("G" + n );
                }
                if(fila.getCell(7).getStringCellValue().isBlank()){
                    celdasInvalidas.add("H" + n );
                }
            } else if(ComDatosGen.normalizarTexto(fila.getCell(1).getStringCellValue()).toLowerCase().trim().equals(CADENA_FISICA)){
                if(fila.getCell(2).getStringCellValue().isBlank()){
                    celdasInvalidas.add("C" + n );
                }
                if(fila.getCell(4).getStringCellValue().isBlank()){
                    celdasInvalidas.add("E" + n );
                }
            }
        } else {
            celdasInvalidas.add("B" + n );
        }
        if(fila.getCell(9).getStringCellValue().isBlank()){
            celdasInvalidas.add("J" + n );
        }
        if(fila.getCell(11).getStringCellValue().isBlank()){
            celdasInvalidas.add("L" + n );
        }
        if(fila.getCell(12).getStringCellValue().isBlank()){
            celdasInvalidas.add("M" + n );
        }
        if(fila.getCell(13).getStringCellValue().isBlank()){
            celdasInvalidas.add("N" + n );
        }
        if(fila.getCell(14).getStringCellValue().isBlank()){
            celdasInvalidas.add("O" + n );
        }
        if(fila.getCell(20).getStringCellValue().isBlank()){
            celdasInvalidas.add("U" + n );
        }
        if(fila.getCell(21).getStringCellValue().isBlank()){
            celdasInvalidas.add("V" + n );
        }
        if(fila.getCell(25).getStringCellValue().isBlank()){
            celdasInvalidas.add("Z" + n );
        }
        if(fila.getCell(26).getStringCellValue().isBlank()){
            celdasInvalidas.add("AA" + n );
        }
        if(fila.getCell(27).getStringCellValue().isBlank()){
            celdasInvalidas.add("AB" + n );
        }
        return celdasInvalidas;
    }

    /**
     * Validamos que la cadena sea exactamente 'fisica' o 'moral'.
     * @param cadena Valor a validar.
     * @param n Posición de la fila actual.
     */
    private String validarCeldasTipoEmpresa(String cadena, Long n) {
        if(ComDatosGen.normalizarTexto(cadena).toLowerCase().trim().equals(CADENA_MORAL)){
            return CADENA_MORAL;
        } else if (ComDatosGen.normalizarTexto(cadena).toLowerCase().trim().equals(CADENA_FISICA)) {
            return CADENA_FISICA;
        } else if(ComDatosGen.normalizarTexto(cadena).toLowerCase().trim().isEmpty()){
            return "";
        }
        return("B" + n );
    }

    /**
     * Validamos que las 4 cadenas cumplan con el formato establecido.
     * @param nombre Cadena que contiene el nombre de la persona.
     * @param nombres Cadena que contiene los nombres de la persona.
     * @param pApe Cadena que contiene el apellido paterno de la persona.
     * @param sApe Cadena que contiene el apellido materno de la persona.
     * @param n Posición de la fila actual.
     */
    private List<String> validarCeldasNombre(String nombre, String nombres, String pApe, String sApe, Long n) {
        List<String> celdasInvalidas = new ArrayList<>();
        HashMap validacion = (HashMap) fisicaService.comprobarFisica(new Fisica(0L, nombre, nombres, pApe, sApe));
        if(validacion.get(CADENA_NOMBRE).equals(2)){
            celdasInvalidas.add("C" + n );
        }
        if(!validacion.get(CADENA_NOMBRES).equals(0)){
            celdasInvalidas.add("D" + n );
        }
        if(validacion.get(CADENA_PRIMERAPELLIDO).equals(2)){
            celdasInvalidas.add("E" + n );
        }
        if(!validacion.get(CADENA_SEGUNDOAPELLIDO).equals(0)){
            celdasInvalidas.add("F" + n );
        }
        return celdasInvalidas;
    }

    /**
     * Nos ayuda a revisar la cadena desde 2 puntos de vista.
     * @param razon Cadena a validar.
     * @param n Posición de la fila actual.
     */
    private String validarCeldasRazonS(String razon, Long n) {
        HashMap validacion = (HashMap) moralService.comprobarMoral(new Moral(0L, 0L, razon));

        if (validacion.get(MORAL_RAZONSOCIAL).equals(3)){
            return ("G" + n);
        }
        return null;
    }

    /**
     * Quitamos espacios iniciales y finales, además convertimos la cadena de clave a mayusculas.
     * @param clave Es la cadena a validar.
     * @param n Posición de la celda a validar.
     */
    private String validarCeldasRegimenS(String clave, Long n) {
        clave = clave.toUpperCase().trim();
        if(clave.isEmpty() || regimenSocServ.existeRegimenClave(clave)){
            return null;
        }
        return ("H" + n);
    }

    /**
     * Validamos que la cadena del RFC cumpla con el formato o verificar que no este duplicado dependiendo del parametro
     *  formato.
     * @param rfc Cadena a validar.
     * @param n Posición de la celda a validar.
     */
    private String validarCeldasRFC(String rfc, Long n) {
        int validacion = personaService.comprobarRfc(rfc.toUpperCase());
        if (validacion == 2){
            return ("J" + n);
        }
        return null;
    }

    /**
     * Validamos que no exista el grupo y la cadena cumpla el formato.
     * @param grupo Cadena a validar.
     * @param n Posición de la celda a validar.
     */
    private String validarCeldasGrupo(String grupo, Long n) {
        int validacion = grupoService.comprobarCreacionGrupo(grupo);
        if(validacion == 3 || validacion == 2){
            return ("K" + n);
        }
        return null;
    }

    /**
     * Validamos que se cumpla el formato de las fechas.
     * @param fechaOp Primer cadena que contiene la fecha de operación.
     * @param fechaU Segunda cadena que contiene la fecha de uso.
     * @param n Posición de la fila donde se encuentran las celdas.
     */
    private List<String> validarCeldasFecha(Cell fechaOp, Cell fechaU, Long n) {
        List<String> celdasInvalidas = new ArrayList<>();
        Empresa validacion = new Empresa();

        try {
            DateTimeFormatter formatter = DateTimeFormatter.ISO_DATE;

            String fechaOpStr = fechaOp.getStringCellValue().trim().toLowerCase(); // Normalize to lowercase
            String fechaUStr = fechaU.getStringCellValue().trim().toLowerCase(); // Normalize to lowercase
            if(fechaOpStr.isEmpty() || fechaUStr.isEmpty()){
                return celdasInvalidas;
            }

            validacion.setFechaOperacion(LocalDate.parse(convertToISODateFormat(fechaOpStr), formatter));
            validacion.setFechaUso(LocalDate.parse(convertToISODateFormat(fechaUStr), formatter));

            HashMap validacionHM = (HashMap) comprobarFechasEmpresa(validacion);
            if (validacionHM.get(EMPRESA_FECHAUSO).equals(2) || validacionHM.get(EMPRESA_FECHAOPERACION).equals(2)) {
                celdasInvalidas.add("L" + n);
                celdasInvalidas.add("M" + n);
            }
        } catch (DateTimeParseException e) {
            celdasInvalidas.add("L" + n);
            celdasInvalidas.add("M" + n);
        }

        return celdasInvalidas;
    }

    /**
     * Le damos formato a las fechas para que los pueda leer bien la ISO.
     * @param dateStr Cadena que contiene la fecha a modificar.
     */
    public static String convertToISODateFormat(String dateStr) {
        // Split the date into day, month, and year
        try {
            String[] dateParts = dateStr.split("-");
            String day = dateParts[0];
            String month = dateParts[1].toLowerCase();  // Convert to lowercase for comparison
            String year = dateParts[2];

            // Map the month abbreviation to a numeric value
            String monthNumber = switch (month) {
                case "ene" -> "01";
                case "feb" -> "02";
                case "mar" -> "03";
                case "abr" -> "04";
                case "may" -> "05";
                case "jun" -> "06";
                case "jul" -> "07";
                case "ago" -> "08";
                case "sep" -> "09";
                case "oct" -> "10";
                case "nov" -> "11";
                case "dic" -> "12";
                default -> throw new IllegalArgumentException("Invalid month: " + month);
            };

            // Return the formatted date in ISO format (yyyy-MM-dd)
            return year + CARACTER_GUION + monthNumber + CARACTER_GUION + day;
    } catch (ArrayIndexOutOfBoundsException e) {
            return CARACTER_VACIO;
        }
    }

    /**
     * A raiz de la cadena regimenes nosotros revisamos que cumpla con una estructura dependiendo del tipo de emrpesa.
     * @param regimenes Cadena que contiene el/los regimen(es) a validar.
     * @param n Posición de la celda.
     * @param tipo Almacena el tipo de empresa que estamos validando.
     */
    private String validarCeldasRegimenF(String regimenes, Long n, String tipo) {
        if(tipo.trim().isBlank() || regimenes.trim().isBlank()){
            return null;
        }
        if (tipo.equals(CADENA_MORAL) && regimenes.contains(CARACTER_COMA)) {
            return ("N" + n);
        }

        List<String> list = Arrays.asList(regimenes.trim().split(",\\s*"));

        for (String cadena : list) {
            if (cadena.isEmpty() || cadena.length() != 3 || (tipo.equals(CADENA_MORAL) &&
                    tipoRegimenServ.obtenerPorMoral(cadena, 0).isEmpty()) ||
                    (tipo.equals(CADENA_FISICA) && tipoRegimenServ.obtenerPorFisica(cadena, 0).isEmpty())) {
                return ("N" + n);  // Exit immediately if condition matches
            }
        }
        return null;
    }

    /**
     * Validamos todas los datos que provienen del objeto domicilio.
     * @param domicilio Objeto que contiene toda la información para dar de alta un domicilio.
     * @param n Posición de las celdas del objeto.
     */
    private List<String> validarCeldasDomicilio(Domicilio domicilio, Long n) {
        List<String> celdasInvalidas = new ArrayList<>();
        HashMap validacion = (HashMap) domicilioService.comprobarDomicilio(domicilio);
        if(validacion.get(DOMICILIO_PAIS).equals(2)){
            celdasInvalidas.add("O" + n );
        }
        if(validacion.get(DOMICILIO_CP).equals(2)){
            celdasInvalidas.add("P" + n );
        }
        if(validacion.get(DOMICILIO_ESTADO).equals(2)){
            celdasInvalidas.add("Q" + n );
        }
        if(validacion.get(DOMICILIO_MUNICIPIODELEGACION).equals(2)){
            celdasInvalidas.add("R" + n );
        }
        if(validacion.get(DOMICILIO_CIUDADPOBLACIONCOMUNIDAD).equals(2)){
            celdasInvalidas.add("S" + n );
        }
        if(validacion.get(DOMICILIO_COLONIAFRACCIONAMIENTO).equals(2)){
            celdasInvalidas.add("T" + n );
        }
        if(validacion.get(DOMICILIO_CALLE).equals(2)){
            celdasInvalidas.add("U" + n );
        }
        if(validacion.get(DOMICILIO_NOEXTERIOR).equals(2)){
            celdasInvalidas.add("V" + n );
        }
        if(validacion.get(DOMICILIO_NOINTERIOR).equals(2)){
            celdasInvalidas.add("W" + n );
        }
        if(validacion.get(DOMICILIO_ENTREENTRE).equals(2)){
            celdasInvalidas.add("X" + n );
        }
        if(validacion.get(DOMICILIO_REFERENCIA).equals(2)){
            celdasInvalidas.add("Y" + n );
        }
        return celdasInvalidas;
    }

    /**
     * Validamos todos los datos que provienen del objeto cliente.
     * @param row Contiene toda la información de una fila de la tabla.
     * @param duplicidad Dependiendo del valor de esta variable se revisa la duplicidad o el formato.
     * @param n Posición de las celdas.
     */
    private List<String> validarCeldasCliente(Row row, boolean duplicidad, Long n) {
        List<String> celdasInvalidas = new ArrayList<>();
        HashMap validacion = (HashMap) clienteServ.comprobarClienteSinId(row.getCell(25).getStringCellValue().trim());
        validacion.putAll(comprobarCorreoYEncargado(row.getCell(26).getStringCellValue().trim(),
                row.getCell(27).getStringCellValue().trim()));
        if(!duplicidad){
            if(validacion.get(CLIENTE_NOMBRE).equals(2)){
                celdasInvalidas.add("Z" + n );
            }
            if(validacion.get(CADENA_CORREOELECTRONICO).equals(2)){
                celdasInvalidas.add("AA" + n );
            }
            if(validacion.get(EMPRESA_PERSONAENCARGADA).equals(2)){
                celdasInvalidas.add("AB" + n );
            }
        } else {
            if(validacion.get(EMPRESA_PERSONAENCARGADA).equals(3)){
                celdasInvalidas.add("AA" + n );
            }
        }
        return celdasInvalidas;
    }

    private Map<String, Integer> comprobarCorreoYEncargado(String correo, String encargado) {
        Map<String, Integer> body = new HashMap<>();

        body.put(EMPRESA_PERSONAENCARGADA, ComDatosGen.comprobarCadenas(encargado));
        body.put(CADENA_CORREOELECTRONICO, CODIGO_EXITO);

        int codCorreo = ComDatosGen.comprobarEmail(correo);

        if(codCorreo != CODIGO_EXITO) {
            body.put(CADENA_CORREOELECTRONICO, codCorreo);
        }

        if(codCorreo == CODIGO_EXITO && empresaRepository.existsPorCorreoElectronico(correo) > 0){
            body.put(CADENA_CORREOELECTRONICO, CODIGO_EXISTENTE);
        }

        return body;
    }

    public String obtenerZonaHoraria(String urlEmpresa){
        Optional<Empresa> empresa = empresaRepository.findPorUrl(urlEmpresa);
        if(empresa.isPresent()) {
            return empresa.get().getZonaHoraria();
        }
        return FECHA_ZONA_MEXICO;
    }

    public Page<Map<String, Object>> listaEmpresasGestionUsuario(String nombreRazon, int page){
        Pageable pageable = PageRequest.of(page, 50);
        return empresaRepository.empresasGestionUsuarios(nombreRazon, pageable);
    }

    /**
     * Metodo que da formato a la fecha para coincidir con las indicaciones del excel
     * @param fecha 0000-00-00
     * @return fecha 00-mmm-0000
     */
    private static String formatearFechaExportar(String fecha) {
        String [] fechaSplit = fecha.split(CARACTER_GUION);
        String year = fechaSplit[0];
        String month = fechaSplit[1];
        String day = fechaSplit[2];

        String monthName = null;
        try {
            monthName = switch (month) {
                case "01" -> "ene";
                case "02" -> "feb";
                case "03" -> "mar";
                case "04" -> "abr";
                case "05" -> "may";
                case "06" -> "jun";
                case "07" -> "jul";
                case "08" -> "ago";
                case "09" -> "sep";
                case "10" -> "oct";
                case "11" -> "nov";
                case "12" -> "dic";
                default -> throw new IllegalArgumentException("Invalid month: " + month);
            };
        } catch (IllegalArgumentException e) {
            Logger.getLogger(EmpresaServiceImpl.class.getName()).log(Level.SEVERE, "Error en las fechas", e);
            throw new RuntimeException(e);
        }

        return day + CARACTER_GUION + monthName + CARACTER_GUION + year;
    }

}