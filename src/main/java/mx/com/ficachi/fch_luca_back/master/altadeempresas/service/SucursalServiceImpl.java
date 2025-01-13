package mx.com.ficachi.fch_luca_back.master.altadeempresas.service;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import mx.com.ficachi.fch_luca_back.master.altadeempresas.entities.Sucursal;
import mx.com.ficachi.fch_luca_back.master.altadeempresas.repositories.SucursalRepository;
import mx.com.ficachi.fch_luca_back.master.multitenant.models.entities.TenantContext;
import mx.com.ficachi.fch_luca_back.master.multitenant.services.TenantService;
import mx.com.ficachi.fch_luca_back.master.seleccionempresa.entities.Empresa;
import mx.com.ficachi.fch_luca_back.master.seleccionempresa.repositories.EmpresaRepository;
import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class SucursalServiceImpl implements  SucursalService{

    @Autowired
    SucursalRepository sucursalRepository;
    @Autowired
    TenantService tenantService;

    @Override
    public void guardarListaSucursal(List<Sucursal> listaSucursal) {
        TenantContext.regresarAGeneral();
        sucursalRepository.saveAll(listaSucursal);
        TenantContext.regresarALastTenant();
    }
    @Override
    public void eliminarListaSucursal(List<Sucursal> listaSucursal) {
        sucursalRepository.deleteAll(listaSucursal);
    }

    @Override
    public List<Sucursal> obtenerListaSucursal(String busqueda) {
        try {
            ObjectMapper objectMapper = new ObjectMapper();
            JSONObject jsonObject = new JSONObject(busqueda);

            List<String> listaNombreSucursal = objectMapper.readValue(
                    jsonObject.getJSONArray("sucursal").toString(),
                    new TypeReference<List<String>>() {
                    });
            return listaNombreSucursal.stream()
                    .map(nombre -> {
                        Sucursal sucursal = new Sucursal();
                        sucursal.setNombreSucursal(nombre);
                        return sucursal;
                    })
                    .collect(Collectors.toList());


        }catch ( Exception e){
            return Collections.emptyList();
        }
    }

    @Override
    public void guardarJsonSucursal(String request) {
        guardarListaSucursal(obtenerListaSucursal(request));
    }

    /**
     * Estan comentadas las lineas porque necesitamos comprobar que sea necesario hacer el cambio.
     *  (Se recomienda hacer uso de los metodos ya creados de TenantContext para cambiar de Tenant sin tener que
     *  usar changeTenant).
     * @param empresa
     * @return
     */
    @Override
    public List<Sucursal> obtenerSucursales(Empresa empresa) {
            String url = empresa.getUrl();
            //tenantService.changeTenant(url);
            List<Sucursal> listaSucursales = sucursalRepository.findAll();
            //tenantService.changeTenant("fch_luca_general");
            return ( listaSucursales == null )? Collections.emptyList() : listaSucursales;

    }
}
