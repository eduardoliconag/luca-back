package mx.com.ficachi.fch_luca_back.master.altadeempresas.service;

import mx.com.ficachi.fch_luca_back.master.altadeempresas.entities.Cliente;
import mx.com.ficachi.fch_luca_back.master.altadeempresas.repositories.ClienteRepository;
import mx.com.ficachi.fch_luca_back.master.multitenant.models.entities.TenantContext;
import mx.com.ficachi.fch_luca_back.master.seleccionempresa.utilities.ComDatosGen;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static mx.com.ficachi.fch_luca_back.master.seleccionempresa.utilities.Constantes.*;

@Service
public class ClienteServiceImpl implements ClienteService{
    private final ClienteRepository clienteRepository;

    public ClienteServiceImpl(ClienteRepository clienteRepository) {
        this.clienteRepository = clienteRepository;
    }

    /**
     * Extraemos todos los clientes que contengan la cadena de la variable nombre en su columna 'nombre_cliente',
     *  'correo_electronico' o 'persona_encargada' y tengan estatus 1.
     * @param nombre Cadena para filtrar lista.
     * @return Lista de clientes.
     */
    @Override
    public List<Map<String, Object>> buscarClientePorNombre(String nombre, int pagina) {
        Pageable pageable = PageRequest.of(pagina,10);
        return clienteRepository.findByNombreClienteContainingAndEstatus(nombre,1, pageable).getContent();
    }

    /**
     * Se comprueba que los parametros recibidos cumplan sus validaciones, además de ser necesario se corrigen
     *  aquí mismo.
     * @param nombreCliente Cadena que contiene el nombre del cliente.
     * @return
     * <li>campo - Referencia al campo que tuvo un problema.</li>
     * <li>estado - Indica el estado del parametro.</li>
     * <li>id_cliente - Identificador del cliente que se le asigno al subirse a la BD.</li>
     * <li>nombre - Nombre del cliente despues de filtrarse.</li>
     */
    @Override
    public Map<String,Object> darDeAltaCliente(String nombreCliente, Long idCliente) {
        Cliente cliente = new Cliente();
        Map<String,Object> resultado = new HashMap<>();

        if(idCliente != null){
            cliente = clienteRepository.findPorIdCliente(idCliente);
            nombreCliente = cliente.getNombreCliente();
        }
        if(nombreCliente.isEmpty()){
            resultado.put(CADENA_CAMPO, CLIENTE_NOMBRE);
            resultado.put(KEY_ESTATUS, CODIGO_VACIO);
            return resultado;
        }
        if(ComDatosGen.comprobarCadenas(nombreCliente) != 0) {
            resultado.put(CADENA_CAMPO, CLIENTE_NOMBRE);
            resultado.put(KEY_ESTATUS, CODIGO_SNFORMATO);
            return resultado;
        }
        if(idCliente == null && clienteRepository.existsPorNombreCliente(nombreCliente) > 0) {
            resultado.put(CADENA_CAMPO, CLIENTE_NOMBRE);
            resultado.put(KEY_ESTATUS, CODIGO_EXISTENTE);
            return resultado;
        }

        cliente.setNombreCliente(ComDatosGen.capitalizeWords(nombreCliente));
        TenantContext.regresarAGeneral();
        clienteRepository.save(cliente);
        TenantContext.regresarALastTenant();
        resultado.put(KEY_ESTATUS, CODIGO_EXITO);
        resultado.put(CLIENTE_ID, cliente.getIdCliente());
        resultado.put(CADENA_NOMBRE, cliente.getNombreCliente());
        return resultado;
    }

    /**
     * Con ayuda del idCliente buscamos el cliente relacionado.
     * @param idCliente Es el identificador del cliente con el que se van a comparar los datos.
     */
    @Override
    public Object comprobarCliente(Long idCliente) {
        Map<String, Object> body = new HashMap<>();

        body.put(CLIENTE_ID, CODIGO_EXITO);

        if (idCliente == null){
            body.put(CLIENTE_ID, CODIGO_VACIO);
        } else if(idCliente <= 0){
            body.put(CLIENTE_ID, CODIGO_SNFORMATO);
        } else if (clienteRepository.findPorIdCliente(idCliente) == null) {
            body.put(CLIENTE_ID, CODIGO_SNCOINCIDENCIAS);
        }

        return body;
    }

    /**
     * Realizamos las comprobaciones sin compararlo con un cliente directamente.
     * @param nombreCliente Cadena que contiene el nombre del cliente que se valida.
     */
    @Override
    public Object comprobarClienteSinId(String nombreCliente) {
        Map<String,Object> resultado = new HashMap<>();
        resultado.put(CLIENTE_NOMBRE, CODIGO_EXITO);

        if(nombreCliente.trim().isEmpty()){
            resultado.put(CLIENTE_NOMBRE, CODIGO_VACIO);
        }
        if(ComDatosGen.comprobarCadenas(nombreCliente) == CODIGO_SNFORMATO) {
            resultado.put(CLIENTE_NOMBRE, CODIGO_SNFORMATO);
        }
        if(clienteRepository.existsPorNombreCliente(nombreCliente) > 0) {
            resultado.put(CLIENTE_NOMBRE, CODIGO_EXISTENTE);
        }
        return resultado;
    }

    /**
     * Con ayuda de una cadena que contiene el nombre del cliente vamos a revisar si existe y en caso que sea así,
     *  extraemos a este mismo.
     * @param nombre Cadena que contiene el nombre del cliente.
     */
    @Override
    public Cliente extraerClientePorNombre(String nombre) {
        if(clienteRepository.existsPorNombreCliente(nombre) > 0){
            return clienteRepository.findPorNombreCliente(nombre);
        }
        return null;
    }
}