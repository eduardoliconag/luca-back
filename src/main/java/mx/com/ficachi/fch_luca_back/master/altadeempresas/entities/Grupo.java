package mx.com.ficachi.fch_luca_back.master.altadeempresas.entities;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;

@Entity
@Table (name = "grupos")
public class Grupo {

    @Id
    @GeneratedValue (strategy = GenerationType.IDENTITY)
    @Column( name = "id_grupo" )
    @JsonProperty ("id_grupo")
    private Long idGrupo;

    @NotNull
    @Column( name = "nombre_grupo" )
    @JsonProperty ("nombre_grupo")
    private String nombreGrupo;

    @NotNull
    @Column( name = "estatus" )
    private  int estatus = 1;

    public Grupo(){}

    public Grupo(Long idGrupo, String nombreGrupo, int estatus) {
        this.idGrupo = idGrupo;
        this.nombreGrupo = nombreGrupo;
        this.estatus = estatus;
    }

    public Long getIdGrupo() {
        return idGrupo;
    }

    public void setIdGrupo(Long idGrupo) {
        this.idGrupo = idGrupo;
    }

    public @NotNull String getNombreGrupo() {
        return nombreGrupo;
    }

    public void setNombreGrupo(@NotNull String nombreGrupo) {
        this.nombreGrupo = nombreGrupo;
    }

    @NotNull
    public int getEstatus() {
        return estatus;
    }

    public void setEstatus(@NotNull int estatus) {
        this.estatus = estatus;
    }
}
