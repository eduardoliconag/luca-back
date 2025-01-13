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

@Service
public class ClienteServiceImpl implements ClienteService{
    @Autowired
    ClienteRepository clienteRepository;

    private static final String CAMPOTXT = "campo";
    private static final String ESTADOTXT = "estado";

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
     *  aquí mismo y si todo es corecto se sube a la BD.
     * @param nombreCliente Cadena que contiene el nombre del cliente.
     * @param correo Cadena que contiene el correo Electronico del cliente.
     * @param encargado Cadena que contiene el nombre del encargado.
     * @return
     * <li>campo - Referencia al campo que tuvo un problema.</li>
     * <li>estado - Indica el estado del parametro.</li>
     * <li>id_cliente - Identificador del cliente que se le asigno al subirse a la BD.</li>
     * <li>nombre - Nombre del cliente despues de filtrarse.</li>
     * <li>encargado - Nombre del encargado despues de filtrarse.</li>
     * <li>correo - Correo electronico del cliente.</li>
     */
    @Override
    public Map<String,Object> darDeAltaCliente(String nombreCliente, String correo, String encargado, Long idCliente) {
        Cliente cliente = new Cliente();
        Map<String,Object> resultado = new HashMap<String,Object>();
        if(idCliente != null){
            cliente = clienteRepository.findPorIdCliente(idCliente);
            nombreCliente = cliente.getNombreCliente();
        }

        if(nombreCliente.isEmpty()){
            resultado.put(CAMPOTXT, "NombreCliente");
            resultado.put(ESTADOTXT, 1);
            return resultado;
        }
        if(ComDatosGen.comprobarCadenas(nombreCliente) != 0) {
            resultado.put(CAMPOTXT, "NombreCliente");
            resultado.put(ESTADOTXT, 2);
            return resultado;//No cumple con el patron
        }
        if(idCliente == null && clienteRepository.existsPorNombreCliente(nombreCliente) > 0) {
            resultado.put(CAMPOTXT, "NombreCliente");
            resultado.put(ESTADOTXT, 3);
            return resultado;
        };

        int codCorreo = ComDatosGen.comprobarEmail(correo);

        if(codCorreo != 0){
            resultado.put(CAMPOTXT, "CorreoElectronico");
            resultado.put(ESTADOTXT, codCorreo);
            return resultado;
        }

        if(clienteRepository.existsPorCorreoElectronico(correo) > 0 && (idCliente == null ||
                !cliente.getCorreoElectronico().equals(correo))) {
            resultado.put(CAMPOTXT, "CorreoElectronico");
            resultado.put(ESTADOTXT, 3);
            return resultado;
        };

        if(encargado.isEmpty()){
            resultado.put(CAMPOTXT, "NombreEncargado");
            resultado.put(ESTADOTXT, 1);
            return resultado;
        }
        if(ComDatosGen.comprobarCadenas(encargado) != 0) {
            resultado.put(CAMPOTXT, "NombreEncargado");
            resultado.put(ESTADOTXT, 2);
            return resultado;
        }

        cliente.setNombreCliente(ComDatosGen.capitalizeWords(nombreCliente));
        cliente.setPersonaEncargada(ComDatosGen.capitalizeWords(encargado));
        cliente.setCorreoElectronico(correo);
        TenantContext.regresarAGeneral();
        clienteRepository.save(cliente);
        TenantContext.regresarALastTenant();
        resultado.put(ESTADOTXT, 0);
        resultado.put("id_cliente", cliente.getIdCliente());
        resultado.put("nombre",cliente.getNombreCliente());
        resultado.put("encargado",cliente.getPersonaEncargada());
        resultado.put("correo",cliente.getCorreoElectronico());
        return resultado;
    }

    /**
     * Con ayuda del idCliente buscamos el cliente relacionado para comparar sus datos actuales con los proporcionados
     *  siendo que si difieren y cumplen con el formato además de que no se utiliza un correo que ya tenga otro cliente
     *  se actualizan los datos del cliente con la nueva información.
     * @param correo Es el correo electronico que se desea asignar al cliente.
     * @param encargado Es el encargado que se desea asignar al cliente.
     * @param idCliente Es el identificador del cliente con el que se van a comparar los datos.
     */
    @Override
    public Object comprobarCliente(String correo, String encargado, Long idCliente) {
        Map<String, Object> body = new HashMap<>();

        body.put("NombreEncargado", 0);
        body.put("CorreoElectronico", 0);

        if(idCliente == null){
            return body;
        }

        Cliente cliente = clienteRepository.findPorIdCliente(idCliente);
        if(!cliente.getPersonaEncargada().equals(encargado)){
            if(encargado.isEmpty() || encargado == null){
                body.put("NombreEncargado", 1);
            } else if(ComDatosGen.comprobarCadenas(encargado) != 0){
                body.put("NombreEncargado", 2);
            }
        }

        if(!cliente.getCorreoElectronico().equals(correo)){
            int codCorreo = ComDatosGen.comprobarEmail(correo);

            if(codCorreo != 0){
                body.put("CorreoElectronico", codCorreo);
            } else if(clienteRepository.existsPorCorreoElectronico(correo) > 0) {
                body.put("CorreoElectronico", 3);
            }
        }

        return body;
    }

    /**
     * Realizamos las comprobaciones sin compararlo con un cliente directamente.
     * @param nombreCliente Cadena que contiene el nombre del cliente que se valida.
     * @param correo Cadena que se contiene el correo del cliente que se valida.
     * @param encargado Cadena que contiene el nombre del encargado relacionado al cliente.
     */
    @Override
    public Object comprobarClienteSinId(String nombreCliente, String correo, String encargado) {
        Map<String,Object> resultado = new HashMap<String,Object>();
        resultado.put("NombreCliente", 0);
        resultado.put("CorreoElectronico", 0);
        resultado.put("NombreEncargado", 0);

        if(nombreCliente.trim().isEmpty()){
            resultado.put("NombreCliente", 1);
        }
        if(ComDatosGen.comprobarCadenas(nombreCliente) == 2) {
            resultado.put("NombreCliente", 2);
        }
        if(clienteRepository.existsPorNombreCliente(nombreCliente) > 0) {
            resultado.put("NombreCliente", 3);
        };

        int codCorreo = ComDatosGen.comprobarEmail(correo);

        if(codCorreo != 0){
            resultado.put("CorreoElectronico", codCorreo);
        }

        if(clienteRepository.existsPorCorreoElectronico(correo) > 0) {
            resultado.put("CorreoElectronico", 3);
        };

        if(encargado.trim().isEmpty()){
            resultado.put("NombreEncargado", 1);
        }
        if(ComDatosGen.comprobarCadenas(encargado) == 2) {
            resultado.put("NombreEncargado", 2);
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