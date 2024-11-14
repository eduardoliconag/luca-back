package mx.com.ficachi.fch_luca_back.master.login.entities;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.persistence.*;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

@Entity
@Table(name="usuario_general")
@JsonIgnoreProperties ( ignoreUnknown = true)// Nombre de tabla "usuarios"
public class Usuario {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_usuario_general")
    @JsonProperty ( "id_usuario_general")
    private Long idUsuario;

    @Column(name = "id_cliente")
    @JsonProperty ( "id_usuario-general")
    private Long idCliente;

    @Column(name = "nombre")
    private String nombre;

    @Column(name = "nombres")
    private String nombres;

    @Column(name = "primer_apellido")
    @JsonProperty ( "primer_apellido")
    private String primerApellido;

    @Column(name = "segundo_apellido")
    @JsonProperty ("segundo_apellido")
    private String segundoApellido;

    @NotBlank
    @Email
    @Column(name = "correo")
    private String correo;

    @NotBlank
    @Column(name = "password")
    private String password;

    @Column(name = "codigo_acceso")
    @JsonProperty ("codigo_acceso")
    private String codigoAcceso;

    @Column(name = "ultima_conexion")
    @JsonProperty ("ultima_conexion")
    private String ultimaConexion;

    @Column(name = "estatus")
    private int estatus = 1;

    @Column(name = "tipo_usuario")
    @JsonProperty ("tipo_usuario")
    private String tipoUsuario;

    @Column(name = "permisos")
    private String permisos;

    public Long getIdUsuario() {
        return idUsuario;
    }

    public void setIdUsuario(Long idUsuario) {
        this.idUsuario = idUsuario;
    }

    public Long getIdCliente() {
        return idCliente;
    }

    public void setIdCliente(Long idCliente) {
        this.idCliente = idCliente;
    }

    public String getNombre() { return nombre; }

    public void setNombre(String nombre) { this.nombre = nombre; }

    public String getNombres() { return nombres; }

    public void setNombres(String nombres) { this.nombres = nombres; }

    public String getPrimerApellido() { return primerApellido; }

    public void setPrimerApellido(String primerApellido) { this.primerApellido = primerApellido; }

    public String getSegundoApellido() { return segundoApellido; }

    public void setSegundoApellido(String segundoApellido) { this.segundoApellido = segundoApellido; }

    public String getCorreo() {
        return correo;
    }

    public void setCorreo(String correo) {
        this.correo = correo;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getCodigoAcceso() {
        return codigoAcceso;
    }

    public void setCodigoAcceso(String codigoAcceso) {
        this.codigoAcceso = codigoAcceso;
    }

    public String getUltimaConexion() { return ultimaConexion; }

    public void setUltimaConexion(String ultimaConexion) { this.ultimaConexion = ultimaConexion; }

    public int getEstatus() { return estatus; }

    public void setEstatus(int estatus) { this.estatus = estatus; }

    public String getTipoUsuario() {
        return tipoUsuario;
    }

    public void setTipoUsuario(String tipoUsuario) {
        this.tipoUsuario = tipoUsuario;
    }

    public String getPermisos() {
        return permisos;
    }

    public void setPermisos(String permisos) {
        this.permisos = permisos;
    }
}
