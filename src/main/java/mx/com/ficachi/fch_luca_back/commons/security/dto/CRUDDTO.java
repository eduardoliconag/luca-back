package mx.com.ficachi.fch_luca_back.commons.security.dto;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class CRUDDTO {
    private Boolean crear;
    private Boolean editar;
    private Boolean eliminar;

    @Getter
    @Setter
    public static class SoloCreacion{
        private Boolean crear;

    }
}
