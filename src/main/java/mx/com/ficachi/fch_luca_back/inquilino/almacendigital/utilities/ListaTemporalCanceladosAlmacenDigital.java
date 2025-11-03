package mx.com.ficachi.fch_luca_back.inquilino.almacendigital.utilities;

import org.springframework.stereotype.Component;
import org.springframework.web.context.annotation.SessionScope;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;


/**
 * Esta clase funciona para permitir guardar idsTemporales de xmls de AlmacenDigital
 * para evitar variables globales
 */

@Component
@SessionScope
public class ListaTemporalCanceladosAlmacenDigital implements Serializable{
    private static final long serialVersionUID = 1L;
    private final List<Long> idsCancelados =  new ArrayList<>();
    public void agregarId(Long id) {
        if (!idsCancelados.contains(id)) {
            idsCancelados.add(id);
        }
    }
    public List<Long> getIds() {
        return idsCancelados;
    }
    public void limpiar() {
        idsCancelados.clear();
    }
    public boolean isEmpty() {
        return idsCancelados.isEmpty();
    }
    public String mostrarIds() {
        return idsCancelados.toString();
    }
    public void removerId(Long id) {
        idsCancelados.remove(id);
    }
    @Override
    public String toString() {
        return this.idsCancelados.toString();
    }
}
