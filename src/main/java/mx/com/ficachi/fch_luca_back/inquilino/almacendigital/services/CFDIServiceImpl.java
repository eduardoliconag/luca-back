package mx.com.ficachi.fch_luca_back.inquilino.almacendigital.services;

import com.fasterxml.jackson.dataformat.xml.XmlMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import mx.com.ficachi.fch_luca_back.inquilino.almacendigital.controller.AdministradorDeCFDIs;
import mx.com.ficachi.fch_luca_back.inquilino.almacendigital.entities.CFDI;

import mx.com.ficachi.fch_luca_back.inquilino.almacendigital.entities.CatalogoCFDI;
import mx.com.ficachi.fch_luca_back.inquilino.almacendigital.entities.CfdiRelacionados;
import mx.com.ficachi.fch_luca_back.inquilino.almacendigital.repositories.CatalogoCFDIRepository;
import mx.com.ficachi.fch_luca_back.inquilino.almacendigital.repositories.DatosCFDIXMLRepository;
import mx.com.ficachi.fch_luca_back.master.multitenant.models.entities.TenantContext;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.io.InputStream;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import java.util.logging.Level;
import java.util.logging.Logger;

@Service
public class CFDIServiceImpl implements CFDIService{

    @Autowired
    DatosCFDIXMLRepository datosCFDIXMLRepo;

    @Autowired
    CatalogoCFDIRepository catalogoCFDIRepo;

    Logger logger = Logger.getLogger(CFDIServiceImpl.class.getName());

    @Override
    public String subirCFDI(InputStream inputStream, String name) throws IOException {
        String resultado = null;
        XmlMapper mapeoDeXML = new XmlMapper();
        mapeoDeXML.registerModule(new JavaTimeModule());
        Set<String> tiposValidos = Set.of("I", "E", "P");
        try {
            CFDI cfdi = mapeoDeXML.readValue(inputStream, CFDI.class);

            System.out.println();
            System.out.println(cfdi.toString());

            if(!cfdi.getVersion().equals("4.0")){
                resultado = name + " : El CFDI no es versión 4.0.";
                return resultado;
            }

            if(!cfdi.getReceptor().getRfc().equals(TenantContext.getCurrentRfc())){
                resultado = name + " : El RFC del receptor no coincide con la empresa actual.";
                return resultado;
            }

            if(datosCFDIXMLRepo.existPorUUID(cfdi.getComplemento().getTimbreFiscalDigital().getUuid()) != 0){
                resultado = name + " : El CFDI ya existe en la BD.";
                return resultado;
            }

            if(!tiposValidos.contains(cfdi.getTipoDeComprobante())){
                resultado = name + " : El tipo de comprobante del CFDI ingresado no es admitido.";
                return resultado;
            }

            if(cfdi.getTipoDeComprobante().equals("P")){
                // Hacer lo correspondiente para un CFDI de pagos.
            } else {
                if(cfdi.getCfdiRelacionados() != null){
                    cfdi.getCfdiRelacionados().forEach(relacion -> {
                        guardarCatalogodeCFDIRelacionado(relacion);

                    });

                }

            }

            return resultado;
        } catch (Exception e) {
            logger.log(Level.SEVERE,e.getMessage(),e);
            return name + " : No es un archivo XML valido.";
        }
    }

    private void guardarCatalogodeCFDIRelacionado(CfdiRelacionados relacion) {
        CatalogoCFDI nuevo = new CatalogoCFDI();

        nuevo.setEstatus(0); // Indicamos que el CFDI está relacionado (0).
        nuevo.setIdCatalogoCfdi(relacion.getRelacionado().getUuid());
        catalogoCFDIRepo.save(nuevo);
    }

}