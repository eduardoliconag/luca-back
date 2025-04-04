package mx.com.ficachi.fch_luca_back.inquilino.informacionadicional.entities;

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
@Table( name = "sucursales")
public class Sucursal {

    @Id
    @GeneratedValue( strategy = GenerationType.IDENTITY )
    @Column ( name = SUCURSAL_ID )
    @JsonProperty(SUCURSAL_ID)
    private Long idSucursal;

    @NotNull
    @Column ( name = SUCURSAL_NOMBRE )
    @JsonProperty ( SUCURSAL_NOMBRE)
    private String nombreSucursal;

    @NotNull
    @Column ( name = CODIGOPOSTAL_CODIGO)
    @JsonProperty (CODIGOPOSTAL_CODIGO)
    private Long codigoPostal;

}