package mx.com.ficachi.fch_luca_back.master.altadeempresas.entities;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

import static mx.com.ficachi.fch_luca_back.master.seleccionempresa.utilities.Constantes.*;

@Setter
@Getter
@Entity
@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonIgnoreProperties(ignoreUnknown = true)
@Table( name = "domicilios" )
public class Domicilio {

    @Id
    @GeneratedValue( strategy = GenerationType.IDENTITY )
    @Column ( name = DOMICILIO_ID )
    @JsonProperty(DOMICILIO_ID)
    private Long idDomicilio;

    @NotNull
    @Column ( name = EMPRESA_ID )
    @JsonProperty ( EMPRESA_ID)
    private Long idEmpresa;

    @NotNull
    @Column ( name = DOMICILIO_CALLE )
    @JsonProperty ( DOMICILIO_CALLE)
    private String calle;

    @NotNull
    @Column ( name = DOMICILIO_NOEXTERIOR )
    @JsonProperty ( DOMICILIO_NOEXTERIOR)
    private String noExterior;

    @Column ( name = DOMICILIO_NOINTERIOR )
    @JsonProperty ( DOMICILIO_NOINTERIOR)
    private String noInterior;

    @Column ( name = DOMICILIO_ENTREENTRE )
    @JsonProperty ( DOMICILIO_ENTREENTRE)
    private String entreEntre;

    @NotNull
    @Column ( name = DOMICILIO_COLONIAFRACCIONAMIENTO )
    @JsonProperty ( DOMICILIO_COLONIAFRACCIONAMIENTO)
    private String coloniaFraccionamiento;

    @NotNull
    @Column ( name = DOMICILIO_CP )
    @JsonProperty ( DOMICILIO_CP)
    private String cp;

    @NotNull
    @Column ( name = DOMICILIO_CIUDADPOBLACIONCOMUNIDAD )
    @JsonProperty ( DOMICILIO_CIUDADPOBLACIONCOMUNIDAD)
    private String ciudadPoblacionComunidad;

    @NotNull
    @Column ( name = DOMICILIO_MUNICIPIODELEGACION )
    @JsonProperty ( DOMICILIO_MUNICIPIODELEGACION)
    private String municipioDelegacion;

    @NotNull
    @Column ( name = DOMICILIO_ESTADO)
    @JsonProperty (DOMICILIO_ESTADO)
    private String estado;

    @NotNull
    @Column ( name = DOMICILIO_PAIS )
    @JsonProperty ( DOMICILIO_PAIS)
    private String pais;

    @Column ( name = DOMICILIO_REFERENCIA )
    @JsonProperty ( DOMICILIO_REFERENCIA)
    private String referencia;

    public Domicilio(){}

    public Domicilio(String pais, String cp, String estado, String municipioDelegacion, String ciudadPoblacionComunidad,
                     String coloniaFraccionamiento, String calle, String noExterior, String noInterior,
                     String entreEntre, String referencia){
        this.pais = pais;
        this.cp = cp;
        this.estado = estado;
        this.municipioDelegacion = municipioDelegacion;
        this.ciudadPoblacionComunidad = ciudadPoblacionComunidad;
        this.coloniaFraccionamiento = coloniaFraccionamiento;
        this.calle = calle;
        this.noExterior = noExterior;
        this.noInterior = noInterior.isBlank() ? null : noInterior;
        this.entreEntre = entreEntre.isBlank() ? null : entreEntre;
        this.referencia = referencia.isBlank() ? null : referencia;
    }
}