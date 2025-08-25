package mx.com.ficachi.fch_luca_back.master.altadeempresas.service;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import mx.com.ficachi.fch_luca_back.master.altadeempresas.entities.UsuarioEmpresa;
import mx.com.ficachi.fch_luca_back.master.altadeempresas.repositories.UsuarioEmpresaRepository;
import mx.com.ficachi.fch_luca_back.master.login.entities.Usuario;
import mx.com.ficachi.fch_luca_back.master.login.repositories.UsuarioRepository;
import mx.com.ficachi.fch_luca_back.master.multitenant.models.entities.TenantContext;
import mx.com.ficachi.fch_luca_back.master.seleccionempresa.entities.Empresa;
import mx.com.ficachi.fch_luca_back.master.seleccionempresa.repositories.EmpresaRepository;
import org.jetbrains.annotations.NotNull;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.logging.Level;
import java.util.logging.Logger;

import static mx.com.ficachi.fch_luca_back.master.seleccionempresa.utilities.Constantes.*;

@Service
public class UsuarioEmpresaServiceImpl implements UsuarioEmpresaService{

    private final UsuarioEmpresaRepository usuarioEmpresaRepository;
    private final UsuarioRepository usuarioRepository;
    private final EmpresaRepository empresaRepository;
    private Logger logger = Logger.getLogger(UsuarioEmpresaServiceImpl.class.getName());

    public UsuarioEmpresaServiceImpl(UsuarioEmpresaRepository usuarioEmpresaRepository, UsuarioRepository usuarioRepository, EmpresaRepository empresaRepository) {
        this.usuarioEmpresaRepository = usuarioEmpresaRepository;
        this.usuarioRepository = usuarioRepository;
        this.empresaRepository = empresaRepository;
    }

    @Override
    public void insertarUsuarioEmpresa(String correo, String urlEmpresa) {
        Optional<Usuario>usuarioTemp;
        Optional<Empresa>empresaTemp;
        empresaTemp = empresaRepository.findPorIdEmpresa(empresaRepository.obtenerEmpresaPorUrl(urlEmpresa));
        usuarioTemp = usuarioRepository.findPorCorreo(correo);
        if(usuarioTemp.isPresent() && empresaTemp.isPresent()) {
            Empresa empresa = empresaTemp.get();
            Usuario usuario = usuarioTemp.get();
            usuarioEmpresaRepository.insertarUsuarioEmpresa(usuario.getIdUsuario(), empresa.getIdEmpresa());
        }
    }

    @Override
    public void borrarEmpresaUsuario(String correo) {
        Optional<UsuarioEmpresa> usuarioEmpTemp;
        Optional<Usuario> usuarioTemp = usuarioRepository.findPorCorreo(correo);
        if(usuarioTemp.isPresent()) {
            usuarioEmpTemp= usuarioEmpresaRepository.findPorIdUsuarioGeneral(usuarioTemp.get().getIdUsuario());
            if(usuarioEmpTemp.isPresent()) {
                usuarioEmpresaRepository.delete(usuarioEmpTemp.get());
            }
        }
    }

    @Override
    public int guardarArrayUsuarios(String json, Long idEmpresa) {
        try {
            ObjectMapper objectMapper = new ObjectMapper();

            // Convertir el string JSON a un JsonNode
            JsonNode rootNode = objectMapper.readTree(json);

            // Obtener el nodo que representa el arreglo "idUsuarioGeneral"
            JsonNode idUsuarioGeneralNode = rootNode.path(USUARIOGENERAL_ID);

            // Deserializar el arreglo anidado en una lista de listas de strings
            List<String> idsList = objectMapper.convertValue(idUsuarioGeneralNode, new TypeReference<>() {
            });

            if(idsList == null){
                return CODIGO_VACIO;
            }

            // Convertir la lista de listas en una lista de objetos UsuarioEmpresa
            idsList.forEach(idUsuario -> {
                        UsuarioEmpresa usuarioEmpresa = new UsuarioEmpresa();

                        // Convertir el primer elemento a Long antes de asignar
                        Long idUsuarioGeneral = Long.parseLong(idUsuario); // Asignar el primer elemento como Long
                        usuarioEmpresa.setIdUsuarioGeneral(idUsuarioGeneral);
                        usuarioEmpresa.setIdEmpresa(idEmpresa);

                        // Guardar en la base de datos
                        TenantContext.regresarAGeneral();
                        usuarioEmpresaRepository.save(usuarioEmpresa);
                        TenantContext.regresarALastTenant();
                    });

            return CODIGO_EXITO; // Retorno exitoso
        } catch (Exception e) {
            e.printStackTrace(); // Imprimir la excepción para diagnóstico
            return CODIGO_ERRORINESPERADO; // Indicar un error
        }
    }

