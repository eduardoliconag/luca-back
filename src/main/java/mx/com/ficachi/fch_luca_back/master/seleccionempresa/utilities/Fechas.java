package mx.com.ficachi.fch_luca_back.master.seleccionempresa.utilities;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class Fechas {

    //Retorna una lista de meses apartir del numero del mes que se ingrese
    public static List<String> obtenerMesString ( int valorMes ){
        return new ArrayList<>(Arrays.asList("Enero","Febrero","Marzo",
                "Abril","Mayo","Junio","Julio","Agosto","Septiembre","Octubre","Noviembre","Diciembre"))
                .stream()
                .skip(valorMes - 1 )
                .toList();
    }
}
