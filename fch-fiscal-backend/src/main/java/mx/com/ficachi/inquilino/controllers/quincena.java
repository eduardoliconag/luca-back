package mx.com.ficachi.inquilino.controllers;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.*;
import java.time.format.DateTimeFormatter;

@RestController
@RequestMapping("/fch-fiscal")
public class quincena {

    @GetMapping("/quincena")
    public String obtenerTiempoRestante() {
        // Obtener la fecha actual
        ZonedDateTime ahora = ZonedDateTime.now(ZoneId.systemDefault());

        // Obtener la fecha actual sin la hora
        LocalDate fechaActual = ahora.toLocalDate();

        // Definir la fecha objetivo
        LocalDate fechaObjetivo;

        if (fechaActual.getDayOfMonth() <= 15) {
            // Si hoy es el día 15 o antes, el objetivo es el día 15 del mes actual
            fechaObjetivo = fechaActual.withDayOfMonth(15);
        } else {
            // Si hoy es después del día 15, el objetivo es el último día del mes
            YearMonth mesActual = YearMonth.of(fechaActual.getYear(), fechaActual.getMonth());
            int ultimoDiaMes = mesActual.lengthOfMonth(); // 28, 29, 30 o 31 dependiendo del mes
            fechaObjetivo = fechaActual.withDayOfMonth(ultimoDiaMes);
        }

        // Convertir la fecha objetivo a ZonedDateTime para incluir la hora
        ZonedDateTime fechaObjetivoZDT = fechaObjetivo.atStartOfDay(ZoneId.systemDefault());

        // Calcular la diferencia entre la fecha actual y la fecha objetivo
        Duration duracion = Duration.between(ahora, fechaObjetivoZDT);

        // Formatear el tiempo restante
        long dias = duracion.toDays();
        long horas = duracion.toHours() % 24;
        long minutos = duracion.toMinutes() % 60;
        long segundos = duracion.getSeconds() % 60;

        // Crear el mensaje de respuesta
        return String.format("Tiempo restante hasta el próximo %d: %d días, %d horas, %d minutos, %d segundos",
                fechaObjetivo.getDayOfMonth(), dias, horas, minutos, segundos);
    }
}

