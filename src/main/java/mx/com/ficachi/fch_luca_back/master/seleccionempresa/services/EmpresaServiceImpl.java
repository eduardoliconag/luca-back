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

import mx.com.ficachi.fch_luca_back.master.seleccionempresa.utilities.Listas;
import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import java.time.LocalDate;
import java.util.*;
import java.util.logging.Level;
import java.util.logging.Logger;
import java.util.stream.Collectors;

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

    Logger logger = Logger.getLogger(EmpresaServiceImpl.class.getName());

    public EmpresaServiceImpl(EmpresaRepository empresaRepository, UsuarioRepository usuarioRepository, PersonaService personaService, UsuarioService usuarioService, CentroDeCostoService centroDeCostoService, SucursalService sucursalService, MoralService moralService, FisicaService fisicaService, GrupoEmpresaService grupoEmpresaService, RegimenFiscalService regimenFiscalService, UsuarioEmpresaService usuarioEmpresaService, GrupoService grupoService, CreacionBDService creacionBDService){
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

    @Override
public Object comprobarFechas( Empresa empresa) {
    if (empresa.getFechaOperacion() == null) {
        if(empresa.getFechaUso() == null){return "Campo requerido no capturado, y/o no se cumple con el formato correcto";
        }return "Campo requerido no capturado, y/o no se cumple con el formato correcto";
    }

    LocalDate fechaOperacion = empresa.getFechaOperacion();
    LocalDate fechaUso = empresa.getFechaUso();

    if (fechaOperacion.isBefore(fechaUso) || fechaUso.equals(fechaOperacion) ) {
        return "Correcto"; // Fecha correcta
    } else if (fechaOperacion.isAfter(fechaUso)) {
        return "Fecha no valida"; // La fecha de inicio operación no debe ser posterior a la fecha de inicio de uso de la aplicación
    } else {
        return "Correcto"; // Fecha correcta
    }
}

    /**
     * Guarda una empresa
     * @param empresa la empresa la cuál se piensa guardar
     * @param correo el correo de un usuario al que corresponde para asignar el idCliente
     * @param persona la persona de la cuál piensa guardarse el idPersona
     */
    @Override
    public void guardarEmpresa (Empresa empresa, Cliente cliente, Persona persona){
        empresa.setIdPersona(persona.getIdPersona());
        empresa.setIdCliente( cliente.getIdCliente());
        empresa.setUrl("fch_luca_"+persona.getRfc());
        empresa.setEjercicioActivo(LocalDate.now().getYear());
        empresa.setPeriodoActivo(LocalDate.now().getMonthValue());
        empresaRepository.save( empresa );
    }

    @Override
    public Long obtenerIdClientePorCorreo(String correo) {
        return empresaRepository.obtenerIdClientePorCorreo(correo);
    }

    @Override
    public Empresa buscarPorUrl(String url) {
        Optional<Empresa> empresa = empresaRepository.findByUrl(url);
        return (empresa.isPresent())? empresa.get():null;
    }

    @Override
    public int obtenerEstatus(Persona persona, Fisica fisica) {
        if(!fisica.getNombre().isEmpty() && !fisica.getNombres().isEmpty() && !fisica.getPrimerApellido().isEmpty() &&
        !fisica.getSegundoApellido().isEmpty() && !persona.getRfc().isEmpty()) {
            Optional<Integer> resultado = empresaRepository.estatusEmpresaFisica(fisica.getNombre(), fisica.getNombres(), fisica.getPrimerApellido(),
                    fisica.getSegundoApellido(), persona.getRfc());
            if(resultado.isPresent()){
                return resultado.get();
            }
        }return -1;

    }

    @Override
    public int obtenerEstatus(Persona persona, Moral moral) {
        if(!moral.getRazonSocial().isEmpty() && !persona.getRfc().isEmpty()) {
            Optional<Integer> resultado =empresaRepository.estatusEmpresaMoral(moral.getRazonSocial(), persona.getRfc());
            if(resultado.isPresent()){
                return resultado.get();
            }
        }return -1;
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
            List<Long> usuariosRegistrados = objectMapper.readValue(
                    jsonObject.getJSONArray("id_usuario_general").toString(), new TypeReference<List<Long>>() {});

            // Actualizar entidades usando métodos separados para claridad
            actualizarPersona(entidadesEmpresa, persona);
            actualizarMoral(entidadesEmpresa, moral);
            actualizarFisica(entidadesEmpresa, fisica);
            actualizarGrupoEmpresa(entidadesEmpresa, grupoEmpresa, empresa);
            actualizarRegimenesFiscales(entidadesEmpresa, regimenesRegistrados);
            actualizarEmpresa(entidadesEmpresa, empresa);
            actualizarUsuarioEmpresa(entidadesEmpresa,usuariosRegistrados);

            body.put("estado", "correcto");
        } catch (Exception e) {
            logger.log(Level.SEVERE, e.getMessage(), e);
            body.put("estado", "ocurrio una exception");
        }
        return body;
    }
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
    public void actualizarUsuarioEmpresa(Map<String, Object> entidadesEmpresa, List<Long> idUsuarioNuevo) {
        entidadesEmpresa.computeIfPresent("id_usuario_empresa", (key, valor) -> {

            List<Long> idUsuarioRegistrado = ((List<?>) valor).stream()
                    .map(id -> ((Number) id).longValue()) // Convertimos cada elemento a Long
                    .toList();

            List<UsuarioEmpresa> usuariosRegistrados = usuarioEmpresaService.obtenerListaPorId(idUsuarioRegistrado);
            List<Long> idUsuariosGenerales = usuariosRegistrados.stream()
                    .map(UsuarioEmpresa::getIdUsuarioGeneral).toList();

            List<UsuarioEmpresa> usuariosNuevos = idUsuarioNuevo.stream()
                    .filter(idActual -> !idUsuariosGenerales.contains(idActual))
                    .map(idUsuario -> {
                        UsuarioEmpresa usuarioEmpresa = new UsuarioEmpresa();
                        usuarioEmpresa.setIdUsuarioGeneral(idUsuario);
                        Empresa empresa = (Empresa)entidadesEmpresa.get("empresa");
                        usuarioEmpresa.setIdEmpresa(empresa.getIdEmpresa());
                        return usuarioEmpresa;
                    }).toList();

            List<UsuarioEmpresa> usuariosEmpresaEliminar = usuariosRegistrados.stream()
                    .filter(idTipo -> !idUsuarioNuevo.contains(idTipo.getIdUsuarioGeneral()))
                    .toList();

            usuarioEmpresaService.borrarListaUsuariosEmpresa(usuariosEmpresaEliminar);
            usuarioEmpresaService.guardarListaUsuariosEmpresa(usuariosNuevos);

            return idUsuarioRegistrado; // Devolver la lista procesada
        });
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
            body.put("Estado","Se guardo correctamente");
            return body;
        }catch (Exception e){
            body.put("Estado","No se pudo guardar correctamente");
            return Collections.emptyMap();
        }
    }
    @Override
    public void guardarEmpresa(Persona persona, Moral moral, Empresa empresa, Cliente cliente, Grupo grupo,
                        RegimenFiscal regimenFiscal, String request){
        try {
            personaService.guardarPersona(persona, "moral");//Guarda en la tabla personas
            moralService.guardarMoral(moral, persona); //guarda los valores que son cadenas con una mayúscula al inicio de cada palabra
            guardarEmpresa(empresa, cliente, persona);//guarda en la tabla empresas
            grupoService.asignarGrupoEmpresa(grupo, empresa);//guarda en la tabla grupos_empresas
            regimenFiscalService.guardarRegimenFiscal(regimenFiscal, persona);//guarda en la tabla de regimenes_fiscales
            usuarioEmpresaService.guardarArrayUsuarios(request, buscarPorUrl(empresa.getUrl()).getIdEmpresa());
            creacionBDService.createDatabase(empresa.getUrl(), request);
        }catch (Exception e){
            logger.log(Level.SEVERE, e.getMessage(), e);
        }
    }

    @Override
    public void guardarEmpresa(Persona persona, Fisica fisica, Empresa empresa, Cliente cliente, Grupo grupo,
                               String request) {
        try {
            personaService.guardarPersona(persona, "fisica");
            fisicaService.guardarFisica(fisica, persona);
            guardarEmpresa(empresa, cliente, persona);
            grupoService.asignarGrupoEmpresa(grupo, empresa);
            regimenFiscalService.guardarListaRegimenFiscal(request, persona);
            usuarioEmpresaService.guardarArrayUsuarios(request,
                    buscarPorUrl(empresa.getUrl()).getIdEmpresa());
            creacionBDService.createDatabase(empresa.getUrl(), request);
        }catch (Exception e){
            logger.log(Level.SEVERE, e.getMessage(), e);
        }
    }
    @Override
    public Map<String, Object> comprobarEmpresa ( Persona persona, Fisica fisica,
                                                  Grupo grupo, Empresa empresa){
        Map<String, Object> body = new HashMap<String, Object>();
        body.put("Existente",0);
        body.put("persona",personaService.comprobarPersona(persona));
        body.put("fisica",fisicaService.comprobarFisica (fisica));
        body.put("grupo",grupoService.comprobarGrupo(grupo));
        body.put("fechas",comprobarFechas(empresa));
        return body;
    }
    @Override
    public Map<String, Object> comprobarEmpresa (Persona persona, Moral moral,
                                                  Grupo grupo, Empresa empresa){
        Map<String, Object> body = new HashMap<String, Object>();
        body.put("Existente",0);
        body.put("persona",personaService.comprobarPersona(persona));
        body.put("Moral",moralService.comprobarMoral (moral));
        body.put("grupo",grupoService.comprobarGrupo(grupo));
        body.put("fechas",comprobarFechas(empresa));
        return body;
    }

    @Override
    public Page<Map<String, Object>> obtenerEmpresasRegistradas(
            String nombre, String nombreComercial, String rfc, String nombreGrupo, int numeroPagina) {
        int tamanopagina = (numeroPagina == 0 )? 50: 15;
        Pageable pageable = PageRequest.of(numeroPagina, tamanopagina);

        return empresaRepository.buscarEmpresas(nombre, nombreComercial, rfc, nombreGrupo, pageable);
    }
}