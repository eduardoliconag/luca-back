package mx.com.ficachi.fch_luca_back.master.altadeempresas.service;

import mx.com.ficachi.fch_luca_back.master.altadeempresas.entities.UsuarioEmpresa;
import mx.com.ficachi.fch_luca_back.master.login.entities.dto.NewUserDTO;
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
    int asignarEmpresas(NewUserDTO.EmpresasDTO empresas, Long idUsuario);
    int actualizarAsignacionEmpresas(Long idUsuario, NewUserDTO.EmpresasDTO empresas);
}
