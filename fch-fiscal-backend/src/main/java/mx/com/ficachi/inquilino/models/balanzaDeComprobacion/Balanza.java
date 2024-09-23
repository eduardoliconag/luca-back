package mx.com.ficachi.inquilino.models.balanzaDeComprobacion;

import jakarta.persistence.*;
import org.springframework.data.annotation.Immutable;
import org.springframework.http.HttpStatusCode;

import java.util.Date;

@Entity
@Table(name = "balanzas")
@Immutable
public class Balanza{
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_balanza")
    private Integer idBalanza;

    @Column (name = "id_configuracion_empresa")
    private Integer idConfiguracionEmpresa;

    @Column (name = "id_usuario")
    private Integer idUsuario;

    @Column(name = "nombre_balanza")
    private String nombreBalanza;

    @Column(name = "fecha")
    private Date fecha;

    public Integer getIdBalanza() {
        return idBalanza;
    }

    public void setIdBalanza(Integer idBalanza) {
        this.idBalanza = idBalanza;
    }

    public Integer getIdConfiguracionEmpresa() {
        return idConfiguracionEmpresa;
    }

    public void setIdConfiguracionEmpresa(Integer idConfiguracionEmpresa) {
        this.idConfiguracionEmpresa = idConfiguracionEmpresa;
    }

    public Integer getIdUsuario() {
        return idUsuario;
    }

    public void setIdUsuario(Integer idUsuario) {
        this.idUsuario = idUsuario;
    }

    public String getNombreBalanza() {
        return nombreBalanza;
    }

    public void setNombreBalanza(String nombreBalanza) {
        this.nombreBalanza = nombreBalanza;
    }

    public Date getFecha() {
        return fecha;
    }

    public void setFecha(Date fecha) {
        this.fecha = fecha;
    }
}
