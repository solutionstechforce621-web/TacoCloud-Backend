package com.api.Summit.API.model.entities;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Entity
@Table(name = "productos")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Producto {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "nombre", nullable = false, length = 100)
    private String nombre;

    @Column(name = "precio_unitario", nullable = false)
    private double precioUnitario;

    @Column(name = "costo", nullable = false)
    private double costo;

    // Campos de inventario
    @Column(name = "stock", nullable = false)
    private int stock;

    @Column(name = "stock_minimo", nullable = false)
    private int stockMinimo;

    @Column(name = "stock_maximo", nullable = false)
    private int stockMaximo;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "negocio_id", nullable = false)
    private Negocio negocio;

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @ManyToMany(fetch = FetchType.LAZY, cascade = {CascadeType.PERSIST, CascadeType.MERGE})
    @JoinTable(
            name = "producto_categoria",
            joinColumns = @JoinColumn(name = "producto_id"),
            inverseJoinColumns = @JoinColumn(name = "categoria_id")
    )
    @Builder.Default
    private Set<Categoria> categorias = new HashSet<>();

    // Métodos auxiliares para gestión de stock
    public boolean tieneStockSuficiente(int cantidad) {
        return this.stock >= cantidad;
    }

    public boolean estaBajoStock() {
        return this.stock < this.stockMinimo;
    }

    public boolean estaSobreStock() {
        return this.stock > this.stockMaximo;
    }

    public void ajustarStock(int cantidad) {
        if (this.stock + cantidad < 0) {
            throw new RuntimeException("No hay suficiente stock. Stock actual: " + this.stock);
        }
        this.stock += cantidad;
    }

    public void addCategoria(Categoria categoria) {
        this.categorias.add(categoria);
        categoria.getProductos().add(this);
    }

    public void removeCategoria(Categoria categoria) {
        this.categorias.remove(categoria);
        categoria.getProductos().remove(this);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Producto)) return false;
        return id != null && id.equals(((Producto) o).getId());
    }

    @Override
    public int hashCode() {
        return getClass().hashCode();
    }
}
