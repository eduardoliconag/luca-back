package mx.com.ficachi.fch_luca_back.master.altadeempresas.service;


import mx.com.ficachi.fch_luca_back.master.altadeempresas.entities.Sucursal;
import mx.com.ficachi.fch_luca_back.master.seleccionempresa.entities.Empresa;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public interface SucursalService {
    void guardarListaSucursal( List<Sucursal> listaSucursal );
    List<Sucursal> obtenerListaSucursal(String busqueda);
    public void guardarJsonSucursal (String request);
    public void eliminarListaSucursal(List<Sucursal> listaSucursal);
    List<Sucursal> obtenerSucursales(Empresa empresa);
}
