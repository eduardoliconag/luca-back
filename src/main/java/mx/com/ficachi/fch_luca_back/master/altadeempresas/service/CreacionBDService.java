package mx.com.ficachi.fch_luca_back.master.altadeempresas.service;

import org.springframework.stereotype.Service;

@Service
public interface CreacionBDService {
    public void createDatabase(String dbName);
}
