package duoc.ecommerce.service;

import duoc.ecommerce.dto.BoletaRequest;
import duoc.ecommerce.dto.DashboardResumenDTO;
import duoc.ecommerce.dto.ItemBoletaRequest;
import duoc.ecommerce.exception.RecursoNoEncontradoException;
import duoc.ecommerce.exception.StockInsuficienteException;
import duoc.ecommerce.model.Boleta;
import duoc.ecommerce.model.DetalleBoleta;
import duoc.ecommerce.model.Producto;
import duoc.ecommerce.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.*;

@Service
@RequiredArgsConstructor
public class BoletaService {

    private final BoletaRepository boletaRepository;
    private final ProductoRepository productoRepository;
    private final UsuarioRepository usuarioRepository;
    private final MensajeContactoRepository contactoRepository;

    public List<Boleta> listarTodas() {
        return boletaRepository.findAllByOrderByFechaDesc();
    }

    public Boleta obtenerPorId(Long id) {
        return boletaRepository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("Boleta no encontrada con ID: " + id));
    }

    public List<Boleta> historialPorCliente(String correo) {
        return boletaRepository.findByCorreoIgnoreCaseOrderByFechaDesc(correo);
    }

    @Transactional
    public Boleta procesarCompra(BoletaRequest req) {
        String estadoFinal = (req.getEstado() != null) ? req.getEstado() : "PAGADO";

        Boleta boleta = Boleta.builder()
                .numeroBoleta("BOL-" + (100000 + new Random().nextInt(900000)))
                .fecha(LocalDateTime.now())
                .nombre(req.getNombre())
                .apellidos(req.getApellidos())
                .correo(req.getCorreo())
                .calle(req.getCalle())
                .departamento(req.getDepartamento())
                .region(req.getRegion())
                .comuna(req.getComuna())
                .indicaciones(req.getIndicaciones())
                .estado(estadoFinal)
                .items(new ArrayList<>())
                .build();

        int subtotalGeneral = 0;

        if (req.getItems() != null) {
            for (ItemBoletaRequest itemReq : req.getItems()) {
                int cant = itemReq.getCantidad() != null ? itemReq.getCantidad() : 1;
                int precio = itemReq.getPrecioUnitario() != null ? itemReq.getPrecioUnitario() : 0;
                String categoria = "General";

                if (itemReq.getProductoId() != null) {
                    Optional<Producto> optProd = productoRepository.findById(itemReq.getProductoId());
                    if (optProd.isPresent()) {
                        Producto prod = optProd.get();
                        categoria = prod.getCategory();
                        if ("PAGADO".equalsIgnoreCase(estadoFinal)) {
                            if (prod.getStock() < cant) {
                                throw new StockInsuficienteException("Stock insuficiente para: " + prod.getName());
                            }
                            int nuevoStock = prod.getStock() - cant;
                            prod.setStock(nuevoStock);
                            prod.setStocked(nuevoStock > 0);
                            productoRepository.save(prod);
                        }
                    }
                }

                int subItem = precio * cant;
                subtotalGeneral += subItem;

                DetalleBoleta detalle = DetalleBoleta.builder()
                        .productoId(itemReq.getProductoId())
                        .nombreProducto(itemReq.getNombreProducto())
                        .categoriaProducto(categoria)
                        .precioUnitario(precio)
                        .cantidad(cant)
                        .subtotal(subItem)
                        .boleta(boleta)
                        .build();

                boleta.getItems().add(detalle);
            }
        }

        boleta.setSubtotal(subtotalGeneral);
        boleta.setTotal(subtotalGeneral > 0 ? subtotalGeneral : req.getTotal());

        return boletaRepository.save(boleta);
    }

    public DashboardResumenDTO obtenerResumenDashboard() {
        return DashboardResumenDTO.builder()
                .totalCompras(boletaRepository.count())
                .ingresosTotales(boletaRepository.sumarIngresosTotales())
                .totalProductos(productoRepository.count())
                .inventarioActual(productoRepository.sumarStockTotal())
                .productosCriticos(productoRepository.findProductosCriticos().size())
                .totalUsuarios(usuarioRepository.count())
                .clientesActivos(usuarioRepository.countByActivoTrue())
                .mensajesSinLeer(contactoRepository.countByLeidoFalse())
                .build();
    }

    public Map<String, Integer> reporteVentasPorCategoria() {
        Map<String, Integer> ventasPorCat = new LinkedHashMap<>();
        for (Boleta b : boletaRepository.findAll()) {
            if ("PAGADO".equalsIgnoreCase(b.getEstado())) {
                for (DetalleBoleta det : b.getItems()) {
                    String cat = det.getCategoriaProducto() != null ? det.getCategoriaProducto() : "Otros";
                    ventasPorCat.merge(cat, det.getSubtotal(), Integer::sum);
                }
            }
        }
        return ventasPorCat;
    }
}