package com.api.Summit.API.service.impl;

import com.api.Summit.API.model.entities.Negocio;
import com.api.Summit.API.model.entities.Producto;
import com.api.Summit.API.model.entities.Proveedor;
import com.api.Summit.API.model.entities.ProveedorProducto;
import com.api.Summit.API.model.enums.EstatusProveedor;
import com.api.Summit.API.model.repository.NegocioRepository;
import com.api.Summit.API.model.repository.ProductoRepository;
import com.api.Summit.API.model.repository.ProveedorProductoRepository;
import com.api.Summit.API.model.repository.ProveedorRepository;
import com.api.Summit.API.service.exception.ProveedorDuplicatedException;
import com.api.Summit.API.service.exception.ProveedorNotFoundException;
import com.api.Summit.API.service.exception.ProveedorProductoNotFoundException;
import com.api.Summit.API.service.interfaces.ProveedorService;
import com.api.Summit.API.view.dto.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Service
@RequiredArgsConstructor
@Slf4j
public class ProveedorServiceImpl implements ProveedorService {
    private final ProveedorRepository proveedorRepository;
    private final ProveedorProductoRepository proveedorProductoRepository;
    private final NegocioRepository negocioRepository;
    private final ProductoRepository productoRepository;

    // ========================
    // Operaciones CRUD básicas
    // ========================

    @Override
    @Transactional(readOnly = true)
    public Page<ProveedorDTO> findAllByNegocioId(Long negocioId, Pageable pageable) {
        log.info("Consultando proveedores para negocio ID: {}", negocioId);

        // Verificar que el negocio existe
        if (!negocioRepository.existsById(negocioId)) {
            throw new RuntimeException("Negocio no encontrado con ID: " + negocioId);
        }

        Page<Proveedor> proveedores = proveedorRepository.findByNegocioId(negocioId, pageable);
        return proveedores.map(this::convertToDTO);
    }

    @Override
    @Transactional(readOnly = true)
    public ProveedorDTO findByIdAndNegocioId(Long id, Long negocioId) {
        log.info("Consultando proveedor ID: {} para negocio ID: {}", id, negocioId);

        Proveedor proveedor = proveedorRepository.findByIdAndNegocioId(id, negocioId)
                .orElseThrow(() -> new ProveedorNotFoundException(id, negocioId));

        return convertToDTO(proveedor);
    }

    @Override
    @Transactional(readOnly = true)
    public ProveedorDTO findByRfcAndNegocioId(String rfc, Long negocioId) {
        log.info("Consultando proveedor con RFC: {} para negocio ID: {}", rfc, negocioId);

        Proveedor proveedor = proveedorRepository.findByRfcAndNegocioId(rfc, negocioId)
                .orElseThrow(() -> new ProveedorNotFoundException(rfc, negocioId));

        return convertToDTO(proveedor);
    }

    @Override
    @Transactional
    public ProveedorDTO saveWithNegocio(ProveedorRequestDTO requestDTO, Long negocioId) {
        log.info("Creando proveedor para negocio ID: {}", negocioId);

        // Validar unicidad del RFC en el negocio
        if (proveedorRepository.existsByRfcAndNegocioId(requestDTO.getRfc(), negocioId)) {
            throw new ProveedorDuplicatedException(requestDTO.getRfc(), negocioId);
        }

        Negocio negocio = negocioRepository.findById(negocioId)
                .orElseThrow(() -> new RuntimeException("Negocio no encontrado con ID: " + negocioId));

        Proveedor proveedor = Proveedor.builder()
                .razonSocial(requestDTO.getRazonSocial())
                .nombreComercial(requestDTO.getNombreComercial())
                .rfc(requestDTO.getRfc())
                .tipoProveedor(requestDTO.getTipoProveedor())
                .estatus(EstatusProveedor.ACTIVO)
                .negocio(negocio)
                .build();

        Proveedor proveedorGuardado = proveedorRepository.save(proveedor);
        log.info("Proveedor creado con ID: {}", proveedorGuardado.getId());

        return convertToDTO(proveedorGuardado);
    }

    @Override
    @Transactional
    public ProveedorDTO updateWithNegocio(Long id, ProveedorRequestDTO requestDTO, Long negocioId) {
        log.info("Actualizando proveedor ID: {} para negocio ID: {}", id, negocioId);

        Proveedor proveedor = proveedorRepository.findByIdAndNegocioId(id, negocioId)
                .orElseThrow(() -> new ProveedorNotFoundException(id, negocioId));

        // Validar unicidad del RFC (excluyendo el proveedor actual)
        if (proveedorRepository.existsByRfcAndNegocioIdAndIdNot(requestDTO.getRfc(), negocioId, id)) {
            throw new ProveedorDuplicatedException(requestDTO.getRfc(), negocioId);
        }

        proveedor.setRazonSocial(requestDTO.getRazonSocial());
        proveedor.setNombreComercial(requestDTO.getNombreComercial());
        proveedor.setRfc(requestDTO.getRfc());
        proveedor.setTipoProveedor(requestDTO.getTipoProveedor());

        Proveedor proveedorActualizado = proveedorRepository.save(proveedor);
        log.info("Proveedor actualizado con ID: {}", proveedorActualizado.getId());

        return convertToDTO(proveedorActualizado);
    }

