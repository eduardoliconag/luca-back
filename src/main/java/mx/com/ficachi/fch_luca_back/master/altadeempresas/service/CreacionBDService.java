package mx.com.ficachi.fch_luca_back.master.altadeempresas.service;

import org.springframework.stereotype.Service;

@Service
public interface CreacionBDService {
    void createDatabase(String dbName , String jsonCentroDeCostos);
}
