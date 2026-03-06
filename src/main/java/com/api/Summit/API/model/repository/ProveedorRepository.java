package com.api.Summit.API.model.repository;

import com.api.Summit.API.model.entities.Proveedor;
import com.api.Summit.API.model.enums.EstatusProveedor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface ProveedorRepository extends JpaRepository<Proveedor, Long> {
    // Métodos para negocio
    Page<Proveedor> findByNegocioId(Long negocioId, Pageable pageable);

    Optional<Proveedor> findByIdAndNegocioId(Long id, Long negocioId);

    Optional<Proveedor> findByRfcAndNegocioId(String rfc, Long negocioId);

    boolean existsByRfcAndNegocioId(String rfc, Long negocioId);

    @Query("SELECT CASE WHEN COUNT(p) > 0 THEN true ELSE false END " +
            "FROM Proveedor p WHERE p.rfc = :rfc AND p.negocio.id = :negocioId AND p.id != :id")
    boolean existsByRfcAndNegocioIdAndIdNot(@Param("rfc") String rfc,
                                            @Param("negocioId") Long negocioId,
                                            @Param("id") Long id);

    // Búsquedas
    @Query("SELECT p FROM Proveedor p WHERE p.negocio.id = :negocioId AND " +
            "(LOWER(p.razonSocial) LIKE LOWER(CONCAT('%', :searchTerm, '%')) OR " +
            "LOWER(p.nombreComercial) LIKE LOWER(CONCAT('%', :searchTerm, '%')))")
    Page<Proveedor> findByNegocioIdAndRazonSocialContainingIgnoreCaseOrNombreComercialContainingIgnoreCase(
            @Param("negocioId") Long negocioId,
            @Param("searchTerm") String razonSocial,
            @Param("searchTerm") String nombreComercial,
            Pageable pageable);

    Page<Proveedor> findByNegocioIdAndEstatus(Long negocioId, EstatusProveedor estatus, Pageable pageable);

    boolean existsByIdAndNegocioId(Long id, Long negocioId);
}
