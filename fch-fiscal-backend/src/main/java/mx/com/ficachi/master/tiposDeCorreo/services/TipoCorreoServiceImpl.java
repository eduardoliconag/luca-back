package mx.com.ficachi.master.tiposDeCorreo.services;

import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import mx.com.ficachi.master.tiposDeCorreo.models.entities.TiposCorreos;
import mx.com.ficachi.master.tiposDeCorreo.repositories.TipoCorreoRepository;

@Service
public class TipoCorreoServiceImpl implements TipoCorreoService {

    @Autowired
    private TipoCorreoRepository repository;

    @Override
    @Transactional(readOnly = true)
    public List<TiposCorreos> findAll() {
        return repository.findAll();
    }

    @Override
    public Optional<TiposCorreos> findById(Long id) {
        return repository.findById(id);
    }

    @SuppressWarnings("null")
    @Override
    public TiposCorreos save(TiposCorreos tipoCorreo) {
        return repository.save(tipoCorreo);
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

    public List<Object[]> isUsed(Long idTipo) {
        return repository.isUsed(idTipo);
    }

	@Override
	public List<Object[]> isUsed(int idTipo) {
		// TODO Auto-generated method stub
		return null;
	}
}
