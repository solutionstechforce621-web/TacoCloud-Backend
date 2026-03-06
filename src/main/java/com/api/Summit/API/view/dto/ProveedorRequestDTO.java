package com.api.Summit.API.view.dto;

import com.api.Summit.API.model.enums.TipoProveedor;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ProveedorRequestDTO {
    @NotBlank(message = "La razón social es requerida")
    @Size(max = 150, message = "La razón social no puede exceder 150 caracteres")
    private String razonSocial;

    @Size(max = 150, message = "El nombre comercial no puede exceder 150 caracteres")
    private String nombreComercial;

    @NotBlank(message = "El RFC es requerido")
    @Size(max = 30, message = "El RFC no puede exceder 30 caracteres")
    private String rfc;

    @NotNull(message = "El tipo de proveedor es requerido")
    private TipoProveedor tipoProveedor;

}
