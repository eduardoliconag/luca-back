package mx.com.ficachi.fch_luca_back.master.altadeempresas.service;

import mx.com.ficachi.fch_luca_back.master.altadeempresas.entities.ModificacionesBD;
import mx.com.ficachi.fch_luca_back.master.altadeempresas.repositories.ModificacionesBDRepository;
import mx.com.ficachi.fch_luca_back.master.login.repositories.UsuarioRepository;
import mx.com.ficachi.fch_luca_back.master.multitenant.models.entities.TenantContext;
import mx.com.ficachi.fch_luca_back.master.seleccionempresa.utilities.FilesPath;
import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.*;
import java.time.format.DateTimeFormatter;
import java.util.*;

import static mx.com.ficachi.fch_luca_back.master.seleccionempresa.utilities.Constantes.*;

@Service
public class ModificacionesBDServiceImpl implements ModificacionesBDService {

    @Autowired
    ModificacionesBDRepository modBDRepo;
    @Autowired
    UsuarioRepository usuarioRepo;

    @Override
    public Map<String, Object> existeAlgunRegistro() {

        if(modBDRepo.cantidadDeModificacinoesTotales() == 0){
            return Map.of("Estado", "4", "Archivo", "");
        } else {
            return Map.of("Estado", "0", "Archivo", modBDRepo.nombreDelArchivoSQLActual() + ".sql");
        }
    }

    /**
     * Método que procesa un archivo SQL subido por el usuario y lo almacena en el servidor.
     * @param archivo Archivo SQL recibido como InputStream.
     * @param ip Dirección IP del usuario que sube el archivo.
     * @return Map con el estado del guardado y el nombre del archivo.
     * @throws IOException Si ocurre un error al leer o guardar el archivo.
     */
    @Override
    public Map<String, Object> subirNuevoArchivoSQL(InputStream archivo, String ip) throws IOException {
        // Obtener la ruta del archivo SQL actual y eliminarlo si existe
        Path filePath = Paths.get(FilesPath.pathGenerator(
                String.valueOf(FilesPath.ABSOLUTE_PATH), "GENERAL", "Actualizacion_" +
                modBDRepo.nombreDelArchivoSQLActual() + ".sql"
        ));
        Files.deleteIfExists(filePath);

        // Obtener y formatear la fecha actual en "ddMMyyyy"
        String fechaFormateada = LocalDate.now(ZoneId.of("America/Mexico_City"))
                .format(DateTimeFormatter.ofPattern("ddMMyyyy"));

        // Guardar el archivo en la ruta generada
        JSONObject bodyKey = FilesPath.saveFile(archivo, FilesPath.pathGenerator("GENERAL", "Actualizacion_" +
                fechaFormateada + EXTENSION_SQL), false);

        // Crear y guardar el registro en la base de datos
        ModificacionesBD nuevoRegistro = new ModificacionesBD();
        nuevoRegistro.setIdUsuarioGeneral(usuarioRepo.findIDPorCorreo(TenantContext.getCurrentUser()));
        nuevoRegistro.setFechaModificacion(ZonedDateTime.now(ZoneId.of("America/Mexico_City")).toLocalDateTime());
        nuevoRegistro.setDireccionIp(ip);

        // Persistir en la BD con cambio de contexto
        TenantContext.regresarAGeneral();
        modBDRepo.save(nuevoRegistro);
        TenantContext.regresarALastTenant();

        // Retornar el estado del guardado y el nombre del archivo
        return Map.of(KEY_ESTATUS, bodyKey.getLong(KEY_ESTATUS), "Archivo", bodyKey.getString(KEY_NOMBREARCHIVO));
    }

    /**
     * Se encarga de extraer todos los registros de las modificaciones que ha sufrido el archivo SQL y los meses los
     *  traduce al español.
     * @param elementos Número de elementos que habrá por pagina.
     * @param filtroInicio Filtro para delimitar desde que fecha se hará la consulta.
     * @param filtroFinal Filtro para delimitar hasta que fecha se hará la consulta.
     * @param pagina Número de pagina que quiere extraer.
     */
    @Override
    public List<Map<String, Object>> obtenerListadoDeModificaciones(int elementos, Date filtroInicio, Date filtroFinal, int pagina) {
        Pageable pageable = PageRequest.of(pagina, elementos);
        List<Map<String, Object>> registros = modBDRepo.obtenerRegistros(filtroInicio, filtroFinal, pageable).getContent();

        // Definir el formateador en español
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd-MMM-yyyy HH:mm:ss", new Locale("es", "ES"));

        // Crear una nueva lista para los resultados modificados
        List<Map<String, Object>> registrosModificados = new ArrayList<>();

        // Transformar las fechas en la lista
        for (Map<String, Object> registro : registros) {
            Map<String, Object> nuevoRegistro = new HashMap<>(registro); // Crear una nueva copia del registro

            if (nuevoRegistro.containsKey("fecha") && nuevoRegistro.get("fecha") instanceof String) {
                try {
                    // Convertir la cadena a LocalDateTime
                    LocalDateTime fechaOriginal = LocalDateTime.parse((String) nuevoRegistro.get("fecha"),
                            DateTimeFormatter.ofPattern("dd-MMM-yyyy HH:mm:ss", Locale.ENGLISH));

                    // Formatear la fecha en español
                    String fechaFormateada = fechaOriginal.format(formatter);
                    nuevoRegistro.put("fecha", fechaFormateada);
                } catch (Exception e) {
                    // Manejo de error si hay problemas con el parseo
                    System.err.println("Error al convertir fecha: " + e.getMessage());
                }
            }

            // Agregar el registro modificado a la nueva lista
            registrosModificados.add(nuevoRegistro);
        }

        return registrosModificados;
    }

}