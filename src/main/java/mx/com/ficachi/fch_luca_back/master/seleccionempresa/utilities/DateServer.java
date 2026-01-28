package mx.com.ficachi.fch_luca_back.master.seleccionempresa.utilities;

import java.net.InetAddress;
import java.sql.Timestamp;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.Period;
import java.time.ZoneId;
import java.time.temporal.ChronoUnit;
import java.util.Calendar;
import java.util.Date;
import java.util.Objects;
import java.util.logging.Logger;

import org.apache.commons.lang3.time.DateUtils;
import org.apache.commons.net.ntp.NTPUDPClient;
import org.apache.commons.net.ntp.TimeInfo;
import org.springframework.stereotype.Component;

@Component
public class DateServer {

    // TODO CHECAR

    private final Period year = Period.ofYears(1);

    Logger logger = Logger.getLogger(DateServer.class.getName());

    //Declaramos el servidor de donde obtendremos la fecha

    String servidor = "0.north-america.pool.ntp.org";
    public Instant getNTPDate() {
        //Se le da un valor nulo por defecto a la variable

        Date fechaRecibida = null;
        //Se crea un objeto de tipo NTPUDPClient Clase de la libreria Commons

        NTPUDPClient cliente = new NTPUDPClient();
        //Tiempo de Espera Antes De Mandar Error.

        cliente.setDefaultTimeout(500);
        try {
            //Obtenemos la direccion IP por medio de el host previamente Asignado

            InetAddress hostAddr = InetAddress.getByName(servidor);
            //Solicitamos la fecha al servidor

            TimeInfo fecha = cliente.getTime(hostAddr);
            //Recibimos y convertimos la fecha a formato DATE

            fechaRecibida = new Date(fecha.getMessage().getTransmitTimeStamp().getTime());
        } catch (Exception e) {
            logger.severe(e.getMessage());
        }
        //Cerramos la comunicación con el cliente

        cliente.close();
        //Retornamos la fecha ya convertida si no es nula , de ser nula regresa la fecha Local

        return fechaRecibida == null ? new Date().toInstant() : fechaRecibida.toInstant() ;
    }

    public Date getNTPDate2() {
        return Date.from(getNTPDate());
    }

    public Date getOnlyNTPDate() {
        return DateUtils.truncate(Date.from(getNTPDate()), Calendar.DATE);
    }

    public Timestamp getOnlyNTPDateTimestamp() {
        return Timestamp.from(getOnlyNTPDate().toInstant());
    }

    public Timestamp getNTPDateTimestamp() {
        return Timestamp.from(getNTPDate());
    }

    /**
     * Por defecto usa "America/Mexico_City" como la zona
     */
    public LocalDateTime getNTPLocalDateTime() {
        return LocalDateTime.ofInstant(getNTPDate(), ZoneId.of("America/Mexico_City"));
    }

    /**
     * Permite definir manualment la zona, si no re requiere "America/Mexico_City" por algun motivo.
     */
    public LocalDateTime getLocalDateTime(ZoneId zone) {
        return LocalDateTime.ofInstant(getNTPDate(), zone);
    }

    public Date getOnlyDatePlus(long l,ChronoUnit unit) {
        return Date.from(getNTPDate().plus(l, unit));
    }

    public Date getOnlyDateMinus(long l,ChronoUnit unit) {
        return Date.from(getNTPDate().minus(l, unit));
    }

    public int getWeekNumber() {
        Calendar cal= Calendar.getInstance();
        cal.setTime(getOnlyNTPDate());
        return cal.get(Calendar.WEEK_OF_YEAR);
    }

    /**
     * Revisa si hoy es al menos exactamente un año despues de la fecha(Instant) proporcionado. Regresa false si la
     * fecha es null.
     * @param date
     */
    public boolean isTodayOneYearLater(Instant date) {
        if (Objects.isNull(date)) return false;
        Date tmp = Date.from(date.plus(year));
        Date now = getOnlyNTPDate();
        return DateUtils.isSameDay(tmp, now) || now.after(tmp);
    }

}