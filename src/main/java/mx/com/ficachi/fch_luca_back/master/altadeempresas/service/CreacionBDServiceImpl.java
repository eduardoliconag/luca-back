package mx.com.ficachi.fch_luca_back.master.altadeempresas.service;

import mx.com.ficachi.fch_luca_back.master.multitenant.services.TenantService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

@Service
public class CreacionBDServiceImpl implements CreacionBDService {
    @Autowired
    private JdbcTemplate jdbcTemplate;
    @Autowired
    TenantService tenantService;

    // Método para crear una base de datos con SQL personalizado
    public void createDatabase(String dbName) {
        // SQL para crear una base de datos
        String createDatabaseSQL = "CREATE DATABASE IF NOT EXISTS " + dbName;
        jdbcTemplate.execute(createDatabaseSQL);
        // Cambiar el esquema a la nueva base de datos
        String useDatabaseSQL = "USE " + dbName;
        jdbcTemplate.execute(useDatabaseSQL);
        String sentencia1 = """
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
        -- Table structure for table `clientes`
        --
        
        DROP TABLE IF EXISTS `clientes`;
        /*!40101 SET @saved_cs_client     = @@character_set_client */;
        /*!50503 SET character_set_client = utf8mb4 */;
        CREATE TABLE `clientes` (
          `id_cliente` int NOT NULL AUTO_INCREMENT,
          `nombre_cliente` text NOT NULL,
          `estatus` tinyint NOT NULL DEFAULT '1' COMMENT 'Donde 0=Activo, 1=Inactivo',
          PRIMARY KEY (`id_cliente`)
        ) ENGINE=InnoDB AUTO_INCREMENT=3 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='Tabla que almacenará los los clientes que tengan el sistema ';
        /*!40101 SET character_set_client = @saved_cs_client */;
        
        
        --
        -- Table structure for table `empresas`
        --
        
        DROP TABLE IF EXISTS `empresas`;
        /*!40101 SET @saved_cs_client     = @@character_set_client */;
        /*!50503 SET character_set_client = utf8mb4 */;
        CREATE TABLE `empresas` (
          `id_empresa` int NOT NULL AUTO_INCREMENT,
          `id_cliente` int NOT NULL,
          `id_persona` int NOT NULL,
          `url` text NOT NULL,
          `fecha_operacion` date DEFAULT NULL COMMENT 'Fecha en la que la empresa inicio sus operaciones',
          `fecha_uso` date DEFAULT NULL COMMENT 'Fecha en la que empezo a utilizar la aplicación',
          `ejercicio_activo` int DEFAULT NULL,
          `periodo_activo` int DEFAULT NULL,
          `estatus` tinyint NOT NULL DEFAULT '1' COMMENT 'Donde 1=Activo, 0=Inactivo',
          PRIMARY KEY (`id_empresa`),
          KEY `fk_empresas_clientes1_idx` (`id_cliente`),
          KEY `fk_empresas_personas1_idx` (`id_persona`),
          CONSTRAINT `fk_empresas_clientes` FOREIGN KEY (`id_cliente`) REFERENCES `clientes` (`id_cliente`),
          CONSTRAINT `fk_empresas_personas` FOREIGN KEY (`id_persona`) REFERENCES `personas` (`id_persona`)
        ) ENGINE=InnoDB AUTO_INCREMENT=10 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='Tabla que almacenará las empresas que tengan acceso al sistema ';
        /*!40101 SET character_set_client = @saved_cs_client */;
        
        --
        -- Table structure for table `fisica`
        --
        
        DROP TABLE IF EXISTS `fisica`;
        /*!40101 SET @saved_cs_client     = @@character_set_client */;
        /*!50503 SET character_set_client = utf8mb4 */;
        CREATE TABLE `fisica` (
          `id_fisica` int NOT NULL AUTO_INCREMENT,
          `id_persona` int NOT NULL,
          `nombre` varchar(100) NOT NULL,
          `nombres` varchar(100) DEFAULT NULL,
          `primer_apellido` varchar(50) NOT NULL,
          `segundo_apellido` varchar(50) DEFAULT NULL,
          PRIMARY KEY (`id_fisica`),
          KEY `fk_fisica_personas1_idx` (`id_persona`),
          CONSTRAINT `fk_fisica_personas` FOREIGN KEY (`id_persona`) REFERENCES `personas` (`id_persona`)
        ) ENGINE=InnoDB AUTO_INCREMENT=7 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
        /*!40101 SET character_set_client = @saved_cs_client */;
        
        --
        -- Table structure for table `grupos`
        --
        
        DROP TABLE IF EXISTS `grupos`;
        /*!40101 SET @saved_cs_client     = @@character_set_client */;
        /*!50503 SET character_set_client = utf8mb4 */;
        CREATE TABLE `grupos` (
          `id_grupo` int NOT NULL AUTO_INCREMENT,
          `nombre_grupo` varchar(75) NOT NULL,
          `estatus` tinyint NOT NULL DEFAULT '1' COMMENT 'Donde 1=Activo y 0=Inactivo',
          PRIMARY KEY (`id_grupo`)
        ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='Tabla que almacenará los grupos de cada empresa';
        /*!40101 SET character_set_client = @saved_cs_client */;
        
        --
        -- Table structure for table `grupos_empresas`
        --
        
        DROP TABLE IF EXISTS `grupos_empresas`;
        /*!40101 SET @saved_cs_client     = @@character_set_client */;
        /*!50503 SET character_set_client = utf8mb4 */;
        CREATE TABLE `grupos_empresas` (
          `id_grupo_empresa` int NOT NULL AUTO_INCREMENT,
          `id_grupo` int NOT NULL COMMENT 'Relación con los grupos ubicados en la tabla "grupos"',
          `id_empresa` int NOT NULL COMMENT 'Relación con la tabla empresas',
          PRIMARY KEY (`id_grupo_empresa`),
          KEY `fk_grupos_empresas_grupos_idx` (`id_grupo`),
          KEY `fk_grupos_empresas_empresas_idx` (`id_empresa`),
          CONSTRAINT `fk_grupos_empresas_empresas` FOREIGN KEY (`id_empresa`) REFERENCES `empresas` (`id_empresa`),
          CONSTRAINT `fk_grupos_empresas_grupos` FOREIGN KEY (`id_grupo`) REFERENCES `grupos` (`id_grupo`)
        ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='Tabla que almacenará la relación entre los grupos y las empresas ';
        /*!40101 SET character_set_client = @saved_cs_client */;
        
        
        --
        -- Table structure for table `moral`
        --
        
        DROP TABLE IF EXISTS `moral`;
        /*!40101 SET @saved_cs_client     = @@character_set_client */;
        /*!50503 SET character_set_client = utf8mb4 */;
        CREATE TABLE `moral` (
          `id_moral` int NOT NULL AUTO_INCREMENT,
          `id_persona` int NOT NULL,
          `id_regimen_societario` int NOT NULL,
          `razon_social` varchar(100) NOT NULL,
          PRIMARY KEY (`id_moral`),
          KEY `fk_moral_personas1_idx` (`id_persona`),
          KEY `fk_regimenes_societario_idx` (`id_regimen_societario`),
          CONSTRAINT `fk_moral_personas` FOREIGN KEY (`id_persona`) REFERENCES `personas` (`id_persona`),
          CONSTRAINT `fk_regimenes_societario` FOREIGN KEY (`id_regimen_societario`) REFERENCES `regimenes_societario` (`id_regimen_societario`)
        ) ENGINE=InnoDB AUTO_INCREMENT=4 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
        /*!40101 SET character_set_client = @saved_cs_client */;
        
        
        --
        -- Table structure for table `personas`
        --
        
        DROP TABLE IF EXISTS `personas`;
        /*!40101 SET @saved_cs_client     = @@character_set_client */;
        /*!50503 SET character_set_client = utf8mb4 */;
        CREATE TABLE `personas` (
          `id_persona` int NOT NULL AUTO_INCREMENT,
          `tipo` enum('Física','Moral') NOT NULL,
          `rfc` char(100) NOT NULL,
          `nombre_comercial` varchar(100) DEFAULT NULL,
          `estatus` tinyint NOT NULL DEFAULT '1' COMMENT 'Donde 1=Activo y 0=Inactivo',
          PRIMARY KEY (`id_persona`)
        ) ENGINE=InnoDB AUTO_INCREMENT=10 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
        /*!40101 SET character_set_client = @saved_cs_client */;
        
        --
        -- Table structure for table `regimenes_fiscales`
        --
        
        DROP TABLE IF EXISTS `regimenes_fiscales`;
        /*!40101 SET @saved_cs_client     = @@character_set_client */;
        /*!50503 SET character_set_client = utf8mb4 */;
        CREATE TABLE `regimenes_fiscales` (
          `id_regimen_fiscal` int NOT NULL AUTO_INCREMENT,
          `id_tipo_regimen` int NOT NULL,
          `id_persona` int NOT NULL,
          PRIMARY KEY (`id_regimen_fiscal`),
          KEY `fk_regimenes_fiscales_tipos_regimenes_idx` (`id_tipo_regimen`),
          KEY `fk_regimenes_fiscales_personas_idx` (`id_persona`),
          CONSTRAINT `fk_regimenes_fiscales_personas` FOREIGN KEY (`id_persona`) REFERENCES `personas` (`id_persona`),
          CONSTRAINT `fk_regimenes_fiscales_tipos_regimenes` FOREIGN KEY (`id_tipo_regimen`) REFERENCES `tipos_regimenes` (`id_tipo_regimen`)
        ) ENGINE=InnoDB AUTO_INCREMENT=3 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='Tabla que almacenará la relación entre las personas y el tipo de regimen';
        /*!40101 SET character_set_client = @saved_cs_client */;
        
        
        --
        -- Table structure for table `regimenes_societario`
        --
        
        DROP TABLE IF EXISTS `regimenes_societario`;
        /*!40101 SET @saved_cs_client     = @@character_set_client */;
        /*!50503 SET character_set_client = utf8mb4 */;
        CREATE TABLE `regimenes_societario` (
          `id_regimen_societario` int NOT NULL AUTO_INCREMENT,
          `id_tipo_regimen_societario` int NOT NULL,
          `nombre_regimen_societario` varchar(125) NOT NULL,
          `clave` varchar(45) NOT NULL,
          PRIMARY KEY (`id_regimen_societario`),
          KEY `fk_regimenes_societario_tipos_regimenes_societario1_idx` (`id_tipo_regimen_societario`),
          CONSTRAINT `fk_regimenes_societario_tipos_regimenes_societario` FOREIGN KEY (`id_tipo_regimen_societario`) REFERENCES `tipos_regimenes_societario` (`id_tipo_regimen_societario`)
        ) ENGINE=InnoDB AUTO_INCREMENT=34 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='Tabla que almacenará la relación de los subtipos de regimenes societarios con el tipo';
        /*!40101 SET character_set_client = @saved_cs_client */;
        
        --
        -- Dumping data for table `regimenes_societario`
        --
        
        LOCK TABLES `regimenes_societario` WRITE;
        /*!40000 ALTER TABLE `regimenes_societario` DISABLE KEYS */;
        INSERT INTO `regimenes_societario` VALUES 
        (1,1,'Sociedad en Nombre Colectivo','SNC'),
        (2,1,'Sociedad en Nombre Colectivo de Capital Variable','SNC de CV'),
        (3,1,'Sociedad en Comandita Simple','SCS'),
        (4,1,'Sociedad en Comandita Simple de Capital Variable','SCS de CV'),
        (5,1,'Sociedad de Responsabilidad Limitada','S de RL'),
        (6,1,'Sociedad de Responsabilidad Limitada de Capital Variable','S de RL de CV'),
        (7,1,'Sociedad Anónima','SA'),(8,1,'Sociedad Anónima de Capital Variable','SA de CV'),
        (9,1,'Sociedad en Comandita por Acciones','SCA'),
        (10,1,'Sociedad en Comandita por Acciones de Capital Variable','SCA de CV'),
        (11,1,'Sociedad por Acciones Simplificada','SAS'),
        (12,1,'Sociedad por Acciones Simplificada de Capital Variable','SAS de CV'),
        (13,1,'Asociación en Participación','A en P'),
        (14,2,'Sociedad Cooperativa de Consumidores de Bienes y/o Servicios','SCCBS'),
        (15,2,'Sociedad Cooperativa de Productores de Bienes y/o Servicios','SCPBS'),
        (16,2,'Sociedad Cooperativa de Ahorro y Préstamo','SCAYP'),(17,3,'Sociedad Civil','SC'),
        (18,3,'Asociación Civil','AC'),(19,4,'Sociedad Anónima Promotora de Inversión','SAPI'),
        (20,4,'Sociedad Anónima Promotora de Inversión de Capital Variable','SAPI de CV'),
        (21,4,'Sociedad Anónima Promotora de Inversión Bursátil','SAPIB'),
        (22,4,'Sociedad Anónima Promotora de Inversión Bursátil de Capital Variable','SAPIB de CV'),
        (23,4,'Sociedad Anónima Bursátil','SAB'),
        (24,4,'Sociedad Anónima Bursátil de Capital Variable','SAB de CV'),
        (25,5,'Asociación Rural de Interés Colectivo','ARIC'),
        (26,5,'Sociedad de Producción Rural Limitada','SPR L'),
        (27,5,'Sociedad de Producción Rural Ilimitada','SPR I'),
        (28,5,'Sociedad de Producción Rural Suplementada','SPR S'),
        (29,6,'Asociación Religiosa','AR'),
        (30,7,'Institución de Asistencia Privada','IAP');
        /*!40000 ALTER TABLE `regimenes_societario` ENABLE KEYS */;
        UNLOCK TABLES;
        
        --
        -- Table structure for table `tipos_regimenes`
        --
        
        DROP TABLE IF EXISTS `tipos_regimenes`;
        /*!40101 SET @saved_cs_client     = @@character_set_client */;
        /*!50503 SET character_set_client = utf8mb4 */;
        CREATE TABLE `tipos_regimenes` (
          `id_tipo_regimen` int NOT NULL AUTO_INCREMENT,
          `regimen_fiscal` char(5) CHARACTER SET utf8mb3 COLLATE utf8mb3_bin DEFAULT NULL,
          `nombre_tipo` varchar(100) CHARACTER SET utf8mb3 COLLATE utf8mb3_bin DEFAULT NULL,
          `tipo` tinyint DEFAULT '0' COMMENT '1 PF, 2 PM, 3 AMBOS',
          `estatus` tinyint NOT NULL DEFAULT '1' COMMENT 'Donde 1=Vigente y 0=No Vigente',
          PRIMARY KEY (`id_tipo_regimen`)
        ) ENGINE=InnoDB AUTO_INCREMENT=24 DEFAULT CHARSET=utf8mb3 COLLATE=utf8mb3_bin COMMENT='Tabla que almacenará las lista de los regimenes fiscales para personas físicas y morales ';
        /*!40101 SET character_set_client = @saved_cs_client */;
        
        --
        -- Dumping data for table `tipos_regimenes`
        --
        
        LOCK TABLES `tipos_regimenes` WRITE;
        /*!40000 ALTER TABLE `tipos_regimenes` DISABLE KEYS */;
        INSERT INTO `tipos_regimenes` VALUES 
        (1,'605','Sueldos y Salarios e Ingresos Asimilados a Salarios ',1,1),
        (2,'606','Arrendamiento',1,1),
        (3,'608','Demás Ingresos',1,1),
        (4,'611','Ingresos por Dividendos (Socios y Accionistas)',1,1),
        (5,'612','Personas Físicas con Actividades Empresariales y Profesionales ',1,1),
        (6,'614','Ingresos por Intereses',1,1),(7,'616','Sin Obligaciones Fiscales',1,1),
        (8,'621','Incorporación Fiscal',1,1),
        (9,'629','De los Regímenes Fiscales Preferentes y de las Empresas Multinacionales',1,0),
        (10,'630','Enajenación de Acciones en Bolsa de Valores',1,0),
        (11,'615','Régimen de los Ingresos por Obtención de Premios',1,1),
        (12,'601','General de Ley Personas Morales',2,1),
        (13,'603','Personas Morales con Fines no Lucrativos ',2,1),
        (14,'620','Sociedades Cooperativas de Producción que Optan por Diferir sus Ingresos',2,1),
        (15,'623','Opcional para Grupos de Sociedades ',2,1),(16,'624','Coordinados',2,1),
        (17,'628','Hidrocarburos',2,0),
        (18,'607','Régimen de Enajenación o Adquisición de Bienes',1,1),
        (19,'609','Consolidación',2,0),
        (20,'610','Residentes en el Extranjero sin Establecimiento Permanente en México',3,1),
        (21,'622','Actividades Agrícolas, Ganaderas, Silvícolas y Pesqueras ',2,1),
        (22,'625','Régimen de las Actividades Empresariales con ingresos a través de Plataformas Tecnológicas',1,1),
        (23,'626','Régimen Simplificado de Confianza',3,1);
        /*!40000 ALTER TABLE `tipos_regimenes` ENABLE KEYS */;
        UNLOCK TABLES;
        
        --
        -- Table structure for table `tipos_regimenes_societario`
        --
        
        DROP TABLE IF EXISTS `tipos_regimenes_societario`;
        /*!40101 SET @saved_cs_client     = @@character_set_client */;
        /*!50503 SET character_set_client = utf8mb4 */;
        CREATE TABLE `tipos_regimenes_societario` (
          `id_tipo_regimen_societario` int NOT NULL AUTO_INCREMENT,
          `nombre_tipo` varchar(125) NOT NULL,
          PRIMARY KEY (`id_tipo_regimen_societario`)
        ) ENGINE=InnoDB AUTO_INCREMENT=9 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='Tabla que almacenará los tipos de regimenes societarios';
        /*!40101 SET character_set_client = @saved_cs_client */;
        
        --
        -- Dumping data for table `tipos_regimenes_societario`
        --
        
        LOCK TABLES `tipos_regimenes_societario` WRITE;
        /*!40000 ALTER TABLE `tipos_regimenes_societario` DISABLE KEYS */;
        INSERT INTO `tipos_regimenes_societario` VALUES 
        (1,'Especies de Sociedades Previstas en Ley General de Sociedades Mercantiles'),
        (2,'Ley General de Sociedades Cooperativas'),
        (3,'Código Civil Federal'),
        (4,'Ley del Mercado De Valores'),
        (5,'Ley Agraria'),
        (6,'Ley de Asociaciones Religiosas y Culto Público'),
        (7,'Ley de Instituciones de Beneficencia Privada Para El Estado De Veracruz De Ignacio De La Llave'),
        (8,'Ley General de Títulos y Operaciones de Crédito');
        /*!40000 ALTER TABLE `tipos_regimenes_societario` ENABLE KEYS */;
        UNLOCK TABLES;
        
        --
        -- Table structure for table `usuario_general`
        --
        
        DROP TABLE IF EXISTS `usuario_general`;
        /*!40101 SET @saved_cs_client     = @@character_set_client */;
        /*!50503 SET character_set_client = utf8mb4 */;
        CREATE TABLE `usuario_general` (
          `id_usuario_general` int NOT NULL AUTO_INCREMENT,
          `id_cliente` int NOT NULL COMMENT 'Relación con la tabla clientes, para determinar el total de usuarios que están relacionados.',
          `nombre` varchar(255) NOT NULL,
          `nombres` varchar(255) DEFAULT NULL COMMENT 'Campo que se utiliza para asignar cuando el usuario tiene más de un nombre',
          `primer_apellido` varchar(255) NOT NULL,
          `segundo_apellido` varchar(255) DEFAULT NULL,
          `correo` varchar(255) NOT NULL,
          `password` varchar(255) NOT NULL,
          `codigo_acceso` varchar(7) DEFAULT NULL,
          `ultima_conexion` varchar(50) DEFAULT NULL,
          `estatus` tinyint NOT NULL DEFAULT '1' COMMENT 'Donde 1=Activo y 0=Inactivo',
          `tipo_usuario` ENUM('Fábrica', 'Colaborador', 'Cliente') NOT NULL COMMENT 'Tipo de usuario que puede ser Fábrica, Colaborador o Cliente',
          `permisos` JSON NOT NULL COMMENT 'Permisos asociados al usuario en formato JSON',
          PRIMARY KEY (`id_usuario_general`),
          KEY `fk_usuario_general_clientes_idx` (`id_cliente`),
          CONSTRAINT `fk_usuario_general_clientes` FOREIGN KEY (`id_cliente`) REFERENCES `clientes` (`id_cliente`)
        ) ENGINE=InnoDB AUTO_INCREMENT=18 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='Tabla que almacenará los datos generales de los usuarios';
        /*!40101 SET character_set_client = @saved_cs_client */;
        
        
        --
        -- Table structure for table `usuarios_empresas`
        --
        
        DROP TABLE IF EXISTS `usuarios_empresas`;
        /*!40101 SET @saved_cs_client     = @@character_set_client */;
        /*!50503 SET character_set_client = utf8mb4 */;
        CREATE TABLE `usuarios_empresas` (
          `id_usuario_empresa` int NOT NULL AUTO_INCREMENT,
          `id_usuario_general` int NOT NULL,
          `id_empresa` int DEFAULT NULL,
          `estatus` tinyint NOT NULL DEFAULT '1' COMMENT 'Donde 1=Activo y 0=Inactivo',
          PRIMARY KEY (`id_usuario_empresa`),
          KEY `fk_usuarios_empresas_usuario_general_idx` (`id_usuario_general`),
          KEY `fk_usuarios_empresas_empresas1_idx` (`id_empresa`),
          CONSTRAINT `fk_usuarios_empresas_empresas` FOREIGN KEY (`id_empresa`) REFERENCES `empresas` (`id_empresa`),
          CONSTRAINT `fk_usuarios_empresas_usuario_general` FOREIGN KEY (`id_usuario_general`) REFERENCES `usuario_general` (`id_usuario_general`)
        ) ENGINE=InnoDB AUTO_INCREMENT=14 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='Tabla que almacenará la relación entre el usuario general y la empresa';
        """;
        ejecutarSentenciasSql(sentencia1);
        tenantService.changeTenant("fch_luca_general");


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
