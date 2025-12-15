package mx.com.ficachi.fch_luca_back.inquilino.almacendigital.utilities;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import java.util.Collections;
import java.util.Map;
import java.util.function.Supplier;
import java.util.logging.Level;
import java.util.logging.Logger;
import static mx.com.ficachi.fch_luca_back.master.seleccionempresa.utilities.Constantes.*;

@Component
public class PeticionHTTP {

    private static final Logger logger = Logger.getLogger(PeticionHTTP.class.getName());
    /**
     * Metodo molde que permite ejecutar peticiones HTTP controladas por los codigos establecidos en FCH_LUCA
     *
     * Para usarlo se debe de:
     *  En el Controller pedir el metodo en el constructor
     *          private final PeticionHTTP peticionHTTP;
     *          public ClaseController( PeticionHTTP peticionHTTP){
     *              this.peticionHTTP = peticionHTTP;
     *          }
     *  En la peticion a usar:
     *      @GetMapping("/ejemplo")
     *     public ResponseEntity<?> metodoEjemplo(@RequestParam String parametros) {
     *         return peticionHTTP.ejecutarPeticionHttp(
     *             () -> ClaseServiceImpl.metodoAEjecutar(parametros)
     *         );
     *
     *
     * @param servicioALlamar Una expresión lambda que envuelve la llamada al method del servicio a ejecutar.
     * Ejemplo: @code () -> miServicio.metodoAEjecutar(param1, param2);
     *
     * @return Un ResponseEntity que envuelve el Map de respuesta del servicio.
     *          Algo importante es que devuelve el estado, por lo que se debe de desenvolver el KEY_RESULTADO
     *          para obtener el registro, puede verse ObtenerEstadisticas en AlmacenDigital

     * Para que el metodo funcione correctamente, en el Service realizar las capturas necesarias y devolver
     * Map.of para que el switch las realice
     *
     * Vease CambiarEstatusXML en AlmacenDigital para ver uso
     *
     */
    public ResponseEntity<Map<String, Object>> ejecutarPeticionHttp(Supplier<Map<String, Object>> servicioALlamar) {
        try {
            //logger.info("Ejecutando peticion HTTP " + servicioALlamar.get());
            Map<String, Object> respuesta = servicioALlamar.get();
            int estatus = (int) respuesta.get(KEY_ESTATUS);
            switch (estatus){
                case CODIGO_EXITO -> {
                    return ResponseEntity.ok().body(respuesta);
                }
                case CODIGO_MULTIESTADO -> {
                    return ResponseEntity.status(HttpStatus.MULTI_STATUS).body(respuesta);
                }
                case CODIGO_SNPERMISOS -> {
                    return ResponseEntity.status(HttpStatus.FORBIDDEN).body(respuesta);
                }
                case CODIGO_VACIO, CODIGO_SNFORMATO -> {
                    return ResponseEntity.status(HttpStatus.NOT_ACCEPTABLE).body(respuesta);
                }
                case CODIGO_SNCOINCIDENCIAS, CODIGO_SNCOINCIDENCIASREDIS -> {
                    return ResponseEntity.status(HttpStatus.CONFLICT).body(respuesta);
                }
                default -> {
                    logger.log(Level.SEVERE, respuesta.toString());
                    return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(respuesta);
                }
            }
        } catch (Exception e) {
            logger.log(Level.SEVERE, e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(
                    Map.of(
                        KEY_ESTATUS, CODIGO_ERRORINESPERADO,
                        KEY_ERROR, e.getMessage(),
                        KEY_RESULTADO, Collections.emptyList()
                    ));
        }
    }
}
