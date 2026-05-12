package mx.com.ficachi.fch_luca_back.master.seleccionempresa.utilities;

import java.util.Map;
import java.util.Set;

/**
 * Clase que solo tiene Constantes para tener un código limpio y uniforme.
 */
public final class Constantes {

    // CODIGOS PARA EL ESTATUS DE LAS RESPUESTAS DE LAS APIs.
    public static final int CODIGO_SNPERMISOS = -1;
    public static final int CODIGO_EXITO = 0;
    public static final int CODIGO_VACIO = 1;
    public static final int CODIGO_SNFORMATO = 2;
    public static final int CODIGO_EXISTENTE = 3;
    public static final int CODIGO_SNCOINCIDENCIAS = 4;
    public static final int CODIGO_ERRORINESPERADO = 5;
    public static final int CODIGO_SNCOINCIDENCIASREDIS = 6;
    public static final int CODIGO_MULTIESTADO = 7;

    // MENSAJES PARA EL ESTATUS DE LAS RESPUESTAS DE LAS APIs
    public static final String MENSAJE_EXITO = "Operación realizada con éxito.";
    public static final String MENSAJE_VACIO = "La solicitud contiene campos obligatorios vacíos o nulos.";
    public static final String MENSAJE_SNFORMATO = "El formato de los datos proporcionados es incorrecto.";
    public static final String MENSAJE_EXISTENTE = "El registro que intenta crear ya existe.";
    public static final String MENSAJE_SNCOINCIDENCIAS = "No se encontraron coincidencias para su búsqueda.";
    public static final String MENSAJE_ERRORINESPERADO = "Ocurrió un error inesperado en el servidor.";
    public static final String MENSAJE_SNCOINCIDENCIASREDIS = "No se encontraron datos en la sesión temporal.";
    public static final String MENSAJE_SNPERMISOS = "No cuenta con los permisos necesarios para realizar esta acción.";
    public static final String MENSAJE_CONEXCEPCION = "Ocurrió un error inesperado: %s";

    public static final String MENSAJE_MULTIESTADO = "Algunos registros fallaron.";

    // Llaves usadas en las respuestas de las APIs.
    public static final String KEY_ERROR = "error";
    public static final String KEY_DETALLE_ERROR = "detalle_error";
    public static final String KEY_ERROR_JWT = "errorjwt";
    public static final String KEY_ESTATUS = "estatus";
    public static final String KEY_INVALIDO = "invalidos";
    public static final String KEY_MENSAJE = "mensaje";
    public static final String KEY_NODEPATH = "NODE_PATH";
    public static final String KEY_NOMBREARCHIVO = "nombre_archivo";
    public static final String KEY_PERMISOS = "permisos";
    public static final String KEY_TIPO = "tipoUsuario";
    public static final String KEY_RESULTADO = "resultado";
    public static final String KEY_TOKENTEMPORAL = "tokentemporal";
    public static final String KEY_TOKENPRINCIPAL = "tokenprincipal";
    public static final String KEY_TOKENPRINCIPAL_TIME = "tokenprincipaltime";
    public static final String KEY_TOKENRECUPERACION = "tokenrecuperacion";
    public static final String KEY_VALIDO = "validos";
    public static final String KEY_PROPIEDAD = "propiedad";
    public static final String KEY_TOTALVALIDOS = "totalValidos";
    public static final String KEY_TOTALINVALIDOS = "totalInvalidos";
    public static final String KEY_TOTALPROCESADOS = "totalProcesados";
    public static final String KEY_TTLMAIN = "TTL_MAIN";

    // Mensajes predeterminados para las respuestas de las APIs.
    public static final String MENSAJE_ERROR = "ERROR";

    //Etiquetas para los Tokens.
    public static final String TOKEN_TEMPORAL = "LUCA_SESSION_TOKEN";
    public static final String TOKEN_MAIN = "MAIN_TOKEN";
    public static final String TOKEN_FUSION = "FUSION_TOKEN";
    public static final String TOKEN_RECUPERACION = "RECUPERACION_TOKEN";

    //Etiquetas para los Headers.
    public static final String HEADER_ATTACHMENT_FILENAME = "attachment; filename=\"";
    public static final String HEADER_ATTACHMENT = "attachment";
    public static final String SWAGGER_REFERER_FRAGMENT = "/swagger-ui/";

    // Mensajes de loggers.
    public static final String LOGGER_EXPORTACIONCORRECTA = "Archivo exportado exitosamente en {}";
    public static final String LOGGER_ERROR_GUARDADODEEXPORTACION = "Error al guardar el archivo exportado: {}";
    public static final String LOGGER_ERROR_GUARDADODETEMPORAL = "Error al guardar el archivo Temporal: %s";
    public static final String LOGGER_ERROR_SNFORMATOJSON = "Un valor no cumple con el valor JSON esperado: %s";
    public static final String LOGGER_ERROR_IOBOT = "Error durante la ejecución del bot (%s): %s";
    public static final String LOGGER_ERROR_INTERRUPCIONBOT = "El bot (%s) se detuvo: %s";
    public static final String LOGGER_ERROR_NOCONTROLADOBOT = "Error no controlado en el bot (%s): %s";
    public static final String LOGGER_ERROR_PARSEARVALORESREDIS = "Error al parsear valores de Redis.";
    public static final String LOGGER_ERROR_FORMATOREDIS = "Formato inesperado en Redis.";
    public static final String LOGGER_ERROR_AVANCEREDIS = "No se encontró información de avance.";
    public static final String LOGGER_ERROR_DETENERBOTNOPROPIO = "El usuario {0} intento detener el bot {1}.";
    public static final String LOGGER_ERROR_SUBIDACFDI = "Error en el guardado de CFDI (%s) : %s";

