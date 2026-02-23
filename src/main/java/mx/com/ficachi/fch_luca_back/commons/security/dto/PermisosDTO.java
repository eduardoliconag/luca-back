package mx.com.ficachi.fch_luca_back.commons.security.dto;

import lombok.Getter;
import lombok.Setter;

import java.util.Map;

@Getter
@Setter
public class PermisosDTO {

    private Configuracion configuracion;
    private AlmacenDigital almacenDigital;

    @Getter
    @Setter
    public static class Configuracion{
        private CRUDDTO grupos;
        private CRUDDTO archivos;
        private CRUDDTO empresas;
        private CRUDDTO usuarios;
        private CRUDDTO sucursales;
        private CRUDDTO.SoloCreacion bancoEmpresa;
        private CRUDDTO centroDeCostos;
        private CRUDDTO cuentasBancarias;
        private CRUDDTO partesRelacionadas;
    }

    @Getter
    @Setter
    public static class AlmacenDigital{
        private PermisosAlmacenDigital identificacionDeXml;
    }

    @Getter
    @Setter
    public static class PermisosAlmacenDigital{
        private Boolean cancelar;
        private Boolean descartar;
        private Boolean verificar;
        private Boolean asignarCentroCosto;
        private Boolean descartarYcancelar;
    }

}
