package mx.com.ficachi.fch_luca_back.inquilino.informacionadicional.services;

import org.springframework.data.domain.Page;
import org.springframework.stereotype.Service;

import java.util.Map;

@Service
public interface CatalogoUsosCFDIService {

    Page<Map<String, Object>> catalogoUsosCFDI(String filtro, int page);
}
