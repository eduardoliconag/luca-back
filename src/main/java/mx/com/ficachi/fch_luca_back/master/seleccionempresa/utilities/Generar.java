package mx.com.ficachi.fch_luca_back.master.seleccionempresa.utilities;

import java.security.SecureRandom;

public class Generar {
    public static String generarPassword() {
        String uppercase = "ABCDEFGHIJKLMNOPQRSTUVWXYZ";
        String lowercase = "abcdefghijklmnopqrstuvwxyz";
        String digits = "0123456789";
        String specialChars = "#?!@$%^&*-";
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
                .sorted((a, b) -> random.nextInt(2) * 2 - 1)
                .forEach(result::append);
        return result.toString();
    }
}
