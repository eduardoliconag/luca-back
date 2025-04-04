package mx.com.ficachi.fch_luca_back.master.seleccionempresa.utilities;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import static mx.com.ficachi.fch_luca_back.master.seleccionempresa.utilities.Constantes.*;

/**
 * Objeto para estandarizar las respuestas que darán mis API a las solicitudes entrantes.
 * @param <T> Generics para retornar cualquier tipo de datos.
 */
public class RespuestaAPI<T> {

    private int estatus;
    private String mensaje;
    private T data;

    public RespuestaAPI() {
    }

    /**
     * Constructor basico para una respuesta completamente personalizable.
     * @param estatus Indicador numérico del estado de la solicitud.
     * @param mensaje Indicador textual del estatus.
     * @param data Datos obtenidos del proceso que se solicitó.
     * NOTA: El @Autowired hace que este constructor sea el predeterminado.
     */
    @Autowired
    public RespuestaAPI(int estatus, String mensaje, T data) {
        this.estatus = estatus;
        this.mensaje = (mensaje != null) ? mensaje : "Mensaje no disponible";
        this.data = data;
    }

    /**
     * Constructor para errores.
     * @param mensaje Explicación textual del error durante el procesamiento de la solicitud.
     */
    public RespuestaAPI(String mensaje) {
        this.estatus = CODIGO_ERRORINESPERADO;
        this.mensaje = (mensaje != null) ? mensaje : MENSAJE_ERROR;
        this.data = null;
    }

    /**
     * Constructor para cuando se procesó correctamente la solicitud.
     * @param mensaje Mensaje opcional referente al caso de éxito.
     * @param data Datos obtenidos del proceso que se solicitó.
     */
    public RespuestaAPI(String mensaje, T data) {
        this.estatus = CODIGO_EXITO;
        this.mensaje = (mensaje != null) ? mensaje : MENSAJE_EXITO;
        this.data = data;
    }

    public int getEstatus() {
        return estatus;
    }

    public void setEstatus(int estatus) {
        this.estatus = estatus;
    }

    public String getMensaje() {
        return mensaje;
    }

    public void setMensaje(String mensaje) {
        this.mensaje = mensaje;
    }

    public T getData() {
        return data;
    }

    public void setData(T data) {
        this.data = data;
    }

    @Override
    public String toString() {
        return "RespuestaAPI{" +
                "estatus=" + estatus +
                ", mensaje='" + mensaje + '\'' +
                ", data=" + data +
                '}';
    }
}