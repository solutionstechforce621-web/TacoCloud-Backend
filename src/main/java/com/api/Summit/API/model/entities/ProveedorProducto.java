package com.api.Summit.API.model.entities;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;

@Entity
@Table(
        name = "proveedor_producto",
        uniqueConstraints = {
                @UniqueConstraint(
                        name = "uk_proveedor_producto",
                        columnNames = {"proveedor_id", "producto_id"}
                )
        }
)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ProveedorProducto {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // ========================
    // Relaciones
    // ========================

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "proveedor_id", nullable = false)
    private Proveedor proveedor;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "producto_id", nullable = false)
    private Producto producto;

    // ========================
    // Condiciones comerciales
    // ========================

    @Column(name = "costo_compra", nullable = false)
    private double costoCompra;

    @Column(name = "moneda", length = 10, nullable = false)
    private String moneda; // MXN, USD, etc.

    @Column(name = "cantidad_minima", nullable = false)
    private int cantidadMinima;

    @Column(name = "lead_time_dias")
    private Integer leadTimeDias;

    @Column(name = "activo", nullable = false)
    private boolean activo;

    // ========================
    // Auditoría
    // ========================

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    // ========================
    // equals & hashCode
    // ========================

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof ProveedorProducto)) return false;
        return id != null && id.equals(((ProveedorProducto) o).getId());
    }

    @Override
    public int hashCode() {
        return getClass().hashCode();
    }
}
