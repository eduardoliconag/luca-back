package mx.com.ficachi.fch_luca_back.master.login.services;


import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.mail.MessagingException;
import mx.com.ficachi.fch_luca_back.master.login.entities.Usuario;
import mx.com.ficachi.fch_luca_back.master.login.repositories.UsuarioRepository;
import mx.com.ficachi.fch_luca_back.master.multitenant.models.entities.TenantContext;
import mx.com.ficachi.fch_luca_back.master.seleccionempresa.utilities.ComDatosGen;
import mx.com.ficachi.fch_luca_back.master.seleccionempresa.utilities.Generar;
import org.eclipse.angus.mail.smtp.SMTPAddressFailedException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.security.crypto.bcrypt.BCrypt;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.logging.Level;
import java.util.logging.Logger;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static mx.com.ficachi.fch_luca_back.master.login.services.SessionService.TIME_FOR_NEW_PERMISOS;
import static mx.com.ficachi.fch_luca_back.master.seleccionempresa.utilities.Constantes.*;

@Service
public class UsuarioServiceImpl implements UsuarioService {

    private final UsuarioRepository usuarioRepository;
    private final EmailService emailServ;
    private final SessionService sessionService;

    Logger logger = Logger.getLogger(UsuarioServiceImpl.class.getName());


    public UsuarioServiceImpl(UsuarioRepository usuarioRepository, EmailService emailServ, SessionService sessionService) {
        this.usuarioRepository = usuarioRepository;
        this.emailServ = emailServ;
        this.sessionService = sessionService;
    }

    @Override
    @Transactional(readOnly = true)
    public List<Usuario> findAll() {
        return usuarioRepository.findAll(); // Buscar todos los usuarios
    }

    @SuppressWarnings("null")
    @Override
    @Transactional(readOnly = true)
    public Optional<Usuario> findById(Long id) {
        return usuarioRepository.findById(id); // Buscar un usuario por medio de un id ingresado
    }


    /*
     * El código Regex valida mínimo 8 caracteres, una letra mayúscula, una letra minúscula,
     * un número y un caracter especial
     */
    @Override
    @Transactional
    public Usuario save(Usuario user) { 
        Pattern pattern = Pattern.compile("^(?=.*?[A-Z])(?=.*?[a-z])(?=.*?[0-9])(?=.*?[#?!@$%^&*-]).{8,}$");
        Matcher matcher = pattern.matcher(user.getPassword());
        if(matcher.find()) { // Si la contraseña es validada
            String password = BCrypt.hashpw(user.getPassword(), BCrypt.gensalt(14)); // Encriptación de contraseña
            user.setPassword(password.substring(7)); // Asignación de contraseña
            TenantContext.regresarAGeneral();
            Usuario resultado = usuarioRepository.save(user);
            TenantContext.regresarALastTenant();
            return resultado;
        }
        return null;
    }
    
    @SuppressWarnings("null")
    @Override
    @Transactional
    public void remove(Long id) { // Elimina un usuario ingresado
        usuarioRepository.deleteById(id);
    }

    @Override
    public List<Map<String, Object>> buscarUsuariosPorNombre(String nombre) {
        return usuarioRepository.obtenerUsuariosPorNombre(nombre);
    }
    @Override
    public List<Map<String, Object>> buscarUsuariosPorCorreo(String correo) {
        return usuarioRepository.obtenerUsuariosPorCorreo(correo);
    }

    @Override
    public List<Map<String, Object>> buscarPorNombreOPorCorreo(String nombre, String correo, int numeroPagina,
                                                               int elementos, Long idEmpresa) {
        Pageable pageable = PageRequest.of(numeroPagina, elementos);
        return usuarioRepository.buscarPorNombreOCorreo(nombre, correo, idEmpresa, pageable).getContent();
    }

    public boolean validacionCorreo(String correo) {
        Pattern pattern = Pattern.compile("^(?! )[a-zA-Z][\\w._-]*[\\w]@(?!-)[a-zA-Z0-9]+(-[a-zA-Z0-9]+)*(\\.[a-zA-Z]{2,})+$");
        Matcher matcher = pattern.matcher(correo);
        return matcher.find();
    }

    /**
     * Obtiene los tipos de usuarios que hay
     * @return retorna una lista de tipos de usuarios
     */
    public List<String> getTiposDeUsuario() {
        return new ArrayList<>(Arrays.asList("Cliente", "Colaborador", "Fabrica"));

    }

