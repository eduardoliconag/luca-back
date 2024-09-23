package mx.com.ficachi.inquilino.services.catalogoDeCuentas;

import mx.com.ficachi.inquilino.models.catalogoDeCuentas.Cuentas;
import mx.com.ficachi.inquilino.repositories.catalogoDeCuentas.CuentasRepository;
import mx.com.ficachi.inquilino.repositories.fch_fiscal_empresa.ConfiguracionEmpresaRepository;
import mx.com.ficachi.inquilino.utilities.UsuarioActual;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.*;

@Service
public class ClasificacionCuentaService {

    @Autowired
    private CuentasRepository cuentasRepository;
    @Autowired
    private UsuarioActual usuarioActual;
    @Autowired
    private ConfiguracionEmpresaRepository configuracionRepository;

    public Cuentas ingresarCuenta(String nombre, String cuenta, String naturaleza, int nivel) {
        Cuentas c = new Cuentas();
        c.setIdUsuario(usuarioActual.getUsuario().getIdUsuario());
        c.setFechaCreacion(new Date());
        c.setNoCuenta(cuenta);
        c.setNaturaleza(naturaleza);
        c.setDescripcion(nombre);
        c.setTipoMoneda("Peso Mexicano");
        c.setEstatus(1);
        c.setNivel(nivel);

        return c;
    }

    public String naturaleza(BigDecimal saldoInicial, BigDecimal cargos, BigDecimal abonos, BigDecimal saldoFinal) {
        boolean Deudora = saldoInicial.add(cargos).subtract(abonos).compareTo(saldoFinal) == 0;
        boolean Acreedora = saldoInicial.add(abonos).subtract(cargos).compareTo(saldoFinal) == 0;

        if (!(Deudora && Acreedora)) {
            if (Deudora) {
                return "Deudora";
            }
            if (Acreedora) {
                return "Acreedora";
            }
        }
        return null;
    }
    @Transactional
    public void actualizarNaturaleza(Integer idCuenta, String naturaleza, boolean heredar){
        if (heredar) {
            cuentasRepository.actualizarNaturalezaHeredada(idCuenta, naturaleza);
        }else{
            cuentasRepository.actualizarNaturaleza(idCuenta, naturaleza);
        }
    }

    @Transactional
    public void actualizarCuentasAcomuladoras(List<Cuentas> cuentas) {
        Map<String, Cuentas> noCuentas = new HashMap<>();

        // Llenar el mapa con todas las cuentas
        for (Cuentas c : cuentas) {
            noCuentas.put(c.getNoCuenta(), c);
        }

        // Actualizar el idCuentaAcomuladora
        for (Cuentas c : cuentas) {
            if (c.getNivel() > 1) {
                // Obtener el padre basado en el prefijo o estructura
                String padre = cuentaPadre(c.getNoCuenta(), c.getNivel());
                Cuentas cuentaPadre = noCuentas.get(padre);

                // Verificar si se encontró la cuenta padre y asignar idCuentaAcomuladora
                if (cuentaPadre != null && cuentaPadre.getNivel() < c.getNivel()) {
                    Integer idCuentaAcomuladora = cuentaPadre.getIdCuenta();
                    c.setIdCuentaAcomuladora(idCuentaAcomuladora);
                    cuentasRepository.updateCuentaAcomuladora(c.getIdCuenta(), idCuentaAcomuladora);
                }
            }
        }
    }

    public int Nivel(String cuenta) {
        String delimitador = configuracionRepository.findById(1).orElseThrow().getDelimitador();

        if (delimitador == null) {
            String estructura = configuracionRepository.findById(1).orElseThrow().getEstructura();
            return nivelPorEstructura(cuenta, estructura);
        } else {
            if (delimitador.equals("+")) {
                String[] partes = cuenta.split("\\+");
                return partes.length;
            }
            String[] partes = cuenta.split(delimitador);
            return partes.length;
        }

    }

    private int nivelPorEstructura(String cuenta, String estructura) {
        String[] niveles = estructura.split("-");
        int longitud = 0;

        for (int i = 0; i < niveles.length; i++) {
            longitud += Integer.parseInt(niveles[i]);
            if (cuenta.length() <= longitud) {
                return i + 1;
            }
        }
        return niveles.length;
    }

    private String cuentaPadre(String noCuenta, int nivelActual) {
        String delimitador = configuracionRepository.findById(1).orElseThrow().getDelimitador();

        if (delimitador == null) {
            String estructura = configuracionRepository.findById(1).orElseThrow().getEstructura();
            return padrePorEstructura(noCuenta, estructura, nivelActual);
        } else {
            // Usar el delimitador para obtener el prefijo de la cuenta padre
            String[] partes = noCuenta.split(delimitador);
            if (partes.length >= nivelActual) {
                StringBuilder padre = new StringBuilder();
                for (int i = 0; i < nivelActual - 1; i++) {
                    padre.append(partes[i]);
                    if (i < nivelActual - 2) {
                        padre.append(delimitador);
                    }
                }
                return padre.toString();
            }
        }
        return null;
    }

    // Ajuste para obtener el padre por la estructura
    private String padrePorEstructura(String noCuenta, String estructura, int nivelActual) {
        String[] niveles = estructura.split("-");
        int longitud = 0;

        // Construir la cuenta padre según el nivel actual
        for (int i = 0; i < nivelActual - 1; i++) {
            longitud += Integer.parseInt(niveles[i]);
        }

        return (noCuenta.length() > longitud) ? noCuenta.substring(0, longitud) : null;
    }
}
