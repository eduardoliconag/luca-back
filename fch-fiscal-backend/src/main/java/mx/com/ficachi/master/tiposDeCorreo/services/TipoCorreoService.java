package mx.com.ficachi.master.tiposDeCorreo.services;

import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Service;

import mx.com.ficachi.master.tiposDeCorreo.models.entities.TiposCorreos;

@Service
public interface TipoCorreoService {
    
    List<TiposCorreos> findAll();
    
    Optional<TiposCorreos> findById(Long id);

    TiposCorreos save(TiposCorreos tiposCorreos);

    void remove(Long id);

    boolean isDuplicate(String nombre);

    List<Object[]> isUsed(int idTipo);

}