    @Override
    @Transactional
    public ProveedorDTO updateEstatus(Long id, String estatus, Long negocioId) {
        log.info("Actualizando estatus a {} para proveedor ID: {} en negocio ID: {}", estatus, id, negocioId);

        Proveedor proveedor = proveedorRepository.findByIdAndNegocioId(id, negocioId)
                .orElseThrow(() -> new ProveedorNotFoundException(id, negocioId));

        try {
            EstatusProveedor nuevoEstatus = EstatusProveedor.valueOf(estatus.toUpperCase());
            proveedor.setEstatus(nuevoEstatus);

            Proveedor proveedorActualizado = proveedorRepository.save(proveedor);
            log.info("Estatus actualizado para proveedor ID: {}", id);

            return convertToDTO(proveedorActualizado);
        } catch (IllegalArgumentException e) {
            throw new RuntimeException("Estatus no válido: " + estatus + ". Valores válidos: ACTIVO, INACTIVO, BLOQUEADO");
        }
    }

    @Override
    @Transactional
    public void deleteByIdAndNegocioId(Long id, Long negocioId) {
        log.info("Eliminando proveedor ID: {} para negocio ID: {}", id, negocioId);

        Proveedor proveedor = proveedorRepository.findByIdAndNegocioId(id, negocioId)
                .orElseThrow(() -> new ProveedorNotFoundException(id, negocioId));

        // En lugar de eliminación física, cambiamos el estatus a INACTIVO
        proveedor.setEstatus(EstatusProveedor.INACTIVO);
        proveedorRepository.save(proveedor);

        log.info("Proveedor marcado como INACTIVO ID: {}", id);
    }

    // ========================
    // Búsquedas
    // ========================

