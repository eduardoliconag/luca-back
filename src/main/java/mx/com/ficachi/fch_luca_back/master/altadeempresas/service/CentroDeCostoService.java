package mx.com.ficachi.fch_luca_back.master.altadeempresas.service;

import mx.com.ficachi.fch_luca_back.master.altadeempresas.entities.CentroDeCosto;
import mx.com.ficachi.fch_luca_back.master.seleccionempresa.entities.Empresa;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

@Service
public interface CentroDeCostoService {
    void guardarListaCentroDeCosto( List<CentroDeCosto> listaCentroDeCosto );
    List<CentroDeCosto> obtenerListaCentroDeCosto(String busqueda);
    void guardarJsonCentroDeCostos (String request);
    public void elimnarListaCentroDeCosto(List<CentroDeCosto> listaCentroDeCosto);
    List<Map<String,Object>> obtenerCentroDeCostos (Empresa empresa);
}
