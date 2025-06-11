package mx.com.ficachi.fch_luca_back.master.altadeempresas.service;

import mx.com.ficachi.fch_luca_back.master.altadeempresas.entities.ModificacionesBD;
import mx.com.ficachi.fch_luca_back.master.altadeempresas.repositories.ModificacionesBDRepository;
import mx.com.ficachi.fch_luca_back.master.login.repositories.UsuarioRepository;
import mx.com.ficachi.fch_luca_back.master.login.services.SessionService;
import mx.com.ficachi.fch_luca_back.master.multitenant.models.entities.TenantContext;
import mx.com.ficachi.fch_luca_back.master.seleccionempresa.repositories.EmpresaRepository;
import mx.com.ficachi.fch_luca_back.master.seleccionempresa.utilities.DateServer;
import mx.com.ficachi.fch_luca_back.master.seleccionempresa.utilities.FilesPath;
import org.json.JSONObject;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.sql.Timestamp;
import java.time.*;
import java.time.format.DateTimeFormatter;
import java.util.*;

import static mx.com.ficachi.fch_luca_back.master.seleccionempresa.utilities.Constantes.*;
import static mx.com.ficachi.fch_luca_back.master.seleccionempresa.utilities.FilesPath.ABSOLUTE_PATH;

@Service
public class ModificacionesBDServiceImpl implements ModificacionesBDService {

    private final ModificacionesBDRepository modBDRepo;
    private final UsuarioRepository usuarioRepo;
    private final DateServer dateServer;
    private final EmpresaRepository empresaRepo;
    private final SessionService sessionService;

    public ModificacionesBDServiceImpl(ModificacionesBDRepository modBDRepo, UsuarioRepository usuarioRepo,
                                       DateServer dateServer, EmpresaRepository empresaRepo,
                                       SessionService sessionService) {
        this.modBDRepo = modBDRepo;
        this.usuarioRepo = usuarioRepo;
        this.dateServer = dateServer;
        this.empresaRepo = empresaRepo;
        this.sessionService = sessionService;
    }

