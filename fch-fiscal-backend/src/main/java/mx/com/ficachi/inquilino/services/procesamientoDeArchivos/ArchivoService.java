package mx.com.ficachi.inquilino.services.procesamientoDeArchivos;

import mx.com.ficachi.inquilino.models.balanzaDeComprobacion.Balanza;
import mx.com.ficachi.inquilino.models.balanzaDeComprobacion.DetallesBalanzas;
import mx.com.ficachi.inquilino.models.catalogoDeCuentas.Cuentas;
import mx.com.ficachi.inquilino.repositories.balanzaDeComprobacion.DetallesBalanzaRepository;
import mx.com.ficachi.inquilino.repositories.catalogoDeCuentas.CuentasRepository;
import mx.com.ficachi.inquilino.services.balanzaDeComprobacion.BalanzaService;
import mx.com.ficachi.inquilino.services.balanzaDeComprobacion.DetallesBalanzaService;
import mx.com.ficachi.inquilino.services.catalogoDeCuentas.ClasificacionCuentaService;
import mx.com.ficachi.inquilino.utilities.UsuarioActual;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;
import java.math.BigDecimal;
import java.util.*;
import java.util.logging.Level;
import java.util.logging.Logger;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

@Service
public class ArchivoService {

    @Autowired
    private CuentasRepository cuentasRepository;
    @Autowired
    private ClasificacionCuentaService clasificacionCuentaService;
    @Autowired
    private DetallesBalanzaRepository detallesBalanzaRepository;
    @Autowired
    private DetallesBalanzaService detallesBalanzaService;
    @Autowired
    private UsuarioActual usuarioActual;
    @Autowired
    private BalanzaService balanzaService;

    private final Logger logger = Logger.getLogger(ArchivoService.class.getName());

    @Transactional
    public List<DetallesBalanzas> procesarArchivo(MultipartFile archivo, String indiceHoja,
                                                  Integer mes) throws IOException {
        String nombreArchivo = archivo.getOriginalFilename();

        List<Cuentas> cuentas = new ArrayList<>();
        List<DetallesBalanzas> detallesBalanzas = new ArrayList<>();

        try (InputStream input = archivo.getInputStream();
             Workbook workbook = new XSSFWorkbook(input)) {

            if ("all".equalsIgnoreCase(indiceHoja)) {
                for (int i = 0; i < workbook.getNumberOfSheets(); i++) {
                    Sheet hoja = workbook.getSheetAt(i);
                    // Asignar el mes basado en el índice de la hoja
                    Integer mesHoja = mes != null ? mes : (i + 1); // Si mes es null, usa el índice de la hoja como mes
                    procesarHoja(hoja, cuentas, detallesBalanzas, mesHoja);
                }
            } else {
                int indice = Integer.parseInt(indiceHoja) - 1;
                if (indice < 0 || indice >= workbook.getNumberOfSheets()) {
                    throw new RuntimeException("Índice de hoja fuera de rango.");
                }
                Sheet hoja = workbook.getSheetAt(indice);
                if (hoja == null) {
                    throw new RuntimeException("La hoja no existe.");
                }
                procesarHoja(hoja, cuentas, detallesBalanzas, mes);
            }

            Balanza balanza = new Balanza();
            balanza.setNombreBalanza(nombreArchivo);
            Balanza balanzaGuardada = balanzaService.datosBalanza(balanza);

            // Guardar las cuentas y obtener las cuentas actualizadas con ID
            List<Cuentas> guardadas = actualizarCuentas(cuentas);
            clasificacionCuentaService.actualizarCuentasAcomuladoras(guardadas);

            // Asignar ID de cuenta a detalles de balanza
            for (DetallesBalanzas detalle : detallesBalanzas) {
                Cuentas cuenta = guardadas.stream()
                        .filter(c -> c.getNoCuenta().equals(detalle.getNoCuenta()))
                        .findFirst()
                        .orElse(null);

                if (cuenta != null) {
                    detalle.setIdCuenta(cuenta.getIdCuenta());
                } else {
                    throw new RuntimeException("No se encontró cuenta para el noCuenta: " + detalle.getNoCuenta());
                }

                detalle.setIdBalanza(balanzaGuardada.getIdBalanza());
            }

            detallesBalanzaRepository.saveAll(detallesBalanzas);

            return detallesBalanzas;
        }
    }

