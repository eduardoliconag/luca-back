package mx.com.ficachi.fch_luca_back.master.seleccionempresa.utilities;

import java.util.*;

public class Listas {

    public static List<Integer> devolverArrayInt(String cadenaArray){
// Convierte la cadena en una lista de enteros
        List<Integer> listaDeArrayEnteros;
        if (cadenaArray != null && !cadenaArray.equals("null") && !cadenaArray.isEmpty()) {
            listaDeArrayEnteros = Arrays.stream(cadenaArray.split(","))
                    .map(String::trim) // Elimina espacios en blanco por si acaso
                    .map(Integer::parseInt)
                    .toList();
        } else {
            listaDeArrayEnteros = Collections.emptyList(); // Retorna una lista vacía si no hay datos válidos
        }
        return listaDeArrayEnteros;
    }

    public static List<String> devolverArrayString(String cadenaArray){
        List<String> listaDeArrayCadenas;
        if (cadenaArray != null && !cadenaArray.equals("null") && !cadenaArray.isEmpty()) {
            listaDeArrayCadenas = Arrays.stream(cadenaArray.split(","))
                    .map(String::trim) // Elimina espacios en blanco por si acaso
                    .toList();
        } else {
            listaDeArrayCadenas = Collections.emptyList(); // Retorna una lista vacía si no hay datos válidos
        }
        return listaDeArrayCadenas;
    }

    public static Map<String,Object> deStringAMap(Map<String,Object> datosEmpresa, List<String> nombreKey){
        Map<String, Object> busqueda = new HashMap<>(datosEmpresa);
        nombreKey.forEach(key -> {
            String regimenesFiscales = String.valueOf(busqueda.get(key));
            busqueda.put(key,devolverArrayInt(regimenesFiscales));
        });
        return busqueda;
    }

    public static Map<String,Object> deStringAMapConvString(Map<String,Object> datosEmpresa, List<String> nombreKey){
        Map<String, Object> busqueda = new HashMap<>(datosEmpresa);
        nombreKey.forEach(key -> {
            String cadena = String.valueOf(busqueda.get(key));
            busqueda.put(key, devolverArrayString(cadena));
        });
        return busqueda;
    }
}
