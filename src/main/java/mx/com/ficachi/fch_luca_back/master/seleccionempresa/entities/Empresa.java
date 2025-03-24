package mx.com.ficachi.fch_luca_back.master.seleccionempresa.entities;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.datatype.jsr310.deser.LocalDateDeserializer;
import com.fasterxml.jackson.datatype.jsr310.ser.LocalDateSerializer;
import jakarta.persistence.*;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.format.annotation.DateTimeFormat;


import java.time.LocalDate;

@Entity
@Table( name = "empresas" )
@JsonIgnoreProperties (ignoreUnknown = true)
public class Empresa {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_empresa")
    @JsonProperty ( "id_empresa" )
    private Long idEmpresa;

    @Column(name = "id_cliente")
    @JsonProperty ( "id_cliente" )
    private Long idCliente;

    @Column(name = "id_persona")
    @JsonProperty ( "id_persona" )
    private Long idPersona;

    @Column(name = "url")
    private String url;

    @JsonDeserialize(using = LocalDateDeserializer.class)
    @JsonFormat(pattern = "yyyy-MM-dd")
    @Column(name = "fecha_operacion")
    @JsonProperty ( "fecha_operacion")
    private LocalDate fechaOperacion;

    @JsonDeserialize(using = LocalDateDeserializer.class)
    @JsonFormat(pattern = "yyyy-MM-dd")
    @Column(name = "fecha_uso")
    @JsonProperty ( "fecha_uso")
    private LocalDate fechaUso;

    @Column(name = "ejercicio_activo")
    @JsonProperty ("ejercicio_activo")
    private  int ejercicioActivo;

    @Column(name = "periodo_activo")
    @JsonProperty ( "periodo_activo" )
    private int periodoActivo;

    @Column(name = "estatus")
    @JsonProperty ( "estatus_empresa")
    private int estatus = 1;

    @Column(name = "clave_privada")
    @JsonProperty ( "clave_privada")
    private String clavePrivada;

    @Column(name = "certificado_digital")
    @JsonProperty ( "certificado_digital")
    private String certificadoDigital;

    public  Empresa(){}

    public Empresa(LocalDate fechaOperacion, LocalDate fechaUso){
        this.fechaOperacion = fechaOperacion;
        this.fechaUso = fechaUso;
    };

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

    public LocalDate getFechaUso() {
        return fechaUso;
    }

    public void setFechaUso(LocalDate fechaUso) {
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

    public int getConexion() {
        return estatus;
    }

    public void setConexion(int conexion) {
        this.estatus = conexion;
    }

    public int getEstatus() {
        return estatus;
    }

    public void setEstatus(int estatus) {
        this.estatus = estatus;
    }

    public String getCertificadoDigital() {
        return certificadoDigital;
    }

    public void setCertificadoDigital(String certificadoDigital) {
        this.certificadoDigital = certificadoDigital;
    }

    public String getClavePrivada() {
        return clavePrivada;
    }

    public void setClavePrivada(String clavePrivada) {
        this.clavePrivada = clavePrivada;
    }
}