    // Mensajes de error.
    public static final String MENSAJE_ERROR_RUTACONTENEDOR = "Falló al crear la ruta contenedora.";
    public static final String MENSAJE_ERROR_SUBIDADEARCHIVO = "Falló en la subida del archivo: ";
    public static final String MENSAJE_ERROR_SUBIDACFDI = "Error en el guardado de CFDI (%s) : %s";
    public static final String MENSAJE_ERROR_IDFECHA = "El número del mes debe estar entre 1 y 12.";
    public static final String MENSAJE_ERROR_NOEXISTEHOJAPLANTILLA = "La hoja 'Empresas' no existe en el archivo.";
    public static final String MENSAJE_ERROR_PROCESADODEARCHIVO = "Error al procesar el archivo: ";
    public static final String MENSAJE_ERROR_AUTENTICACION = "Falló la autenticación, por favor revisa tu correo y contraseña.";
    public static final String MENSAJE_ERROR_FORMATOJSON = "Formato de JSON inválido.";
    public static final String MENSAJE_ERROR_NOCONTROLADO = "Error inesperado: %s";
    public static final String MENSAJE_ERROR_SERVIDOR =  "Error interno del servidor: ";
    public static final String MENSAJE_ERROR_GENERARTOKEN = "No se logró generar el token, tienes que iniciar sesión.";
    public static final String MENSAJE_ERROR_VALIDARTOKENS = "Formato del Token Fusion invalido, sesión no válida.";
    public static final String MENSAJE_ERROR_VALIDARTOKENS_FUSION = "Token fusion vacío, sesión no válida.";
    public static final String MENSAJE_ERROR_VALIDARROKENS_RECONEXION = "Valores inválidos, reconexión no válida.";
    public static final String MENSAJE_ERROR_IPDISTINTA = "No se encuentra en una IP registrada, cerrando sesión.";
    public static final String MENSAJE_ERROR_TOKENAUTENTICACION = "El token de autenticación es invalido.";
    public static final String MENSAJE_ERROR_TOKENEXISTENTE = "El token aún es valido";
    public static final String MENSAJE_ERROR_CREARBOT = "No se pudo crear el bot.";
    public static final String MENSAJE_ERROR_BOT = "El bot no concluyo su proceso";
    public static final String MENSAJE_ERROR_ERRORGENERAL = "Error inesperado dentro del Portal del SAT. Inténtelo nuevamente.";
    public static final String MENSAJE_ERROR_ERROR_GENERAR_ARCHIVO = "Error al generar el Archivo: %s. Inténtelo nuevamente.";
    public static final String MENSAJE_ERROR_RECIBIRARCHIVOS = "No se recibieron archivos.";
    public static final String MENSAJE_ERROR_PERIODO = "Error en el periodo.";
    public static final String MENSAJE_ERROR_EJERCICIO = "Error en el ejercicio.";
    public static final String MENSAJE_ERROR_CARACTERESESPECIALES = "El nombre del archivo no debe contener caracteres especiales.";
    public static final String MENSAJE_ERROR_EXISTENCIABOT = "El bot no se encontró.";
    public static final String MENSAJE_ERROR_DETENERBOTNOPROPIETARIO = "Solo el creador del bot puede detenerlo.";
    public static final String MENSAJE_ERROR_SUBIDACFDIS = "Ocurrió un error al subir los CFDIs.";
    public static final String MENSAJE_ERROR_ARCHIVOVACIO = "El archivo no se recibió correctamente.";
    public static final String MENSAJE_ERROR_PERMISOS = "El usuario no cuenta con los permisos para realizar esta acción.";
    public static final String MENSAJE_ERROR_LIMITE_SESIONES= "Se ha alcanzado el límite de sesiones activas.";
    public static final String MENSAJE_ERROR_SIN_INCIDENCIAS= "No se encontraron incidencias.";
    public static final String MENSAJE_ERROR_LEER_INPUT_STREAM= "No se pudieron leer todos los bytes del InputStream.";
    public static final String MENSAJE_ERROR_JSON_INVALIDO= "Formato de JSON inválido.";
    public static final String MENSAJE_ERROR_JSON_PETICION= "Error de JSON en la petición: {}";
    public static final String MENSAJE_ERROR_USUARIO_NO_ACTIVO= "El usuario no se encuentra loggeado.";
    public static final String MENSAJE_ERROR_DUPLICACION_VERIFICIACIONMULTIPLE= "Se encontraron IDs duplicados entre 'verificacionMultiple' y 'cancelados': {}";
    public static final String MENSAJE_ERROR_RESPUESTAMALFORMADA = "Respuesta de servicio exitosa pero malformada.";
    public static final String MENSAJE_ERROR_CAMPO_VACIO = "El %s no puede ser nulo o vacio";
    public static final String MENSAJE_ERROR_SESION_EXPIRADA = "Sesión expirada. Reautenticarse.";

    public static final String MENSAJE_ERROR_NAVEGACION = "Error en navegación";

    // Mapas de estado con su mensaje

    public static final  Map<String, Object> MAP_EXITO = Map.of(
            KEY_ESTATUS, CODIGO_EXITO,
            KEY_MENSAJE, MENSAJE_EXITO
    );
    public static final  Map<String, Object> MAP_ERROR_VACIO = Map.of(
            KEY_ESTATUS, CODIGO_VACIO,
            KEY_MENSAJE, MENSAJE_VACIO
    );
    public static final  Map<String, Object> MAP_ERROR_SNFORMATO = Map.of(
            KEY_ESTATUS, CODIGO_SNFORMATO,
            KEY_MENSAJE, MENSAJE_SNFORMATO
    );
    public static final  Map<String, Object> MAP_ERROR_EXISTENTE = Map.of(
            KEY_ESTATUS, CODIGO_EXISTENTE,
            KEY_MENSAJE, MENSAJE_EXISTENTE
    );
    public static final  Map<String, Object> MAP_ERROR_SNCOINCIDENCIAS = Map.of(
            KEY_ESTATUS, CODIGO_SNCOINCIDENCIAS,
            KEY_MENSAJE, MENSAJE_SNCOINCIDENCIAS
    );
    public static final  Map<String, Object> MAP_ERROR_INESPERADO = Map.of(
            KEY_ESTATUS, CODIGO_ERRORINESPERADO,
            KEY_MENSAJE, MENSAJE_ERRORINESPERADO
    );
    public static final  Map<String, Object> MAP_ERROR_SNCOINCIDENCIASREDIS = Map.of(
            KEY_ESTATUS, CODIGO_SNCOINCIDENCIASREDIS,
            KEY_MENSAJE, MENSAJE_SNCOINCIDENCIASREDIS
    );
    public static final  Map<String, Object> MAP_SNPERMISOS = Map.of(
            KEY_ESTATUS, CODIGO_SNPERMISOS,
            KEY_MENSAJE, MENSAJE_SNPERMISOS
    );

    public static final  Map<String, Object> MAP_MULTIESTADO = Map.of(
            KEY_ESTATUS, CODIGO_MULTIESTADO,
            KEY_MENSAJE, MENSAJE_MULTIESTADO
    );

    // Mensajes concatenados
    public static final String MENSAJE_ERROR_CONCATENADO_ARCHIVO = "El archivo %s";
    public static final String MENSAJE_EXITO_CONCATENADO_CFDI_SUBIDA = " se subió correctamente.";
    public static final String MENSAJE_ERROR_CONCATENADO_CFDI_XML = " no es de tipo <strong>XML</strong>.";
    public static final String MENSAJE_ERROR_CONCATENADO_CFDI_TIPO = " tiene un tipo de comprobante no admitido";
    public static final String MENSAJE_ERROR_CONCATENADO_CFDI_EJERCICIO = " no coincide con el ejercicio en el que se encuentra";
    public static final String MENSAJE_ERROR_CONCATENADO_CFDI_RECEPTOR = " tiene un RFC que no coincide con la empresa actual";
    public static final String MENSAJE_ERROR_CONCATENADO_CFDI_VERSION = " no es la versión actual";
    public static final String MENSAJE_ERROR_CONCATENADO_CFDI_PERIODO = " no coincide con el periodo en el que se encuentra";
    public static final String MENSAJE_ERROR_CONCATENADO_CFDI_EXISTENTE = " ya se encuentra cargado en la Empresa";
    public static final String MENSAJE_ERROR_CONCATENADO_CFDI_REPORTE_PDF = "Error al generar el PDF de CFDI: ";
    public static final String MENSAJE_ERROR_CONCATENADO_VERIFICACION_MULTIPLE = "Error inesperado en el guardado de los datos del Almacen Digital: %s";

    // Mensajes concatenados para las validaciones de los CFDI.
    public static final String MENSAJE_ERROR_CONCATENADO_CFDI_COMPROBANTE_METODO_PAGO = ", el comprobante contiene el método de pago <strong>%s</strong>, ";
    public static final String MENSAJE_ERROR_CONCATENADO_CFDI_PPD = "por lo que se requiere la forma de pago: <strong>99 - Por definir</strong>.";
    public static final String MENSAJE_ERROR_CONCATENADO_CFDI_PUE = "por lo que <strong>no</strong> se requiere la forma de pago: <strong>99 - Por definir</strong>.";

    public static final String MENSAJE_ERROR_CONCATENADO_CFDI_TIPO_COMPROBANTE = ", el comprobante es de tipo <strong>Pago</strong>, ";
    public static final String MENSAJE_ERROR_CONCATENADO_CFDI_PAGO = "por lo que el <strong>Subtotal</strong> debe ser igual a <strong>$0.00</strong>.";
    public static final String MENSAJE_ERROR_CONCATENADO_CFDI_DESCUENTO_TOTAL = "por lo que el <strong>Total</strong> debe ser igual a <strong>$ 0.00</strong>.";
    public static final String MENSAJE_ERROR_CONCATENADO_CFDI_CONDICIONES_PAGO = "por lo que <strong>no</strong> debe contener <strong>Condiciones de Pago.</strong>";
    public static final String MENSAJE_ERROR_CONCATENADO_CFDI_PAGO_CON_DESCUENTO = "por lo que <strong>no</strong> debe contener <strong>Descuentos</strong>";
    public static final String MENSAJE_ERROR_CONCATENADO_CFDI_PAGO_CON_IMPUESTOS = "por lo que <strong>no</strong> debe contener <strong>Impuestos</strong>";
    public static final String MENSAJE_ERROR_CONCATENADO_CFDI_FORMA_METODO_PAGO = "por lo que <strong>no</strong> debe contener <strong>Forma de Pago ni Método de Pago</strong>";
    public static final String MENSAJE_ERROR_CONCATENADO_CFDI_TOTAL_PAGOS = "porque su importe total debe ser <strong>igual</strong> a <strong>$ 0.00</strong>";

