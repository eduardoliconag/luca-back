package mx.com.ficachi.fch_luca_back.inquilino.almacendigital.entities.dtos.filter;

import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class FiltroIdentificacionXML {
    private String ejercicio;     // 2024
    private String periodo;       // 01

    private String emisor;
    private String uso;

    private String emision;       // día (dd)
    private String timbrado;      // día (dd)

    private String serieFolio;

    private String tipo;
    private String metodo;
    private String forma;

    private String nombre;

    private Integer estatus = 5;  // default "todos"
    private Integer page = 0;

    /* ==========================
       Helpers de negocio
       ========================== */

    @JsonIgnore
    public boolean tieneFiltroEmision() {
        return emision != null && !emision.isBlank();
    }

    @JsonIgnore
    public boolean tieneFiltroTimbrado() {
        return timbrado != null && !timbrado.isBlank();
    }

    @JsonIgnore
    public boolean estatusEsTodos() {
        return estatus != null && estatus == 5;
    }

}