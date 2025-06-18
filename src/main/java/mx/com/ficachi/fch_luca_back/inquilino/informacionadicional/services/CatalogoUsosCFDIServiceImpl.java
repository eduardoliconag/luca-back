package mx.com.ficachi.fch_luca_back.inquilino.informacionadicional.services;

import mx.com.ficachi.fch_luca_back.inquilino.informacionadicional.repositories.CatalogoUsoCFDIRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.Map;

@Service
public class CatalogoUsosCFDIServiceImpl implements CatalogoUsosCFDIService {

    @Autowired
    CatalogoUsoCFDIRepository catalogoUsoCFDIRepository;

    public Page<Map<String, Object>> catalogoUsosCFDI(String filtro, int page) {
        Pageable pageRequest = PageRequest.of(page, 10);
        return catalogoUsoCFDIRepository.obtenerUsosCFDI(filtro, pageRequest);
    }
}
