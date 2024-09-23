package mx.com.ficachi.master.tiposDeDomicilio.services;

import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Service;

import mx.com.ficachi.master.tiposDeDomicilio.models.entities.TiposDomicilios;

@Service
public interface TipoDomicilioService {

    List<TiposDomicilios> findAll();

    Optional<TiposDomicilios> findById(Long id);

    TiposDomicilios save(TiposDomicilios tipoDomicilio);

    void remove(Long id);

    boolean isDuplicate(String nombre);

    List<Object[]> isUsed(Long idTipo);
    
}
