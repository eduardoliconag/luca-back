package mx.com.ficachi.fch_luca_back.inquilino.informacionadicional.services;

import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

@Service
public interface BancoService {
    List<Map<String,Object>> obtenerFusionDeBancos(String filtro, int pagina);
}