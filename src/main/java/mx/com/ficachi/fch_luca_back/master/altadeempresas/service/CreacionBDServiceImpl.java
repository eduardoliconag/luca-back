package mx.com.ficachi.fch_luca_back.master.altadeempresas.service;

import mx.com.ficachi.fch_luca_back.master.altadeempresas.repositories.ModificacionesBDRepository;
import mx.com.ficachi.fch_luca_back.master.multitenant.models.entities.TenantContext;
import mx.com.ficachi.fch_luca_back.master.multitenant.services.TenantService;
import mx.com.ficachi.fch_luca_back.master.seleccionempresa.repositories.EmpresaRepository;
import mx.com.ficachi.fch_luca_back.master.seleccionempresa.utilities.FilesPath;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.logging.Level;
import java.util.logging.Logger;

import static mx.com.ficachi.fch_luca_back.master.seleccionempresa.utilities.Constantes.*;

@Service
public class CreacionBDServiceImpl implements CreacionBDService {

    private final ModificacionesBDRepository modBDRepo;
    private final JdbcTemplate jdbcTemplate;
    private final TenantService tenantService;
    private final Logger logger = Logger.getLogger(CreacionBDServiceImpl.class.getName());
    private final EmpresaRepository empresaRepo;

    public CreacionBDServiceImpl(ModificacionesBDRepository modBDRepo, JdbcTemplate jdbcTemplate, TenantService tenantService, EmpresaRepository empresaRepo) {
        this.modBDRepo = modBDRepo;
        this.jdbcTemplate = jdbcTemplate;
        this.tenantService = tenantService;
        this.empresaRepo = empresaRepo;
    }

    /**
     * Se encarga de crear una BD para la empresa dada partiendo de la estructura del documento SQL en el servidor.
     * @param dbName Nombre de la nueva BD.
     */
    public void createDatabase(String dbName) {
        try {
            // Crear la BD
            String bd = "`" + dbName + "`";
            String createDatabaseSQL = "CREATE DATABASE IF NOT EXISTS " + bd;
            jdbcTemplate.execute(createDatabaseSQL);

            // Leer el archivo SQL como String
            String sql = leerArchivoSQL();

            // Reemplazar el nombre de la BD en el script
            sql = sql.replaceAll("DROP TABLE IF EXISTS ", "DROP TABLE IF EXISTS " + bd + ".");
            sql = sql.replaceAll("CREATE TABLE ", "CREATE TABLE " + bd + ".");
            sql = sql.replaceAll("LOCK TABLES ", "LOCK TABLES " + bd + ".");
            sql = sql.replaceAll("ALTER TABLE ", "ALTER TABLE " + bd + ".");

            // Ejecutar sentencias SQL
            ejecutarSentenciasSql(sql);

        } catch (Exception e) {
            tenantService.changeTenant(TENANTCONTEXT_GENERALDB);
            logger.log(Level.SEVERE, e.getMessage(), e);
        }
    }

    /**
     * Da lectura al archivo .sql que contiene la estructura para las empresas.
     * @return Devuelve el contenido del archivo en formato de cadena.
     */
    private String leerArchivoSQL() throws IOException {
        String tenantActual = TenantContext.getCurrentTenant();
        // En caso que el usuario se encuentre sin seleccionar una empresa se le setea la zona de México.
        String zonaHoraria = TENANTCONTEXT_GENERALDB.equals(tenantActual) ? FECHA_ZONA_MEXICO :
                empresaRepo.obtenerZonaHoraria(tenantActual, FECHA_ZONA_MEXICO);

        String rutaArchivo = FilesPath.pathGenerator(String.valueOf(FilesPath.ABSOLUTE_PATH), CADENA_GENERAL,
                modBDRepo.nombreDelArchivoSQLActual(zonaHoraria) + EXTENSION_SQL);
        Path path = Paths.get(rutaArchivo);
        return Files.readString(path);
    }

    /**
     * Encargado de ejecutar linea por linea la cadena recibida.
     * @param sqlStatements Cadena que contiene lo necesario para crear una BD.
     */
    public void ejecutarSentenciasSql(String sqlStatements) {
        // Dividir el conjunto de sentencias SQL en sentencias individuales usando ';' como separador
        String[] statements = sqlStatements.split(";");

        // Recorrer cada sentencia obtenida
        for (String statement : statements) {
            // Eliminar espacios en blanco antes y después de la sentencia
            statement = statement.trim();

            // Si la sentencia no está vacía, proceder a ejecutarla
            if (!statement.isEmpty()) {
                try {
                    // Ejecutar la sentencia en la base de datos usando JdbcTemplate
                    jdbcTemplate.execute(statement);
                } catch (Exception e) {
                    // En caso de error, imprimir la sentencia que falló y el error en la consola
                    logger.log(Level.SEVERE, "Error al ejecutar la sentencia: {}", statement);
                    throw new IllegalArgumentException("Error al ejecutar la sentencia: {}" + statement);
                }
            }
        }
    }

}