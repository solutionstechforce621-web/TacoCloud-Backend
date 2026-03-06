package com.api.Summit.API.service.exception;

public class ProveedorDuplicatedException extends BusinessException {
    public ProveedorDuplicatedException(String message) {
        super(message);
    }

    public ProveedorDuplicatedException(String rfc, Long negocioId) {
        super("Ya existe un proveedor con RFC: " + rfc + " en el negocio: " + negocioId);
    }
}
