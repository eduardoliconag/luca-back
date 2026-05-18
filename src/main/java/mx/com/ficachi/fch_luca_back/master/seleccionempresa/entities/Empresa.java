package mx.com.ficachi.fch_luca_back.master.seleccionempresa.entities;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import com.fasterxml.jackson.datatype.jsr310.deser.LocalDateDeserializer;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;

import static mx.com.ficachi.fch_luca_back.master.seleccionempresa.utilities.Constantes.*;

@Setter
@Getter
@Entity
@Table( name = "empresas" )
@JsonIgnoreProperties (ignoreUnknown = true)
@Schema(description = "Entidad empresa")
public class Empresa {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = EMPRESA_ID)
    @JsonProperty ( EMPRESA_ID )
    @Schema(description = EMPRESA_ID)
    private Long idEmpresa;

    @Column(name = CLIENTE_ID)
    @JsonProperty ( CLIENTE_ID )
    @Schema(description = CLIENTE_ID)
    private Long idCliente;

    @Column(name = PERSONA_ID)
    @JsonProperty ( PERSONA_ID )
    @Schema(description = PERSONA_ID)
    private Long idPersona;

    @Column(name = CADENA_URL)
    @Schema(description = CADENA_URL)
    private String url;

    @JsonDeserialize(using = LocalDateDeserializer.class)
    @JsonFormat(pattern = "yyyy-MM-dd")
    @Column(name = EMPRESA_FECHAOPERACION)
    @JsonProperty ( EMPRESA_FECHAOPERACION)
    @Schema(description = EMPRESA_FECHAOPERACION + " yyyy-MM-dd")
    private LocalDate fechaOperacion;

    @JsonDeserialize(using = LocalDateDeserializer.class)
    @JsonFormat(pattern = "yyyy-MM-dd")
    @Column(name = EMPRESA_FECHAUSO)
    @JsonProperty ( EMPRESA_FECHAUSO)
    @Schema(description = EMPRESA_FECHAUSO + " yyyy-MM-dd")
    private LocalDate fechaUso;

    @NotNull
    @Column(name = EMPRESA_PERSONAENCARGADA)
    @JsonProperty ( EMPRESA_PERSONAENCARGADA )
    @Schema(description = EMPRESA_PERSONAENCARGADA)
    private String personaEncargada;

    @NotNull
    @Column(name = CADENA_CORREOELECTRONICO)
    @JsonProperty (CADENA_CORREOELECTRONICO)
    @Schema(description = CADENA_CORREOELECTRONICO)
    private String correoElectronico;

    @Column(name = EMPRESA_EJERCICIOACTIVO)
    @JsonProperty (EMPRESA_EJERCICIOACTIVO)
    @Schema(description = EMPRESA_EJERCICIOACTIVO)
    private  int ejercicioActivo;

    @Column(name = EMPRESA_PERIODOACTIVO)
    @JsonProperty ( EMPRESA_PERIODOACTIVO )
    @Schema(description = EMPRESA_PERIODOACTIVO )
    private int periodoActivo;

    @Column(name = KEY_ESTATUS)
    @JsonProperty ( EMPRESA_ESTATUS )
    @Schema(description = EMPRESA_ESTATUS )
    private int estatus = 1;

    @Column(name = EMPRESA_CLAVEPRIVADA)
    @JsonProperty ( EMPRESA_CLAVEPRIVADA )
    @Schema(description = EMPRESA_CLAVEPRIVADA )
    private String clavePrivada;

    @Column(name = EMPRESA_CERTIFICADODIGITAL)
    @JsonProperty ( EMPRESA_CERTIFICADODIGITAL )
    @Schema(description = EMPRESA_CERTIFICADODIGITAL )
    private String certificadoDigital;

    @Column(name = EMPRESA_ZONAHORARIA)
    @JsonProperty ( EMPRESA_ZONAHORARIA )
    @Schema(description = EMPRESA_ZONAHORARIA )
    private String zonaHoraria;

    public  Empresa(){}

    public Empresa(LocalDate fechaOperacion, LocalDate fechaUso){
        this.fechaOperacion = fechaOperacion;
        this.fechaUso = fechaUso;
    }

}