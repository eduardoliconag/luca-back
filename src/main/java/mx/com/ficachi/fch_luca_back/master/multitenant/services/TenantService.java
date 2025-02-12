package mx.com.ficachi.fch_luca_back.master.multitenant.services;

import mx.com.ficachi.fch_luca_back.master.multitenant.config.DataSourceConfig;
import mx.com.ficachi.fch_luca_back.master.multitenant.config.TenantRoutingDataSource;
import mx.com.ficachi.fch_luca_back.master.multitenant.models.entities.TenantContext;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;

import javax.sql.DataSource;

@Service
@Lazy
public class TenantService {

    @Autowired
    private DataSourceConfig DSConfig;

    public void changeTenant(String url){
        DataSource existingDS =
                ((TenantRoutingDataSource) DSConfig.dataSource())
                        .getResolvedDataSources()
                        .get(url);
    if(existingDS == null){
        DSConfig.getRoutingDataSource().addDataSource(url, DSConfig.createAndAddDataSource(url));
    }
        System.out.print(" INTERACCIÓN DEL USUARIO 'Cambiar Tenant a "+ url +"' ");
        TenantContext.setCurrentTenant(url);
    }

}