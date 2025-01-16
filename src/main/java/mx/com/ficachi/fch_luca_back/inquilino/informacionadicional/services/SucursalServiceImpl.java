package mx.com.ficachi.fch_luca_back.inquilino.informacionadicional.services;

import com.fasterxml.jackson.core.JsonProcessingException;
import mx.com.ficachi.fch_luca_back.inquilino.informacionadicional.entities.Sucursal;
import mx.com.ficachi.fch_luca_back.inquilino.informacionadicional.repositories.SucursalRepository;
import mx.com.ficachi.fch_luca_back.master.seleccionempresa.utilities.ComDatosGen;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.*;

@Service
public class SucursalServiceImpl implements SucursalService{

    @Autowired
    SucursalRepository sucursalRepo;

    /**
     * Se valida que ambas cadenas cumplan con su respectivo formato y validaciones, en caso que sean validas será dada
     *  de alta la sucursal.
     * @param nombre Cadena para el nombre de la sucursal.
     * @param codigo Cadena para el código postal de la sucursal.
     * @return
     */
    @Override
    public Map<String, Object> darDeAltaSucursal(String nombre, String codigo) {
        Map<String, Object> resultado = new HashMap<>();

        resultado.put("Estado", 5);
        resultado.put("Nombre", ComDatosGen.comprobarCadenasAlfY7Simb(nombre));
        resultado.put("CodigoPostal", ComDatosGen.comprobarCadenasNum10Dig(codigo));

        if(resultado.get("Nombre").equals(0)){
            resultado.put("Nombre", sucursalRepo.existsPorNombre(nombre));
        }
        if(!resultado.containsValue(1) && !resultado.containsValue(2) && !resultado.containsValue(3)){
            Sucursal nuevo = new Sucursal();
            nuevo.setNombreSucursal(nombre);
            nuevo.setCodigoPostal(Long.parseLong(codigo));
            sucursalRepo.save(nuevo);
            resultado.put("Estado", 0);
        }
        return resultado;
    }

    /**
     * Permite extraer las sucursales de la BD haciendo uso de algunos filtros.
     * @param fNombre Filtro de Nombre.
     * @param fCodigo Filtro de Codigo Postal.
     * @param elementos Elementos por pagina.
     */
    @Override
    public List<Map<String, Object>> obtenerSucursales(String fNombre, String fCodigo, int pagina, int elementos) {
        Pageable pageable = PageRequest.of(pagina, elementos);
        return sucursalRepo.obtenerSucursales(fNombre, fCodigo, pageable).getContent();
    }

    /**
     * Extraemos una Sucursal de la BD por medio del identificador dado.
     * @param idSucursal Identificador de la sucursal a buscar.
     */
    @Override
    public Map<String, Object> obtenerSucursal(Long idSucursal) throws JsonProcessingException {

        Optional<Sucursal> sucursalOptional = sucursalRepo.findPorIdSucursal(idSucursal);

        if(!sucursalOptional.isPresent()){
            return Collections.emptyMap();
        }

        Sucursal original = sucursalOptional.get();
        Map<String,Object> resultado = new HashMap<String,Object>();

        resultado.put("Nombre", original.getNombreSucursal());
        resultado.put("CodigoPostal", original.getCodigoPostal());

        return resultado;
    }

    /**
     * En caso de que exista la sucursal y sus datos sean validos, se hará la actualización de la misma.
     * @param id Identificador de la sucursal a actualizar.
     * @param nombre Cadena que se actualizara como nombre.
     * @param codigo Cadena que se usará para el codigo postal.
     * @return
     */
    @Override
    public Map<String, Object> actualizarSucursal(Long id, String nombre, String codigo) {
        Map<String, Object> resultado = new HashMap<>();
        Optional<Sucursal> sucursalOptional = sucursalRepo.findPorIdSucursal(id);

        if(!sucursalOptional.isPresent()){
            resultado.put("Estado", 4);
            return resultado;
        }
        resultado.put("Estado", 5);
        resultado.put("Nombre", ComDatosGen.comprobarCadenasAlfY7Simb(nombre));
        resultado.put("CodigoPostal", ComDatosGen.comprobarCadenasNum10Dig(codigo));

        if(!sucursalOptional.get().getNombreSucursal().equals(nombre) && resultado.get("Nombre").equals(0)){
            resultado.put("Nombre", sucursalRepo.existsPorNombre(nombre));
        }
        if(!resultado.containsValue(1) && !resultado.containsValue(2) && !resultado.containsValue(3)){
            Sucursal actualizar = sucursalOptional.get();
            actualizar.setNombreSucursal(nombre);
            actualizar.setCodigoPostal(Long.parseLong(codigo));
            sucursalRepo.save(actualizar);
            resultado.put("Estado", 0);
        }
        return resultado;
    }

    /**
     * Encargado de comprobar que la sucursal exista para luego eliminarla.
     * @param id Identificador de la sucursal a eliminar.
     */
    @Override
    public Map<String, Object> eliminarSucursal(Long id) {
        Map<String, Object> resultado = new HashMap<>();
        Optional<Sucursal> sucursalOptional = sucursalRepo.findPorIdSucursal(id);

        if(!sucursalOptional.isPresent()){
            resultado.put("Estado", 4);
            return resultado;
        }

        sucursalRepo.eliminarSucursalPorId(id);
        resultado.put("Estado", 0);
        return resultado;
    }

}