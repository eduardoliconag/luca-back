package mx.com.ficachi.fch_luca_back.master.multitenant.config;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.jdbc.DataSourceBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import javax.sql.DataSource;

@Configuration
public class DataSourceConfig {

    private TenantRoutingDataSource routingDataSource;

    @Bean
    public DataSource dataSource(){
        routingDataSource = new TenantRoutingDataSource();
        routingDataSource.setDefaultTargetDataSource(generalDataSource());
        return routingDataSource;
    }
    /**
     * Configura la DataSource por defecto para la aplicación
     * @return un DriverManagerDataSource configurada como la DataSource default
     */
    @Bean
    @Qualifier
    public DataSource generalDataSource() {
        return DataSourceBuilder.create()
                .url("jdbc:mysql://host.docker.internal:3306/fch_luca_general?allowPublicKeyRetrieval=true&useSSL=true&useUnicode=true&useJDBCCompliantTimezoneShift=true&useLegacyDatetimeCode=false&serverTimezone=UTC")
                 .username("fch_luca")
                .password("FCHServ09*/")
                .driverClassName("com.mysql.cj.jdbc.Driver")
                .build();
    }

    public DataSource createAndAddDataSource(String url){
        return DataSourceBuilder.create()
                .url("jdbc:mysql://host.docker.internal:3306/"+url.toLowerCase()+"?allowPublicKeyRetrieval=true&useSSL=true&useUnicode=true&useJDBCCompliantTimezoneShift=true&useLegacyDatetimeCode=false&serverTimezone=UTC")
                .username("fch_luca")
                .password("FCHServ09*/")
                .driverClassName("com.mysql.cj.jdbc.Driver")
                .build();
    }

    public TenantRoutingDataSource getRoutingDataSource() {
        return routingDataSource;
    }
}
