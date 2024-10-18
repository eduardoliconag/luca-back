package mx.com.ficachi.fch_luca_back.master.seleccionempresa.repositories;

import mx.com.ficachi.fch_luca_back.master.login.entities.Usuario;
import mx.com.ficachi.fch_luca_back.master.seleccionempresa.entities.Empresa;
import org.json.simple.JSONObject;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import javax.swing.text.html.Option;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Repository
public interface EmpresaRespository extends JpaRepository <Empresa, Long> {

    Empresa findByIdEmpresa (Integer idEmpresa );
    @Transactional ( readOnly = true )
    @Query(value = """
            SELECT
                razon_social as nombre_empresa, url
            FROM
                fch_luca_general.moral
                    INNER JOIN
                empresas ON empresas.id_persona = moral.id_persona
                    INNER JOIN
                usuario_general ON usuario_general.id_cliente = empresas.id_cliente
                WHERE correo LIKE :correo;
            """,nativeQuery = true )
    List<Map<String, Object>> obtenerEmpresa(@Param( "correo" ) String correo);

    @Transactional
    @Query (value = """
            SELECT id_empresa FROM empresas WHERE empresas.url= :url
            """, nativeQuery = true)
    public Long obtenerEmpresaPorUrl (@Param ("url")String url);

    @Query (value = """
            SELECT id_cliente FROM usuario_general WHERE correo LIKE :correo;
           """, nativeQuery = true)
    Long obtenerIdClientePorCorreo(@Param( "correo" ) String correo);

    @Transactional ( readOnly = true )
    Optional<Empresa> findByIdCliente(Long id);

    @Transactional ( readOnly = true )
    Optional<Empresa> findByUrl (String nombre);




}
