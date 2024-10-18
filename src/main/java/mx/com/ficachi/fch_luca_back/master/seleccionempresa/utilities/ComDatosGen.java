package mx.com.ficachi.fch_luca_back.master.seleccionempresa.utilities;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class ComDatosGen {
    public static boolean comprobarRfc ( String rfc ){
        Pattern pattern=Pattern.compile("^[A-Z&Ñ]{3,4}[0-9]{2}(0[1-9]|1[012])(0[1-9]|[12][0-9]|3[01])[A-Z0-9]{2}[0-9A]$");
        Matcher matcher=pattern.matcher(rfc);
        return (matcher.find());
    }
    public static boolean comprobarCadenase ( String cadena ){
        Pattern pattern=Pattern.compile("^[a-zA-ZñáéíóúÑÁÉÍÓÚ\\s]{1,30}$");
        Matcher matcher=pattern.matcher(cadena);
        return (matcher.find());
    }

    public static boolean comprobarNombreGrupo ( String cadena ){
        Pattern pattern=Pattern.compile("^[a-zA-ZñáéíóúÑÁÉÍÓÚ\\-_ü& \\s]{1,30}$");
        Matcher matcher=pattern.matcher(cadena);
        return (matcher.find());
    }
}
