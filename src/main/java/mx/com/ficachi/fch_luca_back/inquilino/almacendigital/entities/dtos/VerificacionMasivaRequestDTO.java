package mx.com.ficachi.fch_luca_back.inquilino.almacendigital.entities.dtos;

import com.fasterxml.jackson.annotation.JsonAlias;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.List;

public class VerificacionMasivaRequestDTO {

    private ModoVerificacionMasiva mode;

    @JsonProperty("ids")
    @JsonAlias("Ids")
    private List<Long> ids;

    public ModoVerificacionMasiva getMode() {
        return mode;
    }

    public void setMode(ModoVerificacionMasiva mode) {
        this.mode = mode;
    }

    public List<Long> getIds() {
        return ids;
    }

    public void setIds(List<Long> ids) {
        this.ids = ids;
    }

    public enum ModoVerificacionMasiva {
        ALL,
        SELECTED_IDS,
        INDETERMINATE
    }
}
