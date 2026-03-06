package com.api.Summit.API.service.exception;
public class ProveedorProductoNotFoundException extends RuntimeException {
    public ProveedorProductoNotFoundException(String message) {
        super(message);
    }

    public ProveedorProductoNotFoundException(Long id) {
        super("Relación Proveedor-Producto no encontrada con ID: " + id);
    }

    public ProveedorProductoNotFoundException(Long proveedorId, Long productoId) {
        super("Relación no encontrada para proveedor ID: " + proveedorId + " y producto ID: " + productoId);
    }
}
