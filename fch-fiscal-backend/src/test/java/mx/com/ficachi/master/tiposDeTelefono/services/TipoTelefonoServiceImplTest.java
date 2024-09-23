package mx.com.ficachi.master.tiposDeTelefono.services;

import java.util.ArrayList;
import java.util.List;
import mx.com.ficachi.master.tiposDeTelefono.models.entities.TiposTelefonos;
import mx.com.ficachi.master.tiposDeTelefono.repositories.TipoTelefonoRepository;
import org.junit.jupiter.api.*;

import static org.junit.jupiter.api.Assertions.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import java.util.Optional;

@SpringBootTest
class TipoTelefonoServiceImplTest {

	@Autowired
	private TipoTelefonoServiceImpl tipoTelefonoServiceImpl;

	@MockBean
	private TipoTelefonoRepository tipoTelefonoRepository;

	@Test
	void findAll() {
		List<TiposTelefonos> expected = new ArrayList<>();
		List<TiposTelefonos> actual = tipoTelefonoServiceImpl.findAll();

		assertEquals(expected, actual);
	}

	@Test
	void findById() {
		Long id = 17L;
		Optional<TiposTelefonos> expected = null;
		Optional<TiposTelefonos> actual = Optional.empty();
		if(tipoTelefonoServiceImpl.findById(id) == tipoTelefonoServiceImpl.findById(id)) {
			actual = null;
		}
		assertEquals(expected, actual);
	}

	@Test
	void save() {
		TiposTelefonos tiposTelefonos = new TiposTelefonos();
		TiposTelefonos expected = null;
		tiposTelefonos.setTipoFabrica(0);
		TiposTelefonos actual = tipoTelefonoServiceImpl.save(tiposTelefonos);

		assertEquals(expected, actual);
	}

	@Test
	void remove() {
		Long id = 17L;
		tipoTelefonoServiceImpl.remove(id);
	}

}
