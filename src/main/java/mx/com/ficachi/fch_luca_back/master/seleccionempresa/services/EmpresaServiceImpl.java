package mx.com.ficachi.fch_luca_back.master.seleccionempresa.services;


import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import mx.com.ficachi.fch_luca_back.master.altadeempresas.entities.*;
import mx.com.ficachi.fch_luca_back.master.altadeempresas.service.*;
import mx.com.ficachi.fch_luca_back.master.login.entities.Usuario;
import mx.com.ficachi.fch_luca_back.master.login.repositories.UsuarioRepository;
import mx.com.ficachi.fch_luca_back.master.login.services.UsuarioService;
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
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.*;
import java.util.logging.Level;
import java.util.logging.Logger;
import java.util.stream.Collectors;
import java.util.stream.Stream;

@Service
public class EmpresaServiceImpl implements EmpresaService{
    @Autowired
    private final EmpresaRepository empresaRepository;
    @Autowired
    private final UsuarioRepository usuarioRepository;
    @Autowired
    private final PersonaService personaService;
    @Autowired
    private final UsuarioService usuarioService;
    @Autowired
    private final CentroDeCostoService centroDeCostoService;
    @Autowired
    private final SucursalService sucursalService;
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

    Logger logger = Logger.getLogger(EmpresaServiceImpl.class.getName());

    public EmpresaServiceImpl(EmpresaRepository empresaRepository, UsuarioRepository usuarioRepository, PersonaService personaService, UsuarioService usuarioService, CentroDeCostoService centroDeCostoService, SucursalService sucursalService, MoralService moralService, FisicaService fisicaService, GrupoEmpresaService grupoEmpresaService, RegimenFiscalService regimenFiscalService, UsuarioEmpresaService usuarioEmpresaService, GrupoService grupoService, CreacionBDService creacionBDService, DomicilioService domicilioService, ClienteService clienteServ){
        this.empresaRepository = empresaRepository;
        this.usuarioRepository=usuarioRepository;
        this.personaService = personaService;
        this.usuarioService = usuarioService;
        this.centroDeCostoService = centroDeCostoService;
        this.sucursalService = sucursalService;
        this.moralService = moralService;
        this.fisicaService = fisicaService;
        this.grupoEmpresaService = grupoEmpresaService;
        this.regimenFiscalService = regimenFiscalService;
        this.usuarioEmpresaService = usuarioEmpresaService;
        this.grupoService = grupoService;
        this.creacionBDService = creacionBDService;
        this.domicilioService = domicilioService;
        this.clienteServ = clienteServ;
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
        return empresaRepository.save(user);
    }

    @Override
    public void remove(Long id) {
    empresaRepository.deleteById(id);
    }

    @Override
    public List<Map<String,Object>> obtenerEmpresas(String correo){
        Optional<Usuario> usuario=usuarioRepository.findByCorreo(correo);
        if(usuario.isPresent()){
            return empresaRepository.obtenerEmpresa(correo);
        }else{
            return Collections.emptyList();
        }
    }

