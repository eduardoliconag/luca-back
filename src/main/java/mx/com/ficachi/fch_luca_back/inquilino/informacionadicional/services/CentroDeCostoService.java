package mx.com.ficachi.fch_luca_back.inquilino.informacionadicional.services;

import mx.com.ficachi.fch_luca_back.inquilino.informacionadicional.entities.CentroDeCosto;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

@Service
public interface CentroDeCostoService {

    List<Map<String, Object>> obtenerCentrosDeCostos(String nombre);

    Map<String, Object> darDeAltaCentro(int sup, String nom);

    Map<String, Object> actualizarCentro(int id, String  nom);

    Map<String, Object> eliminarCentro(int id);

    Map<String, Object> page(Pageable pageable, String nombre);

    Map<String, Object> obtenerRama(Long id, String nombre);

    Map<String, Object> buscarJerarquia(String nombre);

}