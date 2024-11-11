package mx.com.ficachi.fch_luca_back.master.altadeempresas.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import mx.com.ficachi.fch_luca_back.master.altadeempresas.entities.UsuarioEmpresa;
import mx.com.ficachi.fch_luca_back.master.login.entities.Usuario;
import mx.com.ficachi.fch_luca_back.master.seleccionempresa.entities.Empresa;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public interface UsuarioEmpresaService  {
    void insertarUsuarioEmpresa (String correo, String urlEmpresa);
    void borrarEmpresaUsuario (String correo );
    int guardarArrayUsuarios (String objetos, Long idEmpresa);
    void guardarListaUsuariosEmpresa (List<UsuarioEmpresa> usuarioEmpresa);
    Optional<UsuarioEmpresa> buscarPorId(Long id);
    void borrarListaUsuariosEmpresa (List<UsuarioEmpresa> usuariosEmpresa);
    List<UsuarioEmpresa> obtenerListaPorId(List<Long> listaIsUsuario);

}
