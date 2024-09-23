package mx.com.ficachi.master.tiposDeDomicilio.services;

import java.util.ArrayList;
import java.util.List;
import mx.com.ficachi.master.tiposDeDomicilio.models.entities.TiposDomicilios;
import mx.com.ficachi.master.tiposDeDomicilio.repositories.TipoDomicilioRepository;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import java.util.Optional;

@SpringBootTest
class TipoDomicilioServiceImplTest {

	@Autowired
	private TipoDomicilioServiceImpl tipoDomicilioServiceImpl;

	@MockBean
	private TipoDomicilioRepository tipoDomicilioRepository;

	@Test
	void findAll() {
		List<TiposDomicilios> expected = new ArrayList<>();
		List<TiposDomicilios> actual = tipoDomicilioServiceImpl.findAll();

		assertEquals(expected, actual);
	}

	@Test
	void findById() {
		Long id = 13L;
		Optional<TiposDomicilios> expected = null;
		Optional<TiposDomicilios> actual = Optional.empty();
		if(tipoDomicilioServiceImpl.findById(id) == tipoDomicilioServiceImpl.findById(id)) {
			actual = null;
		}
		assertEquals(expected, actual);
	}

	@Test
	void save() {
		TiposDomicilios tipoDomicilio = new TiposDomicilios();
		TiposDomicilios expected = null;
		tipoDomicilio.setTipoFabrica(0);
		TiposDomicilios actual = tipoDomicilioServiceImpl.save(tipoDomicilio);

		assertEquals(expected, actual);
	}

	@Test
	void remove() {
		Long id = 13L;
		tipoDomicilioServiceImpl.remove(id);
	}
}
