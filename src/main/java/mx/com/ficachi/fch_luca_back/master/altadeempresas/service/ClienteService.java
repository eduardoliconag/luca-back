package mx.com.ficachi.fch_luca_back.master.altadeempresas.service;

import mx.com.ficachi.fch_luca_back.master.altadeempresas.entities.Cliente;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

@Service
public interface ClienteService {

    List<Map<String, Object>> buscarClientePorNombre(String nombre, int pagina);

    Map<String,Object> darDeAltaCliente(String nombreCliente, String correo, String encargado, Long idCliente);

    Object comprobarCliente(String correo, String encargado, Long idCliente);

    Object comprobarClienteSinId(String nombreCliente, String correo, String encargado);

    Cliente extraerClientePorNombre(String nombre);

}