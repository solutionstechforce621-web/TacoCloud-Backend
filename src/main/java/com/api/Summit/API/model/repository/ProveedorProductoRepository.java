package com.api.Summit.API.model.repository;

import com.api.Summit.API.model.entities.ProveedorProducto;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface ProveedorProductoRepository extends JpaRepository<ProveedorProducto, Long> {
    // Buscar por proveedor y producto
    Optional<ProveedorProducto> findByProveedorIdAndProductoId(Long proveedorId, Long productoId);

    // Listar productos de un proveedor
    Page<ProveedorProducto> findByProveedorId(Long proveedorId, Pageable pageable);

    // Listar proveedores de un producto
    Page<ProveedorProducto> findByProductoId(Long productoId, Pageable pageable);

    // Buscar solo relaciones activas
    @Query("SELECT pp FROM ProveedorProducto pp WHERE pp.proveedor.id = :proveedorId AND pp.activo = true")
    Page<ProveedorProducto> findActiveByProveedorId(@Param("proveedorId") Long proveedorId, Pageable pageable);

    @Query("SELECT pp FROM ProveedorProducto pp WHERE pp.producto.id = :productoId AND pp.activo = true")
    Page<ProveedorProducto> findActiveByProductoId(@Param("productoId") Long productoId, Pageable pageable);
}
