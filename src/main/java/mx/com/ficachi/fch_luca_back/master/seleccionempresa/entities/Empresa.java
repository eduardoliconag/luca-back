package mx.com.ficachi.fch_luca_back.master.seleccionempresa.entities;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import com.fasterxml.jackson.datatype.jsr310.deser.LocalDateDeserializer;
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
public class Empresa {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = EMPRESA_ID)
    @JsonProperty ( EMPRESA_ID )
    private Long idEmpresa;

    @Column(name = CLIENTE_ID)
    @JsonProperty ( CLIENTE_ID )
    private Long idCliente;

    @Column(name = PERSONA_ID)
    @JsonProperty ( PERSONA_ID )
    private Long idPersona;

    @Column(name = CADENA_URL)
    private String url;

    @JsonDeserialize(using = LocalDateDeserializer.class)
    @JsonFormat(pattern = "yyyy-MM-dd")
    @Column(name = EMPRESA_FECHAOPERACION)
    @JsonProperty ( EMPRESA_FECHAOPERACION)
    private LocalDate fechaOperacion;

    @JsonDeserialize(using = LocalDateDeserializer.class)
    @JsonFormat(pattern = "yyyy-MM-dd")
    @Column(name = EMPRESA_FECHAUSO)
    @JsonProperty ( EMPRESA_FECHAUSO)
    private LocalDate fechaUso;

    @NotNull
    @Column(name = EMPRESA_PERSONAENCARGADA)
    @JsonProperty ( EMPRESA_PERSONAENCARGADA )
    private String personaEncargada;

    @NotNull
    @Column(name = CADENA_CORREOELECTRONICO)
    @JsonProperty (CADENA_CORREOELECTRONICO)
    private String correoElectronico;

    @Column(name = EMPRESA_EJERCICIOACTIVO)
    @JsonProperty (EMPRESA_EJERCICIOACTIVO)
    private  int ejercicioActivo;

    @Column(name = EMPRESA_PERIODOACTIVO)
    @JsonProperty ( EMPRESA_PERIODOACTIVO )
    private int periodoActivo;

    @Column(name = KEY_ESTATUS)
    @JsonProperty ( EMPRESA_ESTATUS )
    private int estatus = 1;

    @Column(name = EMPRESA_CLAVEPRIVADA)
    @JsonProperty ( EMPRESA_CLAVEPRIVADA )
    private String clavePrivada;

    @Column(name = EMPRESA_CERTIFICADODIGITAL)
    @JsonProperty ( EMPRESA_CERTIFICADODIGITAL )
    private String certificadoDigital;

    @Column(name = EMPRESA_ZONAHORARIA)
    @JsonProperty ( EMPRESA_ZONAHORARIA )
    private String zonaHoraria;

    public  Empresa(){}

    public Empresa(LocalDate fechaOperacion, LocalDate fechaUso){
        this.fechaOperacion = fechaOperacion;
        this.fechaUso = fechaUso;
    }

}