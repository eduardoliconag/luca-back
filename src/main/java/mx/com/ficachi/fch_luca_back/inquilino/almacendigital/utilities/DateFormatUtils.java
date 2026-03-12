package mx.com.ficachi.fch_luca_back.inquilino.almacendigital.utilities;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

import static mx.com.ficachi.fch_luca_back.master.seleccionempresa.utilities.Constantes.*;

public class DateFormatUtils {

    private DateFormatUtils() {}

    private static final DateTimeFormatter DD_MM_YYYY = DateTimeFormatter.ofPattern(FECHA_DDMMYYYY);
    private static final DateTimeFormatter D_MM_YYYY  = DateTimeFormatter.ofPattern(FECHA_DMMYYYY);

    public static LocalDateTime stringALocalDateTimeDDMMYYYY(String fecha) {
        return LocalDate.parse(fecha, DD_MM_YYYY).atStartOfDay();
    }

    // entrada: "MM-YYYY" -> construye "01-MM-YYYY"
    public static LocalDateTime stringALocalDateTimeMMYYYY(String mesAnio) {
        return LocalDate.parse("01-" + mesAnio, D_MM_YYYY).atStartOfDay();
    }

    public static String convertirMesAnio(String valor) {
        DateTimeFormatter entrada = DateTimeFormatter.ofPattern(FECHA_MMYYYY);
        DateTimeFormatter salida = DateTimeFormatter.ofPattern(FECHA_MMMYYYY, new Locale("es", "ES"));

        YearMonth yearMonth = YearMonth.parse(valor, entrada);
        return yearMonth.format(salida).toLowerCase();
    }


}
