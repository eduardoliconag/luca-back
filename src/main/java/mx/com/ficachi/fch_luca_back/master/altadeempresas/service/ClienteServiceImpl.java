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
        if(!nombreCliente.isEmpty()){
            if(ComDatosGen.comprobarCadenas(nombreCliente) == 0){
                if(!clienteRepository.existsByNombreCliente(nombreCliente)){
                    Cliente cliente = new Cliente();
                    cliente.setNombreCliente(ComDatosGen.capitalizeWords(nombreCliente));
                    clienteRepository.save(cliente);
                    return 0;
                }return "Dato existente";
            }return 1; //No cumple con el patron
        }return "Campo requerido no capturado";
    }
}
