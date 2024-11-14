package mx.com.ficachi.fch_luca_back.master.altadeempresas.service;

import mx.com.ficachi.fch_luca_back.master.altadeempresas.entities.Cliente;
import mx.com.ficachi.fch_luca_back.master.altadeempresas.repositories.ClienteRepository;
import mx.com.ficachi.fch_luca_back.master.seleccionempresa.utilities.ComDatosGen;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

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
    public Object darDeAltaCliente(String nombreCliente) {
        Cliente cliente = new Cliente();

        if(nombreCliente.isEmpty()) return "Campo requerido no capturado";
        if(ComDatosGen.comprobarCadenas(nombreCliente) != 0) return 1;//No cumple con el patron
        if(clienteRepository.existsByNombreCliente(nombreCliente)) return "Dato existente";

        cliente.setNombreCliente(ComDatosGen.capitalizeWords(nombreCliente));
        clienteRepository.save(cliente);
        return 0;
    }
}
