package mx.com.ficachi.fch_luca_back.master.seleccionempresa.utilities;

import jakarta.validation.constraints.NotNull;
import mx.com.ficachi.fch_luca_back.master.login.entities.Usuario;
import mx.com.ficachi.fch_luca_back.master.login.repositories.UsuarioRepository;
import mx.com.ficachi.fch_luca_back.master.multitenant.models.entities.TenantContext;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.bcrypt.BCrypt;

import java.text.Normalizer;
import java.util.Arrays;
import java.util.Optional;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

import static mx.com.ficachi.fch_luca_back.master.seleccionempresa.utilities.Constantes.*;

public class ComDatosGen {

    public static boolean comprobarRfc ( String rfc ){
        Pattern pattern=Pattern.compile("^[A-Z&Ñ]{3,4}\\d{2}(0[1-9]|1[012])(0[1-9]|[12]\\d|3[01])[A-Z0-9]{2}[0-9A]$");
        Matcher matcher=pattern.matcher(rfc);
        return (matcher.find());
    }
    /*
       Solo debe de aceptar; acentos, diéresis, ñ, y espacios entre palabras. Los artículos  deben estar
         en minúsculas.
     */
    public static int comprobarCadenas(@NotNull String cadena ){
        Pattern pattern = Pattern.compile("^[a-zA-ZáéíóúÁÉÍÓÚñÑäëïöüÄËÏÖÜ\\s]{1,50}$");
        Matcher matcher = pattern.matcher(cadena);
        if (!cadena.isEmpty()){
            if (matcher.find()){
                return CODIGO_EXITO;//paso con éxito
            }return CODIGO_SNFORMATO;//el valor no coincide con el patron
        }return CODIGO_VACIO; //el valor es nulo
    }

    public static boolean comprobarNombreGrupo ( String cadena ){
        Pattern pattern=Pattern.compile("^[a-zA-ZñáéíóúÑÁÉÍÓÚ\\-_ü& \\s]{1,30}$");
        Matcher matcher=pattern.matcher(cadena);
        return (matcher.find());
    }

    public static String capitalizeWords(String input) {
        if(input == null || input.isBlank()){
            return null;
        }
        // Divide la cadena en palabras usando espacios como delimitador
        return Arrays.stream(input.split("\\s+"))
                .map(ComDatosGen::capitalizeWord)
                .collect(Collectors.joining(" "));
    }

    private static String capitalizeWord(String word) {
        // Si la palabra es un artículo, la mantenemos en minúsculas
        if (Arrays.asList(CONJUNTO_ARTICULOS).contains(word.toLowerCase())) {
            return word.toLowerCase().trim();
        }
        // Si no es un artículo, capitalizamos solo la primera letra
        return word.substring(0, 1).toUpperCase() + word.substring(1).toLowerCase();
    }

    public static boolean comprobarCadena(String cadena){
        Pattern pattern=Pattern.compile("^[a-zA-ZñáéíóúÑÁÉÍÓÚäëïöüÄËÏÖÜ]{1,50}$");
        Matcher matcher=pattern.matcher(cadena);
        return (matcher.find());
    }

    public static int comprobarRazonSocial (String razonSocial){
        if(razonSocial != null && !razonSocial.isEmpty()) {
            Pattern pattern = Pattern.compile("^.{1,150}$");
            Matcher matcher = pattern.matcher(razonSocial);

            if(matcher.find()) {
                return CODIGO_EXITO;
            }
            return CODIGO_SNFORMATO;
        }
        return CODIGO_VACIO;
    }

    public static String normalizarTexto(String texto) {
        if (texto == null) {
            return null;
        }
        // Normalizar el texto y eliminar acentos
        return Normalizer.normalize(texto, Normalizer.Form.NFD)
                .replaceAll("[^\\p{ASCII}]", "");
    }

    /**
     * Revisa el string que recibe para un formato de email.
     * @param email Cadena a revisar.
     * @return
     * <li>0 - Cadena Valida.</li>
     * <li>1 - Cadena Nula.</li>
     * <li>2 - Cadena Invalida.</li>
     */
    public static int comprobarEmail(String email) {
        if (email == null || email.isEmpty()){
            return CODIGO_VACIO;
        }

        if (!email.matches("^[a-zA-ZñáéíóúÑÁÉÍÓÚ]+[a-zA-ZñáéíóúÑÁÉÍÓÚ1234567890_\\-.]*@" +
                "[a-zA-ZñáéíóúÑÁÉÍÓÚ1234567890]+[a-zA-ZñáéíóúÑÁÉÍÓÚ1234567890\\-]*" +
                "[a-zA-ZñáéíóúÑÁÉÍÓÚ1234567890]+([.][a-zA-Z]+)*$")){
            return CODIGO_SNFORMATO;
        }

        return CODIGO_EXITO;

    }

