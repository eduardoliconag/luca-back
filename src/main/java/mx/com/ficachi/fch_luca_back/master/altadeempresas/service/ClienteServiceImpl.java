package mx.com.ficachi.fch_luca_back.master.altadeempresas.service;

import mx.com.ficachi.fch_luca_back.master.altadeempresas.entities.Cliente;
import mx.com.ficachi.fch_luca_back.master.altadeempresas.repositories.ClienteRepository;
import mx.com.ficachi.fch_luca_back.master.seleccionempresa.utilities.ComDatosGen;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;

@Service
public class ClienteServiceImpl implements ClienteService{
    @Autowired
    ClienteRepository clienteRepository;

    @Override
    public Page<Cliente> buscarClientePorNombre(String nombre, int page, int size) {
        Pageable pageable = PageRequest.of(page,size);
        return clienteRepository.findByNombreClienteContainingAndEstatus(nombre,1, pageable);
    }

    @Override
    public Map<String,Object> darDeAltaCliente(String nombreCliente) {
        Cliente cliente = new Cliente();
        Map<String,Object> resultado = new HashMap<String,Object>();

        if(nombreCliente.isEmpty()){
            resultado.put("estado", "Campo requerido no capturado");
            resultado.put("id_cliente", 0);
            return resultado;
        }
        if(ComDatosGen.comprobarCadenas(nombreCliente) != 0) {
            resultado.put("estado", 1);
            resultado.put("id_cliente", 0);
            return resultado;//No cumple con el patron
        }
        if(clienteRepository.existsByNombreCliente(nombreCliente)) {
            resultado.put("estado", "Dato existente");
            resultado.put("id_cliente", 0);
            return resultado;
        };

        cliente.setNombreCliente(ComDatosGen.capitalizeWords(nombreCliente));
        clienteRepository.save(cliente);
        resultado.put("estado", 0);
        resultado.put("id_cliente", cliente.getIdCliente());
        resultado.put("nombre",cliente.getNombreCliente());
        return resultado;
    }
}
