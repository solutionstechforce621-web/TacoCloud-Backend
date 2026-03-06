package com.api.Summit.API.service.interfaces;

import com.api.Summit.API.model.entities.Proveedor;
import com.api.Summit.API.view.dto.ProveedorDTO;
import com.api.Summit.API.view.dto.ProveedorProductoDTO;
import com.api.Summit.API.view.dto.ProveedorProductoRequestDTO;
import com.api.Summit.API.view.dto.ProveedorRequestDTO;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface ProveedorService {
    // Operaciones CRUD básicas
    Page<ProveedorDTO> findAllByNegocioId(Long negocioId, Pageable pageable);
    ProveedorDTO findByIdAndNegocioId(Long id, Long negocioId);
    ProveedorDTO findByRfcAndNegocioId(String rfc, Long negocioId);
    ProveedorDTO saveWithNegocio(ProveedorRequestDTO proveedorRequestDTO, Long negocioId);
    ProveedorDTO updateWithNegocio(Long id, ProveedorRequestDTO proveedorRequestDTO, Long negocioId);
    ProveedorDTO updateEstatus(Long id, String estatus, Long negocioId);
    void deleteByIdAndNegocioId(Long id, Long negocioId);

    // Búsquedas
    Page<ProveedorDTO> searchByNombreOrRazonSocial(Long negocioId, String searchTerm, Pageable pageable);
    Page<ProveedorDTO> findByEstatusAndNegocioId(String estatus, Long negocioId, Pageable pageable);

    // Operaciones de catálogo (ProveedorProducto)
    ProveedorProductoDTO addProductoToProveedor(Long proveedorId, ProveedorProductoRequestDTO requestDTO, Long negocioId);
    ProveedorProductoDTO updateProductoProveedor(Long proveedorProductoId, ProveedorProductoRequestDTO requestDTO, Long negocioId);
    ProveedorProductoDTO updateProductoProveedorActivo(Long proveedorProductoId, boolean activo, Long negocioId);
    void removeProductoFromProveedor(Long proveedorProductoId, Long negocioId);

    Page<ProveedorProductoDTO> findProductosByProveedorId(Long proveedorId, Long negocioId, Pageable pageable);
    Page<ProveedorProductoDTO> findProveedoresByProductoId(Long productoId, Long negocioId, Pageable pageable);

    // Métodos para compatibilidad (lanzan excepción)
    Page<ProveedorDTO> findAll(Pageable pageable);
    ProveedorDTO findById(Long id);
    ProveedorDTO save(ProveedorRequestDTO proveedorRequestDTO);
    ProveedorDTO update(Long id, ProveedorRequestDTO proveedorRequestDTO);
    void deleteById(Long id);

    // Método interno para obtener entidad
    Proveedor findEntityByIdAndNegocioId(Long id, Long negocioId);
}
