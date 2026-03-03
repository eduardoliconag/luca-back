package mx.com.ficachi.fch_luca_back.master.seleccionempresa.utilities;

import java.util.*;

import static mx.com.ficachi.fch_luca_back.master.seleccionempresa.utilities.Constantes.*;

public class Listas {

    private Listas() {
        throw new IllegalStateException(CADENA_CLASEDEUTILERIA);
    }

    /**
     * Con base a una cadena genera una lista de valores Integer.
     * @param cadenaArray Cadena que contiene valores númericos enteros divididos por comas.
     * @return Lista de valores Integer.
     */
    public static List<Integer> devolverArrayInt(String cadenaArray){
// Convierte la cadena en una lista de enteros
        List<Integer> listaDeArrayEnteros;
        if (cadenaArray != null && !cadenaArray.equals(CADENA_NULL) && !cadenaArray.isEmpty()) {
            listaDeArrayEnteros = Arrays.stream(cadenaArray.split(CARACTER_COMA))
                    .map(String::trim) // Elimina espacios en blanco por si acaso
                    .map(Integer::parseInt)
                    .toList();
        } else {
            listaDeArrayEnteros = Collections.emptyList(); // Retorna una lista vacía si no hay datos válidos
        }
        return listaDeArrayEnteros;
    }

    /**
     * Con base a una cadena genera una lista seccionando la cadena dada.
     * @param cadenaArray Cadena que contiene cadenas independientes divididas por comas.
     * @return Lista de cadenas.
     */
    public static List<String> devolverArrayString(String cadenaArray){
        List<String> listaDeArrayCadenas;
        if (cadenaArray != null && !cadenaArray.equals(CADENA_NULL) && !cadenaArray.isEmpty()) {
            listaDeArrayCadenas = Arrays.stream(cadenaArray.split(CARACTER_COMA))
                    .map(String::trim) // Elimina espacios en blanco por si acaso
                    .toList();
        } else {
            listaDeArrayCadenas = Collections.emptyList(); // Retorna una lista vacía si no hay datos válidos
        }
        return listaDeArrayCadenas;
    }

    /**
     * Se encarga de mapear valores Integer de una cadena.
     * @param datosEmpresa Mapeo de valores que incluyen los valores que se van a mapear independientemente.
     * @param nombreKey Palabras clave para extraer los valores del mapeo dado.
     * @return Un mapeo que solo contiene los valores numericos enteros pertenecientes a las palabras claves dadas.
     */
    public static Map<String,Object> deStringAMap(Map<String,Object> datosEmpresa, List<String> nombreKey){
        Map<String, Object> busqueda = new HashMap<>(datosEmpresa);
        nombreKey.forEach(key -> {
            String regimenesFiscales = String.valueOf(busqueda.get(key));
            busqueda.put(key,devolverArrayInt(regimenesFiscales));
        });
        return busqueda;
    }

    /**
     * Se encarga de mapear valores String de una cadena.
     * @param datosEmpresa Mapeo de valores que incluyen los valores que se van a mapear independiemente.
     * @param nombreKey Palabras clave para extraer los valores del mapeo dado.
     * @return Un maéo que solo contiene las cadenas pertenecientes a las palabras claves dadas.
     */
    public static Map<String,Object> deStringAMapConvString(Map<String,Object> datosEmpresa, List<String> nombreKey){
        Map<String, Object> busqueda = new HashMap<>(datosEmpresa);
        nombreKey.forEach(key -> {
            String cadena = String.valueOf(busqueda.get(key));
            busqueda.put(key, devolverArrayString(cadena));
        });
        return busqueda;
    }
}
