package mx.com.ficachi.master.login.models.entities;

import org.hibernate.annotations.Immutable;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "vista_usuarios")
@Immutable
public class VistaUsuarios {

    @Id
    @Column(name = "id_usuario")
    private Integer idUsuario;

    @Column(name= "id_cliente")
    private Integer idCliente;

    @Column
    private String correo;

    @Column(name= "codigo_acceso")
    private Integer codigoAcceso;

    @Column(name= "ruta_imagen")
    private String rutaImagen;

    @Column(name= "nombre_usuario")
    private String nombreUsuario;

    public Integer getIdUsuario() {
        return idUsuario;
    }

    public void setIdUsuario(Integer idUsuario) {
        this.idUsuario = idUsuario;
    }

    public Integer getIdCliente() {
        return idCliente;
    }

    public void setIdCliente(Integer idCliente) {
        this.idCliente = idCliente;
    }

    public String getCorreo() {
        return correo;
    }

    public void setCorreo(String correo) {
        this.correo = correo;
    }

    public Integer getCodigoAcceso() {
        return codigoAcceso;
    }

    public void setCodigoAcceso(Integer codigoAcceso) {
        this.codigoAcceso = codigoAcceso;
    }

    public String getRutaImagen() {
        return rutaImagen;
    }

    public void setRutaImagen(String rutaImagen) {
        this.rutaImagen = rutaImagen;
    }

    public String getNombreUsuario() {
        return nombreUsuario;
    }

    public void setNombreUsuario(String nombreUsuario) {
        this.nombreUsuario = nombreUsuario;
    }
    
}
