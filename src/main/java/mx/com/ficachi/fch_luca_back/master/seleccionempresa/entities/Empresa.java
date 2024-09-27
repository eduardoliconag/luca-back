package mx.com.ficachi.fch_luca_back.master.seleccionempresa.entities;

import jakarta.persistence.*;


import java.time.LocalDate;
import java.util.Date;

@Entity
@Table( name = "empresas" )
public class Empresa {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_empresa")
    private Long idEmpresa;

    @Column(name = "id_cliente")
    private Long idCliente;

    @Column(name = "id_persona")
    private Long idPersona;

    @Column(name = "url")
    private String url;

    @Column(name = "fecha_operacion")
    private LocalDate fechaOperacion;

    @Column(name = "fecha_uso")
    private String fechaUso;

    @Column(name = "ejercicio_activo")
    private  int ejercicioActivo;

    @Column(name = "periodo_activo")
    private int periodoActivo;

    @Column(name = "estatus")
    private String conexion;

    public Long getIdEmpresa() {
        return idEmpresa;
    }

    public void setIdEmpresa(Long idEmpresa) {
        this.idEmpresa = idEmpresa;
    }

    public Long getIdCliente() {
        return idCliente;
    }

    public void setIdCliente(Long idCliente) {
        this.idCliente = idCliente;
    }

    public Long getIdPersona() {
        return idPersona;
    }

    public void setIdPersona(Long idPersona) {
        this.idPersona = idPersona;
    }

    public String getUrl() {
        return url;
    }

    public void setUrl(String url) {
        this.url = url;
    }

    public LocalDate getFechaOperacion() {
        return fechaOperacion;
    }

    public void setFechaOperacion(LocalDate fechaOperacion) {
        this.fechaOperacion = fechaOperacion;
    }

    public String getFechaUso() {
        return fechaUso;
    }

    public void setFechaUso(String fechaUso) {
        this.fechaUso = fechaUso;
    }

    public int getEjercicioActivo() {
        return ejercicioActivo;
    }

    public void setEjercicioActivo(int ejercicioActivo) {
        this.ejercicioActivo = ejercicioActivo;
    }

    public int getPeriodoActivo() {
        return periodoActivo;
    }

    public void setPeriodoActivo(int periodoActivo) {
        this.periodoActivo = periodoActivo;
    }

    public String getConexion() {
        return conexion;
    }

    public void setConexion(String conexion) {
        this.conexion = conexion;
    }
}