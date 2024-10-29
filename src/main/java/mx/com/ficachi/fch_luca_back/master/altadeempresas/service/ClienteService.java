package mx.com.ficachi.fch_luca_back.master.altadeempresas.service;

import mx.com.ficachi.fch_luca_back.master.altadeempresas.entities.Cliente;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Service;

@Service
public interface ClienteService {
    Page<Cliente> buscarClientePorNombre(String nombre, int page, int size);
    Object darDeAltaCliente(String nombreCliente);
}
