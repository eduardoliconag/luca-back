package mx.com.ficachi.fch_luca_back.inquilino.informacionadicional.repositories;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.Map;

public interface CustomBancoRepository {
    Page<Map<String, Object>> obtenerBancosDinamico(String bd, String nombre, Pageable pageable);
}
