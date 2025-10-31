package mx.com.ficachi.fch_luca_back.inquilino.almacendigital.utilities;

import mx.com.ficachi.fch_luca_back.inquilino.almacendigital.controller.AdministradorDeAlmacenDigital;
import org.jetbrains.annotations.NotNull;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.web.bind.annotation.PostMapping;

import java.math.BigDecimal;
import java.text.DecimalFormat;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.logging.Level;
import java.util.logging.Logger;

import static mx.com.ficachi.fch_luca_back.master.seleccionempresa.utilities.Constantes.*;
import static mx.com.ficachi.fch_luca_back.master.seleccionempresa.utilities.Constantes.CODIGO_ERRORINESPERADO;
import static mx.com.ficachi.fch_luca_back.master.seleccionempresa.utilities.Constantes.CODIGO_EXITO;
import static mx.com.ficachi.fch_luca_back.master.seleccionempresa.utilities.Constantes.CODIGO_SNCOINCIDENCIAS;
import static mx.com.ficachi.fch_luca_back.master.seleccionempresa.utilities.Constantes.CODIGO_SNCOINCIDENCIASREDIS;
import static mx.com.ficachi.fch_luca_back.master.seleccionempresa.utilities.Constantes.CODIGO_SNFORMATO;
import static mx.com.ficachi.fch_luca_back.master.seleccionempresa.utilities.Constantes.CODIGO_SNPERMISOS;
import static mx.com.ficachi.fch_luca_back.master.seleccionempresa.utilities.Constantes.CODIGO_VACIO;
import static mx.com.ficachi.fch_luca_back.master.seleccionempresa.utilities.Constantes.KEY_ERROR;
import static mx.com.ficachi.fch_luca_back.master.seleccionempresa.utilities.Constantes.KEY_ESTATUS;
import static mx.com.ficachi.fch_luca_back.master.seleccionempresa.utilities.Constantes.KEY_MENSAJE;
import static mx.com.ficachi.fch_luca_back.master.seleccionempresa.utilities.Constantes.KEY_RESULTADO;
import static mx.com.ficachi.fch_luca_back.master.seleccionempresa.utilities.Constantes.MENSAJE_ERROR_PERMISOS;

@Component
public class Utilities {

    public static String convertirFecha(String fecha) {
        Map<String, String> meses = new HashMap<>();
        meses.put("01", "ene");
        meses.put("02", "feb");
        meses.put("03", "mar");
        meses.put("04", "abr");
        meses.put("05", "may");
        meses.put("06", "jun");
        meses.put("07", "jul");
        meses.put("08", "ago");
        meses.put("09", "sep");
        meses.put("10", "oct");
        meses.put("11", "nov");
        meses.put("12", "dic");
        return fechaDDMMYYYY(fecha, meses);
    }

    @NotNull
    private static String fechaDDMMYYYY(String fecha, Map<String, String> meses) {
        String[] soloFecha = fecha.split(" ");
        String fechaSinHora = soloFecha[0];
        String[] partes = fechaSinHora.split("-");
        if (partes.length != 3) throw new IllegalArgumentException("Fecha inválida");

        String dia = partes[2];
        String mes = "";
        if(meses != null) {
            mes = meses.get(partes[1]);
        }else{
            mes = partes[1];
        }
        String anio = partes[0];

        if (mes == null) throw new IllegalArgumentException("Mes inválido");
        return dia + "-" + mes + "-" + anio;
    }

    public static final DecimalFormat formatoPesos = new DecimalFormat("#,##0.00");

    // Para conversiones de cm a puntos (1 pulgada = 2.54 cm = 72 puntos)
    public static float convertCmToPoints(float cm) {
        return cm * 72 / 2.54f;
    }

    public static float convertPointsToFloat(float points) {
        return points; // Los puntos ya son float
    }

    public static String porcesarFechasCFDI(String fecha) {

        if(fecha.contains("T")) {
            fecha = fecha.replace("T", " ");
        }

        String[] partes = fecha.split(" ");
        String fechaSinHora = partes[0];
        fechaSinHora = convertirFecha(fechaSinHora);

        String hora = partes[1];
        String[] partesHora = hora.split(":");
        String horaConSegundos = partesHora[0] + ":" + partesHora[1] + ":" + partesHora[2];
        return fechaSinHora + " " + horaConSegundos;

    }

    //metodo para convertir un null a un string vacio
    public static String valorOEmpty(String valor) {
        return valor != null ? valor : "";
    }

    //metodo para convertir un BigDecimal null a un valor 0
    public static BigDecimal valorOBigDecimalZero(BigDecimal valor) {
        return valor != null ? valor : BigDecimal.ZERO;
    }
}
