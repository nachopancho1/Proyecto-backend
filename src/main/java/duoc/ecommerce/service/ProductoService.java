package duoc.ecommerce.service;

import duoc.ecommerce.exception.RecursoNoEncontradoException;
import duoc.ecommerce.model.Producto;
import duoc.ecommerce.repository.ProductoRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ProductoService {

    private final ProductoRepository productoRepository;

    public List<Producto> listar(String buscar) {
        if (buscar != null && !buscar.isBlank()) {
            return productoRepository.findByNameContainingIgnoreCase(buscar);
        }
        return productoRepository.findAll();
    }

    public Producto obtenerPorId(Long id) {
        return productoRepository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("Producto no encontrado con ID: " + id));
    }

    public List<Producto> listarPorCategoria(String categoria) {
        return productoRepository.findByCategoryIgnoreCase(categoria);
    }

    public List<Producto> listarOfertas() {
        return productoRepository.findByEnOfertaTrue();
    }

    public List<Producto> listarCriticos() {
        return productoRepository.findProductosCriticos();
    }

    public Producto crear(Producto producto) {
        if (producto.getStock() == null) producto.setStock(20);
        if (producto.getStockCritico() == null) producto.setStockCritico(10);
        if (producto.getEnOferta() == null) producto.setEnOferta(false);
        producto.setStocked(producto.getStock() > 0);
        return productoRepository.save(producto);
    }

    public Producto actualizar(Long id, Producto datos) {
        Producto existente = obtenerPorId(id);
        existente.setName(datos.getName());
        existente.setPrice(datos.getPrice());
        existente.setPrecioOferta(datos.getPrecioOferta());
        existente.setEnOferta(datos.getEnOferta() != null ? datos.getEnOferta() : false);
        existente.setCategory(datos.getCategory());
        existente.setStock(datos.getStock());
        existente.setStockCritico(datos.getStockCritico() != null ? datos.getStockCritico() : 10);
        existente.setStocked(datos.getStock() != null && datos.getStock() > 0);
        existente.setImageName(datos.getImageName());
        existente.setDescription(datos.getDescription());
        return productoRepository.save(existente);
    }

    public void eliminar(Long id) {
        Producto existente = obtenerPorId(id);
        productoRepository.delete(existente);
    }
}