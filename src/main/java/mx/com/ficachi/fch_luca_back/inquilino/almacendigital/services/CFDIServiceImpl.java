package mx.com.ficachi.fch_luca_back.inquilino.almacendigital.services;

import com.fasterxml.jackson.dataformat.xml.XmlMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import mx.com.ficachi.fch_luca_back.inquilino.almacendigital.entities.CFDI;

import mx.com.ficachi.fch_luca_back.master.multitenant.models.entities.TenantContext;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.io.InputStream;
import java.util.HashMap;
import java.util.Map;

@Service
public class CFDIServiceImpl implements CFDIService{

    @Override
    public Map<String, Object> subirCFDI(InputStream inputStream, String name) throws IOException {
        Map<String,Object> resultado = new HashMap<String,Object>();
        XmlMapper mapeoDeXML = new XmlMapper();
        mapeoDeXML.registerModule(new JavaTimeModule());
        CFDI cfdi = mapeoDeXML.readValue(inputStream, CFDI.class);

        if(!cfdi.getVersion().equals("4.0")){
            resultado.put("Estado", 2);
            return resultado;
        }

        if(!cfdi.getReceptor().getRfc().equals(TenantContext.getCurrentRfc())){
            resultado.put("Estado", 4);
            return resultado;
        }

        resultado.put("Estado", cfdi.toString());

        return resultado;
    }

}