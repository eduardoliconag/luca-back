package mx.com.ficachi.fch_luca_back.master.altadeempresas.entities;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.persistence.*;
import jakarta.validation.GroupSequence;
import jakarta.validation.constraints.NotNull;

@Entity
@Table (name = "clientes")
@JsonIgnoreProperties (ignoreUnknown = true)
public class Cliente {

    @Id
    @GeneratedValue (strategy = GenerationType.IDENTITY)
    @Column(name = "id_cliente")
    @JsonProperty ( "id_cliente")
    private Long idCliente;

    @NotNull
    @Column(name = "nombre_cliente")
    @JsonProperty ( "nombre_cliente")
    private String nombreCliente;

    @NotNull
    @Column(name = "persona_encargada")
    @JsonProperty ( "persona_encargada")
    private String personaEncargada;

    @NotNull
    @Column(name = "correo_electronico")
    @JsonProperty ( "correo_electronico")
    private String correoElectronico;

    @NotNull
    @Column(name = "estatus")
    @JsonProperty ("estatus_cliente")
    private int estatus = 1;

    public Long getIdCliente() {
        return idCliente;
    }

    public void setIdCliente(Long idCliente) {
        this.idCliente = idCliente;
    }

    public String getNombreCliente() {
        return nombreCliente;
    }

    public void setNombreCliente(String nombreCliente) {
        this.nombreCliente = nombreCliente;
    }

    public String getCorreoElectronico() {
        return correoElectronico;
    }

    public void setCorreoElectronico(String correoElectronico) {
        this.correoElectronico = correoElectronico;
    }

    public String getPersonaEncargada() {
        return personaEncargada;
    }

    public void setPersonaEncargada(String personaEncargada) {
        this.personaEncargada = personaEncargada;
    }

    public int getEstatus() {
        return estatus;
    }

    public void setEstatus(int estatus) {
        this.estatus = estatus;
    }
}