    /**
     * Valida y guarda los datos del usuario.
     * @param usuario Información del usuario a dar de alta.
     * @return
     * <li>0 - No hubo problemas al dar de alta.</li>
     * <li>1 - Algún valor es nulo.</li>
     * <li>2 - Algún valor no cumple con el formato.</li>
     * <li>3 - El correo ya existe.</li>
     */
    public Object guardarUsuario(Usuario usuario)  throws MessagingException{
        if (usuario == null ||  usuario.getCorreo() == null || usuario.getNombre() == null ||
                usuario.getPrimerApellido() == null) return 1;
        if (!validacionCorreo(usuario.getCorreo()) || ComDatosGen.comprobarCadenas(usuario.getNombre()) != 0 ||
                (usuario.getNombres() != null && ComDatosGen.comprobarCadenas(usuario.getNombres()) != 0) ||
                ComDatosGen.comprobarCadenas(usuario.getPrimerApellido())  != 0||
                (usuario.getSegundoApellido() != null && ComDatosGen.comprobarCadenas(usuario.getSegundoApellido()) != 0
                )) return 2;
        if (usuarioRepository.existsPorCorreo(usuario.getCorreo()) > 0) return 3;

        String password = Generar.generarPassword();
        usuario.setPassword(BCrypt.hashpw(password, BCrypt.gensalt(14)));

        TenantContext.regresarAGeneral();
        usuario.setNombre(usuario.getNombre().trim());
        usuarioRepository.save(usuario);
        TenantContext.regresarALastTenant();

        try {
            emailServ.sendMailNewUser(usuario.getCorreo(), password);
        }catch (SMTPAddressFailedException e){
            logger.log(Level.WARNING, e.getMessage());
            return 0;
        }

        return 0; //se guardo correctamente
    }

    public int actualizarDatosUsuario(Usuario usuario) throws JsonProcessingException {

        if (usuario == null ||  usuario.getCorreo() == null || usuario.getNombre() == null ||
                usuario.getPrimerApellido() == null) return 1;
        long id = usuario.getIdUsuario();

        if(usuarioRepository.existsPorIdUsuario(id) == 0 ) {
            return CODIGO_SNCOINCIDENCIAS;
        }
        boolean correoValido = validacionCorreo(usuario.getCorreo());
        int nombreValido = ComDatosGen.comprobarCadenas(usuario.getNombre());
        boolean nombresValido = usuario.getNombres() != null
                && ComDatosGen.comprobarCadenas(usuario.getNombres()) != 0;
        int primerApellidoValido = ComDatosGen.comprobarCadenas(usuario.getPrimerApellido());
        boolean segundoApellidoValido = usuario.getSegundoApellido() != null
                && ComDatosGen.comprobarCadenas(usuario.getSegundoApellido()) != 0;

        if (!correoValido || nombreValido != 0 || nombresValido || primerApellidoValido != 0|| segundoApellidoValido)
            return 2;

        TenantContext.regresarAGeneral();
        Usuario usuarioExistente = usuarioRepository.buscarUsuarioPorId(id);
        boolean usuarioActivo = consultarUsuarioActivoEnRedis(usuarioExistente);
        if(usuarioActivo ) {
            sessionService.eliminarPermisos(usuarioExistente.getCorreo());
        }

        String tipoUsuario = "fabrica".equals(usuario.getTipoUsuario()) ? USUARIOGENERAL_TIPOUSUARIO_FABRICA : usuario.getTipoUsuario();
        usuarioExistente.setCorreo(usuario.getCorreo());
        usuarioExistente.setNombre(usuario.getNombre());
        usuarioExistente.setNombres(usuario.getNombres());
        usuarioExistente.setPrimerApellido(usuario.getPrimerApellido());
        usuarioExistente.setSegundoApellido(usuario.getSegundoApellido());
        usuarioExistente.setTipoUsuario(tipoUsuario);
        usuarioExistente.setPermisos(usuario.getPermisos());

        Map<String, Object> mapOfPermisos = new HashMap<>();
        ObjectMapper objectMapper = new ObjectMapper();
        JsonNode permisosJson = objectMapper.readTree(usuario.getPermisos());
        mapOfPermisos.put(USUARIOGENERAL_PERMISOS, permisosJson);
        mapOfPermisos.put(KEY_ESTATUS, 0);
        mapOfPermisos.put("tipoUsuario", tipoUsuario);
        if(usuarioActivo) {

            long ttl = sessionService.getPermisosTTL(usuarioExistente.getCorreo());
            long ttlRestante = TIME_FOR_NEW_PERMISOS - ttl;
            if(ttl < TIME_FOR_NEW_PERMISOS) {
            sessionService.registerPermisosTTLRestante(usuarioExistente.getCorreo(), mapOfPermisos, ttlRestante);
            }else{
                sessionService.registerPermisos(usuarioExistente.getCorreo(), mapOfPermisos);
            }
        }
        usuarioRepository.save(usuarioExistente);
        TenantContext.regresarALastTenant();
        return 0;
    }

