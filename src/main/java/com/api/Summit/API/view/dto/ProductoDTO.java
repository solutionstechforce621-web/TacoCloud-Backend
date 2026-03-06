package com.api.Summit.API.view.dto;

import lombok.*;

import java.util.Set;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ProductoDTO {
    private Long id;
    private String nombre;
    private double precioUnitario;
    private double costo;
    private int stock;
    private int stockMinimo;
    private int stockMaximo;
    private boolean bajoStock;
    private boolean sobreStock;
    private Long negocioId;
    private Set<CategoriaSimpleDTO> categorias; // Cambiado a CategoriaSimpleDTO
}
