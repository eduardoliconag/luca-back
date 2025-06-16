package mx.com.ficachi.fch_luca_back.master.altadeempresas.service;

import mx.com.ficachi.fch_luca_back.master.altadeempresas.entities.UsuarioEmpresa;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.Optional;

@Service
public interface UsuarioEmpresaService  {
    void insertarUsuarioEmpresa (String correo, String urlEmpresa);
    void borrarEmpresaUsuario (String correo );
    int guardarArrayUsuarios (String objetos, Long idEmpresa);
    void guardarListaUsuariosEmpresa (List<UsuarioEmpresa> usuarioEmpresa);
    Optional<UsuarioEmpresa> buscarPorId(Long id);
    void borrarListaUsuariosEmpresa (List<UsuarioEmpresa> usuariosEmpresa);
    List<UsuarioEmpresa> obtenerListaPorId(List<Long> listaIdUsuario);
    List<UsuarioEmpresa> findByIdUsuarioGeneral(List<Long> idUsuario);
    int asignarEmpresas(Map<String, Object> empresas, Long idUsuario);
    int actualizarAsignacionEmpresas(Long idUsuario, Map<String, Object>empresas);
}
