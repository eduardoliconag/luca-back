package mx.com.ficachi.fch_luca_back.master.seleccionempresa.services;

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
import mx.com.ficachi.fch_luca_back.master.login.services.UsuarioService;
import mx.com.ficachi.fch_luca_back.master.multitenant.models.entities.TenantContext;
import mx.com.ficachi.fch_luca_back.master.multitenant.services.TenantService;
import mx.com.ficachi.fch_luca_back.master.seleccionempresa.entities.Empresa;
import mx.com.ficachi.fch_luca_back.master.seleccionempresa.repositories.EmpresaRepository;
import mx.com.ficachi.fch_luca_back.master.seleccionempresa.utilities.ComDatosGen;
import mx.com.ficachi.fch_luca_back.master.seleccionempresa.utilities.Fechas;

import mx.com.ficachi.fch_luca_back.master.seleccionempresa.utilities.FilesPath;
import mx.com.ficachi.fch_luca_back.master.seleccionempresa.utilities.Listas;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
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

@Service
public class EmpresaServiceImpl implements EmpresaService{
    @Autowired
    private final EmpresaRepository empresaRepository;
    @Autowired
    private final UsuarioRepository usuarioRepository;
    @Autowired
    private final TipoRegimenRepository tipoRegimenRepo;
    @Autowired
    private final RegimenSocietarioRepository regimenSocietarioRepo;
    @Autowired
    private final PersonaService personaService;
    @Autowired
    private final UsuarioService usuarioService;
    @Autowired
    private final MoralService moralService;
    @Autowired
    private final FisicaService fisicaService;
    @Autowired
    private final GrupoEmpresaService grupoEmpresaService;
    @Autowired
    private final RegimenFiscalService regimenFiscalService;
    @Autowired
    private final UsuarioEmpresaService usuarioEmpresaService;
    @Autowired
    private final GrupoService grupoService;
    @Autowired
    private final CreacionBDService creacionBDService;
    @Autowired
    private final DomicilioService domicilioService;
    @Autowired
    private final ClienteService clienteServ;
    @Autowired
    private final RegimenSocietarioService regimenSocServ;
    @Autowired
    private final TipoRegimenService tipoRegimenServ;
    @Autowired
    private final TenantService tenantService;
    @Autowired
    private final DomicilioRepository domicilioRepo;
    @Autowired
    private final UsuarioEmpresaRepository usuarioEmpresaRepo;

    Logger logger = Logger.getLogger(EmpresaServiceImpl.class.getName());

    public EmpresaServiceImpl(EmpresaRepository empresaRepository, UsuarioRepository usuarioRepository,
                              TipoRegimenRepository tipoRegimenRepo, RegimenSocietarioRepository regimenSocietarioRepo,
                              PersonaService personaService, UsuarioService usuarioService,
                              MoralService moralService, FisicaService fisicaService,
                              GrupoEmpresaService grupoEmpresaService, RegimenFiscalService regimenFiscalService,
                              UsuarioEmpresaService usuarioEmpresaService, GrupoService grupoService,
                              CreacionBDService creacionBDService, DomicilioService domicilioService,
                              ClienteService clienteServ, RegimenSocietarioService regimenSocServ,
                              TipoRegimenService tipoRegimenServ, TenantService tenantService,
                              DomicilioRepository domicilioRepo, UsuarioEmpresaRepository usuarioEmpresaRepo){
        this.empresaRepository = empresaRepository;
        this.usuarioRepository=usuarioRepository;
        this.tipoRegimenRepo = tipoRegimenRepo;
        this.regimenSocietarioRepo = regimenSocietarioRepo;
        this.personaService = personaService;
        this.usuarioService = usuarioService;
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
        this.tenantService = tenantService;
        this.domicilioRepo = domicilioRepo;
        this.usuarioEmpresaRepo = usuarioEmpresaRepo;
    }

    @Override
    public List<Empresa> findAll() {
        return empresaRepository.findAll();
    }

    @Override
    public Optional<Empresa> findById(Long id) {
        return empresaRepository.findById(id);
    }

    @Override
    public Empresa save(Empresa user) {
        TenantContext.regresarAGeneral();
        Empresa resultado = empresaRepository.save(user);
        TenantContext.regresarALastTenant();
        return resultado;
    }

    @Override
    public void remove(Long id) {
    empresaRepository.deleteById(id);
    }

    @Override
    public List<Map<String,Object>> obtenerEmpresas(String filtro, String correo, int pagina){
        Pageable pageable = PageRequest.of(pagina, 10);
        Optional<Usuario> usuario = usuarioRepository.findPorCorreo(correo);
        if(!usuario.isPresent()){
            return Collections.emptyList();
        }
        if(usuario.get().getTipoUsuario().equals("Fábrica")){
            return empresaRepository.obtenerEmpresasSNValidar(filtro, pageable).getContent();
        } else {
            return empresaRepository.obtenerEmpresasValidar(filtro, usuario.get().getIdUsuario(), pageable).getContent();
        }
    }

