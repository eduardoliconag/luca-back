package mx.com.ficachi.fch_luca_back.master.altadeempresas.entities;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

import static mx.com.ficachi.fch_luca_back.master.seleccionempresa.utilities.Constantes.*;

@Setter
@Getter
@Entity
@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonIgnoreProperties(ignoreUnknown = true)
@Table( name = "modificaciones_bd")
public class ModificacionesBD {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = MODIFICACIONBD_ID)
    @JsonProperty(MODIFICACIONBD_ID)
    private Long idModificacionBD;

    @NotNull
    @Column(name = USUARIOGENERAL_ID)
    @JsonProperty(USUARIOGENERAL_ID)
    private Long idUsuarioGeneral;

    @NotNull
    @Column(name = MODIFICACIONBD_FECHAMODIFICACION)
    @JsonProperty (MODIFICACIONBD_FECHAMODIFICACION)
    private LocalDateTime fechaModificacion;

    @NotNull
    @Column(name = MODIFICACIONBD_DIRECCIONIP)
    @JsonProperty(MODIFICACIONBD_DIRECCIONIP)
    private String direccionIp;

}