    @Override
    public void guardarListaUsuariosEmpresa(List<UsuarioEmpresa> usuarioEmpresa) {
        List<Long> ids = new ArrayList<>();
        List<Long> idsExistentes = usuarioEmpresaRepository.obtenerIdsPorEmpresa(usuarioEmpresa.get(0).
                getIdEmpresa());
        usuarioEmpresa.forEach(us -> {
            if (idsExistentes.contains(us.getIdUsuarioGeneral())) {
                ids.add(us.getIdUsuarioGeneral());
            } else {
                TenantContext.regresarAGeneral();
                usuarioEmpresaRepository.save(us);
                TenantContext.regresarALastTenant();
            }
        });
        usuarioEmpresaRepository.cambiarEstatusPorIds(1, usuarioEmpresa.get(0).getIdEmpresa(), ids);
    }

    @Override
    public Optional<UsuarioEmpresa> buscarPorId(Long id) {
        return usuarioEmpresaRepository.findById(id);
    }

    @Override
    public void borrarListaUsuariosEmpresa(List<UsuarioEmpresa> usuariosEmpresa) {
        List<Long> ids = new ArrayList<>();

        usuariosEmpresa.forEach(id -> ids.add(id.getIdUsuarioGeneral()));
        usuarioEmpresaRepository.cambiarEstatusPorIds(0, usuariosEmpresa.get(0).getIdEmpresa(), ids);
    }

    @Override
    public List<UsuarioEmpresa> obtenerListaPorId(List<Long> listaIdUsuario) {
        return usuarioEmpresaRepository.obtenerPorListaDeIds(listaIdUsuario);
    }

    @Override
    public List<UsuarioEmpresa> findByIdUsuarioGeneral(List<Long> idUsuario) {
        return usuarioEmpresaRepository.buscarListaPorIdUsuario(idUsuario);
    }

    public int actualizarAsignacionEmpresas(Long idUsuario, Map<String, Object>empresas) {
        boolean all =(boolean) empresas.get("all");
        List<?> idEmpresasRaw = (List<?>) empresas.get("idEmpresas");
        List<Long> idEmpresas = parsearDatosAsignacion(idEmpresasRaw);
        List<Long> asignacionesEmpresasExistentes = usuarioEmpresaRepository.obtenerEmpresasAsignadasAUsuario(idUsuario);

        if(all) {
            if(!idEmpresas.isEmpty()) {
                List<Long> combinadas = new ArrayList<>(idEmpresas);
                combinadas.addAll(asignacionesEmpresasExistentes);
                idEmpresas = empresaRepository.obtenerEmpresasExcluyendo(combinadas);
            }else{
                idEmpresas = empresaRepository.obtenerEmpresasExcluyendo(asignacionesEmpresasExistentes);
            }
        }else{
            List<Long> finalEmpresas = idEmpresas;
            List<Long> empresasSobrantes = asignacionesEmpresasExistentes.stream()
                    .filter(id -> !finalEmpresas.contains(id))
                    .toList();

            List<Long> empresasNuevas = finalEmpresas.stream()
                    .filter(id -> !asignacionesEmpresasExistentes.contains(id))
                    .toList();
            for(Long id : empresasSobrantes) {
                usuarioEmpresaRepository.cambiarEstatus(idUsuario, id);
            }

            idEmpresas = empresasNuevas;

        }

        return guardarAsignacionEmpresa(idUsuario, idEmpresas);
    }

    public int asignarEmpresas(Map<String, Object>empresas, Long idUsuario) {
        boolean all =(boolean) empresas.get("all");
        List<?> idEmpresasRaw = (List<?>) empresas.get("idEmpresas");

        List<Long> idEmpresas = parsearDatosAsignacion(idEmpresasRaw);

        if(all) {
            if(idEmpresas.isEmpty()) {
                idEmpresas = empresaRepository.getAllIdEmpresas();
            }else{
                idEmpresas = empresaRepository.obtenerEmpresasExcluyendo(idEmpresas);

            }
        }
        if(idEmpresas.isEmpty()) {
            return CODIGO_EXITO;
        }

        return guardarAsignacionEmpresa(idUsuario, idEmpresas);
    }

    private int guardarAsignacionEmpresa(Long idUsuario, List<Long> idEmpresas) {
        try {
            for (Long id : idEmpresas) {
                TenantContext.regresarAGeneral();
                UsuarioEmpresa usuarioEmpresa = new UsuarioEmpresa();
                usuarioEmpresa.setIdEmpresa(id);
                usuarioEmpresa.setIdUsuarioGeneral(idUsuario);
                usuarioEmpresaRepository.save(usuarioEmpresa);
                TenantContext.regresarALastTenant();
            }
            return CODIGO_EXITO;
        }catch (Exception e) {
            logger.log(Level.SEVERE, e.getMessage());
            return CODIGO_ERRORINESPERADO;
        }
    }

    @NotNull
    private static List<Long> parsearDatosAsignacion(List<?> idEmpresasRaw) {
        return idEmpresasRaw.stream()
                .map(obj -> {
                    if (obj instanceof Integer) {
                        return ((Integer) obj).longValue();
                    } else if (obj instanceof Long) {
                        return (Long) obj;
                    } else {
                        throw new IllegalArgumentException("Tipo no soportado en idEmpresas: " + obj.getClass());
                    }
                })
                .toList();
    }

}