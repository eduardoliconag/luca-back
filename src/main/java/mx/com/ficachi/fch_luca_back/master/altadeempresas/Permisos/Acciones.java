package mx.com.ficachi.fch_luca_back.master.altadeempresas.Permisos;

import org.json.JSONObject;
import org.springframework.context.annotation.Configuration;

@Configuration
public class Acciones {
    private String crearEmpresa;
    private String editarEmpresa;
    private String eliminarEmpresa;
    private String crearUsuarios;
    private String editarUsuarios;
    private String eliminarUsuarios;
    private String crearGrupos;
    private String editarGrupos;
    private String eliminarGrupos;

    public Acciones() {
        // Inicializar las variables si es necesario
        this.crearEmpresa = "";
        this.editarEmpresa = "";
        this.eliminarEmpresa = "";
        this.crearUsuarios = "";
        this.editarUsuarios = "";
        this.eliminarUsuarios = "";
        this.crearGrupos = "";
        this.editarGrupos = "";
        this.eliminarGrupos = "";
    }

    // Getters y Setters
    public String getCrearEmpresa() {
        return crearEmpresa;
    }

    public void setCrearEmpresa(String crearEmpresa) {
        this.crearEmpresa = crearEmpresa;
    }

    public String getEditarEmpresa() {
        return editarEmpresa;
    }

    public void setEditarEmpresa(String editarEmpresa) {
        this.editarEmpresa = editarEmpresa;
    }

    public String getEliminarEmpresa() {
        return eliminarEmpresa;
    }

    public void setEliminarEmpresa(String eliminarEmpresa) {
        this.eliminarEmpresa = eliminarEmpresa;
    }

    public String getCrearUsuarios() {
        return crearUsuarios;
    }

    public void setCrearUsuarios(String crearUsuarios) {
        this.crearUsuarios = crearUsuarios;
    }

    public String getEditarUsuarios() {
        return editarUsuarios;
    }

    public void setEditarUsuarios(String editarUsuarios) {
        this.editarUsuarios = editarUsuarios;
    }

    public String getEliminarUsuarios() {
        return eliminarUsuarios;
    }

    public void setEliminarUsuarios(String eliminarUsuarios) {
        this.eliminarUsuarios = eliminarUsuarios;
    }

    public String getCrearGrupos() {
        return crearGrupos;
    }

    public void setCrearGrupos(String crearGrupos) {
        this.crearGrupos = crearGrupos;
    }

    public String getEditarGrupos() {
        return editarGrupos;
    }

    public void setEditarGrupos(String editarGrupos) {
        this.editarGrupos = editarGrupos;
    }

    public String getEliminarGrupos() {
        return eliminarGrupos;
    }

    public void setEliminarGrupos(String eliminarGrupos) {
        this.eliminarGrupos = eliminarGrupos;
    }
}
