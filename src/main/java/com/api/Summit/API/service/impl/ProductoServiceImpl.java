package com.api.Summit.API.service.impl;

import com.api.Summit.API.model.entities.Categoria;
import com.api.Summit.API.model.entities.Negocio;
import com.api.Summit.API.model.entities.Producto;
import com.api.Summit.API.model.repository.CategoriaRepository;
import com.api.Summit.API.model.repository.NegocioRepository;
import com.api.Summit.API.model.repository.ProductoRepository;
import com.api.Summit.API.reports.excel.service.ProductoExcelReportService;
import com.api.Summit.API.reports.pdf.service.ProductoReportService;
import com.api.Summit.API.service.exception.BusinessException;
import com.api.Summit.API.service.exception.ResourceNotFoundException;
import com.api.Summit.API.service.interfaces.ProductoService;
import com.api.Summit.API.view.dto.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashSet;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class ProductoServiceImpl implements ProductoService {
    private final ProductoRepository productoRepository;
    private final NegocioRepository negocioRepository;
    private final CategoriaRepository categoriaRepository;
    private final ProductoReportService productoReportService;
    private final ProductoExcelReportService productoExcelReportService;

    // Métodos CRUD básicos con negocio
    @Override
    @Transactional(readOnly = true)
    public Page<ProductoDTO> findAllByNegocioId(Long negocioId, Pageable pageable) {
        Page<Producto> productos = productoRepository.findByNegocioId(negocioId, pageable);
        return productos.map(this::convertToDTO);
    }

    @Override
    @Transactional(readOnly = true)
    public ProductoDTO findByIdAndNegocioId(Long id, Long negocioId) {
        Producto producto = productoRepository.findByIdAndNegocioId(id, negocioId)
                .orElseThrow(() -> new RuntimeException("Producto no encontrado con ID: " + id + " para el negocio: " + negocioId));
        return convertToDTO(producto);
    }

    @Override
    @Transactional
    public ProductoDTO saveWithNegocio(ProductoRequestDTO productoRequestDTO, Long negocioId) {
        // Validar unicidad del nombre en el negocio
        if (productoRepository.existsByNombreAndNegocioId(productoRequestDTO.getNombre(), negocioId)) {
            throw new RuntimeException("Ya existe un producto con el nombre: " + productoRequestDTO.getNombre() + " en este negocio");
        }

        // Validar stock
        productoRequestDTO.validarStock();

        Negocio negocio = negocioRepository.findById(negocioId)
                .orElseThrow(() -> new RuntimeException("Negocio no encontrado con ID: " + negocioId));

        Producto producto = Producto.builder()
                .nombre(productoRequestDTO.getNombre())
                .precioUnitario(productoRequestDTO.getPrecioUnitario())
                .costo(productoRequestDTO.getCosto())
                .stock(productoRequestDTO.getStock())
                .stockMinimo(productoRequestDTO.getStockMinimo())
                .stockMaximo(productoRequestDTO.getStockMaximo())
                .negocio(negocio)
                .build();

        // Asignar categorías
        if (productoRequestDTO.getCategoriasIds() != null && !productoRequestDTO.getCategoriasIds().isEmpty()) {
            Set<Categoria> categorias = new HashSet<>();
            for (Long categoriaId : productoRequestDTO.getCategoriasIds()) {
                Categoria categoria = categoriaRepository.findById(categoriaId)
                        .orElseThrow(() -> new RuntimeException("Categoría no encontrada con ID: " + categoriaId));

                // Verificar que la categoría pertenezca al mismo negocio
                if (!categoria.getNegocio().getId().equals(negocioId)) {
                    throw new RuntimeException("La categoría con ID: " + categoriaId + " no pertenece al negocio: " + negocioId);
                }

                categorias.add(categoria);
                producto.addCategoria(categoria);
            }
        }

        Producto productoGuardado = productoRepository.save(producto);
        return convertToDTO(productoGuardado);
    }

    @Override
    @Transactional
    public ProductoDTO updateWithNegocio(Long id, ProductoRequestDTO productoRequestDTO, Long negocioId) {
        Producto producto = productoRepository.findByIdAndNegocioId(id, negocioId)
                .orElseThrow(() -> new RuntimeException("Producto no encontrado con ID: " + id + " para el negocio: " + negocioId));

        // Validar unicidad del nombre (excluyendo el producto actual)
        if (productoRepository.existsByNombreAndNegocioIdAndIdNot(productoRequestDTO.getNombre(), negocioId, id)) {
            throw new RuntimeException("Ya existe otro producto con el nombre: " + productoRequestDTO.getNombre() + " en este negocio");
        }

        // Validar stock
        productoRequestDTO.validarStock();

        producto.setNombre(productoRequestDTO.getNombre());
        producto.setPrecioUnitario(productoRequestDTO.getPrecioUnitario());
        producto.setCosto(productoRequestDTO.getCosto());
        producto.setStock(productoRequestDTO.getStock());
        producto.setStockMinimo(productoRequestDTO.getStockMinimo());
        producto.setStockMaximo(productoRequestDTO.getStockMaximo());

        // Actualizar categorías
        if (productoRequestDTO.getCategoriasIds() != null) {
            // Limpiar categorías existentes
            Set<Categoria> categoriasActuales = new HashSet<>(producto.getCategorias());
            for (Categoria categoria : categoriasActuales) {
                producto.removeCategoria(categoria);
            }

            // Agregar nuevas categorías
            for (Long categoriaId : productoRequestDTO.getCategoriasIds()) {
                Categoria categoria = categoriaRepository.findById(categoriaId)
                        .orElseThrow(() -> new RuntimeException("Categoría no encontrada con ID: " + categoriaId));

                if (!categoria.getNegocio().getId().equals(negocioId)) {
                    throw new RuntimeException("La categoría con ID: " + categoriaId + " no pertenece al negocio: " + negocioId);
                }

                producto.addCategoria(categoria);
            }
        }

        Producto productoActualizado = productoRepository.save(producto);
        return convertToDTO(productoActualizado);
    }

    // Métodos de gestión de stock
    @Override
    @Transactional
    public ProductoDTO ajustarStock(Long productoId, int cantidad, Long negocioId) {
        Producto producto = productoRepository.findByIdAndNegocioId(productoId, negocioId)
                .orElseThrow(() -> new RuntimeException("Producto no encontrado con ID: " + productoId + " para el negocio: " + negocioId));

        producto.ajustarStock(cantidad);

        // Validar que no exceda el stock máximo
        if (producto.getStock() > producto.getStockMaximo()) {
            throw new RuntimeException("El stock excede el máximo permitido. Máximo: " + producto.getStockMaximo());
        }

        Producto productoActualizado = productoRepository.save(producto);
        return convertToDTO(productoActualizado);
    }

    @Override
    @Transactional
    public ProductoDTO setStock(Long productoId, int nuevaCantidad, Long negocioId) {
        Producto producto = productoRepository.findByIdAndNegocioId(productoId, negocioId)
                .orElseThrow(() -> new RuntimeException("Producto no encontrado con ID: " + productoId + " para el negocio: " + negocioId));

        if (nuevaCantidad < 0) {
            throw new RuntimeException("El stock no puede ser negativo");
        }

        if (nuevaCantidad > producto.getStockMaximo()) {
            throw new RuntimeException("El stock no puede exceder el máximo permitido: " + producto.getStockMaximo());
        }

        producto.setStock(nuevaCantidad);
        Producto productoActualizado = productoRepository.save(producto);
        return convertToDTO(productoActualizado);
    }

    // Métodos de consulta de stock
    @Override
    @Transactional(readOnly = true)
    public Page<ProductoDTO> findProductosBajoStock(Long negocioId, Pageable pageable) {
        Page<Producto> productos = productoRepository.findByNegocioIdAndStockLessThanStockMinimo(negocioId, pageable);
        return productos.map(this::convertToDTO);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<ProductoDTO> findProductosSobreStock(Long negocioId, Pageable pageable) {
        Page<Producto> productos = productoRepository.findByNegocioIdAndStockGreaterThanStockMaximo(negocioId, pageable);
        return productos.map(this::convertToDTO);
    }

    @Override
    @Transactional(readOnly = true)
    public boolean verificarStockSuficiente(Long productoId, int cantidadRequerida, Long negocioId) {
        Producto producto = productoRepository.findByIdAndNegocioId(productoId, negocioId)
                .orElseThrow(() -> new RuntimeException("Producto no encontrado con ID: " + productoId + " para el negocio: " + negocioId));
        return producto.tieneStockSuficiente(cantidadRequerida);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<ProductoDTO> searchByNombreAndNegocioId(String nombre, Long negocioId, Pageable pageable) {
        Page<Producto> productos = productoRepository.findByNegocioIdAndNombreContainingIgnoreCase(negocioId, nombre, pageable);
        return productos.map(this::convertToDTO);
    }

    @Override
    @Transactional
    public void deleteByIdAndNegocioId(Long id, Long negocioId) {
        Producto producto = productoRepository.findByIdAndNegocioId(id, negocioId)
                .orElseThrow(() -> new RuntimeException("Producto no encontrado con ID: " + id + " para el negocio: " + negocioId));
        productoRepository.delete(producto);
    }

    // Métodos de reportes
    @Override
    @Transactional(readOnly = true)
    public byte[] generateProductosReportPdf(Long negocioId, String tipoReporte) {
        return productoReportService.generateProductosReportPdf(negocioId, tipoReporte);
    }

    @Override
    @Transactional(readOnly = true)
    public byte[] generateProductosExcelReport(Long negocioId, String tipoReporte) {
        return productoExcelReportService.generateProductosExcelReport(negocioId, tipoReporte);
    }

    @Override
    @Transactional(readOnly = true)
    public Producto findEntityByIdAndNegocioId(Long id, Long negocioId) {
        return productoRepository.findByIdAndNegocioId(id, negocioId)
                .orElseThrow(() -> new RuntimeException("Producto no encontrado con ID: " + id + " para el negocio: " + negocioId));
    }

    // Método de conversión a DTO
    private ProductoDTO convertToDTO(Producto producto) {
        return ProductoDTO.builder()
                .id(producto.getId())
                .nombre(producto.getNombre())
                .precioUnitario(producto.getPrecioUnitario())
                .costo(producto.getCosto())
                .stock(producto.getStock())
                .stockMinimo(producto.getStockMinimo())
                .stockMaximo(producto.getStockMaximo())
                .bajoStock(producto.estaBajoStock())
                .sobreStock(producto.estaSobreStock())
                .negocioId(producto.getNegocio().getId())
                .categorias(producto.getCategorias() != null ?
                        producto.getCategorias().stream()
                                .map(categoria -> CategoriaSimpleDTO.builder()
                                        .id(categoria.getId())
                                        .nombre(categoria.getNombre())
                                        .descripcion(categoria.getDescripcion())
                                        .negocioId(categoria.getNegocio().getId())
                                        .build())
                                .collect(Collectors.toSet()) : null)
                .build();
    }

    // Métodos de la interfaz que no se usan (mantener compatibilidad)
    @Override
    @Transactional(readOnly = true)
    public Page<ProductoDTO> findAll(Pageable pageable) {
        throw new UnsupportedOperationException("Use findAllByNegocioId instead");
    }

    @Override
    @Transactional(readOnly = true)
    public ProductoDTO findById(Long id) {
        throw new UnsupportedOperationException("Use findByIdAndNegocioId instead");
    }

    @Override
    @Transactional
    public ProductoDTO save(ProductoRequestDTO productoRequestDTO) {
        throw new UnsupportedOperationException("Use saveWithNegocio instead");
    }

    @Override
    @Transactional
    public ProductoDTO update(Long id, ProductoRequestDTO productoRequestDTO) {
        throw new UnsupportedOperationException("Use updateWithNegocio instead");
    }

    @Override
    @Transactional
    public void deleteById(Long id) {
        throw new UnsupportedOperationException("Use deleteByIdAndNegocioId instead");
    }
}