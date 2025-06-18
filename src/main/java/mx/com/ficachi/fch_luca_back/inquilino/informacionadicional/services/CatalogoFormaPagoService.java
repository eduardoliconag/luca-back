package mx.com.ficachi.fch_luca_back.inquilino.informacionadicional.services;

import org.springframework.data.domain.Page;
import org.springframework.stereotype.Service;

import java.util.Map;

@Service
public interface CatalogoFormaPagoService {

    Page<Map<String, Object>> catalogoFormasPago(String filtro, int page);
}