    public static final String MENSAJE_ERROR_CONCATENADO_CFDI_TOTAL_INGRESOS = ", el comprobante es de tipo <strong>Ingreso</strong>, " +
            "porque su importe total debe ser <strong>mayor</strong> a <strong>$ 0.00</strong>";
    public static final String MENSAJE_ERROR_CONCATENADO_CFDI_TOTAL_EGRESOS = ", el comprobante es de tipo <strong>Egreso</strong>, " +
            "porque su importe total debe ser <strong>mayor</strong> a <strong>$ 0.00</strong>";

    public static final String MENSAJE_ERROR_CONCATENADO_CFDI_PRODUCTO_SERVICIO = ", el comprobante indica que el producto o servicio es ";
    public static final String MENSAJE_ERROR_CONCATENADO_CFDI_OBJETO_IMP_01 = "<strong>02 - Sí objeto de impuesto</strong>, por lo que " +
            "<strong>se deben</strong> desglosar los <strong>impuestos</strong> a nivel de concepto.";
    public static final String MENSAJE_ERROR_CONCATENADO_CFDI_OBJETO_IMP_02 = "<strong>01 - No objeto de impuesto</strong>, por lo que " +
            "<strong>no</strong> se deben desglosar <strong>impuestos</strong> a nivel de concepto.";
    public static final String MENSAJE_ERROR_CONCATENADO_CFDI_OBJETO_IMP_03 = "<strong>03 - Sí objeto de impuesto y no obligado al desglose</strong>, por lo que " +
            "<strong>no</strong> se deben desglosar <strong>impuestos</strong> a nivel de concepto.";

    public static final String MENSAJE_ERROR_CONCATENADO_CFDI_RELACION = ", el comprobante contiene una relación con clave <strong>%s</strong>, ";
    public static final String MENSAJE_ERROR_CONCATENADO_CFDI_RELACION_1_2 = "por lo que el CFDI relacionado debe ser de tipo <strong>Ingreso o Egreso</strong>.";
    public static final String MENSAJE_ERROR_CONCATENADO_CFDI_RELACION_3 = "por lo que el CFDI relacionado debe ser de tipo <strong>Ingreso o Egreso</strong>.";
    public static final String MENSAJE_ERROR_CONCATENADO_CFDI_RELACION_4 = "por lo que, si este comprobante es de tipo <strong>Ingreso</strong> o <strong>Egreso</strong>, " +
            "debe sustituir un comprobante del mismo tipo o entre ellos.";
    public static final String MENSAJE_ERROR_CONCATENADO_CFDI_RELACION_5 = "por lo que, si este comprobante es de tipo <strong>Tralsado</strong>, " +
            " y los comprobantes relacionados deben ser de tipo <strong>Ingreso</strong> o <strong>Egreso</strong>.";
    public static final String MENSAJE_ERROR_CONCATENADO_CFDI_RELACION_6 = "por lo que, si este comprobante es de tipo <strong>Ingreso</strong> o <strong>Egreso</strong>, " +
            " y los comprobantes relacionados deben ser de tipo <strong>Traslado</strong>.";
    public static final String MENSAJE_ERROR_CONCATENADO_CFDI_RELACION_7 = "por lo que este y los relacionados deben ser de tipo <strong>Ingreso</strong> o <strong>Egreso</strong>.";

    public static final String MENSAJE_ERROR_CONCATENADO_CFDI_COMERCIO_EXTERIOR = ", el comprobante indica operación de exportación " +
            "con clave <strong>02</strong>, por lo que es obligatorio incluir el <strong>Complemento para Comercio Exterior</strong>.";
    public static final String MENSAJE_ERROR_CONCATENADO_CFDI_DESCUENTO_SUBTOTAL = ", el comprobante contiene un <strong>descuento</strong> " +
            "que excede el valor del <strong>Subtotal</strong>.";
    public static final String MENSAJE_ERROR_CONCATENADO_CFDI_TIPO_CAMBIO_OBLIGATORIO = ", el comprobante contiene una moneda distinta " +
            "a <strong>MXN</strong>, por lo que es obligatorio registrar el <strong>Tipo de Cambio</strong>.";
    public static final String MENSAJE_ERROR_CONCATENADO_CFDI_TIPO_CAMBIO_INCORRECTO = ", el comprobante contiene la moneda <strong>MXN</strong> y un " +
            "<strong>Tipo de Cambio</strong> registrado, por lo que su valor debe ser <strong>$1.00</strong>.";

    // Llaves usadas para la entidad 'ACENTAMIENTO'
    public static final String ACENTAMIENTO_ID = "id_acentamiento";
    public static final String ACENTAMIENTO_NOMBRE = "nombre_acentamiento";
    public static final String ACENTAMIENTO_TIPO = "tipo_acentamiento";
    public static final String ACENTAMIENTO_TIPOV2 = "tipoAcentamiento";

    // Llaves usadas para la entidad 'ARCHIVO'
    public static final String ARCHIVO_ID = "id_archivo";
    public static final String ARCHIVO_RUTA = "ruta";

    // Llaves usadas para la entidad 'BANCO'
    public static final String BANCO_ID = "id_banco";
    public static final String BANCO_NOMBRE = "nombre_banco";

    // Llaves usadas para la entidad 'BANCOEMPRESA'
    public static final String BANCOEMPRESA_ID = "id_banco_empresa";

    // Llaves usadas para la entidad 'CATALOGOCFDI'
    public static final String CATALOGOCFDI_ID = "id_catalogo_cfdi";

    // Llaves usadas para la entidad 'CATALOGOUSOCFDI'
    public static final String CATALOGOUSOCFDI_ID = "id_catalogo_uso_cfdi";

    // Llaves usadas para la entidad 'CENTRODECOSTO'
    public static final String CENTRODECOSTO_CATEGORIASUPERIOR = "categoria_superior";
    public static final String CENTRODECOSTO_ID = "id_centro_de_costo";
    public static final String CENTRODECOSTO_NIVEL = "nivel";
    public static final String CENTRODECOSTO= "centroCosto";

    // Llaves usadas para la extracción de la info de un 'CFDI'.
    public static final String CFDI_CANTIDAD = "Cantidad";
    public static final String CFDI_CFDIRELACIONADO = "CfdiRelacionado";
    public static final String CFDI_CFDIRELACIONADOS = "CfdiRelacionados";
    public static final String CFDI_CLAVEPRODSERV = "ClaveProdServ";
    public static final String CFDI_CLAVEUNIDAD = "ClaveUnidad";
    public static final String CFDI_COMPLEMENTO = "Complemento";
    public static final String CFDI_CONCEPTO = "Concepto";
    public static final String CFDI_CONCEPTOS = "Conceptos";
    public static final String CFDI_DESCRIPCION = "Descripcion";
    public static final String CFDI_DESCUENTO = "Descuento";
    public static final String CFDI_DOCTORELACIONADO = "DoctoRelacionado";
    public static final String CFDI_DOCUMENTOID = "IdDocumento";
    public static final String CFDI_EMISOR = "Emisor";
    public static final String CFDI_FOLIO = "Folio";
    public static final String CFDI_FORMAPAGO = "FormaPago";
    public static final String CFDI_IMPUESTO = "Impuesto";
    public static final String CFDI_IMPUESTOS = "Impuestos";
    public static final String CFDI_IMPUESTOSLOCALES = "ImpuestosLocales";
    public static final String CFDI_IMPORTE = "Importe";
    public static final String CFDI_METODOPAGO = "MetodoPago";
    public static final String CFDI_MONEDA = "Moneda";
    public static final String CFDI_PAGOS = "Pagos";
    public static final String CFDI_RECEPTOR = "Receptor";
    public static final String CFDI_RETENCIONES = "Retenciones";
    public static final String CFDI_SERIE = "Serie";
    public static final String CFDI_SUBTOTAL = "SubTotal";
    public static final String CFDI_TIMBREFISCALDIGITAL = "TimbreFiscalDigital";
    public static final String CFDI_TIPODECOMPROBANTE = "TipoDeComprobante";
    public static final String CFDI_TIPORELACION = "TipoRelacion";
    public static final String CFDI_TOTAL = "Total";
    public static final String CFDI_TOTALDETRASLADOS = "TotaldeTraslados";
    public static final String CFDI_TOTALDERETENCIONES = "TotaldeRetenciones";
    public static final String CFDI_TOTALIMPUESTOSRETENIDOS = "TotalImpuestosRetenidos";
    public static final String CFDI_TOTALIMPUESTOSTRALADADOS = "TotalImpuestosTrasladados";
    public static final String CFDI_TRASLADOS = "Traslados";
    public static final String CFDI_USOCFDI = "UsoCFDI";
    public static final String CFDI_VALORUNITARIO = "ValorUnitario";
    public static final String CFDI_VERSION = "Version";

