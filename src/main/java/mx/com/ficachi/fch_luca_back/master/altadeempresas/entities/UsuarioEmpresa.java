package mx.com.ficachi.fch_luca_back.master.altadeempresas.entities;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;

@Entity
@Table(name = "usuarios_empresas")
@JsonIgnoreProperties (ignoreUnknown = true)
public class UsuarioEmpresa {

    @Id
    @GeneratedValue (strategy = GenerationType.IDENTITY)
    @Column ( name = "id_usuario_empresa" )
    @JsonProperty ( "id_usuario_empresa")
    private Long idUsuarioEmpresa;

    @NotNull
    @Column ( name = "id_usuario_general" )
    @JsonProperty ( "id_usuario_general")
    private Long idUsuarioGeneral;

    @NotNull
    @Column ( name = "id_empresa" )
    @JsonProperty ( "id_empresa")
    private Long idEmpresa;

    @Column ( name = "estatus" )
    private int estatus = 1;

    public UsuarioEmpresa() {
    }

    public Long getIdUsuarioEmpresa() {
        return idUsuarioEmpresa;
    }

    public void setIdUsuarioEmpresa(Long idUsuarioEmpresa) {
        this.idUsuarioEmpresa = idUsuarioEmpresa;
    }

    public @NotNull Long getIdUsuarioGeneral() {
        return idUsuarioGeneral;
    }

    public void setIdUsuarioGeneral(@NotNull Long idUsuarioGeneral) {
        this.idUsuarioGeneral = idUsuarioGeneral;
    }

    public @NotNull Long getIdEmpresa() {
        return idEmpresa;
    }

    public void setIdEmpresa(@NotNull Long idEmpresa) {
        this.idEmpresa = idEmpresa;
    }

    public int getEstatus() {
        return estatus;
    }

    public void setEstatus(int estatus) {
        this.estatus = estatus;
    }
}
