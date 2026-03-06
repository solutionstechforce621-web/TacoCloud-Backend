package com.api.Summit.API.view.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ProveedorProductoRequestDTO {
    @NotNull(message = "El ID del producto es requerido")
    private Long productoId;

    @NotNull(message = "El costo de compra es requerido")
    @Positive(message = "El costo de compra debe ser mayor a 0")
    private double costoCompra;

    @NotBlank(message = "La moneda es requerida")
    private String moneda;

    @NotNull(message = "La cantidad mínima es requerida")
    @Min(value = 1, message = "La cantidad mínima debe ser al menos 1")
    private int cantidadMinima;

    @Min(value = 0, message = "El lead time no puede ser negativo")
    private Integer leadTimeDias;

    @NotNull(message = "El estado activo es requerido")
    private Boolean activo;
}