    // Llaves usadas para la entidad 'CIUDAD'
    public static final String CIUDAD_ID = "id_ciudad";
    public static final String CIUDAD_NOMBRE = "nombre_ciudad";

    // Llaves usadas para el objeto 'CLIENTE'
    public static final String CLIENTE_ESTATUS = "estatus_cliente";
    public static final String CLIENTE_ID = "id_cliente";
    public static final String CLIENTE_NOMBRE = "nombre_cliente";

    // Llaves usadas para la entidad 'CLAVEPRODUCTOSERVICIO'
    public static final String CLAVEPRODUCTOSERVICIO_ID = "id_clave_producto_servicio";

    // Llaves usadas para la entidad 'CODIGOPOSTAL'
    public static final String CODIGOPOSTAL_CODIGO = "codigo_postal";
    public static final String CODIGOPOSTAL_CODIGOPOSTAL = "CodigoPostal";
    public static final String CODIGOPOSTAL_ID = "id_codigo_postal";

    // Llaves usadas para la entidad 'CUENTABANCARIA'
    public static final String CUENTABANCARIA_ALIAS = "alias";
    public static final String CUENTABANCARIA_ALIAS_CAPITAL = "Alias";
    public static final String CUENTABANCARIA_CUENTA = "cuenta_bancaria";
    public static final String CUENTABANCARIA_ID = "id_cuenta_bancaria";
    public static final String CUENTABANCARIA_CUENTA_CAPITAL = "Cuenta";

    // Llaves usadas para la entidad 'DATOSCFDIXML'
    public static final String DATOSCFDIXML_DESCUENTO = "descuento";
    public static final String DATOSCFDIXML_ESTATUSSAT = "estatus_sat";
    public static final String DATOSCFDIXML_FECHAALTA = "fecha_alta";
    public static final String DATOSCFDIXML_FECHAEMISION = "fecha_emision";
    public static final String DATOSCFDIXML_FECHATIMBRADO = "fecha_timbrado";
    public static final String DATOSCFDIXML_FECHAPAGO = "fecha_pago";
    public static final String DATOSCFDIXML_FOLIO = "folio";
    public static final String DATOSCFDIXML_ID = "id_dato_cfdi_xml";
    public static final String DATOSCFDIXML_IMPUESTORETENIDOIEPS = "impuesto_retenido_ieps";
    public static final String DATOSCFDIXML_IMPUESTORETENIDOISR = "impuesto_retenido_isr";
    public static final String DATOSCFDIXML_IMPUESTOSRETENIDOIVA = "impuestos_retenido_iva";
    public static final String DATOSCFDIXML_IMPUESTOSRETENIDOLOCAL = "impuestos_retenido_local";
    public static final String DATOSCFDIXML_IMPUESTOSTRASLADADOIVA = "impuestos_trasladado_iva";
    public static final String DATOSCFDIXML_IMPUESTOSTRASLADADOLOCAL = "impuestos_trasladado_local";
    public static final String DATOSCFDIXML_IMPUESTOTRASLADADOIEPS = "impuesto_trasladado_ieps";
    public static final String DATOSCFDIXML_METODOPAGO = "metodo_pago";
    public static final String DATOSCFDIXML_RFCEMISOR = "RFC_emisor";
    public static final String DATOSCFDIXML_RFCRECEPTOR = "RFC_receptor";
    public static final String DATOSCFDIXML_SERIE = "serie";
    public static final String DATOSCFDIXML_SUBTOTAL = "subtotal";
    public static final String DATOSCFDIXML_TIPOCOMPROBANTE = "tipo_comprobante";
    public static final String DATOSCFDIXML_TOTAL = "total";
    public static final String DATOSCFDIXML_IDCENTROCOSTOS = "id_centro_de_costo";
    public static final String DATOSCFDIXML_IDTIPOREGIMEN = "id_tipo_regimen";
    public static final String DATOSCFDIXML_LUGAR_EXPEDICION = "lugar_expedicion";
    public static final String DATOSCFDIXML_TIPO_CAMBIO = "tipo_cambio";
    public static final String DATOSCFDIXML_ADVERTENCIA = "advertencia";

    // Llaves usadas para la entidad DATOSPAGO
    public static final String DATOSPAGO_ID = "id_dato_pago";
    public static final String DATOSPAGO_IDDATOSCFDIXML = "id_dato_cfdi_xml";
    public static final String DATOSPAGO_METODO_PAGO = "metodo_pago";
    public static final String DATOSPAGO_FECHAPAGO = "fecha_pago";
    public static final String DATOSPAGO_FORMAPAGO = "id_forma_pago";
    public static final String DATOSPAGO_MONEDA = "id_moneda";
    public static final String DATOSPAGO_MONTO = "monto_pago";
    public static final String DATOSPAGO_IMPUESTORETENIDOIEPS = "impuesto_retenido_ieps";
    public static final String DATOSPAGO_IMPUESTOSRETENIDOIVA = "impuesto_retenido_iva";
    public static final String DATOSPAGO_IMPUESTOSTRASLADADOIVA = "impuesto_trasladado_iva";
    public static final String DATOSPAGO_IMPUESTOTRASLADADOIEPS = "impuesto_trasladado_ieps";
    public static final String DATOSPAGO_TOTAL = "total";


    // Llaves usadas para la entidad REGISTROPAGO
    public static final String REGISTROPAGO_ID = "id_registro_pago";
    public static final String REGISTROPAGO_IDDATOFDIINFERIOR = "id_dato_cfdi_xml_inferior";
    public static final String REGISTROPAGO_IDDETALLE = "id_detalle_xml";
    public static final String REGISTROPAGO_MONTOPAGO = "monto_pago";
    public static final String REGISTROPAGO_FECHAPAGO = "fecha_pago";
    public static final String REGISTROPAGO_TIPO = "tipo";
    public static final String REGISTROPAGO_ESTATUSSAT = "estatus_sat";
    public static final String REGISTROPAGO_ESTATUS = "estatus";
    public static final String REGISTROPAGO_ADVERTENCIA = "advertencia";



    // Llaves usadas para la entidad 'DETALLESXML'
    public static final String DETALLESXML_CANTIDAD = "cantidad";
    public static final String DETALLESXML_ID = "id_detalle_xml";
    public static final String DETALLESXML_IMPUESTORETENIDOIVA = "impuesto_retenido_iva";
    public static final String DETALLESXML_IMPUESTOTRASLADADOIVA = "impuesto_trasladado_iva";
    public static final String DETALLESXML_PRECIOUNITARIO = "precio_unitario";
    public static final String DETALLESXML_PRODUCTO = "producto";
    public static final String DETALLESXML_FECHAPAGO = "fecha_pago";
    public static final String DETALLESXML_FORMAPAGO = "id_forma_pago";
    public static final String DETALLESXML_METODOPAGO = "metodo_pago";
    public static final String DETALLESXML_MONTO = "monto_pago";
    public static final String DETALLESXML_IDDATOPAGO = "id_dato_pago";
    public static final String DETALLESXML_IDJERARQUIA = "id_jerarquia_cfdi";


