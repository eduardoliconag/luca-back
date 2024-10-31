package mx.com.ficachi.fch_luca_back.master.altadeempresas.service;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import mx.com.ficachi.fch_luca_back.master.altadeempresas.entities.CentroDeCosto;
import mx.com.ficachi.fch_luca_back.master.altadeempresas.entities.RegimenFiscal;
import mx.com.ficachi.fch_luca_back.master.altadeempresas.repositories.CentroDeCostoRepository;
import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collector;
import java.util.stream.Collectors;

@Service
public class CentroDeCostoServiceImpl implements CentroDeCostoService{
    @Autowired
    CentroDeCostoRepository centroDeCostoRepository;

    @Override
    public void guardarListaCentroDeCosto(List<CentroDeCosto> listaCentroDeCosto) {
            centroDeCostoRepository.saveAll(listaCentroDeCosto);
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
}
