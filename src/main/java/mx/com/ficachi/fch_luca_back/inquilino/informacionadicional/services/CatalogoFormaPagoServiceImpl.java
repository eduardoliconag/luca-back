package mx.com.ficachi.fch_luca_back.inquilino.informacionadicional.services;

import mx.com.ficachi.fch_luca_back.inquilino.informacionadicional.repositories.CatalogoFormaPagoRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.Map;

@Service
public class CatalogoFormaPagoServiceImpl implements CatalogoFormaPagoService {

    private final CatalogoFormaPagoRepository catalogoFormaPagoRepository;

    public CatalogoFormaPagoServiceImpl(CatalogoFormaPagoRepository catalogoFormaPagoRepository) {
        this.catalogoFormaPagoRepository = catalogoFormaPagoRepository;
    }

    public Page<Map<String, Object>> catalogoFormasPago(String filtro, int page) {
        Pageable pageRequest = PageRequest.of(page, 10);
        return catalogoFormaPagoRepository.obtenerFormasPago(filtro, pageRequest);
    }
}