    @Override
    @Transactional(readOnly = true)
    public Page<ProveedorDTO> searchByNombreOrRazonSocial(Long negocioId, String searchTerm, Pageable pageable) {
        log.info("Buscando proveedores con término: {} para negocio ID: {}", searchTerm, negocioId);

        Page<Proveedor> proveedores = proveedorRepository.findByNegocioIdAndRazonSocialContainingIgnoreCaseOrNombreComercialContainingIgnoreCase(
                negocioId, searchTerm, searchTerm, pageable);

        return proveedores.map(this::convertToDTO);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<ProveedorDTO> findByEstatusAndNegocioId(String estatus, Long negocioId, Pageable pageable) {
        log.info("Buscando proveedores con estatus: {} para negocio ID: {}", estatus, negocioId);

        try {
            EstatusProveedor estatusEnum = EstatusProveedor.valueOf(estatus.toUpperCase());
            Page<Proveedor> proveedores = proveedorRepository.findByNegocioIdAndEstatus(negocioId, estatusEnum, pageable);
            return proveedores.map(this::convertToDTO);
        } catch (IllegalArgumentException e) {
            throw new RuntimeException("Estatus no válido: " + estatus);
        }
    }

    // ========================
    // Operaciones de catálogo (ProveedorProducto)
    // ========================

    @Override
    @Transactional
    public ProveedorProductoDTO addProductoToProveedor(Long proveedorId, ProveedorProductoRequestDTO requestDTO, Long negocioId) {
        log.info("Agregando producto ID: {} a proveedor ID: {} para negocio ID: {}",
                requestDTO.getProductoId(), proveedorId, negocioId);

        // Validar que el proveedor pertenece al negocio
        Proveedor proveedor = proveedorRepository.findByIdAndNegocioId(proveedorId, negocioId)
                .orElseThrow(() -> new ProveedorNotFoundException(proveedorId, negocioId));

        // Validar que el producto pertenece al negocio
        Producto producto = productoRepository.findByIdAndNegocioId(requestDTO.getProductoId(), negocioId)
                .orElseThrow(() -> new RuntimeException("Producto no encontrado con ID: " + requestDTO.getProductoId() + " para el negocio: " + negocioId));

        // Validar que no exista ya la relación
        Optional<ProveedorProducto> existingRelation = proveedorProductoRepository.findByProveedorIdAndProductoId(proveedorId, requestDTO.getProductoId());
        if (existingRelation.isPresent()) {
            throw new RuntimeException("El producto ya está asignado a este proveedor");
        }

        ProveedorProducto proveedorProducto = ProveedorProducto.builder()
                .proveedor(proveedor)
                .producto(producto)
                .costoCompra(requestDTO.getCostoCompra())
                .moneda(requestDTO.getMoneda())
                .cantidadMinima(requestDTO.getCantidadMinima())
                .leadTimeDias(requestDTO.getLeadTimeDias())
                .activo(requestDTO.getActivo() != null ? requestDTO.getActivo() : true)
                .build();

        ProveedorProducto saved = proveedorProductoRepository.save(proveedorProducto);
        log.info("Producto agregado al proveedor. Relación ID: {}", saved.getId());

        return convertToProveedorProductoDTO(saved);
    }

    @Override
    @Transactional
    public ProveedorProductoDTO updateProductoProveedor(Long proveedorProductoId, ProveedorProductoRequestDTO requestDTO, Long negocioId) {
        log.info("Actualizando relación proveedor-producto ID: {}", proveedorProductoId);

        ProveedorProducto proveedorProducto = proveedorProductoRepository.findById(proveedorProductoId)
                .orElseThrow(() -> new ProveedorProductoNotFoundException(proveedorProductoId));

        // Validar que el proveedor pertenece al negocio
        if (!proveedorProducto.getProveedor().getNegocio().getId().equals(negocioId)) {
            throw new RuntimeException("La relación no pertenece al negocio: " + negocioId);
        }

        // Validar que el producto pertenece al negocio
        Producto producto = productoRepository.findByIdAndNegocioId(requestDTO.getProductoId(), negocioId)
                .orElseThrow(() -> new RuntimeException("Producto no encontrado con ID: " + requestDTO.getProductoId() + " para el negocio: " + negocioId));

        proveedorProducto.setProducto(producto);
        proveedorProducto.setCostoCompra(requestDTO.getCostoCompra());
        proveedorProducto.setMoneda(requestDTO.getMoneda());
        proveedorProducto.setCantidadMinima(requestDTO.getCantidadMinima());
        proveedorProducto.setLeadTimeDias(requestDTO.getLeadTimeDias());

        if (requestDTO.getActivo() != null) {
            proveedorProducto.setActivo(requestDTO.getActivo());
        }

        ProveedorProducto updated = proveedorProductoRepository.save(proveedorProducto);
        log.info("Relación proveedor-producto actualizada ID: {}", updated.getId());

        return convertToProveedorProductoDTO(updated);
    }

    @Override
    @Transactional
    public ProveedorProductoDTO updateProductoProveedorActivo(Long proveedorProductoId, boolean activo, Long negocioId) {
        log.info("Actualizando estado activo a {} para relación ID: {}", activo, proveedorProductoId);

        ProveedorProducto proveedorProducto = proveedorProductoRepository.findById(proveedorProductoId)
                .orElseThrow(() -> new ProveedorProductoNotFoundException(proveedorProductoId));

        // Validar que pertenece al negocio
        if (!proveedorProducto.getProveedor().getNegocio().getId().equals(negocioId)) {
            throw new RuntimeException("La relación no pertenece al negocio: " + negocioId);
        }

        proveedorProducto.setActivo(activo);
        ProveedorProducto updated = proveedorProductoRepository.save(proveedorProducto);

        return convertToProveedorProductoDTO(updated);
    }

    @Override
    @Transactional
    public void removeProductoFromProveedor(Long proveedorProductoId, Long negocioId) {
        log.info("Removiendo producto de proveedor. Relación ID: {}", proveedorProductoId);

        ProveedorProducto proveedorProducto = proveedorProductoRepository.findById(proveedorProductoId)
                .orElseThrow(() -> new ProveedorProductoNotFoundException(proveedorProductoId));

        // Validar que pertenece al negocio
        if (!proveedorProducto.getProveedor().getNegocio().getId().equals(negocioId)) {
            throw new RuntimeException("La relación no pertenece al negocio: " + negocioId);
        }

        // En lugar de eliminación física, marcamos como inactivo
        proveedorProducto.setActivo(false);
        proveedorProductoRepository.save(proveedorProducto);

        log.info("Producto removido (marcado como inactivo) de proveedor. Relación ID: {}", proveedorProductoId);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<ProveedorProductoDTO> findProductosByProveedorId(Long proveedorId, Long negocioId, Pageable pageable) {
        log.info("Consultando productos del proveedor ID: {} para negocio ID: {}", proveedorId, negocioId);

        // Validar que el proveedor pertenece al negocio
        if (!proveedorRepository.existsByIdAndNegocioId(proveedorId, negocioId)) {
            throw new ProveedorNotFoundException(proveedorId, negocioId);
        }

        Page<ProveedorProducto> relaciones = proveedorProductoRepository.findByProveedorId(proveedorId, pageable);
        return relaciones.map(this::convertToProveedorProductoDTO);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<ProveedorProductoDTO> findProveedoresByProductoId(Long productoId, Long negocioId, Pageable pageable) {
        log.info("Consultando proveedores del producto ID: {} para negocio ID: {}", productoId, negocioId);

        // Validar que el producto pertenece al negocio
        if (!productoRepository.existsByIdAndNegocioId(productoId, negocioId)) {
            throw new RuntimeException("Producto no encontrado con ID: " + productoId + " para el negocio: " + negocioId);
        }

        Page<ProveedorProducto> relaciones = proveedorProductoRepository.findByProductoId(productoId, pageable);
        return relaciones.map(this::convertToProveedorProductoDTO);
    }

    // ========================
    // Métodos de compatibilidad
    // ========================

    @Override
    @Transactional(readOnly = true)
    public Page<ProveedorDTO> findAll(Pageable pageable) {
        throw new UnsupportedOperationException("Use findAllByNegocioId instead");
    }

    @Override
    @Transactional(readOnly = true)
    public ProveedorDTO findById(Long id) {
        throw new UnsupportedOperationException("Use findByIdAndNegocioId instead");
    }

    @Override
    @Transactional
    public ProveedorDTO save(ProveedorRequestDTO proveedorRequestDTO) {
        throw new UnsupportedOperationException("Use saveWithNegocio instead");
    }

    @Override
    @Transactional
    public ProveedorDTO update(Long id, ProveedorRequestDTO proveedorRequestDTO) {
        throw new UnsupportedOperationException("Use updateWithNegocio instead");
    }

    @Override
    @Transactional
    public void deleteById(Long id) {
        throw new UnsupportedOperationException("Use deleteByIdAndNegocioId instead");
    }

    @Override
    @Transactional(readOnly = true)
    public Proveedor findEntityByIdAndNegocioId(Long id, Long negocioId) {
        return proveedorRepository.findByIdAndNegocioId(id, negocioId)
                .orElseThrow(() -> new ProveedorNotFoundException(id, negocioId));
    }

    // ========================
    // Métodos de conversión
    // ========================

    private ProveedorDTO convertToDTO(Proveedor proveedor) {
        return ProveedorDTO.builder()
                .id(proveedor.getId())
                .razonSocial(proveedor.getRazonSocial())
                .nombreComercial(proveedor.getNombreComercial())
                .rfc(proveedor.getRfc())
                .tipoProveedor(proveedor.getTipoProveedor())
                .estatus(proveedor.getEstatus())
                .negocioId(proveedor.getNegocio().getId())
                .createdAt(proveedor.getCreatedAt())
                .updatedAt(proveedor.getUpdatedAt())
                .build();
    }

    private ProveedorProductoDTO convertToProveedorProductoDTO(ProveedorProducto proveedorProducto) {
        return ProveedorProductoDTO.builder()
                .id(proveedorProducto.getId())
                .proveedorId(proveedorProducto.getProveedor().getId())
                .proveedor(convertToProveedorSimpleDTO(proveedorProducto.getProveedor()))
                .productoId(proveedorProducto.getProducto().getId())
                .producto(convertToProductoSimpleDTO(proveedorProducto.getProducto()))
                .costoCompra(proveedorProducto.getCostoCompra())
                .moneda(proveedorProducto.getMoneda())
                .cantidadMinima(proveedorProducto.getCantidadMinima())
                .leadTimeDias(proveedorProducto.getLeadTimeDias())
                .activo(proveedorProducto.isActivo())
                .createdAt(proveedorProducto.getCreatedAt())
                .updatedAt(proveedorProducto.getUpdatedAt())
                .build();
    }

    private ProveedorSimpleDTO convertToProveedorSimpleDTO(Proveedor proveedor) {
        return ProveedorSimpleDTO.builder()
                .id(proveedor.getId())
                .razonSocial(proveedor.getRazonSocial())
                .nombreComercial(proveedor.getNombreComercial())
                .rfc(proveedor.getRfc())
                .tipoProveedor(proveedor.getTipoProveedor())
                .estatus(proveedor.getEstatus())
                .build();
    }

    private ProductoSimpleDTO convertToProductoSimpleDTO(Producto producto) {
        return ProductoSimpleDTO.builder()
                .id(producto.getId())
                .nombre(producto.getNombre())
                .precioUnitario(producto.getPrecioUnitario())
                .costo(producto.getCosto())
                .stock(producto.getStock())
                .stockMinimo(producto.getStockMinimo())
                .stockMaximo(producto.getStockMaximo())
                .build();
    }
}
