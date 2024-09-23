package mx.com.ficachi.inquilino.services.catalogoDeCuentas;

import mx.com.ficachi.inquilino.models.balanzaDeComprobacion.BalanzaDeComprobacion;
import mx.com.ficachi.inquilino.models.catalogoDeCuentas.CatalogoDeCuentas;
import mx.com.ficachi.inquilino.repositories.catalogoDeCuentas.CatalogoDeCuentasRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class CatalogoDeCuentasService {

    @Autowired
    private CatalogoDeCuentasRepository catalogoRepository;
    
    public Page<CatalogoDeCuentas> obtenerCatalogoDeCuentasPaginado(String cuenta, String descripcion, int page, int size){
        Pageable pageable = PageRequest.of(page,size);
        return catalogoRepository.findByCuentaContainingAndDescripcionContaining(cuenta, descripcion, pageable);
    }
}