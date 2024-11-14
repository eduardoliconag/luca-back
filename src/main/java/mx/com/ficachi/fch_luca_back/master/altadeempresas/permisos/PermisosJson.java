package mx.com.ficachi.fch_luca_back.master.altadeempresas.permisos;

public class PermisosJson {

    String predeterminado= """     
            [
               {
                 "name": "Configuracion",
                 "children": [
                   {
                     "name": "Empresas",
                     "children": [
                       { "name": "Crear Empresa", "permission": false },
                       { "name": "Editar Empresa", "permission": false },
                       { "name": "Eliminar Empresa", "permission": false }
                     ]
                   },
                   {
                     "name": "Usuarios",
                     "children": [
                       { "name": "Crear Usuarios", "permission": false },
                       { "name": "Editar Usuarios", "permission": false },
                       { "name": "Eliminar Usuarios", "permission": false }
                     ]
                   },
                   {
                     "name": "Grupos",
                     "children": [
                       { "name": "Crear Grupos", "permission": false },
                       { "name": "Editar Grupos", "permission": false },
                       { "name": "Eliminar Grupos", "permission": false }
                     ]
                   }
                 ]
               }
             ]
            
            """;

    String fabrica = """  
            
            [
               {
                 "name": "Configuracion",
                 "children": [
                   {
                     "name": "Empresas",
                     "children": [
                       { "name": "Crear Empresa", "permission": true },
                       { "name": "Editar Empresa", "permission": true },
                       { "name": "Eliminar Empresa", "permission": true }
                     ]
                   },
                   {
                     "name": "Usuarios",
                     "children": [
                       { "name": "Crear Usuarios", "permission": true },
                       { "name": "Editar Usuarios", "permission": true },
                       { "name": "Eliminar Usuarios", "permission": true }
                     ]
                   },
                   {
                     "name": "Grupos",
                     "children": [
                       { "name": "Crear Grupos", "permission": true },
                       { "name": "Editar Grupos", "permission": true },
                       { "name": "Eliminar Grupos", "permission": true }
                     ]
                   }
                 ]
               }
             ]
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