    // Claves para la entidad 'DOMICILIO'
    public static final String DOMICILIO_CALLE = "calle";
    public static final String DOMICILIO_CIUDADPOBLACIONCOMUNIDAD = "ciudad_poblacion_comunidad";
    public static final String DOMICILIO_COLONIAFRACCIONAMIENTO = "colonia_fraccionamiento";
    public static final String DOMICILIO_CP = "cp";
    public static final String DOMICILIO_ENTREENTRE = "entre_entre";
    public static final String DOMICILIO_ESTADO = "estado";
    public static final String DOMICILIO_ID = "id_domicilio";
    public static final String DOMICILIO_MUNICIPIODELEGACION = "municipio_delegacion";
    public static final String DOMICILIO_NOEXTERIOR = "no_exterior";
    public static final String DOMICILIO_NOINTERIOR = "no_interior";
    public static final String DOMICILIO_PAIS = "pais";
    public static final String DOMICILIO_REFERENCIA = "referencia";

    // Llaves usadas para el objeto 'EMPRESA'
    public static final String EMPRESA_CERTIFICADODIGITAL = "certificado_digital";
    public static final String EMPRESA_CLAVEPRIVADA = "clave_privada";
    public static final String EMPRESA_EJERCICIOACTIVO = "ejercicio_activo";
    public static final String EMPRESA_ESTATUS = "estatus_empresa";
    public static final String EMPRESA_FECHAOPERACION = "fecha_operacion";
    public static final String EMPRESA_FECHAUSO = "fecha_uso";
    public static final String EMPRESA_ID = "id_empresa";
    public static final String EMPRESA_PERIODOACTIVO = "periodo_activo";
    public static final String EMPRESA_PERSONAENCARGADA = "persona_encargada";
    public static final String EMPRESA_ZONAHORARIA = "zona_horaria";

    // Llaves usadas para la entidad 'ESTADO'
    public static final String ESTADO_ID = "id_estado";
    public static final String ESTADO_NOMBRE = "nombre_estado";

    // Llaves usadas para el objeto 'FISICA'
    public static final String FISICA_ID = "id_fisica";

    // Llaves usadas para el objeto 'FORMAPAGO'
    public static final String FORMAPAGO_ID = "id_forma_pago";

    // Llaves usadas para el objeto 'GRUPO'
    public static final String GRUPO_ID = "id_grupo";
    public static final String GRUPO_NOMBRE = "nombre_grupo";

    // Llaves usadas para el objeto 'GRUPOEMPRESA'
    public static final String GRUPOEMPRESA_ID = "id_grupo_empresa";
    public static final String GRUPOEMPRESA_IDEMPRESA = "id_empresa_grupo_empresa";

    // Llaves usadas para la entidad 'JERARQUIACFDI'
    public static final String JERARQUIACFDI_CATALOGOCFDISUPERIORID = "id_catalogo_cfdi_superior";
    public static final String JERARQUIACFDI_ID = "id_jerarquia_cfdi";

    // Llaves usadas para el objeto 'MODIFICACIONBD'
    public static final String MODIFICACIONBD_DIRECCIONIP = "direccion_ip";
    public static final String MODIFICACIONBD_FECHAMODIFICACION = "fecha_modificacion";
    public static final String MODIFICACIONBD_ID = "id_modificacion_bd";

    // Llaves usadas para el objeto 'MONEDA'
    public static final String MONEDA_ID = "id_moneda";

    // Llaves usadas para el objeto 'MORAL'
    public static final String MORAL_ID = "id_moral";
    public static final String MORAL_RAZONSOCIAL = "razon_social";

    // Llaves usadas para el objeto 'MUNICIPIO'
    public static final String MUNICIPIO_ID = "id_municipio";
    public static final String MUNICIPIO_NOMBRE = "nombre_municipio";

    // Llaves usadas para el objeto 'PAIS'.
    public static final String PAIS_CODIGO = "codigo_pais";
    public static final String PAIS_ID = "id_pais";
    public static final String PAIS_ISOALFA2 = "ISO_alfa2";
    public static final String PAIS_ISOALFA3 = "ISO_alfa3";
    public static final String PAIS_ISONUMERICO = "ISO_numerico";
    public static final String PAIS_NOMBRE = "nombre_pais";

    // Llaves usadas para la entidad 'PARTE_RELACIONADA'.
    public static final String PARTE_RELACIONADA_ID = "id_parte_relacionada";

    // Llaves usadas para el objeto 'PERSONA'.
    public static final String PERSONA_ESTATUS = "estatus_persona";
    public static final String PERSONA_ID = "id_persona";
    public static final String PERSONA_NOMBRECOMERCIAL = "nombre_comercial";
    public static final String PERSONA_RFC = "rfc";
    public static final String PERSONA_TIPO = "tipo_persona";

    // Llaves usadas para el objeto 'REGIMENFISCAL'.
    public static final String REGIMENFISCAL_ID = "id_regimen_fiscal";

    // Llaves usadas para el objeto 'REGIMENSOCIETARIO'.
    public static final String REGIMENSOCIETARIO_ID = "id_regimen_societario";
    public static final String REGIMENSOCIETARIO_IDREGIMENSOCIETARIO = "IdRegimenSocietario";
    public static final String REGIMENSOCIETARIO_NOMBRE = "nombre_regimen_societario";
    public static final String REGIMENSOCIETARIO_TIPOREGIMEN_ID = "id_tipo_regimen_societario";

    // Llaves usadas para la entidad 'SUCURSAL'.
    public static final String SUCURSAL_ID = "id_sucursal";
    public static final String SUCURSAL_NOMBRE = "nombre_sucursal";

    // Llaves usadas para el objeto 'TENANTCONTEXT'.
    public static final String TENANTCONTEXT_GENERALDB = "fch_luca_general";
    public static final String TENANTCONTEXT_CAMBIODETENANT_SAT = "CAMBIO DE TENANT POR SUBIDA DE CREDENCIALES DEL SAT ";
    public static final String TENANTCONTEXT_AUTOMATICA = "INTERACCIÓN AUTOMATICA ";
    public static final String TENANTCONTEXT_USUARIO = "INTERACCIÓN DEL USUARIO ";
    public static final String TENANTCONTEXT_CODIGOACCESO = "'Generación de código de acceso'";
    public static final String TENANTCONTEXT_VALIDACIONCODIGO = "'Validación de código de acceso'";
    public static final String TENANTCONTEXT_REGRESARGENERAL = "'Regresar a General'";
    public static final String TENANTCONTEXT_REGRESARANTERIOR = "'Regresar al Tenant anterior'";
    public static final String TENANTCONTEXT_CAMBIOCONTRASENA = "'Cambio de contraseña'";
    public static final String TENANTCONTEXT_DEFAULT = "'Tenant Default (Solicitud)'";
    public static final String TENANTCONTEXT_LISTADO = "'Tenant Listado (Solicitud)'";
    public static final String TENANTCONTEXT_RECONEXION = "**********  RECONEXIÓN  **********";

    // Llaves usadas para el objeto 'TIPOREGIMEN'.
    public static final String TIPOREGIMEN_ID = "id_tipo_regimen";
    public static final String TIPOREGIMEN_NOMBRETIPO = "nombre_tipo";
    public static final String TIPOREGIMEN_REGIMENFISCAL = "regimen_fiscal";
    public static final String TIPOREGIMEN_TIPO = "tipo";

    // Llaves usadas para la entidad 'TIPORELACIONCFDI'.
    public static final String TIPORELACIONCFDI_ID = "id_tipo_relacion_cfdi";

    // Llaves usadas para la entidad 'UNIDADMEDIDA'.
    public static final String UNIDADMEDIDA_ID = "id_unidad_medida";

