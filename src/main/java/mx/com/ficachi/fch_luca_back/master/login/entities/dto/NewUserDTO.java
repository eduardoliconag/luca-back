package mx.com.ficachi.fch_luca_back.master.login.entities.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Getter;
import lombok.Setter;
import mx.com.ficachi.fch_luca_back.commons.security.dto.PermisosDTO;

import java.util.List;

@Getter
@Setter
public class NewUserDTO {
    @JsonProperty("id_cliente")
    private Long idCliente;
    private UsuarioDTO usuario;

    @Getter
    @Setter
    public static class UsuarioDTO{

        @JsonProperty("id_usuario_general")
        private Long idUsuarioGeneral;
        private String correo;
        private String nombre;
        private String nombres;
        @JsonProperty("primer_apellido")
        private String primerApellido;
        @JsonProperty("segundo_apellido")
        private String segundoApellido;
        @JsonProperty("tipo_usuario")
        private String tipoUsuario;
        private PermisosDTO permisos;
        private EmpresasDTO empresas;

    }

    @Getter
    @Setter
    public static class EmpresasDTO{
        private Boolean all;
        private List<Long> idEmpresas;
    }

}
