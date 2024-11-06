package mx.com.ficachi.fch_luca_back.master.altadeempresas.entities;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.persistence.*;

@Entity
@Table(name = "grupos_empresas")
@JsonIgnoreProperties(ignoreUnknown = true)
public class GrupoEmpresa {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_grupo_empresa")
    @JsonProperty("id_grupo_empresa")
    private Long idGrupoEmpresa;

    @Column(name = "id_grupo")
    @JsonProperty("id_grupo")
    private Long idGrupo;

    @Column(name = "id_empresa")
    @JsonProperty("id_empresa_grupo_empresa")
    private Long idEmpresa;

    public Long getIdGrupoEmpresa() {
        return idGrupoEmpresa;
    }

    public void setIdGrupoEmpresa(Long idGrupoEmpresa) {
        this.idGrupoEmpresa = idGrupoEmpresa;
    }

    public Long getIdGrupo() {
        return idGrupo;
    }

    public void setIdGrupo(Long idGrupo) {
        this.idGrupo = idGrupo;
    }

    public Long getIdEmpresa() {
        return idEmpresa;
    }

    public void setIdEmpresa(Long idEmpresa) {
        this.idEmpresa = idEmpresa;
    }
}