    private boolean consultarUsuarioActivoEnRedis(Usuario usuarioExistente) {
        boolean usuarioActivo = false;
        List<Object> sessionsList = sessionService.getSessions(usuarioExistente.getCorreo());
        for(Object session : sessionsList) {
            String sessionId = (String) session;
            usuarioActivo = sessionService.isUserLoggedIn(usuarioExistente.getCorreo() + sessionId.trim(), true);
            if(usuarioActivo) {
                break;
            }
        }
        return usuarioActivo;
    }

    @Override
    public void guardarListaUsuarios(List<Usuario> usuarios) {
        usuarioRepository.saveAll(usuarios);
    }

    /**
     * Obtenemos una lista perfecta para rellenar una lista desplegable.
     * @param filtro Cadena para filtrar por correo o nombre.
     */
    @Override
    public Page<Map<String, Object>> obtenerUsuario(String filtro, int pagina) {
        Pageable pageable = PageRequest.of(pagina,15);
        return usuarioRepository.obtenerUsuario(filtro, pageable);
    }

    /**
     * Elimina al usuario seleccionado siempre y cuando exista.
     *
     * @param idUsuario - Identificador del usuario.
     * @return
     */
    @Override
    public Object eliminarUsuario(Long idUsuario) {
        if(usuarioRepository.existsPorIdUsuario(idUsuario) > 0){
            usuarioRepository.eliminarUsuarioPorId(idUsuario);
            return 0;
        }
        return 4;
    }

    /**
     * Con ayuda del usuario actual consultamos la BD para obtener los permisos que se le han asignado y les damos formato.
     */
    @Override
    public Map<String, Object> obtenerPermisosByCorreo(String correo) throws JsonProcessingException {
        Map<String, Object> resultado = new HashMap<>();
        ObjectMapper objectMapper = new ObjectMapper();
        resultado.put(KEY_ESTATUS, CODIGO_SNCOINCIDENCIAS);
        resultado.put(KEY_PERMISOS, objectMapper.readTree(PEMISOS_FALSE));

        try {
            if(correo == null){
                correo = TenantContext.getCurrentUser();
            }
            Optional<Usuario> userOpt = usuarioRepository.findPorCorreo(correo);

            if (userOpt.isPresent()) {
                Usuario usuario = userOpt.get();
                if (usuario.getPermisos() != null && !usuario.getPermisos().equals(CADENA_NULL)) {
                    JsonNode permisosJson = objectMapper.readTree(usuario.getPermisos());
                    resultado.put(KEY_ESTATUS, CODIGO_EXITO);
                    resultado.put(KEY_PERMISOS, permisosJson);
                    resultado.put(KEY_TIPO, usuario.getTipoUsuario());
                }
            }
        } catch (Exception e) {
            resultado.put(KEY_ESTATUS, CODIGO_ERRORINESPERADO);
            resultado.put(KEY_ERROR, "Error al obtener los permisos: " + e.getMessage());
        }

        return resultado;
    }

