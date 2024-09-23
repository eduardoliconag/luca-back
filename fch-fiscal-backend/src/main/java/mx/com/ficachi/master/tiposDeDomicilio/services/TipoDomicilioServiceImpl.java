package mx.com.ficachi.master.tiposDeDomicilio.services;

import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import mx.com.ficachi.master.tiposDeDomicilio.models.entities.TiposDomicilios;
import mx.com.ficachi.master.tiposDeDomicilio.repositories.TipoDomicilioRepository;

@Service
public class TipoDomicilioServiceImpl implements TipoDomicilioService {

    @Autowired
    private TipoDomicilioRepository repository;

    @Override
    @Transactional(readOnly = true)
    public List<TiposDomicilios> findAll() {
        return repository.findAll();
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<TiposDomicilios> findById(Long id) {
        return repository.findById(id);
    }

    @SuppressWarnings("null")
    @Override
    public TiposDomicilios save(TiposDomicilios tipoDomicilio) {
        return repository.save(tipoDomicilio);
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

	@Override
	public List<Object[]> isUsed(Long idTipo) {
		// TODO Auto-generated method stub
		return null;
	}
    
}
