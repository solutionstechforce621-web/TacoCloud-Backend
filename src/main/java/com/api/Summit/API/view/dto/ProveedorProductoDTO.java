package com.api.Summit.API.view.dto;

import lombok.*;

import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ProveedorProductoDTO {
    private Long id;
    private Long proveedorId;
    private ProveedorSimpleDTO proveedor;
    private Long productoId;
    private ProductoSimpleDTO producto;
    private double costoCompra;
    private String moneda;
    private int cantidadMinima;
    private Integer leadTimeDias;
    private boolean activo;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
