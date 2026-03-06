package com.api.Summit.API.view.controller;

import com.api.Summit.API.service.exception.ApiResponse;
import com.api.Summit.API.service.interfaces.ProveedorService;
import com.api.Summit.API.view.dto.ProveedorDTO;
import com.api.Summit.API.view.dto.ProveedorProductoDTO;
import com.api.Summit.API.view.dto.ProveedorProductoRequestDTO;
import com.api.Summit.API.view.dto.ProveedorRequestDTO;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/proveedores")
@CrossOrigin(origins = "*")
@RequiredArgsConstructor
public class ProveedorController {

    private final ProveedorService proveedorService;

    // ========================
    // Operaciones CRUD básicas
    // ========================

    @GetMapping("/negocio/{negocioId}")
    public ResponseEntity<Page<ProveedorDTO>> getProveedoresByNegocio(
            @PathVariable Long negocioId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {

        Pageable pageable = PageRequest.of(page, size);
        Page<ProveedorDTO> proveedores = proveedorService.findAllByNegocioId(negocioId, pageable);
        return ResponseEntity.ok(proveedores);
    }

    @GetMapping("/{id}/negocio/{negocioId}")
    public ResponseEntity<ProveedorDTO> getProveedorById(
            @PathVariable Long id,
            @PathVariable Long negocioId) {

        ProveedorDTO proveedor = proveedorService.findByIdAndNegocioId(id, negocioId);
        return ResponseEntity.ok(proveedor);
    }

    @GetMapping("/rfc/{rfc}/negocio/{negocioId}")
    public ResponseEntity<ProveedorDTO> getProveedorByRfc(
            @PathVariable String rfc,
            @PathVariable Long negocioId) {

        ProveedorDTO proveedor = proveedorService.findByRfcAndNegocioId(rfc, negocioId);
        return ResponseEntity.ok(proveedor);
    }

    @PostMapping("/negocio/{negocioId}")
    public ResponseEntity<ProveedorDTO> createProveedor(
            @Valid @RequestBody ProveedorRequestDTO proveedorRequestDTO,
            @PathVariable Long negocioId) {

        ProveedorDTO nuevoProveedor = proveedorService.saveWithNegocio(proveedorRequestDTO, negocioId);
        return new ResponseEntity<>(nuevoProveedor, HttpStatus.CREATED);
    }

    @PutMapping("/{id}/negocio/{negocioId}")
    public ResponseEntity<ProveedorDTO> updateProveedor(
            @PathVariable Long id,
            @Valid @RequestBody ProveedorRequestDTO proveedorRequestDTO,
            @PathVariable Long negocioId) {

        ProveedorDTO proveedorActualizado = proveedorService.updateWithNegocio(id, proveedorRequestDTO, negocioId);
        return ResponseEntity.ok(proveedorActualizado);
    }

    @PatchMapping("/{id}/estatus/negocio/{negocioId}")
    public ResponseEntity<ProveedorDTO> updateEstatus(
            @PathVariable Long id,
            @RequestParam String estatus,
            @PathVariable Long negocioId) {

        ProveedorDTO proveedorActualizado = proveedorService.updateEstatus(id, estatus, negocioId);
        return ResponseEntity.ok(proveedorActualizado);
    }

    @DeleteMapping("/{id}/negocio/{negocioId}")
    public ResponseEntity<ApiResponse<String>> deleteProveedor(
            @PathVariable Long id,
            @PathVariable Long negocioId) {

        try {
            proveedorService.deleteByIdAndNegocioId(id, negocioId);
            return ResponseEntity.ok(ApiResponse.success("Proveedor marcado como INACTIVO correctamente"));
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(ApiResponse.error(e.getMessage()));
        }
    }

    // ========================
    // Búsquedas
    // ========================

    @GetMapping("/negocio/{negocioId}/buscar")
    public ResponseEntity<Page<ProveedorDTO>> searchProveedores(
            @PathVariable Long negocioId,
            @RequestParam String termino,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {

        Pageable pageable = PageRequest.of(page, size);
        Page<ProveedorDTO> proveedores = proveedorService.searchByNombreOrRazonSocial(negocioId, termino, pageable);
        return ResponseEntity.ok(proveedores);
    }

    @GetMapping("/negocio/{negocioId}/estatus/{estatus}")
    public ResponseEntity<Page<ProveedorDTO>> getProveedoresByEstatus(
            @PathVariable Long negocioId,
            @PathVariable String estatus,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {

        Pageable pageable = PageRequest.of(page, size);
        Page<ProveedorDTO> proveedores = proveedorService.findByEstatusAndNegocioId(estatus, negocioId, pageable);
        return ResponseEntity.ok(proveedores);
    }

    // ========================
    // Operaciones de catálogo
    // ========================

    @PostMapping("/{proveedorId}/productos/negocio/{negocioId}")
    public ResponseEntity<ProveedorProductoDTO> addProductoToProveedor(
            @PathVariable Long proveedorId,
            @Valid @RequestBody ProveedorProductoRequestDTO requestDTO,
            @PathVariable Long negocioId) {

        ProveedorProductoDTO relacion = proveedorService.addProductoToProveedor(proveedorId, requestDTO, negocioId);
        return new ResponseEntity<>(relacion, HttpStatus.CREATED);
    }

    @PutMapping("/productos/{proveedorProductoId}/negocio/{negocioId}")
    public ResponseEntity<ProveedorProductoDTO> updateProductoProveedor(
            @PathVariable Long proveedorProductoId,
            @Valid @RequestBody ProveedorProductoRequestDTO requestDTO,
            @PathVariable Long negocioId) {

        ProveedorProductoDTO relacion = proveedorService.updateProductoProveedor(proveedorProductoId, requestDTO, negocioId);
        return ResponseEntity.ok(relacion);
    }

    @PatchMapping("/productos/{proveedorProductoId}/activo/negocio/{negocioId}")
    public ResponseEntity<ProveedorProductoDTO> updateProductoProveedorActivo(
            @PathVariable Long proveedorProductoId,
            @RequestParam boolean activo,
            @PathVariable Long negocioId) {

        ProveedorProductoDTO relacion = proveedorService.updateProductoProveedorActivo(proveedorProductoId, activo, negocioId);
        return ResponseEntity.ok(relacion);
    }

    @DeleteMapping("/productos/{proveedorProductoId}/negocio/{negocioId}")
    public ResponseEntity<ApiResponse<String>> removeProductoFromProveedor(
            @PathVariable Long proveedorProductoId,
            @PathVariable Long negocioId) {

        try {
            proveedorService.removeProductoFromProveedor(proveedorProductoId, negocioId);
            return ResponseEntity.ok(ApiResponse.success("Producto removido del proveedor correctamente"));
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(ApiResponse.error(e.getMessage()));
        }
    }

    @GetMapping("/{proveedorId}/productos/negocio/{negocioId}")
    public ResponseEntity<Page<ProveedorProductoDTO>> getProductosByProveedor(
            @PathVariable Long proveedorId,
            @PathVariable Long negocioId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {

        Pageable pageable = PageRequest.of(page, size);
        Page<ProveedorProductoDTO> productos = proveedorService.findProductosByProveedorId(proveedorId, negocioId, pageable);
        return ResponseEntity.ok(productos);
    }

    @GetMapping("/productos/{productoId}/proveedores/negocio/{negocioId}")
    public ResponseEntity<Page<ProveedorProductoDTO>> getProveedoresByProducto(
            @PathVariable Long productoId,
            @PathVariable Long negocioId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {

        Pageable pageable = PageRequest.of(page, size);
        Page<ProveedorProductoDTO> proveedores = proveedorService.findProveedoresByProductoId(productoId, negocioId, pageable);
        return ResponseEntity.ok(proveedores);
    }
}
