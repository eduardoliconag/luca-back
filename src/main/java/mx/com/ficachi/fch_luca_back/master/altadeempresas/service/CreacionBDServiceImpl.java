package mx.com.ficachi.fch_luca_back.master.altadeempresas.service;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import mx.com.ficachi.fch_luca_back.master.altadeempresas.controller.DarDeAltaController;
import mx.com.ficachi.fch_luca_back.master.altadeempresas.entities.CentroDeCosto;
import mx.com.ficachi.fch_luca_back.master.multitenant.services.TenantService;
import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;
import java.util.stream.Collectors;

@Service
public class CreacionBDServiceImpl implements CreacionBDService {

    @Autowired
    private JdbcTemplate jdbcTemplate;
    @Autowired
    TenantService tenantService;
    @Autowired
    CentroDeCostoService centroDeCostoService;
    @Autowired
    SucursalService sucursalService;

    Logger logger = Logger.getLogger(CreacionBDServiceImpl.class.getName());

    // Método para crear una base de datos con SQL personalizado

    public void createDatabase(String dbName, String json) {
        ObjectMapper objectMapper = new ObjectMapper();
        JSONObject jsonObject = new JSONObject(json);
        try {
            // SQL para crear una base de datos
            String bd = "`" + dbName+"`";
            String createDatabaseSQL = "CREATE DATABASE IF NOT EXISTS " + bd;
            jdbcTemplate.execute(createDatabaseSQL);
            // Cambiar el esquema a la nueva base de datos
           // String useDatabaseSQL = "USE " + dbName;
            //jdbcTemplate.execute(useDatabaseSQL);
            String sentencia1 = String.format("""
                            -- MySQL dump 10.13  Distrib 8.0.33, for Win64 (x86_64)
                            --
                            -- Host: 127.0.0.1    Database: fch_luca_mofj940409t30
                            -- ------------------------------------------------------
                            -- Server version	8.0.33
                    
                            /*!40101 SET @OLD_CHARACTER_SET_CLIENT=@@CHARACTER_SET_CLIENT */;
                            /*!40101 SET @OLD_CHARACTER_SET_RESULTS=@@CHARACTER_SET_RESULTS */;
                            /*!40101 SET @OLD_COLLATION_CONNECTION=@@COLLATION_CONNECTION */;
                            /*!50503 SET NAMES utf8 */;
                            /*!40103 SET @OLD_TIME_ZONE=@@TIME_ZONE */;
                            /*!40103 SET TIME_ZONE='+00:00' */;
                            /*!40014 SET @OLD_UNIQUE_CHECKS=@@UNIQUE_CHECKS, UNIQUE_CHECKS=0 */;
                            /*!40014 SET @OLD_FOREIGN_KEY_CHECKS=@@FOREIGN_KEY_CHECKS, FOREIGN_KEY_CHECKS=0 */;
                            /*!40101 SET @OLD_SQL_MODE=@@SQL_MODE, SQL_MODE='NO_AUTO_VALUE_ON_ZERO' */;
                            /*!40111 SET @OLD_SQL_NOTES=@@SQL_NOTES, SQL_NOTES=0 */;
                    
                            --
                            -- Table structure for table `centros_de_costos`
                            --
                    
                            DROP TABLE IF EXISTS %s.`centros_de_costos`;
                            /*!40101 SET @saved_cs_client     = @@character_set_client */;
                            /*!50503 SET character_set_client = utf8mb4 */;
                            CREATE TABLE %s.`centros_de_costos` (
                              `id_centro_de_costo` int NOT NULL AUTO_INCREMENT,
                              `nombre_centro_costo` varchar(100) NOT NULL,
                              PRIMARY KEY (`id_centro_de_costo`)
                            ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='Tabla que almacenará los centros de costo de la empresa';
                            /*!40101 SET character_set_client = @saved_cs_client */;
                    
                            --
                            -- Dumping data for table `centros_de_costos`
                            --
                    
                            LOCK TABLES %s.`centros_de_costos` WRITE;
                            /*!40000 ALTER TABLE %s.`centros_de_costos` DISABLE KEYS */;
                            /*!40000 ALTER TABLE %s.`centros_de_costos` ENABLE KEYS */;
                            UNLOCK TABLES;
                    
                            --
                            -- Table structure for table `sucursales`
                            --
                    
                            DROP TABLE IF EXISTS %s.`sucursales`;
                            /*!40101 SET @saved_cs_client     = @@character_set_client */;
                            /*!50503 SET character_set_client = utf8mb4 */;
                            CREATE TABLE %s.`sucursales` (
                              `id_sucursal` int NOT NULL AUTO_INCREMENT,
                              `nombre_sucursal` varchar(100) NOT NULL,
                              PRIMARY KEY (`id_sucursal`)
                            ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='Tabla que almacenará las sucursales de la empresa ';
                            /*!40101 SET character_set_client = @saved_cs_client */;
                    
                            --
                            -- Dumping data for table `sucursales`
                            --
                    
                            LOCK TABLES %s.`sucursales` WRITE;
                            /*!40000 ALTER TABLE %s.`sucursales` DISABLE KEYS */;
                            /*!40000 ALTER TABLE %s.`sucursales` ENABLE KEYS */;
                            UNLOCK TABLES;
                    
                            --
                            -- Dumping events for database 'fch_luca_mofj940409t30'
                            --
                    
                            --
                            -- Dumping routines for database 'fch_luca_mofj940409t30'
                            --
                            /*!40103 SET TIME_ZONE=@OLD_TIME_ZONE */;
                    
                            /*!40101 SET SQL_MODE=@OLD_SQL_MODE */;
                            /*!40014 SET FOREIGN_KEY_CHECKS=@OLD_FOREIGN_KEY_CHECKS */;
                            /*!40014 SET UNIQUE_CHECKS=@OLD_UNIQUE_CHECKS */;
                            /*!40101 SET CHARACTER_SET_CLIENT=@OLD_CHARACTER_SET_CLIENT */;
                            /*!40101 SET CHARACTER_SET_RESULTS=@OLD_CHARACTER_SET_RESULTS */;
                            /*!40101 SET COLLATION_CONNECTION=@OLD_COLLATION_CONNECTION */;
                            /*!40111 SET SQL_NOTES=@OLD_SQL_NOTES */;
                    
                            -- Dump completed on 2024-10-26 10:51:52
                    
                    """, bd,bd,bd,bd,bd,bd,bd,bd,bd,bd);
            ejecutarSentenciasSql(sentencia1);
           /** tenantService.changeTenant(dbName.toLowerCase());
            centroDeCostoService.guardarJsonCentroDeCostos(json);
            sucursalService.guardarJsonSucursal(json);
            tenantService.changeTenant("fch_luca_general");**/



//           List<String> nombreCentros = objectMapper.readValue(
//                   jsonObject.getJSONArray("centro_de_costo").toString(),
//                   new TypeReference<List<String>>(){});
//            String centrosValues = nombreCentros.stream()
//                    .map(value -> String.format("('%s')", value.replace("'", "''"))) // Escapa comillas simples
//                    .collect(Collectors.joining(", "));
//            String insertarCentros = String.format("INSERT INTO %s.centros_de_costos (nombre_centro_costo) VALUES %s;", bd,centrosValues);
//            jdbcTemplate.execute(insertarCentros);
//            //-----------------------------------------------------------------
//            List<String> nombreSucursales = objectMapper.readValue(
//                    jsonObject.getJSONArray("sucursal").toString(),
//                    new TypeReference<List<String>>(){});
//            String sucursalesValues = nombreSucursales.stream()
//                    .map(value -> String.format("('%s')", value.replace("'", "''"))) // Escapa comillas simples
//                    .collect(Collectors.joining(", "));
//            String insertarSucursales = String.format(" INSERT INTO %s.`sucursales` (nombre_sucursal) VALUES %s", bd,sucursalesValues);
//            jdbcTemplate.execute(insertarSucursales);

        }catch (Exception e){
            tenantService.changeTenant("fch_luca_general");
            logger.log(Level.SEVERE,e.getMessage(),e);


        }

    }
    public void ejecutarSentenciasSql(String sqlStatements) {
        // Separar las sentencias individuales usando ';'
        String[] statements = sqlStatements.split(";");
        for (String statement : statements) {
            statement = statement.trim();
            if (!statement.isEmpty()) {
                try {
                    jdbcTemplate.execute(statement);
                } catch (Exception e) {
                    System.err.println("Error al ejecutar la sentencia SQL: " + statement);
                    System.err.println("Error: " + e.getMessage());
                    e.printStackTrace();
                }
            }
        }
    }
}
