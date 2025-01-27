package mx.com.ficachi.fch_luca_back.master.altadeempresas.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import mx.com.ficachi.fch_luca_back.master.multitenant.services.TenantService;
import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

import java.util.logging.Level;
import java.util.logging.Logger;

@Service
public class CreacionBDServiceImpl implements CreacionBDService {

    @Autowired
    private JdbcTemplate jdbcTemplate;
    @Autowired
    TenantService tenantService;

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
                            -- Table structure for table `archivos`
                            --
                            
                            DROP TABLE IF EXISTS %s.`archivos`;
                            /*!40101 SET @saved_cs_client     = @@character_set_client */;
                            /*!50503 SET character_set_client = utf8mb4 */;
                            CREATE TABLE %s.`archivos` (
                              `id_archivo` int NOT NULL AUTO_INCREMENT,
                              `nombre` varchar(255) NOT NULL,
                              `ruta` varchar(255) NOT NULL COMMENT 'Ruta del servidor donde se guardarán los archivos',
                              PRIMARY KEY (`id_archivo`)
                            ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='Tabla donde se almacenarán los archivos que se carguen en el submódulo Información Adicional 	';
                            /*!40101 SET character_set_client = @saved_cs_client */;
                            
                            --
                            -- Dumping data for table `archivos`
                            --
                            
                            LOCK TABLES %s.`archivos` WRITE;
                            /*!40000 ALTER TABLE %s.`archivos` DISABLE KEYS */;
                            /*!40000 ALTER TABLE %s.`archivos` ENABLE KEYS */;
                            UNLOCK TABLES;
                            
                            --
                            -- Table structure for table `bancos_empresa`
                            --
                            
                            DROP TABLE IF EXISTS %s.`bancos_empresa`;
                            /*!40101 SET @saved_cs_client     = @@character_set_client */;
                            /*!50503 SET character_set_client = utf8mb4 */;
                            CREATE TABLE %s.`bancos_empresa` (
                              `id_banco_empresa` int NOT NULL AUTO_INCREMENT,
                              `nombre` varchar(255) NOT NULL,
                              `razon_social` varchar(255) DEFAULT NULL,
                              PRIMARY KEY (`id_banco_empresa`)
                            ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='Tabla que almacenará los bancos creados por le usuario.';
                            /*!40101 SET character_set_client = @saved_cs_client */;
                            
                            --
                            -- Dumping data for table `bancos_empresa`
                            --
                            
                            LOCK TABLES %s.`bancos_empresa` WRITE;
                            /*!40000 ALTER TABLE %s.`bancos_empresa` DISABLE KEYS */;
                            /*!40000 ALTER TABLE %s.`bancos_empresa` ENABLE KEYS */;
                            UNLOCK TABLES;
                            
                            --
                            -- Table structure for table `catalogo_cfdi`
                            --
                            
                            DROP TABLE IF EXISTS %s.`catalogo_cfdi`;
                            /*!40101 SET @saved_cs_client     = @@character_set_client */;
                            /*!50503 SET character_set_client = utf8mb4 */;
                            CREATE TABLE %s.`catalogo_cfdi` (
                              `id_catalogo_cfdi` char(36) NOT NULL COMMENT 'uuid : Identificador Universalmente Unico',
                              `estatus` tinyint NOT NULL COMMENT '0 = Cancelado, 1 = Vigente - Por defecto los carga vigentes',
                              PRIMARY KEY (`id_catalogo_cfdi`)
                            ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='En esta tabla se guarda el XML una vez que se carga en el Almacén Digital ';
                            /*!40101 SET character_set_client = @saved_cs_client */;
                            
                            --
                            -- Dumping data for table `catalogo_cfdi`
                            --
                            
                            LOCK TABLES %s.`catalogo_cfdi` WRITE;
                            /*!40000 ALTER TABLE %s.`catalogo_cfdi` DISABLE KEYS */;
                            /*!40000 ALTER TABLE %s.`catalogo_cfdi` ENABLE KEYS */;
                            UNLOCK TABLES;
                            
                            --
                            -- Table structure for table `centros_de_costos`
                            --
                            
                            DROP TABLE IF EXISTS %s.`centros_de_costos`;
                            /*!40101 SET @saved_cs_client     = @@character_set_client */;
                            /*!50503 SET character_set_client = utf8mb4 */;
                            CREATE TABLE %s.`centros_de_costos` (
                              `id_centro_de_costo` int NOT NULL AUTO_INCREMENT,
                              `categoria_superior` int DEFAULT NULL,
                              `nombre` varchar(75) DEFAULT NULL,
                              `nivel` int DEFAULT NULL,
                              PRIMARY KEY (`id_centro_de_costo`)
                            ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='Tabla que almacenará los centros de costos que serán utilizados por la empresa';
                            /*!40101 SET character_set_client = @saved_cs_client */;
                            
                            --
                            -- Dumping data for table `centros_de_costos`
                            --
                            
                            LOCK TABLES %s.`centros_de_costos` WRITE;
                            /*!40000 ALTER TABLE %s.`centros_de_costos` DISABLE KEYS */;
                            /*!40000 ALTER TABLE %s.`centros_de_costos` ENABLE KEYS */;
                            UNLOCK TABLES;
                            
                            --
                            -- Table structure for table `cuentas_bancarias`
                            --
                            
                            DROP TABLE IF EXISTS %s.`cuentas_bancarias`;
                            /*!40101 SET @saved_cs_client     = @@character_set_client */;
                            /*!50503 SET character_set_client = utf8mb4 */;
                            CREATE TABLE %s.`cuentas_bancarias` (
                              `id_cuenta_bancaria` int NOT NULL AUTO_INCREMENT,
                              `id_banco` int DEFAULT NULL COMMENT 'Camnpo con fk a tabla bancos',
                              `id_banco_empresa` int DEFAULT NULL COMMENT 'Camnpo con fk a tabla bancos_empresa',
                              `alias` varchar(80) NOT NULL,
                              `cuenta_bancaria` char(20) NOT NULL,
                              PRIMARY KEY (`id_cuenta_bancaria`),
                              KEY `fk_cuentas_bancarias_bancos_empresa_idx` (`id_banco_empresa`),
                              CONSTRAINT `fk_cuentas_bancarias_bancos_empresa` FOREIGN KEY (`id_banco_empresa`) REFERENCES `bancos_empresa` (`id_banco_empresa`)
                            ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='Tabla que almacenará las cuentas bancarias de la empresa';
                            /*!40101 SET character_set_client = @saved_cs_client */;
                            
                            --
                            -- Dumping data for table `cuentas_bancarias`
                            --
                            
                            LOCK TABLES %s.`cuentas_bancarias` WRITE;
                            /*!40000 ALTER TABLE %s.`cuentas_bancarias` DISABLE KEYS */;
                            /*!40000 ALTER TABLE %s.`cuentas_bancarias` ENABLE KEYS */;
                            UNLOCK TABLES;
                            
                            --
                            -- Table structure for table `datos_cfdi_xml`
                            --
                            
                            DROP TABLE IF EXISTS %s.`datos_cfdi_xml`;
                            /*!40101 SET @saved_cs_client     = @@character_set_client */;
                            /*!50503 SET character_set_client = utf8mb4 */;
                            CREATE TABLE %s.`datos_cfdi_xml` (
                              `id_dato_cfdi_xml` int NOT NULL AUTO_INCREMENT,
                              `id_catalogo_cfdi` char(36) NOT NULL COMMENT 'uuid : Identificador Universalmente Unico',
                              `id_moneda` char(5) NOT NULL,
                              `id_forma_pago` char(5) DEFAULT NULL,
                              `id_archivo` int NOT NULL,
                              `id_usuario_general` int NOT NULL COMMENT 'responsable de creacion de datos',
                              `fecha_timbrado` datetime NOT NULL,
                              `fecha_alta` datetime NOT NULL COMMENT 'fecha de alta de datos para el cfdi',
                              `RFC_emisor` char(13) NOT NULL,
                              `RFC_receptor` char(13) NOT NULL,
                              `total` decimal(24,6) NOT NULL,
                              `estatus_sat` tinyint NOT NULL COMMENT 'Estatus Oficial del SAT donde:1= Vigente, 0=Cancelado',
                              `estatus` tinyint NOT NULL DEFAULT '0' COMMENT 'Estatus que tiene el XML en el ERP donde: 0=Cancelado, 1=Vigente, 2=Descartado ',
                              `serie` char(25) DEFAULT NULL,
                              `folio` char(40) DEFAULT NULL,
                              `tipo_comprobante` enum('I','E','P','N','T') DEFAULT NULL,
                              `metodo_pago` enum('PUE','PPD') DEFAULT NULL,
                              `subtotal` decimal(24,6) DEFAULT NULL,
                              `impuestos_retenido` decimal(24,6) DEFAULT NULL,
                              `impuestos_trasladado` decimal(24,6) DEFAULT NULL,
                              `impuestos_trasladado_local` decimal(24,6) DEFAULT NULL,
                              `impuestos_retenido_local` decimal(24,6) DEFAULT NULL,
                              `descuento` decimal(24,6) DEFAULT NULL,
                              PRIMARY KEY (`id_dato_cfdi_xml`),
                              KEY `fk_datos_cfdi_xml_catalogo_cfdi1_idx` (`id_catalogo_cfdi`),
                              KEY `fk_datos_cfdi_xml_archivos1_idx` (`id_archivo`),
                              CONSTRAINT `fk_datos_cfdi_xml_archivos1` FOREIGN KEY (`id_archivo`) REFERENCES `archivos` (`id_archivo`),
                              CONSTRAINT `fk_datos_cfdi_xml_catalogo_cfdi1` FOREIGN KEY (`id_catalogo_cfdi`) REFERENCES `catalogo_cfdi` (`id_catalogo_cfdi`)
                            ) ENGINE=InnoDB AUTO_INCREMENT=926 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='Tabla donde se guardan los datos completos del XML';
                            /*!40101 SET character_set_client = @saved_cs_client */;
                            
                            --
                            -- Dumping data for table `datos_cfdi_xml`
                            --
                            
                            LOCK TABLES %s.`datos_cfdi_xml` WRITE;
                            /*!40000 ALTER TABLE %s.`datos_cfdi_xml` DISABLE KEYS */;
                            /*!40000 ALTER TABLE %s.`datos_cfdi_xml` ENABLE KEYS */;
                            UNLOCK TABLES;
                            
                            --
                            -- Table structure for table `jerarquia_cfdi`
                            --
                            
                            DROP TABLE IF EXISTS %s.`jerarquia_cfdi`;
                            /*!40101 SET @saved_cs_client     = @@character_set_client */;
                            /*!50503 SET character_set_client = utf8mb4 */;
                            CREATE TABLE %s.`jerarquia_cfdi` (
                              `id_jerarquia_cfdi` int NOT NULL AUTO_INCREMENT,
                              `id_catalogo_cfdi` char(36) NOT NULL COMMENT 'uuid : Identificador Universalmente Unico',
                              `id_catalogo_cfdi_superior` char(36) NOT NULL COMMENT 'uuid : Identificador Universalmente Unico',
                              `id_tipo_relacion_cfdi` char(11) NOT NULL,
                              PRIMARY KEY (`id_jerarquia_cfdi`),
                              KEY `fk_catalogo_cfdi_has_catalogo_cfdi_catalogo_cfdi2_idx` (`id_catalogo_cfdi_superior`),
                              KEY `fk_catalogo_cfdi_has_catalogo_cfdi_catalogo_cfdi1_idx` (`id_catalogo_cfdi`),
                              KEY `fk_jerarquia_cfdi_tipos_relacion_cfdi1_idx` (`id_tipo_relacion_cfdi`),
                              CONSTRAINT `fk_catalogo_cfdi_has_catalogo_cfdi_catalogo_cfdi1` FOREIGN KEY (`id_catalogo_cfdi`) REFERENCES `catalogo_cfdi` (`id_catalogo_cfdi`),
                              CONSTRAINT `fk_catalogo_cfdi_has_catalogo_cfdi_catalogo_cfdi2` FOREIGN KEY (`id_catalogo_cfdi_superior`) REFERENCES `catalogo_cfdi` (`id_catalogo_cfdi`),
                              CONSTRAINT `fk_jerarquia_cfdi_tipos_relacion_cfdi1` FOREIGN KEY (`id_tipo_relacion_cfdi`) REFERENCES `tipos_relacion_cfdi` (`id_tipo_relacion_cfdi`)
                            ) ENGINE=InnoDB AUTO_INCREMENT=183 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
                            /*!40101 SET character_set_client = @saved_cs_client */;
                            
                            --
                            -- Dumping data for table `jerarquia_cfdi`
                            --
                            
                            LOCK TABLES %s.`jerarquia_cfdi` WRITE;
                            /*!40000 ALTER TABLE %s.`jerarquia_cfdi` DISABLE KEYS */;
                            /*!40000 ALTER TABLE %s.`jerarquia_cfdi` ENABLE KEYS */;
                            UNLOCK TABLES;
                            
                            --
                            -- Table structure for table `partes_relacionadas`
                            --
                            
                            DROP TABLE IF EXISTS %s.`partes_relacionadas`;
                            /*!40101 SET @saved_cs_client     = @@character_set_client */;
                            /*!50503 SET character_set_client = utf8mb4 */;
                            CREATE TABLE %s.`partes_relacionadas` (
                              `id_parte_relacionada` int NOT NULL AUTO_INCREMENT,
                              `tipo_persona` enum('Física','Moral') NOT NULL,
                              `nombre` varchar(60) DEFAULT NULL,
                              `nombres` varchar(80) DEFAULT NULL,
                              `primer_apellido` varchar(55) DEFAULT NULL,
                              `segundo_apellido` varchar(55) DEFAULT NULL,
                              `id_regimen_societario` int DEFAULT NULL,
                              `razon_social` varchar(100) DEFAULT NULL,
                              `rfc` varchar(100) DEFAULT NULL COMMENT 'Rfc 4 letras persona fisica, 6 dig fecha, 3 caracteres Homonimo 3 letras persona moral, 6 dig fecha, 3 caracteres  Homonimo',
                              PRIMARY KEY (`id_parte_relacionada`)
                            ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='Tabla que almacenará las partes relacionadas que estan con la empresa';
                            /*!40101 SET character_set_client = @saved_cs_client */;
                            
                            --
                            -- Dumping data for table `partes_relacionadas`
                            --
                            
                            LOCK TABLES %s.`partes_relacionadas` WRITE;
                            /*!40000 ALTER TABLE %s.`partes_relacionadas` DISABLE KEYS */;
                            /*!40000 ALTER TABLE %s.`partes_relacionadas` ENABLE KEYS */;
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
                              `codigo_postal` int NOT NULL,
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
                            /*!40103 SET TIME_ZONE=@OLD_TIME_ZONE */;
                            
                            /*!40101 SET SQL_MODE=@OLD_SQL_MODE */;
                            /*!40014 SET FOREIGN_KEY_CHECKS=@OLD_FOREIGN_KEY_CHECKS */;
                            /*!40014 SET UNIQUE_CHECKS=@OLD_UNIQUE_CHECKS */;
                            /*!40101 SET CHARACTER_SET_CLIENT=@OLD_CHARACTER_SET_CLIENT */;
                            /*!40101 SET CHARACTER_SET_RESULTS=@OLD_CHARACTER_SET_RESULTS */;
                            /*!40101 SET COLLATION_CONNECTION=@OLD_COLLATION_CONNECTION */;
                            /*!40111 SET SQL_NOTES=@OLD_SQL_NOTES */;
                            
                            -- Dump completed on 2025-01-25 11:24:10

                    """, bd,bd,bd,bd,bd,bd,bd,bd,bd,bd,bd,bd,bd,bd,bd,bd,bd,bd,bd,bd,bd,bd,bd,bd,bd,bd,bd,bd,bd,bd,bd,
                    bd,bd,bd,bd,bd,bd,bd,bd,bd,bd,bd,bd,bd,bd);
            ejecutarSentenciasSql(sentencia1);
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
