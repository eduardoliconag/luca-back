package mx.com.ficachi.inquilino.services.balanzaDeComprobacion;

import mx.com.ficachi.inquilino.models.balanzaDeComprobacion.DetallesBalanzas;
import mx.com.ficachi.inquilino.repositories.balanzaDeComprobacion.DetallesBalanzaRepository;
import mx.com.ficachi.inquilino.utilities.UsuarioActual;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Service
public class DetallesBalanzaService {

    @Autowired
    private DetallesBalanzaRepository detallesRepository;
    @Autowired
    private UsuarioActual usuarioActual;

    @Transactional
    public void guardarDetalles (List<DetallesBalanzas> detallesBalanzas){

        detallesRepository.saveAll(detallesBalanzas);
    }
    public void guardarDetallesBalanza(List<DetallesBalanzas> detallesBalanzas,
                                       String cuenta,
                                       BigDecimal saldoInicial,
                                       BigDecimal cargos, BigDecimal abonos,
                                       BigDecimal saldoFinal, Integer mes) {
        DetallesBalanzas detalle = new DetallesBalanzas();
        String ejercicioActivo = usuarioActual.getEjercicioActivo();
        detalle.setNoCuenta(cuenta);  // Guardar el noCuenta para asignar después
        detalle.setPeriodoEjercicio(Integer.parseInt(ejercicioActivo));
        detalle.setPeriodoMes(mes);
        detalle.setSaldoInicial(saldoInicial);
        detalle.setCargo(cargos);
        detalle.setAbono(abonos);
        detalle.setSaldoFinal(saldoFinal);
        detallesBalanzas.add(detalle);
    }
    @Transactional
    public void eliminarPorPeriodo(Integer periodoEjercicio, Integer periodoMes) {
        if (periodoEjercicio != null) {
            detallesRepository.deleteByPeriodoEjercicio(periodoEjercicio);
        } else if (periodoMes != null) {
            if (!detallesRepository.existsByPeriodoMes(periodoMes)) {
                throw new IllegalArgumentException("El periodo es inválido o no contiene datos para eliminar");
            }
            detallesRepository.deleteByPeriodoMes(periodoMes);
        } else {
            throw new IllegalArgumentException("Debe especificar un mes o seleccionar el periodo para poder eliminar.");
        }
    }

}