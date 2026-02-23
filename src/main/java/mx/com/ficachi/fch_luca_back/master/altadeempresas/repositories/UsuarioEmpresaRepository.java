package mx.com.ficachi.fch_luca_back.master.altadeempresas.repositories;

import mx.com.ficachi.fch_luca_back.master.altadeempresas.entities.UsuarioEmpresa;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Repository
public interface UsuarioEmpresaRepository extends JpaRepository <UsuarioEmpresa, Long> {

    @Modifying
    @Transactional
    @Query ( value = """
            INSERT INTO fch_luca_general.usuarios_empresas (id_usuario_general,id_empresa) VALUES (:idUsuarioGeneral,:idEmpresa)
            """, nativeQuery = true)
    void insertarUsuarioEmpresa (@Param ("idUsuarioGeneral") Long idUsuario,@Param ("idEmpresa") Long idEmpresa);

    @Transactional ( readOnly = true )
    @Query(value = """
            SELECT * FROM fch_luca_general.usuarios_empresas WHERE id_usuario_general = :idUsuarioEmpresa
            """,nativeQuery = true )
    Optional<UsuarioEmpresa> findPorIdUsuarioGeneral (Long idUsuarioEmpresa);

    @Transactional (readOnly = true)
    @Query ( value = """
            SELECT * FROM fch_luca_general.usuarios_empresas ue WHERE ue.id_usuario_empresa IN :listaUsuario;
            """, nativeQuery = true)
    List<UsuarioEmpresa> obtenerPorListaDeIds(@Param ("listaUsuario")List<Long> listaIdUsuario);

    @Query ( value = """
            SELECT * FROM fch_luca_general.usuarios_empresas ue WHERE ue.id_usuario_general IN :listaUsuario;
            """, nativeQuery = true)
    List<UsuarioEmpresa> buscarListaPorIdUsuario
            (@Param ("listaUsuario")List<Long> listaIdUsuario);

    /**
     * Actualziamos todos los estatus de los usuarios con los ids dados.
     * @param estatus Estatus a actualizar.
     * @param idEmp Indentificador de la empresa.
     * @param idUsrs Identificadores de los usuarios.
     */
    @Modifying
    @Transactional
    @Query ( value = """
            UPDATE fch_luca_general.usuarios_empresas SET estatus = :estatus WHERE id_empresa = :idEmp AND id_usuario_general IN (:idUsrs)
            """, nativeQuery = true)
    void cambiarEstatusPorIds (@Param ("estatus") int estatus,@Param ("idEmp") Long idEmp,
                               @Param("idUsrs") List<Long> idUsrs);

    /**
     * Obtenemos todos los usuarios de una empresa.
     * @param id Identificador de la emrpesa.
     */
    @Transactional (readOnly = true)
    @Query ( value = """
            SELECT ue.id_usuario_general FROM fch_luca_general.usuarios_empresas ue WHERE ue.id_empresa = :id;
            """, nativeQuery = true)
    List<Long> obtenerIdsPorEmpresa(@Param ("id")Long id);

    /**
     * Obtenemos el número de veces que existe la relación entre ambos identificadores.
     * @param idEmpresa Identificador de la empresa.
     * @param idUsuario Identificador del usuario.
     */
    @Transactional(readOnly = true)
    @Query( value = """
            SELECT COUNT(*) FROM fch_luca_general.usuarios_empresas WHERE id_empresa = :idEmpresa AND 
                id_usuario_general = :idUsuario AND estatus = 1
            """, nativeQuery = true)
    int existeRelacion(Long idEmpresa, Long idUsuario);

    @Transactional(readOnly = true)
    @Query( value = """
        SELECT id_empresa FROM fch_luca_general.usuarios_empresas WHERE id_usuario_general = :id and estatus = 1
        """, nativeQuery = true)
    List<Long> obtenerEmpresasAsignadasAUsuario(Long id);

    @Transactional
    @Modifying
    @Query(value = """
            UPDATE fch_luca_general.usuarios_empresas SET estatus = IF(estatus = 1, 0, 1) WHERE id_usuario_general = :idUsuario and id_empresa = :idEmpresa
            """, nativeQuery = true)
    void cambiarEstatus(@Param("idUsuario") Long idUsuario, @Param("idEmpresa") Long idEmpresa);

    @Transactional(readOnly = true)
    @Query( value = """
        SELECT * FROM fch_luca_general.usuarios_empresas WHERE id_usuario_general = :id and id_empresa = :idEmpresa
        """, nativeQuery = true)
    UsuarioEmpresa obtenerEmpresaAsignadasAUsuario(@Param("id") Long id, @Param("idEmpresa") Long idEmpresa);
}