    //Obtiene una lista de años, desde el año de operación hasta cuatro años después de la fecha actual
    @Override
    public List<Integer> obtenerOperacion(String url){
        Optional<Empresa> empresa = empresaRepository.findPorUrl( url );
        List<Integer> fechas=new ArrayList<>();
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
            if( year != empresa.get().getFechaOperacion().getYear()) mesInicio=1;
            return Fechas.obtenerMesString( mesInicio );
        }
        return Collections.emptyList();
    }
    //Comprueba si la fecha de inicio operación es anterior a la fecha de inicio de uso de la aplicación
    @Override
    public Object comprobarFechas( Empresa empresa) {
        Map<String, Object> body = new HashMap<String, Object>();
        body.put("fecha_uso",2);
        body.put("fecha_operacion",2);

        if (empresa.getFechaOperacion() == null || empresa.getFechaUso() == null) {
            body.put("fecha_operacion",1);
            body.put("fecha_uso",1);
            return body;
        }

        LocalDate fechaOperacion = empresa.getFechaOperacion();
        LocalDate fechaUso = empresa.getFechaUso();

        if (fechaOperacion.isBefore(fechaUso) || fechaUso.equals(fechaOperacion) ) {
            // Fecha correcta
            body.put("fecha_uso",0);
            body.put("fecha_operacion",0);
        } else if (fechaOperacion.isAfter(fechaUso)) {
            body.put("fecha_uso",2);
            body.put("fecha_operacion",2);
             // La fecha de inicio operación no debe ser posterior a la fecha de inicio de uso de la aplicación
        } else {
            body.put("fecha_uso",0);
            body.put("fecha_operacion",0);// Fecha correcta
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
        int numeroRFC=empresaRepository.repetidos(persona.getRfc());
        empresa.setIdPersona(persona.getIdPersona());
        empresa.setIdCliente( cliente.getIdCliente());
        empresa.setUrl("fch_luca_"+persona.getRfc()+((numeroRFC>0)?"-"+numeroRFC:""));
        empresa.setEjercicioActivo(LocalDate.now().getYear());
        empresa.setPeriodoActivo(LocalDate.now().getMonthValue());
        TenantContext.regresarAGeneral();
        empresaRepository.save( empresa );
        TenantContext.regresarALastTenant();
    }
    /**
     * Obtiene el idCliente por el correo
     * @param correo el correo del usuario al que corresponde el idCliente
     * @return retorna el idCliente
     */
    @Override
    public Long obtenerIdClientePorCorreo(String correo) {
        return empresaRepository.obtenerIdClientePorCorreo(correo);
    }

    /**
     * Busca una empresa por el url
     * @param url el url de la empresa de la cuál se busca
     * @return retorna la empresa si existe, null si no lo encuentra
     */
    @Override
    public Empresa buscarPorUrl(String url) {
        Optional<Empresa> empresa = empresaRepository.findPorUrl(url);
        return (empresa.isPresent())? empresa.get():null;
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

        if (empresaOptional.isPresent()) {
            Empresa empresa = empresaOptional.get();
            ObjectMapper objectMapper = new ObjectMapper();
            Optional<Persona> personaOptional = personaService.buscarPorId(empresa.getIdPersona());
            Map<String,Object> altaEmpresa = new HashMap<String,Object>();
            String url = empresaOptional.get().getUrl().toLowerCase();

            // Verifica que personaOptional esté presente antes de continuar
            if (personaOptional.isPresent()) {
                String tipo = personaOptional.get().getTipo();

                if ("fisica".equalsIgnoreCase(ComDatosGen.normalizarTexto(tipo))) {
                    String jsonEmpresa = objectMapper.writeValueAsString(empresaRepository.obtenerAltaEmpresaFisica(idEmpresa));
                    altaEmpresa.putAll(ordenarJsonEmpresa(jsonEmpresa));
                    altaEmpresa.putAll( Listas.deStringAMap(altaEmpresa,
                            new ArrayList<>(List.of("id_tipo_regimen", "id_usuario_general"))));
                    altaEmpresa.putAll( Listas.deStringAMapConvString(altaEmpresa,
                            new ArrayList<>(List.of("regimen_fiscal"))));
                    System.out.print(" CAMBIO DE TENANT POR EXTRACCIÓN DE EMPRESA ");
                    TenantContext.setCurrentTenant(url); // Esto se hace debido a que necesitamos conocer la empresa para poder extraer correctamente las credenciales del SAT.
                    return altaEmpresa;
                } else if (tipo.equalsIgnoreCase("moral")) {
                    String jsonEmpresa = objectMapper.writeValueAsString(empresaRepository.obtenerAltaEmpresaMoral(idEmpresa));
                    altaEmpresa.putAll(ordenarJsonEmpresa(jsonEmpresa));
                    altaEmpresa.putAll(Listas.deStringAMap(altaEmpresa,
                            new ArrayList<>(List.of("id_usuario_general"))));
                    System.out.print(" CAMBIO DE TENANT POR EXTRACCIÓN DE EMPRESA ");
                    TenantContext.setCurrentTenant(url); // Esto se hace debido a que necesitamos conocer la empresa para poder extraer correctamente las credenciales del SAT.
                    return altaEmpresa;
                }
            }
        }
        return Collections.emptyMap();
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
            Map<String, Object> empresaJson = new HashMap<String, Object>();
            GrupoEmpresa grupoEmpresa = objectMapper.readValue(json, GrupoEmpresa.class);
            Fisica fisica = objectMapper.readValue(json, Fisica.class);
            Moral moral = objectMapper.readValue(json, Moral.class);
            Persona persona = objectMapper.readValue(json, Persona.class);
            Empresa empresa = objectMapper.readValue(json, Empresa.class);
            Cliente cliente = objectMapper.readValue(json, Cliente.class);
            Domicilio domicilio = objectMapper.readValue(json, Domicilio.class);

            empresaJson.put( "grupo_empresa", grupoEmpresa);
            empresaJson.put( "id_usuario_general", jsonObject.get("id_usuario_general"));
            empresaJson.put ( "regimen_fiscal",jsonObject.get("regimen_fiscal"));
            empresaJson.put( "id_tipo_regimen", jsonObject.get("id_tipo_regimen"));
            empresaJson.put( "persona", persona);
            empresaJson.put( "empresa", empresa);
            empresaJson.put( "cliente", cliente);
            empresaJson.put("domicilio", domicilio);
            if(jsonObject.get("tipo_persona").toString().equalsIgnoreCase("física")){
                empresaJson.put ( "fisica",fisica);
            }else if(jsonObject.get("tipo_persona").toString().equalsIgnoreCase("moral")){
                empresaJson.put ( "moral",moral);
                empresaJson.put ( "regimen_societario",jsonObject.get("clave"));
            }
            return empresaJson;
        } catch (Exception e) {
            e.printStackTrace();
            return Collections.emptyMap();
        }
    }

    /**
     * Metodo que actualiza los datos de una empresa
     * @param request json del cuál obtiene los datos de actualización de la empresa
     * @return retorna correcto o informa si hubo un error durante la acutalización
     */
    @Override
    public Map<String, Object> actualizarEmpresa(String request) {
        Map<String, Object> estado = guardarDatos(request);
        return estado;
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
            Long idEmpresa = jsonObject.getJSONObject("empresa").getLong("id_empresa");

            Map<String, Object> entidadesEmpresaTemp = obtenerEntidadesEmpresa(idEmpresa);
            Map<String, Object> entidadesEmpresa = Listas.deStringAMap(
                    entidadesEmpresaTemp, List.of("id_tipo_regimen", "id_usuario_general"));

            // Deserializar objetos desde el JSON
            Persona persona = objectMapper.readValue(jsonObject.getJSONObject("persona").toString(), Persona.class);
            Fisica fisica = (jsonObject.has("fisica"))?
            objectMapper.readValue(jsonObject.getJSONObject("fisica").toString(), Fisica.class):null;
            Moral moral = (jsonObject.has("moral"))?
                    objectMapper.readValue(jsonObject.getJSONObject("moral").toString(), Moral.class):null;
            Empresa empresa = objectMapper.readValue(jsonObject.getJSONObject("empresa").toString(), Empresa.class);
            Grupo grupo = grupoService.buscarPorNombre(jsonObject.getJSONObject("grupo").getString("nombre_grupo"));
            Domicilio domicilio = objectMapper.readValue(jsonObject.getJSONObject("domicilio").toString(),
                    Domicilio.class);
            Cliente cliente = objectMapper.readValue(jsonObject.getJSONObject("cliente").toString(),Cliente.class);
            cliente.setIdCliente(empresaRepository.findPorIdEmpresa(empresa.getIdEmpresa()).get().getIdCliente());
            List<Long> regimenesRegistrados = objectMapper.readValue(
                    jsonObject.getJSONArray("id_tipo_regimen").toString(), new TypeReference<List<Long>>() {});

            if (fisica != null){
                body = new JSONObject(comprobarEmpresa(persona, fisica, cliente, grupo, domicilio, empresa));
            } else {
                body = new JSONObject(comprobarEmpresa(persona, moral, cliente, grupo, domicilio, empresa,
                        moralService.buscarPersonaMoral(moral.getIdMoral()).get().getRazonSocial().toLowerCase().
                                equals(moral.getRazonSocial().toLowerCase().trim())));
            }
            if(verificarCorrecto(body)) {
                // Actualizar entidades usando métodos separados para claridad
                actualizarPersona(entidadesEmpresa, persona);
                actualizarMoral(entidadesEmpresa, moral);
                actualizarFisica(entidadesEmpresa, fisica);
                actualizarGrupoEmpresa(entidadesEmpresa, empresa, grupo);
                actualizarRegimenesFiscales(entidadesEmpresa, regimenesRegistrados);
                empresa.setIdCliente(cliente.getIdCliente());
                actualizarEmpresa(entidadesEmpresa, empresa);
                actualizarUsuarioEmpresa(entidadesEmpresa, request);
                actualizarDomicilio(entidadesEmpresa, domicilio);
                actualizarCliente(entidadesEmpresa, cliente);
                body.put("estado", 0);
            } else {
                body.put("estado", 5);
            }
        } catch (Exception e) {
            logger.log(Level.SEVERE, e.getMessage(), e);
            body.put("estado", 5);
        }
        return body.toMap();
    }

    /**
     * obtiene las entidades de una empresa
     * @param idEmpresa a partir de la id de la empresa, comienza la busqueda de las entidaddes guardadas en la base
     *                  de datos
     * @return retorna un map con todas las entidades
     */
    @Override
    public Map<String, Object> obtenerEntidadesEmpresa (Long idEmpresa){
        Optional<Empresa> empresa = empresaRepository.findPorIdEmpresa(idEmpresa);
        ObjectMapper objectMapper = new ObjectMapper();
        try{
            if(empresa.isPresent()) {
                Empresa empresaActual= empresa.get();
                String tipo = personaService.buscarPorId(empresaActual.getIdPersona()).get().getTipo();
                if(ComDatosGen.normalizarTexto(tipo).equalsIgnoreCase("fisica")) {
                    return ordenarJsonEmpresa(objectMapper.writeValueAsString(
                            empresaRepository.obtenerEntidadesEmpresaFisica(idEmpresa)));
                }else if( ComDatosGen.normalizarTexto(tipo).equalsIgnoreCase("moral")){
                    return ordenarJsonEmpresa(objectMapper.writeValueAsString(
                            empresaRepository.obtenerEntidadesEmpresaMoral(idEmpresa)));
                }
                return Collections.emptyMap();
            } return Collections.emptyMap();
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
        entidadesEmpresa.computeIfPresent("persona", (key, valor) -> {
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
            entidadesEmpresa.computeIfPresent("moral", (key, valor) -> {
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
            entidadesEmpresa.computeIfPresent("fisica", (key, valor) -> {
                Fisica fisicaTemp = fisicaService.buscarPorId(((Fisica) valor).getIdFisica()).get();
                fisicaTemp.setNombre(fisica.getNombre());
                fisicaTemp.setNombres(fisica.getNombres());
                fisicaTemp.setPrimerApellido(fisica.getPrimerApellido());
                fisicaTemp.setSegundoApellido(fisica.getSegundoApellido());
                fisicaService.guardarFisica(fisicaTemp);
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
        entidadesEmpresa.computeIfPresent("grupo_empresa", (key, valor) -> {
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
        entidadesEmpresa.computeIfPresent("id_tipo_regimen", (key, valor) -> {

            Empresa empresa = (Empresa)entidadesEmpresa.get("empresa");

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
            Long idEmpresa = jsonObject.getJSONObject("empresa").getLong("id_empresa");
            ObjectMapper objectMapper = new ObjectMapper();
            List<Long> agregados = objectMapper.readValue(
                    jsonObject.getJSONObject("id_usuario_empresa").getJSONArray("agregados")
                            .toString(), new TypeReference<List<Long>>() {});
            List<Long> eliminados = objectMapper.readValue(
                    jsonObject.getJSONObject("id_usuario_empresa").getJSONArray("eliminados")
                            .toString(), new TypeReference<List<Long>>() {});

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
        entidadesEmpresa.computeIfPresent("empresa", (key, valor) -> {
            Empresa empresaTemp = (Empresa) valor;
            empresaTemp.setFechaOperacion(empresa.getFechaOperacion());
            empresaTemp.setFechaUso(empresa.getFechaUso());
            empresaTemp.setIdCliente(empresa.getIdCliente());
            empresaTemp.setEjercicioActivo(LocalDate.now().getYear());
            empresaTemp.setPeriodoActivo(LocalDate.now().getMonthValue());
            empresaTemp.setEstatus(1);
            TenantContext.regresarAGeneral();
            empresaRepository.save(empresaTemp);
            TenantContext.regresarALastTenant();
            return empresaTemp;
        });
    }

    @Override
    public void actualizarDomicilio(Map<String, Object> entidadesEmpresa, Domicilio domicilio) {
        entidadesEmpresa.computeIfPresent("domicilio", (key, valor) -> {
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
    public void actualizarCliente(Map<String, Object> entidadesEmpresa, Cliente cliente) {
        clienteServ.darDeAltaCliente(cliente.getNombreCliente(), cliente.getCorreoElectronico(),
                cliente.getPersonaEncargada(), cliente.getIdCliente());
    }

    @Override
    public void guardarEmpresa(Persona persona, Moral moral, Empresa empresa, Cliente cliente, Grupo grupo,
                               Domicilio domicilio, RegimenFiscal regimenFiscal, String request){
        try {
            personaService.guardarPersona(persona, "moral");//Guarda en la tabla personas
            moralService.guardarMoral(moral, persona); //guarda los valores que son cadenas con una mayúscula al inicio de cada palabra
            guardarEmpresa(empresa, cliente, persona);//guarda en la tabla empresas
            clienteServ.darDeAltaCliente("",cliente.getCorreoElectronico(), cliente.getPersonaEncargada(),
                    cliente.getIdCliente());
            grupoService.asignarGrupoEmpresa(grupo, empresa);//guarda en la tabla grupos_empresas
            regimenFiscalService.guardarRegimenFiscal(regimenFiscal, persona);//guarda en la tabla de regimenes_fiscales
            domicilio.setIdEmpresa(empresa.getIdEmpresa().toString());
            domicilioService.guardarDomicilio(domicilio);
            String url = empresa.getUrl().toLowerCase();
            usuarioEmpresaService.guardarArrayUsuarios(request, buscarPorUrl(url).getIdEmpresa());
            creacionBDService.createDatabase(url, request);
            System.out.print(" CAMBIO DE TENANT POR SUBIDA DE CREDENCIALES DEL SAT ");
            TenantContext.setCurrentTenant(url); // Esto se hace debido a que necesitamos conocer la empresa para poder subir correctamente las credenciales del SAT.
        }catch (Exception e){
            logger.log(Level.SEVERE, e.getMessage(), e);
        }
    }

    @Override
    public void guardarEmpresa(Persona persona, Fisica fisica, Empresa empresa, Cliente cliente, Grupo grupo,
                               Domicilio domicilio, String request) {
        try {
            personaService.guardarPersona(persona, "fisica");
            fisicaService.guardarFisica(fisica, persona);
            guardarEmpresa(empresa, cliente, persona);
            clienteServ.darDeAltaCliente("",cliente.getCorreoElectronico(), cliente.getPersonaEncargada(),
                    cliente.getIdCliente());
            grupoService.asignarGrupoEmpresa(grupo, empresa);
            regimenFiscalService.guardarListaRegimenFiscal(request, persona);
            domicilio.setIdEmpresa(empresa.getIdEmpresa().toString());
            domicilioService.guardarDomicilio(domicilio);
            String url = empresa.getUrl().toLowerCase();
            usuarioEmpresaService.guardarArrayUsuarios(request,
                    buscarPorUrl(url).getIdEmpresa());
            creacionBDService.createDatabase(url, request);
            System.out.print(" CAMBIO DE TENANT POR SUBIDA DE CREDENCIALES DEL SAT ");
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
    public String comprobarEmpresa ( Persona persona, Fisica fisica, Cliente cliente,
                                                  Grupo grupo, Domicilio domicilio, Empresa empresa){
        JSONObject body = new JSONObject();
        if(persona.getRfc() != null){
            body.put("persona",personaService.comprobarPersona(persona, true));
        }
        body.put("fisica",fisicaService.comprobarFisica(fisica));
        body.put("grupo",grupoService.comprobarGrupo(grupo));
        body.put("domicilio",domicilioService.comprobarDomicilio(domicilio));
        body.put("fechas",comprobarFechas(empresa));
        body.put("cliente", clienteServ.comprobarCliente(cliente.getCorreoElectronico(), cliente.getPersonaEncargada(),
                cliente.getIdCliente()));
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
            // Ignorar la clave "Estado"
            if ("Estado".equals(key)) {
                continue;
            }
            Object value = jsonObject.get(key);

            // Si el valor es un JSONObject, llama recursivamente
            if (value instanceof JSONObject ){
                if (!verificarCorrecto((JSONObject) value)) {
                    return false;
                }
            }
            // Si el valor es un String, verifica si es "Correcto"
            else if (value instanceof Integer) {
                if (!value.equals(0)) {
                    return false;
                }
            }
            // Si el valor no es ni JSONObject ni Long, no cumple con la condición
            else {
                return false;
            }
        }
        return true;
    }

    @Override
    public int repetidas(String rfc) {
        return empresaRepository.repetidos(rfc);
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
        int estatus = (int) json.getLong("estatus");
        Optional<Empresa> empresa;
        if(id == null){
            body.put("Estado",1);
            return body;
        }

        empresa = empresaRepository.findPorIdEmpresa(id);

        if(!empresa.isPresent()){
            body.put("Estado",4);
        } else if(estatus != 1 && estatus != 0) {
            body.put("Estado", 2);
        } else {
            empresa.get().setEstatus(estatus);
            TenantContext.regresarAGeneral();
            empresaRepository.save(empresa.get());
            TenantContext.regresarALastTenant();
            body.put("Estado",0);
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

        if(empresa.isPresent()){
            if(!current.getTipoUsuario().equals("Fábrica") &&
                    usuarioEmpresaRepo.existeRelacion(empresa.get().getIdEmpresa(), current.getIdUsuario()) == 0){
                resultado.put("Estado", 5);
            } else {
                resultado.put("Estado", 0);
            }
        } else {
            resultado.put("Estado", 4);
        }
        return resultado;
    }

    @Override
    public String comprobarEmpresa (Persona persona, Moral moral, Cliente cliente,
                                                  Grupo grupo, Domicilio domicilio, Empresa empresa, Boolean sNCambio){
        JSONObject body = new JSONObject();
        if(persona.getRfc() != null){
            body.put("persona",personaService.comprobarPersona(persona, false));
        }
        body.put("moral", sNCambio ? 0 : moralService.comprobarMoral (moral));
        body.put("grupo",grupoService.comprobarGrupo(grupo));
        body.put("domicilio",domicilioService.comprobarDomicilio(domicilio));
        body.put("fechas",comprobarFechas(empresa));
        body.put("cliente", clienteServ.comprobarCliente(cliente.getCorreoElectronico(), cliente.getPersonaEncargada(),
                cliente.getIdCliente()));
        return body.toString();
    }

    /**
     * Retorna una lista con todas las empresas registradas que cumplan con los filtros.
     */
    @Override
    public Page<Map<String, Object>> obtenerEmpresasRegistradas(
            String nombre, String nombreComercial, String rfc, String nombreGrupo, int estatus, int numeroPagina) {
        int tamanopagina = (numeroPagina == 0 )? 50: 15;
        Pageable pageable = PageRequest.of(numeroPagina, tamanopagina);

        return empresaRepository.buscarEmpresas(nombre, nombreComercial, rfc, nombreGrupo, estatus, pageable);
    }

    public void exportarAExcel(String newFilePath, Long idCliente) {
        // Obtener la lista de empresas desde el repositorio
        List<Map<String, Object>> empresas = empresaRepository.formatoExportar(idCliente);

        // Ruta del archivo de plantilla
        String archivo = FilesPath.ABSOLUTE_PATH.toString() + "exp_plantilla\\Empresas_Luca_(plantilla).xlsx";

        try (FileInputStream fis = new FileInputStream(archivo);
             Workbook workbook = new XSSFWorkbook(fis)) {

            // Obtener la hoja "Empresas"
            Sheet empresasSheet = workbook.getSheet("Empresas");

            // Verificar que la hoja "Empresas" existe
            if (empresasSheet == null) {
                throw new RuntimeException("La hoja 'Empresas' no existe en el archivo.");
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
                if (cell != null) {
                    String cellValue = cell.getStringCellValue().trim();
                    switch (ComDatosGen.normalizarTexto(cellValue).toLowerCase()) {
                        case "tipo de empresa":
                            columnIndexes.put("tipo", i);
                            columnStyles.put("tipo", estilo);
                            break;
                        case "nombre completo":
                            columnIndexes.put("nombre_completo", i);
                            columnStyles.put("nombre_completo", estilo);
                            break;
                        case "razon social y regimen societario":
                            columnIndexes.put("razon_regimen", i);
                            columnStyles.put("razon_regimen", estilo);
                            break;
                        case "nombre comercial":
                            columnIndexes.put("nombre_comercial", i);
                            columnStyles.put("nombre_comercial", estilo);
                            break;
                        case "rfc":
                            columnIndexes.put("rfc", i);
                            columnStyles.put("rfc", estilo);
                            break;
                        case "grupo":
                            columnIndexes.put("nombre_grupo", i);
                            columnStyles.put("nombre_grupo", estilo);
                            break;
                        case "fecha de inic. de operacion de la empresa":
                            columnIndexes.put("fecha_operacion", i);
                            columnStyles.put("fecha_operacion", estilo);
                            break;
                        case "fecha de inic. de uso de la aplicacion":
                            columnIndexes.put("fecha_uso", i);
                            columnStyles.put("fecha_uso", estilo);
                            break;
                        case "regimen fiscal":
                            columnIndexes.put("id_tipo_regimen", i);
                            columnStyles.put("id_tipo_regimen", estilo);
                            break;
                        case "pais":
                            columnIndexes.put("pais", i);
                            columnStyles.put("pais", estilo);
                            break;
                        case "cod. postal":
                            columnIndexes.put("cp", i);
                            columnStyles.put("cp", estilo);
                            break;
                        case "estado":
                            columnIndexes.put("estado", i);
                            columnStyles.put("estado", estilo);
                            break;
                        case "municipio":
                            columnIndexes.put("municipio_delegacion", i);
                            columnStyles.put("municipio_delegacion", estilo);
                            break;
                        case "ciudad":
                            columnIndexes.put("ciudad_poblacion_comunidad", i);
                            columnStyles.put("ciudad_poblacion_comunidad", estilo);
                            break;
                        case "fraccionamiento":
                            columnIndexes.put("colonia_fraccionamiento", i);
                            columnStyles.put("colonia_fraccionamiento", estilo);
                            break;
                        case "calle-avenida":
                            columnIndexes.put("calle", i);
                            columnStyles.put("calle", estilo);
                            break;
                        case "no. exterior":
                            columnIndexes.put("no_exterior", i);
                            columnStyles.put("no_exterior", estilo);
                            break;
                        case "no. interior":
                            columnIndexes.put("no_interior", i);
                            columnStyles.put("no_interior", estilo);
                            break;
                        case "entre":
                            columnIndexes.put("entre_entre", i);
                            columnStyles.put("entre_entre", estilo);
                            break;
                        case "referencia":
                            columnIndexes.put("referencia", i);
                            columnStyles.put("referencia", estilo);
                            break;
                        case "cliente":
                            columnIndexes.put("nombre_cliente", i);
                            columnStyles.put("nombre_cliente", estilo);
                            break;
                        case "correo electronico":
                            columnIndexes.put("correo_electronico", i);
                            columnStyles.put("correo_electronico", estilo);
                            break;
                        case "persona encargada":
                            columnIndexes.put("persona_encargada", i);
                            columnStyles.put("persona_encargada", estilo);
                            break;
                        default:
                            break;
                    }
                }
            }

            // Ahora que tenemos los índices de las columnas, comenzamos a insertar los valores de la lista de empresas
            // Empezamos desde la fila 2 (índice 2) y vaciamos las columnas correspondientes
            int rowNum = 2;  // Empezamos en la fila 3 (índice 2), asumiendo que la fila 1 es el encabezado
            for (Map<String, Object> empresa : empresas) {
                Row row = empresasSheet.getRow(rowNum);
                if (row == null) {
                    row = empresasSheet.createRow(rowNum);
                }
                // Insertar los valores en las columnas correspondientes usando el índice
                setCellValueAndStyle(row, columnIndexes.get("tipo"), String.valueOf(empresa.get("tipo")), columnStyles.get("tipo"));

                String nombre = empresa.get("nombre") == null ? "" :
                        empresa.get("nombre").toString();
                String nombres = empresa.get("nombres") == null ? "" :
                        " "+empresa.get("nombres").toString();
                String primerApellido =  empresa.get("primerApellido") == null ? "" :
                        " "+empresa.get("primerApellido").toString();
                String segundoApellido = empresa.get("segundoApellido") == null ? "" :
                        " "+empresa.get("segundoApellido").toString();

                setCellValueAndStyle(row, columnIndexes.get("nombre_completo"),nombre + nombres +
                                primerApellido+ segundoApellido,columnStyles.get("nombre_completo"));

                setCellValueAndStyle(row, columnIndexes.get("razon_regimen"),
                        String.valueOf((empresa.get("razon_regimen") == null ) ? "" :empresa.get("razon_regimen")),
                        columnStyles.get("razon_regimen"));
                setCellValueAndStyle(row, columnIndexes.get("nombre_comercial"),
                        String.valueOf((empresa.get("nombre_comercial") == null ) ?"": empresa.get("nombre_comercial")),
                        columnStyles.get("nombre_comercial"));
                setCellValueAndStyle(row, columnIndexes.get("rfc"), String.valueOf(empresa.get("rfc")),
                        columnStyles.get("rfc"));
                setCellValueAndStyle(row, columnIndexes.get("nombre_grupo"),
                        String.valueOf((empresa.get("nombre_grupo")== null)? "": empresa.get("nombre_grupo")),
                        columnStyles.get("nombre_grupo"));
                setCellValueAndStyle(row, columnIndexes.get("fecha_operacion"),
                        String.valueOf(empresa.get("fecha_operacion")), columnStyles.get("fecha_operacion"));
                setCellValueAndStyle(row, columnIndexes.get("fecha_uso"),
                        String.valueOf(empresa.get("fecha_uso")), columnStyles.get("fecha_uso"));
                setCellValueAndStyle(row, columnIndexes.get("id_tipo_regimen"),
                        String.valueOf(empresa.get("id_tipo_regimen")), columnStyles.get("id_tipo_regimen"));
                setCellValueAndStyle(row, columnIndexes.get("pais"),
                        String.valueOf(empresa.get("pais")), columnStyles.get("pais"));
                setCellValueAndStyle(row, columnIndexes.get("cp"),
                        String.valueOf(empresa.get("cp")), columnStyles.get("cp"));
                setCellValueAndStyle(row, columnIndexes.get("estado"),
                        String.valueOf(empresa.get("estado")), columnStyles.get("estado"));
                setCellValueAndStyle(row, columnIndexes.get("municipio_delegacion"),
                        String.valueOf(empresa.get("municipio_delegacion")), columnStyles.get("municipio_delegacion"));
                setCellValueAndStyle(row, columnIndexes.get("ciudad_poblacion_comunidad"),
                        String.valueOf(empresa.get("ciudad_poblacion_comunidad")), columnStyles.get("ciudad_poblacion_comunidad"));
                setCellValueAndStyle(row, columnIndexes.get("colonia_fraccionamiento"),
                        String.valueOf(empresa.get("colonia_fraccionamiento")), columnStyles.get("colonia_fraccionamiento"));
                setCellValueAndStyle(row, columnIndexes.get("calle"),
                        String.valueOf(empresa.get("calle")), columnStyles.get("calle"));
                setCellValueAndStyle(row, columnIndexes.get("no_exterior"),
                        String.valueOf(empresa.get("no_exterior")), columnStyles.get("no_exterior"));
                setCellValueAndStyle(row, columnIndexes.get("no_interior"),
                        String.valueOf(empresa.get("no_interior")), columnStyles.get("no_interior"));
                setCellValueAndStyle(row, columnIndexes.get("entre_entre"),
                        String.valueOf(empresa.get("entre_entre")), columnStyles.get("entre_entre"));
                setCellValueAndStyle(row, columnIndexes.get("referencia"),
                        String.valueOf(empresa.get("referencia")), columnStyles.get("referencia"));
                setCellValueAndStyle(row, columnIndexes.get("nombre_cliente"),
                        String.valueOf(empresa.get("nombre_cliente")), columnStyles.get("nombre_cliente"));
                setCellValueAndStyle(row, columnIndexes.get("correo_electronico"),
                        String.valueOf(empresa.get("correo_electronico")), columnStyles.get("correo_electronico"));
                setCellValueAndStyle(row, columnIndexes.get("persona_encargada"),
                        String.valueOf(empresa.get("persona_encargada")), columnStyles.get("persona_encargada"));
                rowNum++;  // Pasar a la siguiente fila
            }

            // Guardar el archivo modificado con los datos insertados
            try (FileOutputStream fos = new FileOutputStream(newFilePath)) {
                workbook.write(fos);
                System.out.println("Archivo exportado exitosamente en " + newFilePath);
            } catch (IOException e) {
                throw new RuntimeException("Error al guardar el archivo exportado", e);
            }

        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    // Método auxiliar para establecer el valor y estilo de una celda
    private void setCellValueAndStyle(Row row, int cellIndex, String value, CellStyle style) {
        Cell cell = row.createCell(cellIndex);
        cell.setCellValue(value);
        cell.setCellStyle(style);
    }

    /**
     * Método principal que se encarga de importar empresas a la BD.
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

        try (Workbook workbook = new XSSFWorkbook(inputStream)) {
            Sheet sheet = workbook.getSheet("Empresas");
            if (sheet == null || sheet.getLastRowNum() == 0) {
                body.put("error", 1);
                return body;
            }

            for (int i = 2; i <= sheet.getLastRowNum(); i++) {
                Row row = sheet.getRow(i);
                if (validarFilaVacia(row)) continue;

                if(validarFila(row, celdasRequeridas, celdasInvalidasTipoEmpresa, celdasInvalidasNombre,
                        celdasInvalidasRazonS, celdasInvalidasRegimenS, celdasInvalidasRFC,
                        celdasInvalidasGrupo, celdasInvalidasFechas, celdasInvalidasRegimenF,
                        celdasInvalidasDomicilio, celdasInvalidasCliente, celdasInvalidasCorreoE)){
                    prepararObjetosParaAltaExcel(row);
                }
            }

            body.put("Requeridos", celdasRequeridas.toString());
            body.put("TipoEmpresa", celdasInvalidasTipoEmpresa.toString());
            body.put("Nombre", celdasInvalidasNombre.toString());
            body.put("RazonSocial", celdasInvalidasRazonS.toString());
            body.put("RegimenSocietario", celdasInvalidasRegimenS.toString());
            body.put("RFC", celdasInvalidasRFC.toString());
            body.put("Grupo", celdasInvalidasGrupo.toString());
            body.put("Fechas", celdasInvalidasFechas.toString());
            body.put("RegimenFiscal", celdasInvalidasRegimenF.toString());
            body.put("Domicilio", celdasInvalidasDomicilio.toString());
            body.put("Cliente", celdasInvalidasCliente.toString());
            body.put("CorreoElectronicoDuplicado", celdasInvalidasCorreoE.toString());
        } catch (IOException e) {
            body.put("error", "Error al procesar el archivo: " + e.getMessage());
        }

        return body;
    }

    /**
     * Método que solo se ejecuta si la fila que paso todos los filtros con exito.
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
        Long idCliente = null;
        String nombreCliente = fila.getCell(25).getStringCellValue().trim().replaceAll("\\s{2,}", " ");
        Cliente cliente = clienteServ.extraerClientePorNombre(nombreCliente);

        if(cliente != null){
            idCliente = cliente.getIdCliente();
        }
        clienteServ.darDeAltaCliente(nombreCliente, fila.getCell(26).getStringCellValue().trim(),
                fila.getCell(27).getStringCellValue().trim().replaceAll("\\s{2,}", " "), idCliente);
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

        if(tipo.equals("fisica")){
            Fisica fisica = new Fisica(null, fila.getCell(2).getStringCellValue().trim(),
                    fila.getCell(3).getStringCellValue().trim(),
                    fila.getCell(4).getStringCellValue().trim(), fila.getCell(5).getStringCellValue().trim());
            request = "{\"id_tipo_regimen\":[" + regimenes + "]}";
            guardarEmpresa(persona, fisica, empresa, cliente, grupo, domicilio, request);
        } else {
            RegimenFiscal regimenFiscal = new RegimenFiscal(tipoRegimenRepo.findPorRegimenFiscal(codigoRF).getIdTipoRegimen());
            Long idRegimenS = regimenSocietarioRepo.findPorClave(fila.getCell(7).getStringCellValue().trim()).getIdRegimenSocietario();
            Moral moral = new Moral(null, idRegimenS, fila.getCell(6).getStringCellValue().trim());
            guardarEmpresa(persona, moral, empresa, cliente, grupo, domicilio, regimenFiscal, "{}");
        }
        //tenantService.changeTenant("fch_luca_general");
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
    private Boolean validarFila(Row row, List<String>... lists) {
        Boolean valido = true;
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

        if (!auxiliarRequeridas.isEmpty()){
            lists[0].addAll(auxiliarRequeridas);
            valido = false;
        }

        if (auxiliarTipoEmpresa.contains("B")){
            lists[1].add(auxiliarTipoEmpresa);
            valido = false;
        }
        if(auxiliarTipoEmpresa.equals("fisica")){
            List<String> auxiliarNombre = validarCeldasNombre(row.getCell(2).getStringCellValue(),
                    row.getCell(3).getStringCellValue(), row.getCell(4).getStringCellValue(),
                    row.getCell(5).getStringCellValue(), n);

            if (!auxiliarNombre.isEmpty()){
                lists[2].addAll(auxiliarNombre);
                valido = false;
            }
        } else if (auxiliarTipoEmpresa.equals("moral")){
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
            if(ComDatosGen.normalizarTexto(fila.getCell(1).getStringCellValue()).toLowerCase().trim().equals("moral")){
                if(fila.getCell(6).getStringCellValue().isBlank()){
                    celdasInvalidas.add("G" + n );
                }
                if(fila.getCell(7).getStringCellValue().isBlank()){
                    celdasInvalidas.add("H" + n );
                }
            } else if(ComDatosGen.normalizarTexto(fila.getCell(1).getStringCellValue()).toLowerCase().trim().equals("fisica")){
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
        if(ComDatosGen.normalizarTexto(cadena).toLowerCase().trim().equals("moral")){
            return "moral";
        } else if (ComDatosGen.normalizarTexto(cadena).toLowerCase().trim().equals("fisica")) {
            return "fisica";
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
        HashMap validacion = (HashMap) fisicaService.comprobarFisica(new Fisica(0l, nombre, nombres, pApe, sApe));
        if(validacion.get("nombre").equals(2)){
            celdasInvalidas.add("C" + n );
        }
        if(!validacion.get("nombres").equals(0)){
            celdasInvalidas.add("D" + n );
        }
        if(validacion.get("primer_apellido").equals(2)){
            celdasInvalidas.add("E" + n );
        }
        if(!validacion.get("segundo_apellido").equals(0)){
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
        HashMap validacion = (HashMap) moralService.comprobarMoral(new Moral(0l, 0l, razon));

        if (validacion.get("razon_social").equals(3)){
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

            HashMap validacionHM = (HashMap) comprobarFechas(validacion);
            if (validacionHM.get("fecha_uso").equals(2) || validacionHM.get("fecha_operacion").equals(2)) {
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
            return year + "-" + monthNumber + "-" + day;
    } catch (ArrayIndexOutOfBoundsException e) {
            return "";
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
        if (tipo.equals("moral") && regimenes.contains(",")) {
            return ("N" + n);
        }

        List<String> list = Arrays.asList(regimenes.trim().split(",\\s*"));

        for (String cadena : list) {
            if (cadena.isEmpty() || cadena.length() != 3 || (tipo.equals("moral") &&
                    tipoRegimenServ.obtenerPorMoral(cadena, 0).isEmpty()) ||
                    (tipo.equals("fisica") && tipoRegimenServ.obtenerPorFisica(cadena, 0).isEmpty())) {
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
        if(validacion.get("pais").equals(2)){
            celdasInvalidas.add("O" + n );
        }
        if(validacion.get("cp").equals(2)){
            celdasInvalidas.add("P" + n );
        }
        if(validacion.get("estado").equals(2)){
            celdasInvalidas.add("Q" + n );
        }
        if(validacion.get("municipio_delegacion").equals(2)){
            celdasInvalidas.add("R" + n );
        }
        if(validacion.get("ciudad_poblacion_comunidad").equals(2)){
            celdasInvalidas.add("S" + n );
        }
        if(validacion.get("colonia_fraccionamiento").equals(2)){
            celdasInvalidas.add("T" + n );
        }
        if(validacion.get("calle").equals(2)){
            celdasInvalidas.add("U" + n );
        }
        if(validacion.get("no_exterior").equals(2)){
            celdasInvalidas.add("V" + n );
        }
        if(validacion.get("no_interior").equals(2)){
            celdasInvalidas.add("W" + n );
        }
        if(validacion.get("entre_entre").equals(2)){
            celdasInvalidas.add("X" + n );
        }
        if(validacion.get("referencia").equals(2)){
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
        HashMap validacion = (HashMap) clienteServ.comprobarClienteSinId(row.getCell(25).getStringCellValue().trim(),
                row.getCell(26).getStringCellValue().trim(), row.getCell(27).getStringCellValue().trim());
        if(!duplicidad){
            if(validacion.get("NombreCliente").equals(2)){
                celdasInvalidas.add("Z" + n );
            }
            if(validacion.get("CorreoElectronico").equals(2)){
                celdasInvalidas.add("AA" + n );
            }
            if(validacion.get("NombreEncargado").equals(2)){
                celdasInvalidas.add("AB" + n );
            }
        } else {
            if(validacion.get("CorreoElectronico").equals(3)){
                celdasInvalidas.add("AA" + n );
            }
        }
        return celdasInvalidas;
    }

}