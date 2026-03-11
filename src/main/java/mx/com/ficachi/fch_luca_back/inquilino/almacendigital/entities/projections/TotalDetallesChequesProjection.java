package mx.com.ficachi.fch_luca_back.inquilino.almacendigital.entities.projections;

import java.math.BigDecimal;

public interface TotalDetallesChequesProjection {
    BigDecimal getTotalXmlVinculados();
    BigDecimal getTotalAbonosManuales();
    BigDecimal getTotal();
}