    // Llaves usadas para el objeto 'USUARIOEMPRESA'.
    public static final String USUARIOEMPRESA_ID = "id_usuario_empresa";
    public static final String USUARIOEMPRESA_ARRAY_NAME_AGREGADOS = "agregados";
    public static final String USUARIOEMPRESA_ARRAY_NAME_ELIMINADOS = "eliminados";

    // Llaves usadas para el objeto 'USUARIOGENERAL'.
    public static final String USUARIOGENERAL_CODIGOACCESO = "codigo_acceso";
    public static final String USUARIOGENERAL_ID = "id_usuario_general";
    public static final String USUARIOGENERAL_PASSWORD = "password";
    public static final String USUARIOGENERAL_PERMISOS = "permisos";
    public static final String USUARIOGENERAL_TIPOUSUARIO = "tipo_usuario";
    public static final String USUARIOGENERAL_ULTIMACONEXION = "ultima_conexion";
    public static final String USUARIOGENERAL_TIPOUSUARIO_FABRICA = "Fábrica";

    // Llaves usadas para el objeto 'ZONAHORARIA'.
    public static final String ZONAHORARIA_ID = "id_zona_horaria";

    //Llaves usadas para la entidad 'Exportacion_detalles_xml'
    public static final String EXPORTACIONDETALLESXML_ESTATUS_XML = "estatus";
    public static final String EXPORTACIONDETALLESXML_DESCARTADO = "descartado";
    public static final String EXPORTACIONDETALLESXML_ADVERTENCIAS = "advertencias";
    public static final String EXPORTACIONDETALLESXML_ADVERTENCIA = "advertencia";
    public static final String EXPORTACIONDETALLESXML_FECHA_EMISION = "fecha_emision";
    public static final String EXPORTACIONDETALLESXML_FECHA_TIMBRADO = "fecha_timbrado";
    public static final String EXPORTACIONDETALLESXML_SERIE_FOLIO = "serie_folio";
    public static final String EXPORTACIONDETALLESXML_UUID = "UUID";
    public static final String EXPORTACIONDETALLESXML_EMISOR_RFC = "emisor_rfc";
    public static final String EXPORTACIONDETALLESXML_TIPO = "tipo";
    public static final String EXPORTACIONDETALLESXML_USO = "uso";
    public static final String EXPORTACIONDETALLESXML_METODO_PAGO = "metodo_pago";
    public static final String EXPORTACIONDETALLESXML_FORMA_PAGO = "forma_pago";
    public static final String EXPORTACIONDETALLESXML_PRODUCTO = "producto";
    public static final String EXPORTACIONDETALLESXML_CENTRO_COSTO = "centro_de_costos";
    public static final String EXPORTACIONDETALLESXML_MONEDA = "moneda";
    public static final String EXPORTACIONDETALLESXML_CAMBIO = "tipo_cambio";
    public static final String EXPORTACIONDETALLESXML_SUBTOTAL = "subtotal";
    public static final String EXPORTACIONDETALLESXML_DESCUENTO = "descuento";
    public static final String EXPORTACIONDETALLESXML_IMPUESTO_TRASLADADO_IVA = "impuesto_trasladado_iva";
    public static final String EXPORTACIONDETALLESXML_IMPUESTO_TRASLADADO_IEPS = "impuesto_trasladado_ieps";
    public static final String EXPORTACIONDETALLESXML_IMPUESTO_TRASLADADO_LOCAL = "impuesto_trasladado_local";
    public static final String EXPORTACIONDETALLESXML_IMPUESTO_RETENIDO_IVA = "impuesto_retenido_iva";
    public static final String EXPORTACIONDETALLESXML_IMPUESTO_RETENIDO_IEPS = "impuesto_retenido_ieps";
    public static final String EXPORTACIONDETALLESXML_IMPUESTO_RETENIDO_ISR = "impuesto_retenido_isr";
    public static final String EXPORTACIONDETALLESXML_IMPUESTO_RETENIDO_LOCAL = "impuesto_retenido_local";
    public static final String EXPORTACIONDETALLESXML_TOTAL = "total";

    //Llaves usadas para el objeto 'Pagos'
    public static final String PAGOS_PAGO = "Pago";

    //Llaves usadas para el objeto 'Pago'
    public static final String PAGO_RFC_EMISOR_CTA_ORD = "RfcEmisorCtaOrd";
    public static final String PAGO_RFC_EMISOR_CTA_BEN = "RfcEmisorCtaBen";
    public static final String PAGO_NUM_OPERACION = "NumOperacion";
    public static final String PAGO_NOM_BANCO_ORD_EXT = "NomBancoOrdExt";
    public static final String PAGO_CTA_BENEFICIARIO = "CtaBeneficiario";
    public static final String PAGO_FECHA_PAGO = "FechaPago";
    public static final String PAGO_CTA_ORDENANTE = "CtaOrdenante";
    public static final String PAGO_MONEDA_P = "MonedaP";
    public static final String PAGO_TIPO_CAMBIO_P = "TipoCambioP";
    public static final String PAGO_FORMA_DE_PAGO_P = "FormaDePagoP";
    public static final String PAGO_MONTO = "Monto";
    public static final String PAGO_IMPUESTOS = "ImpuestosP";
    public static final String PAGO_CADENA = "CadenaPago";

