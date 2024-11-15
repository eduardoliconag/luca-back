package mx.com.ficachi.fch_luca_back.master.altadeempresas.service;

import mx.com.ficachi.fch_luca_back.master.altadeempresas.entities.Cliente;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Service;

import java.util.Map;

@Service
public interface ClienteService {
    Page<Cliente> buscarClientePorNombre(String nombre, int page, int size);
    Map<String,Object> darDeAltaCliente(String nombreCliente);
}
