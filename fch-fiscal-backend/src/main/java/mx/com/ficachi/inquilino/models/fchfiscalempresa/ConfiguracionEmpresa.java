package mx.com.ficachi.inquilino.models.fchfiscalempresa;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import org.hibernate.annotations.Immutable;

import java.util.Date;

@Entity
@Table(name= "configuracion_empresa")
@Immutable
public class ConfiguracionEmpresa {
    @Id
    @Column(name= "id_configuracion_empresa")
    private Integer idConfiguracionEmpresa;

    @Column(name= "id_usuario")
    private Integer idUsuario;

    @Column(name= "fecha_configuracion")
    private Date fechaConfiguracion;

    @Column(name= "delimitador")
    private String delimitador;

    @Column(name= "estructura")
    private String estructura;

    public int getIdConfiguracionEmpresa() {
        return idConfiguracionEmpresa;
    }

    public void setIdConfiguracionEmpresa(int idConfiguracionEmpresa) {
        this.idConfiguracionEmpresa = idConfiguracionEmpresa;
    }

    public int getIdUsuario() {
        return idUsuario;
    }

    public void setIdUsuario(int idUsuario) {
        this.idUsuario = idUsuario;
    }

    public Date getFechaConfiguracion() {
        return fechaConfiguracion;
    }

    public void setFechaConfiguracion(Date fechaConfiguracion) {
        this.fechaConfiguracion = fechaConfiguracion;
    }

    public String getDelimitador() {
        return delimitador;
    }

    public void setDelimitador(String delimitador) {
        this.delimitador = delimitador;
    }

    public String getEstructura() {
        return estructura;
    }

    public void setEstructura(String estructura) {
        this.estructura = estructura;
    }
}
