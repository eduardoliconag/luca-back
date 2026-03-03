package mx.com.ficachi.fch_luca_back.master.login.entities;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.persistence.*;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;

import static mx.com.ficachi.fch_luca_back.master.seleccionempresa.utilities.Constantes.*;

@Setter
@Getter
@Entity
@Table(name="usuario_general")
@JsonIgnoreProperties ( ignoreUnknown = true)// Nombre de tabla "usuarios"
public class Usuario {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = USUARIOGENERAL_ID)
    @JsonProperty ( USUARIOGENERAL_ID)
    private Long idUsuario;

    @Column(name = CLIENTE_ID)
    @JsonProperty ( CLIENTE_ID) // (Borrar) Antes tenía "id_usuario-general", si hay algún conflicto empezar rastreando eso.

    private Long idCliente;

    @Column(name = CADENA_NOMBRE)
    private String nombre;

    @Column(name = CADENA_NOMBRES)
    private String nombres;

    @Column(name = CADENA_PRIMERAPELLIDO)
    @JsonProperty (CADENA_PRIMERAPELLIDO)
    private String primerApellido;

    @Column(name = CADENA_SEGUNDOAPELLIDO)
    @JsonProperty (CADENA_SEGUNDOAPELLIDO)
    private String segundoApellido;

    @NotBlank
    @Email
    @Column(name = CADENA_CORREO)
    private String correo;

    @NotBlank
    @Column(name = USUARIOGENERAL_PASSWORD)
    private String password;

    @Column(name = USUARIOGENERAL_CODIGOACCESO)
    @JsonProperty (USUARIOGENERAL_CODIGOACCESO)
    private String codigoAcceso;

    @Column(name = USUARIOGENERAL_ULTIMACONEXION)
    @JsonProperty (USUARIOGENERAL_ULTIMACONEXION)
    private String ultimaConexion;

    @Column(name = KEY_ESTATUS)
    private int estatus = 1;

    @Column(name = USUARIOGENERAL_TIPOUSUARIO)
    @JsonProperty (USUARIOGENERAL_TIPOUSUARIO)
    private String tipoUsuario;

    @Column(name = USUARIOGENERAL_PERMISOS)
    private String permisos;

}
