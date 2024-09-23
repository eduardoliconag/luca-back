package mx.com.ficachi.inquilino.services.balanzaDeComprobacion;

import mx.com.ficachi.inquilino.models.balanzaDeComprobacion.BalanzaDeComprobacion;
import mx.com.ficachi.inquilino.repositories.balanzaDeComprobacion.BalanzaDeComprobacionRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class BalanzaDeComprobacionService {

    @Autowired
    private BalanzaDeComprobacionRepository balanzaRepository;

    public List<BalanzaDeComprobacion> obtenerBalanzaDeComprobacion(){
        return balanzaRepository.findAll();
    }

    public Page<BalanzaDeComprobacion> obtenerBalanzaPaginada(String noCuenta, String descripcion,int page, int size){
        Pageable pageable = PageRequest.of(page,size);
            return balanzaRepository.findByNoCuentaContainingAndDescripcionContaining(noCuenta, descripcion, pageable);
    }
}