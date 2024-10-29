package mx.com.ficachi.fch_luca_back.master.altadeempresas.permisos;

public class PermisosJson {
    String predeterminado= """     
            {
                "configuracion":{
                    "Empresas":{
                        "crearEmpresa":false,
                        "editarEmpresa":false,
                        "eliminarEmpresa":false
                    },
                    "Usuarios":{
                        "crearUsuarios":false,
                        "editarUsuarios":false,
                        "eliminarUsuarios":false
                    },
                    "grupos":{
                        "crearGrupos":false,
                        "editarGrupos":false,
                        "eliminarGrupos":false
                    }
                }
            }
            """;

    String fabrica = """   
            {
                "configuracion":{
                    "Empresas":{
                        "crearEmpresa":true,
                        "editarEmpresa":true,
                        "eliminarEmpresa":true
                    },
                    "Usuarios":{
                        "crearUsuarios":true,
                        "editarUsuarios":true,
                        "eliminarUsuarios":true
                    },
                    "grupos":{
                        "crearGrupos":true,
                        "editarGrupos":true,
                        "eliminarGrupos":true
                    }
                
                }
            }
            """;

    public String getPredeterminado() {
        return predeterminado;
    }

    public void setPredeterminado(String predeterminado) {
        this.predeterminado = predeterminado;
    }

    public String getFabrica() {
        return fabrica;
    }

    public void setFabrica(String fabrica) {
        this.fabrica = fabrica;
    }
}
