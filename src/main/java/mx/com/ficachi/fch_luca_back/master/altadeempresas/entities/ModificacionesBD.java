package mx.com.ficachi.fch_luca_back.master.altadeempresas.entities;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Entity
@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonIgnoreProperties(ignoreUnknown = true)
@Table( name = "modificaciones_bd")
public class ModificacionesBD {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_modificacion_bd")
    @JsonProperty("id_modificacion_bd")
    private Long idModificacionBD;

    @NotNull
    @Column(name = "id_usuario_general")
    @JsonProperty("id_usuario_general")
    private Long idUsuarioGeneral;

    @NotNull
    @Column(name = "fecha_modificacion")
    @JsonProperty ( "fecha_modificacion")
    private LocalDateTime fechaModificacion;

    @NotNull
    @Column(name = "direccion_ip")
    @JsonProperty("direccion_ip")
    private String direccionIp;

    public Long getIdUsuarioGeneral() {
        return idUsuarioGeneral;
    }

    public void setIdUsuarioGeneral(Long idUsuarioGeneral) {
        this.idUsuarioGeneral = idUsuarioGeneral;
    }

    public Long getIdModificacionBD() {
        return idModificacionBD;
    }

    public void setIdModificacionBD(Long idModificacionBD) {
        this.idModificacionBD = idModificacionBD;
    }

    public LocalDateTime getFechaModificacion() {
        return fechaModificacion;
    }

    public void setFechaModificacion(LocalDateTime fechaModificacion) {
        this.fechaModificacion = fechaModificacion;
    }

    public String getDireccionIp() {
        return direccionIp;
    }

    public void setDireccionIp(String direccionIp) {
        this.direccionIp = direccionIp;
    }
}