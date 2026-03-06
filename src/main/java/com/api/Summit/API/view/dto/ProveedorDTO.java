package com.api.Summit.API.view.dto;
import com.api.Summit.API.model.enums.EstatusProveedor;
import com.api.Summit.API.model.enums.TipoProveedor;
import lombok.*;

import java.time.LocalDateTime;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ProveedorDTO {
    private Long id;
    private String razonSocial;
    private String nombreComercial;
    private String rfc;
    private TipoProveedor tipoProveedor;
    private EstatusProveedor estatus;
    private Long negocioId;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
