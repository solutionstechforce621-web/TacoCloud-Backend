package com.api.Summit.API.view.dto;

import com.api.Summit.API.model.enums.EstatusProveedor;
import com.api.Summit.API.model.enums.TipoProveedor;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ProveedorSimpleDTO {
    private Long id;
    private String razonSocial;
    private String nombreComercial;
    private String rfc;
    private TipoProveedor tipoProveedor;
    private EstatusProveedor estatus;
}