    //Obtiene una lista de años, desde el año de operación hasta cuatro años después de la fecha actual
    @Override
    public List<Integer> obtenerOperacion(String url){
        Optional<Empresa> empresa = empresaRepository.findByUrl( url );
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
        Optional<Empresa> empresa = empresaRepository.findByUrl( urlEmpresa );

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
        empresaRepository.save( empresa );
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
        Optional<Empresa> empresa = empresaRepository.findByUrl(url);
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

        Optional<Empresa> empresaOptional = empresaRepository.findByIdEmpresa(idEmpresa);

        if (empresaOptional.isPresent()) {
            Empresa empresa = empresaOptional.get();
            ObjectMapper objectMapper = new ObjectMapper();
            Optional<Persona> personaOptional = personaService.buscarPorId(empresa.getIdPersona());
            List<Integer> listaDeCentros = centroDeCostoService.obtenerCentroDeCostos(empresa)
                    .stream()
                    .map(centro -> (Integer) centro.get("id_centro_de_costo"))
                    .toList();
            List<Long> listaSucursales = sucursalService.obtenerSucursales(empresa)
                    .stream()
                    .map(centro -> centro.getIdSucursal())
                    .toList();
            Map<String,Object> altaEmpresa = new HashMap<String,Object>();

            altaEmpresa.put("nombre_centro_costo",listaDeCentros);
            altaEmpresa.put("sucursales",listaSucursales);

            // Verifica que personaOptional esté presente antes de continuar
            if (personaOptional.isPresent()) {
                String tipo = personaOptional.get().getTipo();

                if ("fisica".equalsIgnoreCase(ComDatosGen.normalizarTexto(tipo))) {
                    String jsonEmpresa = objectMapper.writeValueAsString(empresaRepository.obtenerAltaEmpresaFisica(idEmpresa));
                    altaEmpresa.putAll(ordenarJsonEmpresa(jsonEmpresa, 1));
                    altaEmpresa.putAll( Listas.deStringAMap(altaEmpresa,
                            new ArrayList<>(List.of("id_regimen_fiscal","id_usuario_empresa"))));

                    return altaEmpresa;
                } else if (tipo.equalsIgnoreCase("moral")) {
                    String jsonEmpresa = objectMapper.writeValueAsString(empresaRepository.obtenerAltaEmpresaMoral(idEmpresa));
                    altaEmpresa.putAll(ordenarJsonEmpresa(jsonEmpresa, 1));
                    altaEmpresa.putAll(Listas.deStringAMap(altaEmpresa,
                            new ArrayList<>(List.of("id_regimen_fiscal","id_usuario_empresa"))));
                    return altaEmpresa;
                }
            }
        }
        return Collections.emptyMap();
    }
    /**
     * Ordena los datos de una empresa en un mapa
     * @param json json de la empresa
     * @param vuelta número de vuelta de la empresa (1: fisica, 2: moral)
     * @return retorna un mapa con los datos de la empresa ordenados
     */
    @Override
    public Map<String,Object> ordenarJsonEmpresa (String json, int vuelta){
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

            empresaJson.put( "grupo_empresa", grupoEmpresa);
            empresaJson.put( "id_usuario_empresa", jsonObject.get("id_usuario_empresa"));
            empresaJson.put( "id_regimen_fiscal", jsonObject.get("id_regimen_fiscal"));
            empresaJson.put( "persona", persona);
            empresaJson.put( "empresa", empresa);
            empresaJson.put( "cliente", cliente);
            if(jsonObject.get("tipo_persona").toString().equalsIgnoreCase("física")){
                empresaJson.put ( "fisica",fisica);
            }else if(jsonObject.get("tipo_persona").toString().equalsIgnoreCase("moral")){
                empresaJson.put ( "moral",moral);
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
        Map<String, Object> body = new HashMap<>();
        try {
            ObjectMapper objectMapper = new ObjectMapper();
            JSONObject jsonObject = new JSONObject(request);
            Long idEmpresa = jsonObject.getJSONObject("empresa").getLong("id_empresa");


            Map<String, Object> entidadesEmpresaTemp = obtenerEntidadesEmpresa(idEmpresa);
            Map<String, Object> entidadesEmpresa = Listas.deStringAMap(
                    entidadesEmpresaTemp, List.of("id_regimen_fiscal", "id_usuario_empresa"));

            // Deserializar objetos desde el JSON
            Persona persona = objectMapper.readValue(jsonObject.getJSONObject("persona").toString(), Persona.class);
            Fisica fisica = (jsonObject.has("fisica"))?
            objectMapper.readValue(jsonObject.getJSONObject("fisica").toString(), Fisica.class):null;
            Moral moral = (jsonObject.has("moral"))?
                    objectMapper.readValue(jsonObject.getJSONObject("moral").toString(), Moral.class):null;
            GrupoEmpresa grupoEmpresa = objectMapper.readValue(
                    jsonObject.getJSONObject("grupo_empresa").toString(), GrupoEmpresa.class);
            Empresa empresa = objectMapper.readValue(jsonObject.getJSONObject("empresa").toString(), Empresa.class);
            List<Long> regimenesRegistrados = objectMapper.readValue(
                    jsonObject.getJSONArray("id_tipo_regimen").toString(), new TypeReference<List<Long>>() {});

            // Actualizar entidades usando métodos separados para claridad
            actualizarPersona(entidadesEmpresa, persona);
            actualizarMoral(entidadesEmpresa, moral);
            actualizarFisica(entidadesEmpresa, fisica);
            actualizarGrupoEmpresa(entidadesEmpresa, grupoEmpresa, empresa);
            actualizarRegimenesFiscales(entidadesEmpresa, regimenesRegistrados);
            actualizarEmpresa(entidadesEmpresa, empresa);
            actualizarUsuarioEmpresa( entidadesEmpresa,request);

            body.put("estado", "correcto");
        } catch (Exception e) {
            logger.log(Level.SEVERE, e.getMessage(), e);
            body.put("estado", "ocurrio una exception");
        }
        return body;
    }

    /**
     * obtiene las entidades de una empresa
     * @param idEmpresa a partir de la id de la empresa, comienza la busqueda de las entidaddes guardadas en la base
     *                  de datos
     * @return retorna un map con todas las entidades
     */
    @Override
    public Map<String, Object> obtenerEntidadesEmpresa (Long idEmpresa){
        Optional<Empresa> empresa = empresaRepository.findByIdEmpresa(idEmpresa);
        ObjectMapper objectMapper = new ObjectMapper();
        try{
            if(empresa.isPresent()) {
                Empresa empresaActual= empresa.get();
                String tipo = personaService.buscarPorId(empresaActual.getIdPersona()).get().getTipo();
                if(ComDatosGen.normalizarTexto(tipo).equalsIgnoreCase("fisica")) {
                    return ordenarJsonEmpresa(objectMapper.writeValueAsString(
                            empresaRepository.obtenerEntidadesEmpresaFisica(idEmpresa)), 2);
                }else if( ComDatosGen.normalizarTexto(tipo).equalsIgnoreCase("moral")){
                    return ordenarJsonEmpresa(objectMapper.writeValueAsString(
                            empresaRepository.obtenerEntidadesEmpresaMoral(idEmpresa)), 2);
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
            personaTemp.setRfc(persona.getRfc());
            if (persona.getNombreComercial() != null) {
                personaTemp.setNombreComercial(persona.getNombreComercial());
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
     * @param grupoEmpresa el grupo
     * @param empresa
     */
    @Override
    public void actualizarGrupoEmpresa(Map<String, Object> entidadesEmpresa, GrupoEmpresa grupoEmpresa,
                                        Empresa empresa) {
        entidadesEmpresa.computeIfPresent("grupo_empresa", (key, valor) -> {
            GrupoEmpresa grupoEmpresaTemp = (GrupoEmpresa) valor;
            if (grupoEmpresa.getIdGrupo() != null) {
                grupoEmpresaTemp.setIdGrupo(grupoEmpresa.getIdGrupo());
                grupoEmpresaTemp.setIdEmpresa(empresa.getIdEmpresa());
            }
            grupoEmpresaService.guardarGrupoEmpresa(grupoEmpresaTemp);
            return grupoEmpresaTemp;
        });
    }

    @Override
    public void actualizarRegimenesFiscales(Map<String, Object> entidadesEmpresa, List<Long> idTipoRegimenNuevo) {
        entidadesEmpresa.computeIfPresent("id_regimen_fiscal", (key, valor) -> {

            List<Long> idRegimenFiscalRegistrado = ((List<?>) valor).stream()
                    .map(id -> ((Number) id).longValue()) // Convertimos cada elemento a Long
                    .toList();

            List<RegimenFiscal> regimenesFiscalesRegistrados =
                    regimenFiscalService.obtenerPorIds(idRegimenFiscalRegistrado);
            List<Long> idTipoRegimenRegistrado = regimenesFiscalesRegistrados.stream()
                    .map(RegimenFiscal::getIdTipoRegimen).toList();

            List<RegimenFiscal> regimenesNuevos = idTipoRegimenNuevo.stream()
                    .filter(idActual -> !idTipoRegimenRegistrado.contains(idActual))
                    .map(idTipoNuevo -> {
                        RegimenFiscal regimenFiscal = new RegimenFiscal();
                        regimenFiscal.setIdTipoRegimen(idTipoNuevo);
                        // Asigna el ID de persona basado en el primer elemento de la lista existente
                        Empresa empresa = (Empresa)entidadesEmpresa.get("empresa");
                        regimenFiscal.setIdPersona(empresa.getIdPersona());
                        return regimenFiscal;
                    }).toList();

            List<RegimenFiscal> regimenesEliminar = regimenesFiscalesRegistrados.stream()
                    .filter(idTipo -> !idTipoRegimenNuevo.contains(idTipo.getIdTipoRegimen()))
                    .toList();

            regimenFiscalService.borrarListaRegimenFiscal(regimenesEliminar);
            regimenFiscalService.guardarListaRegimenFiscal(regimenesNuevos);

            return idRegimenFiscalRegistrado; // Devolver la lista procesada
        });
    }
    @Override
    public void actualizarUsuarioEmpresa( Map<String, Object> entidadesEmpresa,String request) {
        try {
            JSONObject jsonObject = new JSONObject(request);
            Long idEmpresa = jsonObject.getJSONObject("empresa").getLong("id_empresa");
            ObjectMapper objectMapper = new ObjectMapper();
            List<Long> agregados = objectMapper.readValue(
                    jsonObject.getJSONObject("id_usuario_general").getJSONArray("agregados")
                            .toString(), new TypeReference<List<Long>>() {});
            List<Long> eliminados = objectMapper.readValue(
                    jsonObject.getJSONObject("id_usuario_general").getJSONArray("eliminados")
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



            usuarioEmpresaService.guardarListaUsuariosEmpresa(usuariosAgregados);
            usuarioEmpresaService.borrarListaUsuariosEmpresa(usuariosEliminados);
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
            empresaRepository.save(empresaTemp);
            return empresaTemp;
        });
    }


    @Override
    public Map<String, Object> actualizarCentrosDeCosto(String json){
        Map<String, Object> body = new HashMap<String, Object>();
        try {
            JSONObject jsonObject = new JSONObject(json);
            ObjectMapper objectMapper = new ObjectMapper();
            List<Sucursal> listaSucursalesagregados = new ArrayList<Sucursal>();
            List<CentroDeCosto> listaCentrosDeCostosagregados = new ArrayList<CentroDeCosto>();
            List<Sucursal> listaSucursaleseliminados = new ArrayList<Sucursal>();
            List<CentroDeCosto> listaCentrosDeCostoseliminados = new ArrayList<CentroDeCosto>();
            body.put("Estado",0);
            return body;
        }catch (Exception e){
            logger.log(Level.SEVERE,e.getMessage(),e);
            body.put("Estado",e.getMessage());
            return Collections.emptyMap();
        }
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
            usuarioEmpresaService.guardarArrayUsuarios(request, buscarPorUrl(empresa.getUrl()).getIdEmpresa());
            creacionBDService.createDatabase(empresa.getUrl(), request);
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
            usuarioEmpresaService.guardarArrayUsuarios(request,
                    buscarPorUrl(empresa.getUrl()).getIdEmpresa());
            creacionBDService.createDatabase(empresa.getUrl(), request);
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
        body.put("persona",personaService.comprobarPersona(persona));
        body.put("fisica",fisicaService.comprobarFisica (fisica));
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

    @Override
    public String comprobarEmpresa (Persona persona, Moral moral, Cliente cliente,
                                                  Grupo grupo, Domicilio domicilio, Empresa empresa){
        JSONObject body = new JSONObject();
        body.put("persona",personaService.comprobarPersona(persona));
        body.put("Moral",moralService.comprobarMoral (moral));
        body.put("grupo",grupoService.comprobarGrupo(grupo));
        body.put("domicilio",domicilioService.comprobarDomicilio(domicilio));
        body.put("fechas",comprobarFechas(empresa));
        body.put("cliente", clienteServ.comprobarCliente(cliente.getCorreoElectronico(), cliente.getPersonaEncargada(),
                cliente.getIdCliente()));
        return body.toString();
    }

    @Override
    public Page<Map<String, Object>> obtenerEmpresasRegistradas(
            String nombre, String nombreComercial, String rfc, String nombreGrupo,Long idCliente,
            int estatus, int numeroPagina) {
        int tamanopagina = (numeroPagina == 0 )? 50: 15;
        Pageable pageable = PageRequest.of(numeroPagina, tamanopagina);

        return empresaRepository.buscarEmpresas(nombre, nombreComercial, rfc, nombreGrupo,idCliente,
                estatus, pageable);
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

/*


              =#%%%%##+
            =@+++++++++#@#
           -@++++++++++++@@
           %+++++@%        @@
          *@++++#*          =#
      *@++#@++++#*          .@
      @++++%+++++@=        -@+
      @+++*%++++++#@@@%@@@+*@
      @+++*#++++++++++++++++@
      @+++##++++++++++++++++@
      @+++*#++++++++++++++++@
      @++++%++++++++++++++++@
      =@+++@+++++++++++++++@%
        =@@@++++++@@@@%++++@
           @++++++@  @++++#@
           @*++++#@  @%+++@
            @@@@@%
/==============================================\
|| _   _  ___    ____ ___ ______     _______  ||
||| \ | |/ _ \  / ___|_ _|  _ \ \   / / ____| ||
|||  \| | | | | \___ \| || |_) \ \ / /|  _|   ||
||| |\  | |_| |  ___) | ||  _ < \ V / | |___  ||
|||_| \_|\___/  |____/___|_| \_\ \_/  |_____| ||
\==============================================/
/*

        │
        │
        │
        │
        ▼


*/

    @Override
    public List<Empresa> leerDeExcel(String filePath) {
        List<Empresa> empresas = new ArrayList<>();

        try (FileInputStream file = new FileInputStream(filePath);
             Workbook workbook = new XSSFWorkbook(file)) {

            Sheet sheet = workbook.getSheet("Empresas");
            for (int i = 1; i <= sheet.getLastRowNum(); i++) {
                Row row = sheet.getRow(i);
                if (row != null) {
                    Empresa empresa = new Empresa();
                    empresa.setFechaOperacion(row.getCell(11).getDateCellValue().toInstant().
                            atZone(ZoneId.systemDefault()).toLocalDate());
                    empresa.setFechaUso(row.getCell(12).getDateCellValue().toInstant().
                            atZone(ZoneId.systemDefault()).toLocalDate());
                    empresas.add(empresa);
                }
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
        return empresas;
    }


}