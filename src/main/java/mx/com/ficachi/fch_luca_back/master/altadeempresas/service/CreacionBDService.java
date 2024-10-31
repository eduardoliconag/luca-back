package mx.com.ficachi.fch_luca_back.master.altadeempresas.service;

import mx.com.ficachi.fch_luca_back.master.altadeempresas.entities.CentroDeCosto;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public interface CreacionBDService {
    void createDatabase(String dbName , String jsonCentroDeCostos);
}
