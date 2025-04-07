package mx.com.ficachi.fch_luca_back.master.multitenant.services;

import mx.com.ficachi.fch_luca_back.master.multitenant.config.DataSourceConfig;
import mx.com.ficachi.fch_luca_back.master.multitenant.config.TenantRoutingDataSource;
import mx.com.ficachi.fch_luca_back.master.multitenant.models.entities.TenantContext;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;

import javax.sql.DataSource;
import java.util.logging.Level;
import java.util.logging.Logger;

import static mx.com.ficachi.fch_luca_back.master.seleccionempresa.utilities.Constantes.TENANTCONTEXT_USUARIO;

@Service
@Lazy
public class TenantService {

    private final DataSourceConfig dsConfig;

    Logger logger = Logger.getLogger(TenantService.class.getName());

    public TenantService(DataSourceConfig dsConfig) {
        this.dsConfig = dsConfig;
    }

    public void changeTenant(String url){
        DataSource existingDS =
                ((TenantRoutingDataSource) dsConfig.dataSource())
                        .getResolvedDataSources()
                        .get(url);
    if(existingDS == null){
        dsConfig.getRoutingDataSource().addDataSource(url, dsConfig.createAndAddDataSource(url));
    }
        logger.log(Level.INFO, TENANTCONTEXT_USUARIO + "'Cambiar Tenant a "+ url +"'");
        TenantContext.setCurrentTenant(url);
    }

}