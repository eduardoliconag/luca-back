package mx.com.ficachi.fch_luca_back.inquilino.informacionadicional.entities;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;
import org.springframework.beans.factory.annotation.Autowired;

import static mx.com.ficachi.fch_luca_back.master.seleccionempresa.utilities.Constantes.*;

@Setter
@Getter
@Entity
@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonIgnoreProperties(ignoreUnknown = true)
@Table( name = "archivos")
public class  Archivo {

    @Id
    @GeneratedValue( strategy = GenerationType.IDENTITY )
    @Column ( name = ARCHIVO_ID )
    @JsonProperty(ARCHIVO_ID)
    private Long idArchivo;

    @NotNull
    @Column ( name = CADENA_NOMBRE)
    @JsonProperty (CADENA_NOMBRE)
    private String nombre;

    @NotNull
    @Column ( name = ARCHIVO_RUTA )
    @JsonProperty ( ARCHIVO_RUTA)
    private String ruta;

    @Autowired
    public Archivo() {
    }

    public Archivo(String ruta, String nombre) {
        this.ruta = ruta;
        this.nombre = nombre;
    }
}