    /**
     * Metodo que extrae los permisos de una modulo y submodulo guardados en redis
     * @param modulo el modulo del que se quiere obtener los permisos
     * @param submodulo el modulo del que se quieren obtener los permisos
     * @return retorna un map con los permisos requeridos
     */
    public Map<String, Object> obtenerPermisosPorModulo(String modulo, String submodulo) {
        Map<String, Object> datosPermisos = new HashMap<>();
        try {

            Map<String, Object> permisosUsuario = sessionService.getPermisosRedis(TenantContext.getCurrentUser());

            Object rawPermisos = permisosUsuario.get(CADENA_PERMISOS);
            if (rawPermisos == null) {
                throw new IllegalArgumentException("No se encontraron permisos para el usuario: " + TenantContext.getCurrentUser());
            }
            ObjectMapper mapper = new ObjectMapper();

            if (rawPermisos instanceof Map) {
                permisosUsuario = (Map<String, Object>) rawPermisos;
            }else if (rawPermisos instanceof String) {
                String json = (String) rawPermisos;
                permisosUsuario = mapper.readValue(json, new TypeReference<>() {});
            } else{
                permisosUsuario = mapper.convertValue(rawPermisos, new TypeReference<>() {});
            }

            if (modulo.equals("configuracion")) {
                permisosUsuario = (Map<String, Object>) permisosUsuario.get("configuracion");
                switch (submodulo) {
                    case CADENA_GRUPOS -> datosPermisos = (Map<String, Object>) permisosUsuario.get(CADENA_GRUPOS);

                    case CADENA_EMPRESAS -> datosPermisos = (Map<String, Object>) permisosUsuario.get(CADENA_EMPRESAS);

                    case CADENA_USUARIOS -> datosPermisos = (Map<String, Object>) permisosUsuario.get(CADENA_USUARIOS);

                    case CADENA_ARCHIVOS_PLURAL ->
                            datosPermisos = (Map<String, Object>) permisosUsuario.get(CADENA_ARCHIVOS_PLURAL);

                    case CADENA_CENTRO_DE_COSTOS ->
                            datosPermisos = (Map<String, Object>) permisosUsuario.get(CADENA_CENTRO_DE_COSTOS);

                    case CADENA_CUENTAS_BANCARIAS ->
                            datosPermisos = (Map<String, Object>) permisosUsuario.get(CADENA_CUENTAS_BANCARIAS);

                    case "bancoEmpresa" -> datosPermisos = (Map<String, Object>) permisosUsuario.get("bancoEmpresa");

                    case CADENA_PARTES_RELACIONADAS ->
                            datosPermisos = (Map<String, Object>) permisosUsuario.get(CADENA_PARTES_RELACIONADAS);

                    case CADENA_SUCURSALES ->
                            datosPermisos = (Map<String, Object>) permisosUsuario.get(CADENA_SUCURSALES);

                    default -> datosPermisos.put(KEY_ESTATUS, CODIGO_EXISTENTE);
                }
            }

            if (modulo.equals(CADENA_ALMACENDIGITAL)) {
                permisosUsuario = (Map<String, Object>) permisosUsuario.get(CADENA_ALMACENDIGITAL);
                switch (submodulo) {
                    case CADENA_IDENTIFICACIONXML ->
                            datosPermisos = (Map<String, Object>) permisosUsuario.get(CADENA_IDENTIFICACIONXML);

                    default -> datosPermisos.put(KEY_ESTATUS, CODIGO_EXISTENTE);
                }
            }


        }catch (Exception e) {
            throw new IllegalArgumentException("Error al obtener los permisos del usario: " + TenantContext.getCurrentUser() + ":  " + e.getMessage());
        }
        return datosPermisos;
    }

    /**
     * Muestra la lista de usuarios con la posibilidad de filtrar por nombre, correo, tipo de usuario y estatus
     * @param nombreCompleto filtro por nombre
     * @param correo filtro por correo
     * @param tipo filtro por tipo de usuario
     * @param estatus filtro por estatus (activo o inactivo)
     * @param pagina la pagina a mostrar
     * @return retorna la lista paginada de usuarios
     */
    public Page<Map<String, Object>> listaGestionDeUsuarios(String nombreCompleto, String correo, String tipo, int estatus, int pagina) {
        Pageable pageable = PageRequest.of(pagina,50);
        return usuarioRepository.listaDeUsuarios(nombreCompleto, correo, tipo, estatus, pageable);
    }

    /**
     * Permite cambiar el estatus de un usuario de activo a inactivo y viceversa
     * @param idUsuario el id del usuario a modificar
     */
    public void cambiarEstatusUsuario (Long idUsuario){
        if(idUsuario == null || idUsuario == 0) return;

        if(usuarioRepository.existsPorIdUsuario(idUsuario) > 0) {
            usuarioRepository.cambiarEstatus(idUsuario);
        }
    }

    /**
     * Consulta los datos de un usuario por su id, mostrando la lista de empresas a las que pertenece y sus permisos
     * @param idUsuario el id del usuario a consultar
     * @return retorna los datos del usuario
     * @throws JsonProcessingException excepción por si falla la conversion de los permisos a Map
     */
    public Map<String, Object> consultarDatosUsuario(Long idUsuario) throws JsonProcessingException {
        Map<String, Object> usuario = new HashMap<>(usuarioRepository.obtenerUsuarioPorId(idUsuario));
        String cadenaEmpresasAsignadas= (String) usuario.get("empresas_asignadas");
        String[] empresasAsignadas = new String[]{};
        if(cadenaEmpresasAsignadas != null){
            empresasAsignadas = cadenaEmpresasAsignadas.split(",");
        }
        List<Integer> listaEmpreasasAsignadas = Arrays.stream(empresasAsignadas).map(Integer::parseInt).toList();
        usuario.put("empresas_asignadas", listaEmpreasasAsignadas);
        ObjectMapper objectMapper = new ObjectMapper();
        usuario.put("permisos",  objectMapper.readValue((String) usuario.get("permisos"), Map.class));

        return usuario;
    }

}