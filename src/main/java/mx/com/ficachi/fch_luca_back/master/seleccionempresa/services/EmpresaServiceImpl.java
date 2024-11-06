package mx.com.ficachi.fch_luca_back.master.seleccionempresa.services;


import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import mx.com.ficachi.fch_luca_back.master.altadeempresas.controller.DarDeAltaController;
import mx.com.ficachi.fch_luca_back.master.altadeempresas.entities.*;
import mx.com.ficachi.fch_luca_back.master.altadeempresas.service.*;
import mx.com.ficachi.fch_luca_back.master.login.entities.Usuario;
import mx.com.ficachi.fch_luca_back.master.login.repositories.UsuarioRepository;
import mx.com.ficachi.fch_luca_back.master.seleccionempresa.entities.Empresa;
import mx.com.ficachi.fch_luca_back.master.seleccionempresa.repositories.EmpresaRepository;
import mx.com.ficachi.fch_luca_back.master.seleccionempresa.utilities.ComDatosGen;
import mx.com.ficachi.fch_luca_back.master.seleccionempresa.utilities.Fechas;

import mx.com.ficachi.fch_luca_back.master.seleccionempresa.utilities.Listas;
import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.AutoConfigureOrder;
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

    Logger logger = Logger.getLogger(EmpresaServiceImpl.class.getName());

    public EmpresaServiceImpl(EmpresaRepository empresaRepository, UsuarioRepository usuarioRepository, PersonaService personaService, CentroDeCostoService centroDeCostoService, SucursalService sucursalService, MoralService moralService, FisicaService fisicaService, GrupoEmpresaService grupoEmpresaService, RegimenFiscalService regimenFiscalService){
        this.empresaRepository = empresaRepository;
        this.usuarioRepository=usuarioRepository;
        this.personaService = personaService;
        this.centroDeCostoService = centroDeCostoService;
        this.sucursalService = sucursalService;
        this.moralService = moralService;
        this.fisicaService = fisicaService;
        this.grupoEmpresaService = grupoEmpresaService;
        this.regimenFiscalService = regimenFiscalService;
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

                if (tipo.equalsIgnoreCase("física")) {
                    String jsonEmpresa = objectMapper.writeValueAsString(empresaRepository.obtenerAltaEmpresaFisica(idEmpresa));
                    altaEmpresa.putAll(ordenarJsonEmpresa(jsonEmpresa, 1));
                    altaEmpresa.putAll( Listas.deStringAMap(altaEmpresa,
                            new ArrayList<>(List.of("regimenes_fiscales","usuarios_generales"))));
                    return altaEmpresa;
                } else if (tipo.equalsIgnoreCase("moral")) {
                    String jsonEmpresa = objectMapper.writeValueAsString(empresaRepository.obtenerAltaEmpresaMoral(idEmpresa));
                    altaEmpresa.putAll(ordenarJsonEmpresa(jsonEmpresa, 1));
                    altaEmpresa.putAll(Listas.deStringAMap(altaEmpresa,
                            new ArrayList<>(List.of("regimenes_fiscales","usuarios_generales"))));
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
            if(vuelta == 1) {empresaJson.put( "usuarios_generales", jsonObject.get("usuarios_generales"));};
            if(vuelta == 1) {empresaJson.put( "regimenes_fiscales", jsonObject.get("regimenes_fiscales"));};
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
    @Override
    public Map<String, Object> actualizarEmpresa(String request) {
        Map<String, Object> estado = guardarDatos(request);
        estado= actualizarCentrosDeCosto(request);
        return estado;
    }

    @Override
    public Map<String, Object> guardarDatos( String request){
        Map<String, Object> body = new HashMap<>();
        try{
            ObjectMapper objectMapper = new ObjectMapper();
            JSONObject jsonObject = new JSONObject(request);
            Long idEmpresa = jsonObject.getJSONObject("empresa").getLong("id_empresa");

            //contiene las entidades relacionadas a la actualización de la empresa
            Map<String,Object> entidadesEmpresa = new HashMap<>(ordenarJsonEmpresa( objectMapper.writeValueAsString (
                            empresaRepository.obtenerEntidadesEmpresaMoral( idEmpresa ) ), 2 ) );
            Persona persona = objectMapper.readValue(jsonObject.getJSONObject("persona").toString(),Persona.class);
            Moral moral = objectMapper.readValue(jsonObject.getJSONObject("moral").toString(), Moral.class);
            GrupoEmpresa grupoEmpresa = objectMapper.readValue(jsonObject.getJSONObject("grupo_empresa")
                    .toString(),GrupoEmpresa.class);
            Empresa empresa = objectMapper.readValue(jsonObject.getJSONObject("empresa").toString(),Empresa.class);
            RegimenFiscal regimenFiscal = objectMapper.readValue(jsonObject.getJSONObject("regimen_fiscal")
                   .toString(),RegimenFiscal.class);
            entidadesEmpresa.computeIfPresent("persona",(key,valor) ->{
                Persona personaTemp = (Persona)valor;
                personaTemp.setRfc(persona.getRfc());
                if(persona.getNombreComercial() != null){
                    personaTemp.setNombreComercial(persona.getNombreComercial());
                }
                personaTemp.setNombreComercial(persona.getNombreComercial());
                personaService.guardarPersona(personaTemp);
                return personaTemp;
            });
            entidadesEmpresa.computeIfPresent("moral",(key,valor) ->{
                Moral moralTemp = (Moral)valor;
                moralTemp.setRazonSocial(moral.getRazonSocial());
                moralTemp.setIdRegimenSocietario(moral.getIdRegimenSocietario());
                moralService.guardarMoral(moralTemp);
                return moralTemp;
            });
            entidadesEmpresa.computeIfPresent("grupo_empresa",(key,valor) ->{
                GrupoEmpresa grupoempresaTemp = (GrupoEmpresa)valor;
                if(grupoEmpresa.getIdGrupo() != null){
                    grupoempresaTemp.setIdGrupo(grupoEmpresa.getIdGrupo());
                    grupoempresaTemp.setIdEmpresa(((Empresa)entidadesEmpresa.get("empresa")).getIdEmpresa());
                }
                grupoEmpresaService.guardarGrupoEmpresa(grupoempresaTemp);
                return grupoempresaTemp;
            });
            entidadesEmpresa.computeIfPresent("empresa",(key,valor) ->{
                Empresa empresaTemp = (Empresa)valor;
                empresaTemp.setFechaOperacion(empresa.getFechaOperacion());
                empresaTemp.setFechaUso(empresa.getFechaUso());
                empresaTemp.setIdCliente(empresa.getIdCliente());
                empresaTemp.setEjercicioActivo(LocalDate.now().getYear());
                empresaTemp.setPeriodoActivo(LocalDate.now().getMonthValue());
                empresaRepository.save(empresaTemp);
                return empresaTemp;
            });
            entidadesEmpresa.computeIfPresent("regimen_fiscal",(key,valor) ->{
                RegimenFiscal regimenFiscalTemp = (RegimenFiscal)valor;
                regimenFiscalTemp.setIdTipoRegimen(regimenFiscal.getIdTipoRegimen());
                regimenFiscalService.guardarRegimenFiscal(regimenFiscalTemp);
                return regimenFiscalTemp;
            });

            body.put("estado", "correcto");
            return body;
        }catch (Exception e){
            logger.log(Level.SEVERE,e.getMessage(),e);
            body.put("estado","ocurrio una exception");
            return body;
        }
    }
    public Map<String, Object> actualizarCentrosDeCosto(String json){
        Map<String, Object> body = new HashMap<String, Object>();
        try {
            JSONObject jsonObject = new JSONObject(json);
            ObjectMapper objectMapper = new ObjectMapper();
            List<Sucursal> listaSucursalesagregados = new ArrayList<Sucursal>();
            List<CentroDeCosto> listaCentrosDeCostosagregados = new ArrayList<CentroDeCosto>();
            List<Sucursal> listaSucursaleseliminados = new ArrayList<Sucursal>();
            List<CentroDeCosto> listaCentrosDeCostoseliminados = new ArrayList<CentroDeCosto>();
            listaSucursalesagregados = objectMapper.readValue(
                    jsonObject.getJSONObject("centro").get("agregados").toString(),
                    new TypeReference<List<Sucursal>>() {});
            listaSucursalesagregados = objectMapper.readValue(
                    jsonObject.getJSONObject("centro").get("eliminados").toString(),
                    new TypeReference<List<Sucursal>>() {});
            listaCentrosDeCostoseliminados = objectMapper.readValue(
                    jsonObject.getJSONObject("sucursales").get("agregados").toString()
                    , new TypeReference<List<CentroDeCosto>>() {});
            listaCentrosDeCostoseliminados = objectMapper.readValue(
                    jsonObject.getJSONObject("sucursales").get("agregados").toString()
                    , new TypeReference<List<CentroDeCosto>>() {});

            centroDeCostoService.guardarListaCentroDeCosto(listaCentrosDeCostosagregados);
            sucursalService.guardarListaSucursal(listaSucursalesagregados);
            centroDeCostoService.elimnarListaCentroDeCosto(listaCentrosDeCostoseliminados);
            sucursalService.eliminarListaSucursal(listaSucursaleseliminados);

            body.put("Estado","Se guardo correctamente");
            return body;
        }catch (Exception e){
            body.put("Estado","No se pudo guardar correctamente");
            return Collections.emptyMap();
        }
    }

}
