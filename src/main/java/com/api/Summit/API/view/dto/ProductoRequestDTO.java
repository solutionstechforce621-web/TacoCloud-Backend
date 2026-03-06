package com.api.Summit.API.view.dto;

import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.Set;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ProductoRequestDTO {

    @NotBlank(message = "El nombre es obligatorio")
    @Size(min = 2, max = 100, message = "El nombre debe tener entre 2 y 100 caracteres")
    private String nombre;

    @NotNull(message = "El precio unitario es obligatorio")
    @Positive(message = "El precio unitario debe ser mayor a 0")
    private Double precioUnitario;

    @NotNull(message = "El costo es obligatorio")
    @Positive(message = "El costo debe ser mayor a 0")
    private Double costo;

    @NotNull(message = "El stock es obligatorio")
    @Min(value = 0, message = "El stock no puede ser negativo")
    private Integer stock;

    @NotNull(message = "El stock mínimo es obligatorio")
    @Min(value = 0, message = "El stock mínimo no puede ser negativo")
    private Integer stockMinimo;

    @NotNull(message = "El stock máximo es obligatorio")
    @Min(value = 1, message = "El stock máximo debe ser al menos 1")
    private Integer stockMaximo;

    private Set<Long> categoriasIds;

    // Método de validación adicional
    public void validarStock() {
        if (stockMinimo >= stockMaximo) {
            throw new RuntimeException("El stock mínimo debe ser menor que el stock máximo");
        }
        if (stock < 0) {
            throw new RuntimeException("El stock no puede ser negativo");
        }
        if (stock > stockMaximo) {
            throw new RuntimeException("El stock no puede exceder el stock máximo");
        }
    }
}