    private void procesarHoja(Sheet hoja, List<Cuentas> cuentas,
                              List<DetallesBalanzas> detallesBalanzas, Integer mes) {
        // Definir el orden de las columnas
        final int COL_CUENTA = 0;
        final int COL_NOMBRE = 1;
        final int COL_SALDO_INICIAL = 2;
        final int COL_CARGOS = 3;
        final int COL_ABONOS = 4;
        final int COL_SALDO_FINAL = 5;

        Row cabecera = hoja.getRow(8);
        if (cabecera == null) {
            throw new RuntimeException("No se encontró la cabecera de la hoja.");
        }

        // Asegurarse de que la cabecera tiene al menos 6 columnas
        if (cabecera.getLastCellNum() < 6) {
            throw new RuntimeException("La hoja no contiene suficientes columnas.");
        }

        // Procesar filas desde la fila 9 en adelante (índice 9 es la fila 10 en la hoja)
        for (int i = 9; i <= hoja.getLastRowNum(); i++) {
            Row fila = hoja.getRow(i);
            if (fila == null || filaVacia(fila, 6)) continue;

            try {
                // Leer las celdas en el orden específico
                String nombre = obtenerValorCadena(fila.getCell(COL_NOMBRE));
                String cuenta = obtenerValorCadena(fila.getCell(COL_CUENTA));
                BigDecimal saldoInicial = obtenerValorDouble(fila.getCell(COL_SALDO_INICIAL));
                BigDecimal cargos = obtenerValorDouble(fila.getCell(COL_CARGOS));
                BigDecimal abonos = obtenerValorDouble(fila.getCell(COL_ABONOS));
                BigDecimal saldoFinal = obtenerValorDouble(fila.getCell(COL_SALDO_FINAL));

                if (nombre == null || cuenta == null || saldoInicial == null ||
                        cargos == null || abonos == null || saldoFinal == null) {
                    continue;
                }

                int nivel = clasificacionCuentaService.Nivel(cuenta);
                String naturaleza = clasificacionCuentaService.naturaleza(saldoInicial, cargos, abonos, saldoFinal);

                Cuentas c = clasificacionCuentaService.ingresarCuenta(nombre, cuenta, naturaleza, nivel);
                cuentas.add(c);

                detallesBalanzaService.guardarDetallesBalanza(
                        detallesBalanzas, cuenta, saldoInicial, cargos, abonos, saldoFinal, mes);
            } catch (Exception e) {
                Cell errorCell = fila.getCell(COL_NOMBRE);
                String columnaError = errorCell != null ? errorCell.getAddress().formatAsString() : "desconocida";
                throw new RuntimeException("Error procesando la celda " + columnaError + ": " + e.getMessage(), e);
            }
        }
    }


    private String obtenerValorCadena(Cell celda) {
        if (celda == null) {
            return null;
        }
        switch (celda.getCellType()) {
            case STRING:
                return celda.getStringCellValue();
            case NUMERIC:
                return BigDecimal.valueOf(celda.getNumericCellValue()).toPlainString();
                default:
                return null;
        }
    }

    private BigDecimal obtenerValorDouble(Cell celda) {
        if (celda == null) {
            return null;
        }
        switch (celda.getCellType()) {
            case NUMERIC:
                return BigDecimal.valueOf(celda.getNumericCellValue());
            case STRING:
                try {
                    return new BigDecimal(celda.getStringCellValue());
                } catch (NumberFormatException e) {
                    logger.log(Level.SEVERE, "El valor no se pudo leer como Double", e);
                    return null;
                }
            default:
                return null;
        }
    }

    @Transactional
    private List<Cuentas> actualizarCuentas(List<Cuentas> cuentas) {
        return cuentas.stream()
                .map(c-> {
                    Cuentas existente = cuentasRepository.findByNoCuenta(c.getNoCuenta());
                    if (existente != null){
                        cuentasRepository.updateCuenta(c.getNoCuenta(),
                                c.getNaturaleza(),
                                c.getDescripcion(),
                                c.getTipoMoneda(),
                                c.getEstatus());
                        return existente;
                    } else {
                        return cuentasRepository.save(c);
                    }
                })
                .collect(Collectors.toList());
    }

    private boolean filaVacia(Row fila, int n) {
        return IntStream.range(0, n)
                .mapToObj(fila::getCell)
                .allMatch(cell -> cell == null || cell.getCellType() == CellType.BLANK);
    }

    private void columnaFaltante(Map<String, Integer> columnas) {
        List<String> falta = columnas.entrySet().stream()
                .filter(e -> e.getValue() == -1)
                .map(Map.Entry::getKey)
                .collect(Collectors.toList());
        if (!falta.isEmpty()) {
            String faltanColumnas = String.join(" , ", falta);
            throw new RuntimeException("No se encontraron las columnas: " + faltanColumnas);
        }
    }
}