    @Override
    public Map<String, Object> existeAlgunRegistro() {

        if(modBDRepo.cantidadDeModificacinoesTotales() == 0){
            return Map.of(KEY_ESTATUS, CODIGO_SNCOINCIDENCIAS, CADENA_ARCHIVO, CARACTER_VACIO);
        } else {
            String tenantActual = TenantContext.getCurrentTenant();
            // En caso que el usuario se encuentre sin seleccionar una empresa se le setea la zona de México.
            String zonaHoraria = TENANTCONTEXT_GENERALDB.equals(tenantActual) ? FECHA_ZONA_MEXICO :
                    empresaRepo.obtenerZonaHoraria(tenantActual, FECHA_ZONA_MEXICO);

            File folder = new File(ABSOLUTE_PATH + CADENA_GENERAL + "\\");

//            File folder = new File("C:\\Users\\residente1\\Desktop\\carpetaPruebas\\");

            File[] archivos = folder.listFiles((dir, name) -> name.startsWith("Actualizacion_") && name.endsWith(".sql"));

            Map<String, Object> response = new HashMap<>();
            response.put(KEY_ESTATUS, CODIGO_EXITO);
            response.put(CADENA_ARCHIVO, archivos[0].getName());
            return response;

//            return Map.of(KEY_ESTATUS, CODIGO_EXITO, CADENA_ARCHIVO, modBDRepo.nombreDelArchivoSQLActual(zonaHoraria)
//                    + EXTENSION_SQL);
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
        String tenantActual = TenantContext.getCurrentTenant();
        // En caso que el usuario se encuentre sin seleccionar una empresa se le setea la zona de México.
        String zonaHoraria = TENANTCONTEXT_GENERALDB.equals(tenantActual) ? FECHA_ZONA_MEXICO :
                empresaRepo.obtenerZonaHoraria(tenantActual, FECHA_ZONA_MEXICO);
        // Obtener la ruta del archivo SQL actual y eliminarlo si existe
        Path filePath = Paths.get(FilesPath.pathGenerator(
                String.valueOf(ABSOLUTE_PATH), CADENA_GENERAL, modBDRepo.nombreDelArchivoSQLActual(zonaHoraria) +
                        EXTENSION_SQL));

//        Path filePath = Paths.get(FilesPath.pathGenerator(
//                String.valueOf("C:\\Users\\residente1\\Desktop\\carpetaPruebas\\"), CADENA_GENERAL, modBDRepo.nombreDelArchivoSQLActual(zonaHoraria) +
//                        EXTENSION_SQL));

        Files.deleteIfExists(filePath);

        // Obtener y formatear la fecha actual en "ddMMyyyy"
        String fechaFormateada = LocalDate.now(ZoneId.of(FECHA_ZONA_MEXICO))
                .format(DateTimeFormatter.ofPattern(FECHA_JUNTA));

        // Guardar el archivo en la ruta generada
        JSONObject bodyKey = FilesPath.saveFile(archivo, FilesPath.pathGenerator(CADENA_GENERAL, "Actualizacion_" +
                fechaFormateada + EXTENSION_SQL), false);
//        JSONObject bodyKey = FilesPath.saveFile(archivo, FilesPath.pathGenerator("C:\\Users\\residente1\\Desktop\\carpetaPruebas\\", "Actualizacion_" +
//                fechaFormateada + EXTENSION_SQL), false);

        // Crear y guardar el registro en la base de datos
        ModificacionesBD nuevoRegistro = new ModificacionesBD();
        nuevoRegistro.setIdUsuarioGeneral(usuarioRepo.findIDPorCorreo(TenantContext.getCurrentUser()));
        // IMPORTANTE: La fecha que se le setea usa la Zona UTC.
        nuevoRegistro.setFechaModificacion(dateServer.getNTPDate());
        nuevoRegistro.setDireccionIp(ip);

        // Persistir en la BD con cambio de contexto
        TenantContext.regresarAGeneral();
        modBDRepo.save(nuevoRegistro);
        TenantContext.regresarALastTenant();

        // Retornar el estado del guardado y el nombre del archivo
        return Map.of(KEY_ESTATUS, bodyKey.getInt(KEY_ESTATUS), CADENA_ARCHIVO, bodyKey.getString(KEY_NOMBREARCHIVO));
    }

    /**
     * Se encarga de extraer todos los registros de las modificaciones que ha sufrido el archivo SQL y los meses los
     *  traduce al español.
     *  Nota: Las fechas almacenadas usarón la Zona UTC, por ende se les debe dar el formato seleccionado por la empresa.
     * @param elementos Número de elementos que habrá por pagina.
     * @param filtroInicio Filtro para delimitar desde que fecha se hará la consulta.
     * @param filtroFinal Filtro para delimitar hasta que fecha se hará la consulta.
     * @param pagina Número de pagina que quiere extraer.
     */
    @Override
    public List<Map<String, Object>> obtenerListadoDeModificaciones(int elementos, Date filtroInicio, Date filtroFinal,
                                                                    int pagina) {
        Pageable pageable = PageRequest.of(pagina, elementos);
        String tenantActual = TenantContext.getCurrentTenant();
        // En caso que el usuario se encuentre sin seleccionar una empresa se le setea la zona de México.
        String zonaHoraria = sessionService.getZonaHorariaRedis(TenantContext.getCurrentUser()) == null ?
                FECHA_ZONA_MEXICO :   sessionService.getZonaHorariaRedis(TenantContext.getCurrentUser());


        /*List<Map<String, Object>> registrosOriginales = modBDRepo.obtenerRegistrosSinFormato(filtroInicio, filtroFinal, pageable);
        List<Map<String, Object>> registrosFormateados = new ArrayList<>();

        DateTimeFormatter formatterSalida = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

        for (Map<String, Object> registro : registrosOriginales) {
            Map<String, Object> registroMutable = new HashMap<>(registro); // Copia mutable

            Timestamp fechaTimestamp = (Timestamp) registroMutable.get("fecha");

            if (fechaTimestamp != null) {
                try {
                    Instant instant = fechaTimestamp.toInstant();
                    ZonedDateTime fechaUtc = instant.atZone(ZoneId.of("UTC"));
                    ZonedDateTime fechaLocal = fechaUtc.withZoneSameInstant(ZoneId.of(zonaHoraria));
                    String fechaFormateada = formatterSalida.format(fechaLocal);

                    // Reemplazamos o agregamos el valor formateado
                    registroMutable.put("fecha", fechaFormateada);
                } catch (Exception e) {
                    registroMutable.put("fecha", fechaTimestamp.toString());
                }
            }

            registrosFormateados.add(registroMutable);
        }

        return registrosFormateados;*/
        return modBDRepo.obtenerRegistros(filtroInicio, filtroFinal, zonaHoraria, pageable).getContent();
    }

}