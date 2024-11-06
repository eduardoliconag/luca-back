package mx.com.ficachi.fch_luca_back.master.altadeempresas.service;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import mx.com.ficachi.fch_luca_back.master.altadeempresas.entities.CentroDeCosto;
import mx.com.ficachi.fch_luca_back.master.altadeempresas.entities.RegimenFiscal;
import mx.com.ficachi.fch_luca_back.master.altadeempresas.repositories.CentroDeCostoRepository;
import mx.com.ficachi.fch_luca_back.master.multitenant.services.TenantService;
import mx.com.ficachi.fch_luca_back.master.seleccionempresa.entities.Empresa;
import mx.com.ficachi.fch_luca_back.master.seleccionempresa.repositories.EmpresaRepository;
import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

import java.sql.JDBCType;
import java.util.*;
import java.util.stream.Collector;
import java.util.stream.Collectors;

@Service
public class CentroDeCostoServiceImpl implements CentroDeCostoService{
    @Autowired
    CentroDeCostoRepository centroDeCostoRepository;
    @Autowired
    TenantService tenantService;

    @Override
    public void guardarListaCentroDeCosto(List<CentroDeCosto> listaCentroDeCosto) {
            centroDeCostoRepository.saveAll(listaCentroDeCosto);
    }
    @Override
    public void elimnarListaCentroDeCosto(List<CentroDeCosto> listaCentroDeCosto) {
        centroDeCostoRepository.deleteAll(listaCentroDeCosto);
    }
    @Override
    public List<CentroDeCosto> obtenerListaCentroDeCosto(String busqueda){
        try {
            ObjectMapper objectMapper = new ObjectMapper();
            JSONObject jsonObject = new JSONObject(busqueda);

            List<String> listaNombreCentroDeCosto = objectMapper.readValue(
                    jsonObject.getJSONArray("centrodecostos").toString(),
                    new TypeReference<List<String>>() {
                    });
            return listaNombreCentroDeCosto.stream()
                    .map(nombre -> {
                        CentroDeCosto centroDeCosto = new CentroDeCosto();
                        centroDeCosto.setNombreCentroDeCosto(nombre);
                        return centroDeCosto;
                    })
                    .collect(Collectors.toList());


        }catch ( Exception e){
            return Collections.emptyList();
        }
    }

    @Override
    public void guardarJsonCentroDeCostos (String request){
        guardarListaCentroDeCosto(obtenerListaCentroDeCosto(request));
    }

    @Override
    public List<Map<String, Object>> obtenerCentroDeCostos(Empresa empresa) {
            tenantService.changeTenant(empresa.getUrl());
            List<Map<String,Object>> listaCentroCostos = centroDeCostoRepository.obtenerCentroCosto();
            tenantService.changeTenant("fch_luca_general");
            return (listaCentroCostos == null)?Collections.emptyList() : listaCentroCostos;

    }
}