    // Llaves compartidas.
    public static final String CADENA_ACTUAL = "actual";
    public static final String CADENA_ARCHIVO = "archivo";
    public static final String CADENA_ARCHIVOS_PLURAL = "archivos";
    public static final String CADENA_CARPETASISTEMA = "luca_files";
    public static final String CADENA_CARPETARAIZ = "srv";
    public static final String CADENA_CLAVE = "clave";
    public static final String CADENA_CLASEDEUTILERIA = "Utility class";
    public static final String CADENA_CLIENTE = "cliente";
    public static final String CADENA_CAPITAL_CLIENTE = "Cliente";
    public static final String CADENA_CODIGO = "codigo";
    public static final String CADENA_CONFIRMACION = "confirmacion";
    public static final String CADENA_CORREO = "correo";
    public static final String CADENA_CORREOELECTRONICO = "correo_electronico";
    public static final String CADENA_CORREOELECTRONICODUPLICADO = "CorreoElectronicoDuplicado";
    public static final String CADENA_DESCARGADOS = "descargados";
    public static final String CADENA_DESTINATARIO = "destinatario";
    public static final String CADENA_DIAORPAG = "diaOrPag";
    public static final String CADENA_DOMICILIO = "domicilio";
    public static final String CADENA_CAPITAL_DOMICILIO = "Domicilio";
    public static final String CADENA_EJERCICIO = "ejercicio";
    public static final String CADENA_EMPRESA = "empresa";
    public static final String CADENA_CAPITAL_FECHA = "Fecha";
    public static final String CADENA_FECHAS = "Fechas";
    public static final String CADENA_FECHATIMBRADO = "FechaTimbrado";
    public static final String CADENA_FIN = "fin";
    public static final String CADENA_FISICA = "fisica";
    public static final String CADENA_FISICA_CAPITAL = "Física";
    public static final String CADENA_FORMA = "forma";
    public static final String CADENA_GENERAL = "GENERAL";
    public static final String CADENA_GRUPO = "grupo";
    public static final String CADENA_CAPITAL_GRUPO = "Grupo";
    public static final String CADENA_GRUPOS = "grupos";
    public static final String CADENA_IDENTIFICACIONXML = "identificacionDeXml";
    public static final String CADENA_GRUPOEMPRESA = "grupo_empresa";
    public static final String CADENA_IDBOT = "idBot";
    public static final String CADENA_INICIO = "inicio";
    public static final String CADENA_ISFORDAY = "isForDay";
    public static final String CADENA_JSTEMP = "Descarga_CFDIs_PortalSAT";
    public static final String CADENA_METODO = "metodo";
    public static final String CADENA_MORAL = "moral";
    public static final String CADENA_MONTH = "month";
    public static final String CADENA_NODE = "node";
    public static final String CADENA_NOMBRE = "nombre";
    public static final String CADENA_CAPITAL_NOMBRE = "Nombre";
    public static final String CADENA_NOMBRE_CARPETACFDI = "DescargaMasivaTemp";
    public static final String CADENA_NOMBRES = "nombres";
    public static final String CADENA_NOMBRES_CAPITAL = "Nombres";
    public static final String CADENA_NOMBRE_COMPLETO = "nombre_completo";
    public static final String CADENA_NUEVA = "nueva";
    public static final String CADENA_NULL = "null";
    public static final String CADENA_PERIODO = "periodo";
    public static final String CADENA_PERSONA = "persona";
    public static final String CADENA_PORCENTAJE = "porcentaje";
    public static final String CADENA_PRETENANT = "fch_luca_";
    public static final String CADENA_PRIMERAPELLIDO = "primer_apellido";
    public static final String CADENA_RAZON_SOCIAL = "razon_social";
    public static final String CADENA_RAZONSOCIAL = "RazonSocial";
    public static final String CADENA_REGIMENFISCAL = "RegimenFiscal";
    public static final String CADENA_REGIMEN_SOCIETARIO= "regimen_societario";
    public static final String CADENA_CAPITAL_REGIMENSOCIETARIO = "RegimenSocietario";
    public static final String CADENA_REGIMENSOCIETARIO = "regimen_societario";
    public static final String CADENA_REQUERIDOS = "Requeridos";
    public static final String CADENA_CAPITAL_RFC = "Rfc";
    public static final String CADENA_SEGUNDOAPELLIDO = "segundo_apellido";
    public static final String CADENA_TIPOEMPRESA = "TipoEmpresa";
    public static final String CADENA_TOTALPAG = "totalPag";
    public static final String CADENA_UBICACION = "ubicacion";
    public static final String CADENA_ERROR = "error";
    public static final String CADENA_URL = "url";
    public static final String CADENA_USERAGENT = "User-Agent";
    public static final String CADENA_USUARIO = "usuario";
    public static final String CADENA_USUARIOS = "usuarios";
    public static final String CADENA_UUID = "UUID";
    public static final String CADENA_USO = "uso";
    public static final String CADENA_VERSION4 = "4.0";
    public static final String CADENA_YEAR = "year";
    public static final String CADENA_PERMISOS= "permisos";
    public static final String CADENA_CONFIGURACION= "configuracion";
    public static final String CADENA_ALMACENDIGITAL = "almacenDigital";
    public static final String CADENA_EMPRESAS= "empresas";
    public static final String CADENA_CONSULTA= "consulta";
    public static final String CADENA_CREAR= "crear";
    public static final String CADENA_EDITAR= "editar";
    public static final String CADENA_ELIMINAR = "eliminar";
    public static final String CADENA_VERIFICAR= "verificar";
    public static final String CADENA_CANCELAR = "cancelar";
    public static final String CADENA_VIGENTE= "vigenciar";
    public static final String CADENA_DESCARTAR =  "descartar";
    public  static final String CADENA_DESCARTARYCANCELAR =  "descartarYcancelar";
    public static final String CADENA_ASIGNARCENTRO_DE_COSTOS = "asignarCentroCosto";
    public static final String CADENA_CENTRO_DE_COSTOS = "centroDeCostos";
    public static final String CADENA_CUENTAS_BANCARIAS = "cuentasBancarias";
    public static final String CADENA_PARTES_RELACIONADAS = "partesRelacionadas";
    public static final String CADENA_SEGUNDO_A= "segundoA";
    public static final String CADENA_SEGUNDO_A_CAPITAL= "SegundoA";
    public static final String CADENA_SUCURSALES = "sucursales";
    public static final String CADENA_INVALIDOS= "invalidos";
    public static final String CADENA_INCIDENCIA= "Incidencia";
    public static final String CADENA_EL_ARCHIVO= "El archivo ";
    public static final String CADENA_SESION_ACTIVA= "sesionActiva";
    public static final String CADENA_ESTADO= "Estado";
    public static final String CADENA_ABRIR_STRING= "<strong>";
    public static final String CADENA_CERRAR_STRING= "</strong>";
    public static final String CADENA_VARIOS= "Varios...";


    // Formatos para concatenacion de cadenas.
    public static final String CONCATENACIONCONARROBA_2_VALORES = "%s@%s";
    public static final String CONCATENACIONCONARROBA_3_VALORES = "%s@%s@%s";
    public static final String CONCATENACIONCONSEPARADOR_3_VALORES = "%s|%s|%s";
    public static final String CONCATENACIONCONARROBA_4_VALORES_V2 = "%s@%s@%s@%s";
    public static final String CONCATENACIONCONARROBA_5_VALORES = "%s@%s@%s@%s@%s";
    public static final String CONCATENACIONCONARROBA_4_VALORES = "%s|%s|%s|%s";
    public static final String CONCATENAMIENTO_NEGRITAHTML = "<strong>%s</strong>";

    // Caracterés en formato de texto.
    public static final String CARACTER_ARROBA = "@";
    public static final String CARACTER_COMA = ",";
    public static final String CARACTER_GUION = "-";
    public static final String CARACTER_GUIONBAJO = "_";
    public static final String CARACTER_PUNTO = ".";
    public static final String CARACTER_VACIO = "";

    // Cadena de caracterés.
    public static final String CONJUNTO_ABECEDARIOINTERNACIONAL = "ABCDEFGHIJKLMNOPQRSTUVWXYZ";
    public static final String CONJUNTO_ABECEDARIOESPANOL = "ABCDEFGHIJKLMNÑOPQRSTUVWXYZ";
    static final String[] CONJUNTO_ARTICULOS = {"del","de","la","las","lo","los","el","al",
            "y","en","para","como","con","por","tu"};
    public static final String CONJUNTO_CARACTERESESPECIALES10 = "#?!@$%^&*-";
    public static final String CONJUNTO_DIGITOS = "0123456789";

    // Formatos de anotación para fecha y hora.
    public static final String FECHA_ISO = "yyyy-MM-dd'T'HH:mm:ss"; //2022-04-20T11:22:03.537Z
    public static final String FECHA_ISO8601 = "yyyy-MM-dd";
    public static final String FECHA_DDMMYYYY= "dd-MM-yyyy";
    public static final String FECHA_DMMYYYY = "d-MM-yyyy";
    public static final String FECHA_JUNTA = "ddMMyyyy";
    public static final String FECHA_MMMMYYYY= "MMMM-yyyy";
    public static final String FECHA_MMMYYYY= "MMM-yyyy";
    public static final String FECHA_MMYYYY= "MM-yyyy";
    public static final String FECHA_SMALLDATETIME = "dd-MMM-yyyy HH:mm:ss";
    public static final String FECHA_ZONA_MEXICO = "America/Mexico_City";

    // Fomatos de anotación para texto.
    public static final String TEXTO_DOBLECIFRA = "%02d";

    // Extensiones de archivos.
    public static final String EXTENSION_CER = ".cer";
    public static final String EXTENSION_JPEG = ".jpeg";
    public static final String EXTENSION_JPG = ".jpg";
    public static final String EXTENSION_JS = ".js";
    public static final String EXTENSION_KEY = ".key";
    public static final String EXTENSION_PDF = ".pdf";
    public static final String EXTENSION_PNG = ".png";
    public static final String EXTENSION_SQL = ".sql";
    public static final String EXTENSION_TXT = ".txt";
    public static final String EXTENSION_XML = ".xml";
    public static final String EXTENSION_ZIP = ".zip";
    public static final String EXTENSION_XLSX = ".xlsx";

    // Tipos de contenido.
    public static final String TIPODECONTENIDO_BINARIO = "application/octet-stream";
    public static final String TIPODECONTENIDO_JPG = "image/jpeg";
    public static final String TIPODECONTENIDO_JSON = "application/json";
    public static final String TIPODECONTENIDO_PDF = "application/pdf";
    public static final String TIPODECONTENIDO_PNG = "image/png";
    public static final String TIPODECONTENIDO_TXT = "text/plain";

