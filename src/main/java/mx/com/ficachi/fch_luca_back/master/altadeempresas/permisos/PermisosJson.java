package mx.com.ficachi.fch_luca_back.master.altadeempresas.permisos;

import lombok.Getter;
import lombok.Setter;
import org.springframework.stereotype.Component;

@Getter
@Setter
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
                      },
                      "archivos": {
                          "crear": false,
                          "editar": false,
                          "eliminar": false
                      },
                      "centroDeCostos": {
                          "crear": false,
                          "editar": false,
                          "eliminar": false
                      },
                      "cuentasBancarias": {
                          "crear": false,
                          "editar": false,
                          "eliminar": false
                      },
                      "bancoEmpresa": {
                          "crear": false
                      },
                      "partesRelacionadas": {
                          "crear": false,
                          "editar": false,
                          "eliminar": false
                      },
                      "sucursales": {
                          "crear": false,
                          "editar": false,
                          "eliminar": false
                      }
                  },
                  "almacenDigital": {
                      "identificacionDeXml": {
                           "cancelar": false,
                           "descartar": false,
                           "verificar": false,
                           "asignarCentroCosto": false,
                           "descartarYcancelar": false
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
                      },
                      "archivos": {
                          "crear": true,
                          "eliminar": true
                      },
                      "centroDeCostos": {
                          "crear": true,
                          "editar": true,
                          "eliminar": true
                      },
                      "cuentasBancarias": {
                          "crear": true,
                          "editar": true,
                          "eliminar": true
                      },
                      "bancoEmpresa": {
                          "crear": true
                      },
                      "partesRelacionadas": {
                         "crear": true,
                          "editar": true,
                          "eliminar": true
                      },
                      "sucursales": {
                          "crear": true,
                          "editar": true,
                          "eliminar": true
                      }
                  },
                   "almacenDigital": {
                      "identificacionDeXml": {
                           "cancelar": true,
                           "descartar": true,
                           "verificar": true,
                           "asignarCentroCosto": true,
                           "descartarYcancelar": true
                      }
                   }
              }
            """;

}
