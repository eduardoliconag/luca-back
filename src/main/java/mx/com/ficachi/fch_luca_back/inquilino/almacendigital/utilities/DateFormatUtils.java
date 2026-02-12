package mx.com.ficachi.fch_luca_back.inquilino.almacendigital.utilities;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class DateFormatUtils {

    private DateFormatUtils() {}

    private static final DateTimeFormatter DD_MM_YYYY = DateTimeFormatter.ofPattern("dd-MM-yyyy");
    private static final DateTimeFormatter D_MM_YYYY  = DateTimeFormatter.ofPattern("d-MM-yyyy");

    public static LocalDateTime stringALocalDateTimeDDMMYYYY(String fecha) {
        return LocalDate.parse(fecha, DD_MM_YYYY).atStartOfDay();
    }

    // entrada: "MM-YYYY" -> construye "01-MM-YYYY"
    public static LocalDateTime stringALocalDateTimeMMYYYY(String mesAnio) {
        return LocalDate.parse("01-" + mesAnio, D_MM_YYYY).atStartOfDay();
    }


}