    /**
     * Valida que solo se contengan caracteres alfanuméricos y 20 signos.
     * @param cadena Cadena a evaluar.
     */
    public static int comprobarCadenasAlfY20Simb(String cadena){
        Pattern pattern=Pattern.compile("^[a-zA-ZáéíóúÁÉÍÓÚñÑäëïöüÄËÏÖÜ0123456789.;,'\"/:°_\\-+#()&*$%\\s]{1,255}$");
        Matcher matcher=pattern.matcher(cadena);
        if (!cadena.isEmpty()){
            if (matcher.find()){
                return 0;
            }return 2;
        }return 1;
    }

    /**
     * Valida que solo se contengan caracteres alfanuméricos y 8 signos.
     * @param cadena Cadena a evaluar.
     */
    public static int comprobarCadenasAlfY8Simb(String cadena){
        Pattern pattern=Pattern.compile("^[a-zA-ZáéíóúÁÉÍÓÚñÑäëïöüÄËÏÖÜ0123456789&\\s]+" +
                "[a-zA-ZáéíóúÁÉÍÓÚñÑäëïöüÄËÏÖÜ0123456789/_\\-&\\s]*" +
                "[a-zA-ZáéíóúÁÉÍÓÚñÑäëïöüÄËÏÖÜ0123456789&\\s]+$");
        Matcher matcher=pattern.matcher(cadena);
        if (!cadena.isEmpty()){
            if (matcher.find()){
                return 0;
            }return 2;
        }return 1;
    }

    /**
     * Valida que solo sean números y su tamaño vaya de 5 a 12 digitos.
     * @param cadena Cadena a evaluar.
     */
    public static int comprobarCuentaBancaria(String cadena){
        Pattern pattern=Pattern.compile("^[0123456789]{5,12}$");
        Matcher matcher=pattern.matcher(cadena);
        if (!cadena.isEmpty()){
            if (matcher.find()){
                return 0;
            }return 2;
        }return 1;
    }

    /**
     * Valida que solo se contengan caracteres alfanuméricos y 7 signos.
     * @param cadena Cadena a evaluar.
     */
    public static int comprobarCadenasAlfY7Simb(String cadena){
        Pattern pattern = Pattern.compile("^[a-zA-ZáéíóúÁÉÍÓÚñÑäëïöüÄËÏÖÜ0123456789_\\-&\\s]{1,100}$");
        Matcher matcher=pattern.matcher(cadena);
        if (cadena != null && !cadena.isEmpty()){
            if (matcher.find()){
                return 0;
            }return 2;
        }return 1;
    }

    /**
     * Valida que solo se contengan caracteres numéricos y 7 signos.
     * @param cadena Cadena a evaluar.
     */
    public static int comprobarCadenasNum10Dig(String cadena){
        Pattern pattern = Pattern.compile("^[0123456789]{1,10}$");
        Matcher matcher=pattern.matcher(cadena);
        if (cadena != null && !cadena.isEmpty()){
            if (matcher.find()){
                return CODIGO_EXITO;
            }
            return CODIGO_SNFORMATO;
        }
        return CODIGO_VACIO;
    }

    /**
     * Hacemos las validaciones basicas para comprobar la contraseña recibida.
     * @param psw Cadena que contiene la contraseña a validar.
     * @return <li>0 - Cadena valida.</li>
     * <li>1 - Cadena vacia.</li>
     * <li>2 - Cadena con el formato incorrecto.</li>
     */
    public static int comprobarCadenaPassword(String psw){
        Pattern pattern = Pattern.compile("^(?=.*?[A-Z])(?=.*?[a-z])(?=.*?[0-9])(?=.*?[#?!@$%^&*-]).{8,}$");
        Matcher matcher = pattern.matcher(psw);

        if(psw.isBlank()){
            return CODIGO_VACIO;
        }
        if(!matcher.find()){
            return CODIGO_SNFORMATO;
        }

        return CODIGO_EXITO;
    }

}