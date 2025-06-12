package mx.com.ficachi.fch_luca_back.master.altadeempresas.permisos;

import org.springframework.stereotype.Component;

@Component
public class PermisosJson {

    String predeterminado= """     
            {
                  "configuracion": {
                      "grupos": {
                          "crear": false,
                          "editar": false,
                          "eliminar": false
                      },
                      "empresas": {
                          "crear": false,
                          "editar": false,
                          "eliminar": false
                      },
                      "usuarios": {
                          "crear": false,
                          "editar": false,
                          "eliminar": false
                      }
                  }
              }
            
            """;

    String fabrica = """  
            {
                  "configuracion": {
                      "grupos": {
                          "crear": true,
                          "editar": true,
                          "eliminar": true
                      },
                      "empresas": {
                          "crear": true,
                          "editar": true,
                          "eliminar": true
                      },
                      "usuarios": {
                          "crear": true,
                          "editar": true,
                          "eliminar": true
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
