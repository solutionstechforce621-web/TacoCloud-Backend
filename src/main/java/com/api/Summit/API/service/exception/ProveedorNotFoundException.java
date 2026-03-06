package com.api.Summit.API.service.exception;

public class ProveedorNotFoundException extends RuntimeException {
    public ProveedorNotFoundException(String message) {
        super(message);
    }

    public ProveedorNotFoundException(Long id, Long negocioId) {
        super("Proveedor no encontrado con ID: " + id + " para el negocio: " + negocioId);
    }

    public ProveedorNotFoundException(String rfc, Long negocioId) {
        super("Proveedor no encontrado con RFC: " + rfc + " para el negocio: " + negocioId);
    }
}
