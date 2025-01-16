package mx.com.ficachi.fch_luca_back.inquilino.informacionadicional.services;

import mx.com.ficachi.fch_luca_back.inquilino.informacionadicional.entities.Sucursal;
import mx.com.ficachi.fch_luca_back.inquilino.informacionadicional.repositories.SucursalRepository;
import mx.com.ficachi.fch_luca_back.master.seleccionempresa.utilities.ComDatosGen;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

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

}