    // Fechas en español.
    public static final String MES_ENERO = "Enero";
    public static final String MES_FEBRERO = "Febrero";
    public static final String MES_MARZO = "Marzo";
    public static final String MES_ABRIL = "Abril";
    public static final String MES_MAYO = "Mayo";
    public static final String MES_JUNIO = "Junio";
    public static final String MES_JULIO = "Julio";
    public static final String MES_AGOSTO = "Agosto";
    public static final String MES_SEPTIEMBRE = "Septiembre";
    public static final String MES_OCTUBRE = "Octubre";
    public static final String MES_NOVIEMBRE = "Noviembre";
    public static final String MES_DICIEMBRE = "Diciembre";

    // Conjuntos de cadenas.
    public static final Set<String> CONJUNTO_TIPOSCFDIVALIDOS = Set.of("I", "E", "P");

    // RUTAS
    public static final String RUTA_PLANTILLA_EMPRESA = "IMP_Plantilla";
    public static final String RUTA_PLANTILLA = "Empresas_Luca_(plantilla).xlsx";
    public static final String RUTA_PLANTILLA_IMPORTAR_EMPRESAS = "Formato_importar_Empresas(plantilla).xlsx";


    /** Ruta de node_modules para el bot SAT. En Docker usar env APP_NODE_MODULES (ej: /app/node_modules). */
    public static final String RUTA_LIBRERIAS_NODE = System.getenv("APP_NODE_MODULES") != null && !System.getenv("APP_NODE_MODULES").isEmpty()
            ? System.getenv("APP_NODE_MODULES") : "C:\\git\\fch-luca-back\\node_modules";
    /** Ruta base del proyecto (working dir del proceso Node). En Docker usar env APP_HOME (ej: /app). */
    public static final String RUTA_PROYECTO = System.getenv("APP_HOME") != null && !System.getenv("APP_HOME").isEmpty()
            ? System.getenv("APP_HOME") : "C:\\git\\fch-luca-back";
    public static final String RUTA_JSBOT = "jsBot";
    public static final String RUTA_JSBOT_DESCARGA = "Descarga_CFDIs_PortalSAT.js";

    //Nombres Archivos
    public static final String NOMBRE_ARCHIVO_REPORTE_INCIDENCIAS = "ReporteXML_Incidencias";
    public static final String NOMBRE_ARCHIVO_REPORTE = "ReporteXML_";

    //Nombres Fuentes
    public static final String FUENTE_ARIAL = "Arial";

    // Plantilla de extracción de empresas
    public static final String PLANTILLA_NOMBREHOJA = "Empresas";
    public static final String PLANTILLA_NOMBRECOLUMNA_TIPODEEMPRESA = "tipo de empresa";
    public static final String PLANTILLA_NOMBRECOLUMNA_NOMBRE = "nombre";
    public static final String PLANTILLA_NOMBRECOLUMNA_NOMBRES = "nombre(s)";
    public static final String PLANTILLA_NOMBRECOLUMNA_PAPELLIDO = "primer apellido";
    public static final String PLANTILLA_NOMBRECOLUMNA_SAPELLIDO = "segundo apellido";
    public static final String PLANTILLA_NOMBRECOLUMNA_RAZONSOCIAL= "razon social o denominacion social";
    public static final String PLANTILLA_NOMBRECOLUMNA_REGIMENSOCIETARIO= "regimen societario";
    public static final String PLANTILLA_NOMBRECOLUMNA_NOMBRECOMERCIAL = "nombre comercial";
    public static final String PLANTILLA_NOMBRECOLUMNA_FECHADEINICDEOPERACIONDELAEMPRESA =
            "fecha de inic. de operacion de la empresa";
    public static final String PLANTILLA_NOMBRECOLUMNA_FECHADEINICDEUSODELAAPLICACION =
            "fecha de inic. de uso de la aplicacion";
    public static final String PLANTILLA_NOMBRECOLUMNA_REGIMENFISCAL = "regimen fiscal";
    public static final String PLANTILLA_NOMBRECOLUMNA_CODPOSTAL = "codigo postal";
    public static final String PLANTILLA_NOMBRECOLUMNA_MUNICIPIO = "municipio";
    public static final String PLANTILLA_NOMBRECOLUMNA_CIUDAD = "ciudad";
    public static final String PLANTILLA_NOMBRECOLUMNA_FRACCIONAMIENTO = "fraccionamiento";
    public static final String PLANTILLA_NOMBRECOLUMNA_CALLEAVENIDA = "calle-avenida";
    public static final String PLANTILLA_NOMBRECOLUMNA_NOEXTERIOR = "no. exterior";
    public static final String PLANTILLA_NOMBRECOLUMNA_NOINTERIOR = "no. interior";
    public static final String PLANTILLA_NOMBRECOLUMNA_ENTRE = "entre";
    public static final String PLANTILLA_NOMBRECOLUMNA_NOMBRECLIENTE = "nombre del cliente";
    public static final String PLANTILLA_NOMBRECOLUMNA_CORREOELECTRONICO = "correo electronico";
    public static final String PLANTILLA_NOMBRECOLUMNA_PERSONAENCARGADA = "persona encargada";
    public static final String PLANTILLA_CABECERADESCARGAARCHIVOCLIENTE = "attachment; filename=Empresas Luca.xlsx";

    // Correos
    public static final String CORREO_ASUNTO_RECUPERACION = "Recuperación de contraseña en Luca - Código de Verificación";
    public static final String CORREO_PLANTILLA_RECUPERACION = "correoRecuperacion.html";

    // Permisos
    public static final String PEMISOS_FALSE = "{" +
            "    \"permisos\": [" +
            "        {" +
            "            \"name\": \"Configuracion\"," +
            "            \"children\": [" +
            "                {" +
            "                    \"name\": \"Empresas\"," +
            "                    \"children\": [" +
            "                        {" +
            "                            \"name\": \"Crear Empresa\"," +
            "                            \"permission\": false" +
            "                        }," +
            "                        {" +
            "                            \"name\": \"Editar Empresa\"," +
            "                            \"permission\": false" +
            "                        }," +
            "                        {" +
            "                            \"name\": \"Eliminar Empresa\"," +
            "                            \"permission\": false" +
            "                        }" +
            "                    ]" +
            "                }," +
            "                {" +
            "                    \"name\": \"Usuarios\"," +
            "                    \"children\": [" +
            "                        {" +
            "                            \"name\": \"Crear Usuarios\"," +
            "                            \"permission\": false" +
            "                        }," +
            "                        {" +
            "                            \"name\": \"Editar Usuarios\"," +
            "                            \"permission\": false" +
            "                        }," +
            "                        {" +
            "                            \"name\": \"Eliminar Usuarios\"," +
            "                            \"permission\": false" +
            "                        }" +
            "                    ]" +
            "                }," +
            "                {" +
            "                    \"name\": \"Grupos\"," +
            "                    \"children\": [" +
            "                        {" +
            "                            \"name\": \"Crear Grupos\"," +
            "                            \"permission\": false" +
            "                        }," +
            "                        {" +
            "                            \"name\": \"Editar Grupos\"," +
            "                            \"permission\": false" +
            "                        }," +
            "                        {" +
            "                            \"name\": \"Eliminar Grupos\"," +
            "                            \"permission\": false" +
            "                        }" +
            "                    ]" +
            "                }" +
            "            ]" +
            "        }" +
            "    ]" +
            "}";

    //Cabeceras para Archivos de Excel
    public static final String[] HEADER_EXPORTACION_XML = {
        "#", "Estatus XML", "¿Descartado?", "¿Con incidencias?", "Fecha Emisión",
                "Fecha Timbrado", "Serie-Folio", "UUID", "Emisor, RFC", "Tipo", "Uso",
                "Mét. Pago", "Forma P.", "Producto(s)", "Centro de Costo", "Estatus Póliza",
                "Moneda", "Tipo Cambio", "Subtotal", "Descuento", "Impuesto Trasladado", "Impuesto Retenido",
                "IVA", "IEPS", "Imp. Tras. Local", "IVA", "ISR", "IEPS", "Imp. Ret. Local", "Total"
    };

    /**
     * Evitamos cualquier instanciación.
     */
    private Constantes() {
        throw new IllegalStateException(CADENA_CLASEDEUTILERIA);
    }
}
