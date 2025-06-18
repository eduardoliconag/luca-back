package mx.com.ficachi.fch_luca_back.inquilino.informacionadicional.services;

import mx.com.ficachi.fch_luca_back.inquilino.informacionadicional.repositories.CatalogoFormaPagoRepository;
import org.opensaml.soap.wstrust.OnBehalfOf;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.Map;

@Service
public class CatalogoFormaPagoServiceImpl implements CatalogoFormaPagoService {

    @Autowired
    private CatalogoFormaPagoRepository catalogoFormaPagoRepository;

    public Page<Map<String, Object>> catalogoFormasPago(String filtro, int page) {
        Pageable pageRequest = PageRequest.of(page, 10);
        return catalogoFormaPagoRepository.obtenerFormasPago(filtro, pageRequest);
    }
}
