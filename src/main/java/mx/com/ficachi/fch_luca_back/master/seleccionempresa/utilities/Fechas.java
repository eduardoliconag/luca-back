package mx.com.ficachi.fch_luca_back.master.seleccionempresa.utilities;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import static mx.com.ficachi.fch_luca_back.master.seleccionempresa.utilities.Constantes.*;

public class Fechas {

    private Fechas() {
        throw new IllegalStateException(CADENA_CLASEDEUTILERIA);
    }

    // Retorna una lista de meses a partir del número del mes que se ingrese
    public static List<String> obtenerMesString(int valorMes) {
        // Verifica que el valor del mes sea válido
        if (valorMes < 1 || valorMes > 12) {
            throw new IllegalArgumentException(MENSAJE_ERROR_IDFECHA);
        }

        // Lista de meses
        List<String> meses = Arrays.asList(MES_ENERO, MES_FEBRERO, MES_MARZO, MES_ABRIL, MES_MAYO, MES_JUNIO, MES_JULIO,
                                            MES_AGOSTO, MES_SEPTIEMBRE, MES_OCTUBRE, MES_NOVIEMBRE, MES_DICIEMBRE);

        // Retorna los meses a partir del mes dado
        return new ArrayList<>(meses.subList(valorMes - 1, meses.size()));
    }

    public static String obtenerNombreMes(int valorMes) {
        if (valorMes < 1 || valorMes > 12) {
            throw new IllegalArgumentException(MENSAJE_ERROR_IDFECHA);
        }

        List<String> meses = Arrays.asList(
                MES_ENERO, MES_FEBRERO, MES_MARZO, MES_ABRIL, MES_MAYO, MES_JUNIO,
                MES_JULIO, MES_AGOSTO, MES_SEPTIEMBRE, MES_OCTUBRE, MES_NOVIEMBRE, MES_DICIEMBRE
        );

        return meses.get(valorMes - 1);
    }

}
