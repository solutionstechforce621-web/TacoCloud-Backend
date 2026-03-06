package com.api.Summit.API.model.entities;

import com.api.Summit.API.model.enums.EstatusProveedor;
import com.api.Summit.API.model.enums.TipoProveedor;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;

@Entity
@Table(
        name = "proveedores",
        uniqueConstraints = {
                @UniqueConstraint(
                        name = "uk_proveedor_rfc_negocio",
                        columnNames = {"rfc", "negocio_id"}
                )
        }
)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Proveedor {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // ========================
    // Datos de identificación
    // ========================

    @Column(name = "razon_social", nullable = false, length = 150)
    private String razonSocial;

    @Column(name = "nombre_comercial", length = 150)
    private String nombreComercial;

    @Column(name = "rfc", nullable = false, length = 30)
    private String rfc;

    // ========================
    // Clasificación
    // ========================

    @Enumerated(EnumType.STRING)
    @Column(name = "tipo_proveedor", nullable = false, length = 30)
    private TipoProveedor tipoProveedor;

    @Enumerated(EnumType.STRING)
    @Column(name = "estatus", nullable = false, length = 20)
    private EstatusProveedor estatus;

    // ========================
    // Relación con Negocio
    // ========================

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "negocio_id", nullable = false)
    private Negocio negocio;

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
        if (!(o instanceof Proveedor)) return false;
        return id != null && id.equals(((Proveedor) o).getId());
    }

    @Override
    public int hashCode() {
        return getClass().hashCode();
    }
}
