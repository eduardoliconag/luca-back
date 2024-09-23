package mx.com.ficachi.master.tiposDeTelefono.services;

import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Service;

import mx.com.ficachi.master.tiposDeTelefono.models.entities.TiposTelefonos;

@Service
public interface TipoTelefonoService {
    
    List<TiposTelefonos> findAll();

    Optional<TiposTelefonos> findById(Long id);

    TiposTelefonos save(TiposTelefonos tiposTelefonos);

    void remove(Long id);

    boolean isDuplicate(String nombre);

    List<Object[]> isUsed(int idTipo);

}
