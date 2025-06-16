package mx.com.ficachi.fch_luca_back.master.login.services;


import com.fasterxml.jackson.core.JsonProcessingException;
import jakarta.mail.MessagingException;
import mx.com.ficachi.fch_luca_back.master.login.entities.Usuario;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.Optional;

@Service
public interface UsuarioService {

    List<Usuario> findAll();

    Optional<Usuario> findById(Long id);

    Usuario save(Usuario user);


    void remove(Long id);

    List<Map<String,Object>> buscarUsuariosPorNombre(String nombre);
    List<Map<String,Object>> buscarUsuariosPorCorreo(String correo);
    List<Map<String,Object>> buscarPorNombreOPorCorreo(String nombre, String correo, int numeroPagina, int elementos,
                                                       Long idEmpresa);
    boolean validacionCorreo (String correo);
    List<String> getTiposDeUsuario();
    public Object guardarUsuario(Usuario usuario) throws MessagingException;
    void guardarListaUsuarios(List<Usuario> usuarios);
    Page<Map<String, Object>> obtenerUsuario(String filtro, int pagina);

    public Object  eliminarUsuario(Long idUsuario);

    Map<String,Object> obtenerPermisosByCorreo (String correo) throws JsonProcessingException;

    Map<String, Object> obtenerPermisosPorModulo(String modulo, String submodulo);

    int actualizarDatosUsuario(Map<String, Object> usuario) throws JsonProcessingException;

    Page<Map<String, Object>> listaGestionDeUsuarios(String nombreCompleto, String correo, String tipo, int estatus, int pagina);

    void cambiarEstatusUsuario (Long idUsuario);

    Map<String, Object> consultarDatosUsuario(Long idUsuario) throws JsonProcessingException;

}
