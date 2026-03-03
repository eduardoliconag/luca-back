package mx.com.ficachi.fch_luca_back.master.altadeempresas.service;

import org.hibernate.query.Page;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

@Service
public interface RegimenSocietarioService {

    boolean existeRegimenSocietario(Long idRegimenSocietario);

    boolean existeRegimenClave(String clave);

    List<Map<String,Object>> buscarRegimenPorClave(String claveRegimen, int pagina);

}
