package mx.com.ficachi.fch_luca_back.master.seleccionempresa.utilities;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class Fechas {

    public static List<String> obtenerMesString ( int valorMes ){
        List<String> mesesReferencia = new ArrayList<>(Arrays.asList("Enero","Febrero","Marzo",
                "Abril","Mayo","Junio","Julio","Agosto","Septiembre","Octubre","Noviembre","Diciembre"));
        for(int i = 0; i < 12 - ( 12 - ( valorMes -1) ); i++) {
            mesesReferencia.removeFirst();
        }
        return mesesReferencia;
    }
}
