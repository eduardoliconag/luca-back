package mx.com.ficachi.master.tiposDeTelefono.services;

import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import mx.com.ficachi.master.tiposDeTelefono.models.entities.TiposTelefonos;
import mx.com.ficachi.master.tiposDeTelefono.repositories.TipoTelefonoRepository;

@Service
public class TipoTelefonoServiceImpl implements TipoTelefonoService {

    @Autowired
    private TipoTelefonoRepository repository;

    @Override
    @Transactional(readOnly = true)
    public List<TiposTelefonos> findAll() {
        return repository.findAll();
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<TiposTelefonos> findById(Long id) {
        return repository.findById(id);
    }

    @SuppressWarnings("null")
    @Override
    public TiposTelefonos save(TiposTelefonos tiposTelefonos) {
        return repository.save(tiposTelefonos);
    }

    @SuppressWarnings("null")
    @Override
    public void remove(Long id) {
        repository.deleteById(id);
    }

    @Override
    public boolean isDuplicate(String nombre) {
        return repository.existsByNombreTipo(nombre);
    }

    public List<Object[]> isUsed(int idTipo) {
        return repository.isUsed(idTipo);
    }
    
}
