package mx.com.ficachi.fch_luca_back.master.seleccionempresa.utilities;

import java.security.SecureRandom;

import static mx.com.ficachi.fch_luca_back.master.seleccionempresa.utilities.Constantes.*;

public class Generar {

    private Generar() {
        throw new IllegalStateException(CADENA_CLASEDEUTILERIA);
    }

    public static String generarPassword() {
        String uppercase = CONJUNTO_ABECEDARIOINTERNACIONAL;
        String lowercase = CONJUNTO_ABECEDARIOINTERNACIONAL.toLowerCase();
        String digits = CONJUNTO_DIGITOS;
        String specialChars = CONJUNTO_CARACTERESESPECIALES10;
        String allChars = uppercase + lowercase + digits + specialChars;
        int passwordLength = 8;

        SecureRandom random = new SecureRandom();
        StringBuilder password = new StringBuilder(passwordLength);

        // Garantizamos que se agregue al menos un carácter de cada tipo
        password.append(uppercase.charAt(random.nextInt(uppercase.length())));
        password.append(lowercase.charAt(random.nextInt(lowercase.length())));
        password.append(digits.charAt(random.nextInt(digits.length())));
        password.append(specialChars.charAt(random.nextInt(specialChars.length())));

        // Rellenamos el resto de la contraseña con caracteres aleatorios
        for (int i = 4; i < passwordLength; i++) {
            password.append(allChars.charAt(random.nextInt(allChars.length())));
        }

        // Mezclamos los caracteres para que no sigan un patrón
        return mezclarString(password.toString(), random);
    }

    private static String mezclarString(String input, SecureRandom random) {
        StringBuilder result = new StringBuilder(input.length());
        input.chars()
                .mapToObj(c -> (char) c)
                .sorted((a, b) -> {
                    // Comparación aleatoria, pero cuando son iguales, no deben ser reordenados
                    if (a.equals(b)) {
                        return 0; // No cambia el orden si son iguales
                    }
                    return random.nextInt(2) * 2 - 1; // aleatoriamente decide el orden
                })
                .forEach(result::append);
        return result.toString();
    }

    /**
     * Se encarga de calcular el porcentaje del avance de la subida.
     * @param actual Numero de archivo procesando (n de total).
     * @param total Cantidad de veces que será llamado.
     * @param inicio Porcentaje inicial.
     * @param fin Porcentaje final.
     * @return Porcentaje despues del calculo.
     */
    public static int calcularPorcentajeRango(int actual, int total, int inicio, int fin) {
        return inicio + (int) Math.round((actual * (fin - inicio) * 1.0) / total);
    }
}