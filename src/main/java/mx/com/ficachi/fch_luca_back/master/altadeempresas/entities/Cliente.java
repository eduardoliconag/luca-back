package mx.com.ficachi.fch_luca_back.master.altadeempresas.entities;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

import static mx.com.ficachi.fch_luca_back.master.seleccionempresa.utilities.Constantes.*;

@Setter
@Getter
@Entity
@Table (name = "clientes")
@JsonIgnoreProperties (ignoreUnknown = true)
public class Cliente {

    @Id
    @GeneratedValue (strategy = GenerationType.IDENTITY)
    @Column(name = CLIENTE_ID)
    @JsonProperty ( CLIENTE_ID)
    private Long idCliente;

    @NotNull
    @Column(name = CLIENTE_NOMBRE)
    @JsonProperty ( CLIENTE_NOMBRE)
    private String nombreCliente;

    @NotNull
    @Column(name = KEY_ESTATUS)
    @JsonProperty (CLIENTE_ESTATUS)
    private int estatus = 1;
}