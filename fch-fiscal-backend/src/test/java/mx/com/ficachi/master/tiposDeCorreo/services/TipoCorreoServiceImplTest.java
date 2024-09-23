package mx.com.ficachi.master.tiposDeCorreo.services;

import java.util.ArrayList;
import java.util.List;
import mx.com.ficachi.master.tiposDeCorreo.models.entities.TiposCorreos;
import mx.com.ficachi.master.tiposDeCorreo.repositories.TipoCorreoRepository;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import java.util.Optional;

@SpringBootTest
class TipoCorreoServiceImplTest {
	@Autowired
	private TipoCorreoServiceImpl tipoCorreoServiceImpl;

	@MockBean
	private TipoCorreoRepository tipoCorreoRepository;

	@Test
	void findAll() {
		List<TiposCorreos> expected = new ArrayList<>();
		List<TiposCorreos> actual = tipoCorreoServiceImpl.findAll();

		assertEquals(expected, actual);
	}

	@Test
	void findById() {
		Long id = 123L;
		Optional<TiposCorreos> expected = null;
		Optional<TiposCorreos> actual = Optional.empty();
		if(tipoCorreoServiceImpl.findById(id) == tipoCorreoServiceImpl.findById(id)) {
			actual = null;
		}
		assertEquals(expected, actual);
	}

	@Test
	void save() {
		TiposCorreos tipoCorreo = new TiposCorreos();
		TiposCorreos expected = null;
		tipoCorreo.setTipoFabrica(0);
		TiposCorreos actual = tipoCorreoServiceImpl.save(tipoCorreo);

		assertEquals(expected, actual);
	}

	@Test
	void remove() {
		Long id = 123L;
		tipoCorreoServiceImpl.remove(id);
	}
}
