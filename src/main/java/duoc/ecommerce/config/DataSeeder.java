package duoc.ecommerce.config;

import duoc.ecommerce.dto.ItemBoletaRequest;
import duoc.ecommerce.dto.BoletaRequest;
import duoc.ecommerce.model.*;
import duoc.ecommerce.repository.*;
import duoc.ecommerce.service.BoletaService;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.List;

@Component
@RequiredArgsConstructor
public class DataSeeder implements CommandLineRunner {

    private final ProductoRepository productoRepository;
    private final CategoriaRepository categoriaRepository;
    private final UsuarioRepository usuarioRepository;
    private final BoletaRepository boletaRepository;
    private final BoletaService boletaService;
    private final PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) {
        if (categoriaRepository.count() == 0) {
            categoriaRepository.saveAll(List.of(
                    new Categoria(null, "Frutas", "Frutas frescas de temporada", "🍎", true),
                    new Categoria(null, "Vegetales", "Verduras y hortalizas frescas", "🥦", true),
                    new Categoria(null, "Carnes", "Cortes seleccionados de vacuno, ave, cerdo y pescado", "🥩", true),
                    new Categoria(null, "Lacteos", "Leches, quesos, yogures y derivados", "🥛", true)
            ));
        }

        if (productoRepository.count() == 0) {
            productoRepository.saveAll(List.of(
                    // Frutas (con tus nombres exactos de image_name)
                    new Producto(null, "Manzana", 1200, 990, true, "Frutas", true, 50, 10, "A.jpg", "Manzana roja dulce y crujiente, ideal para colaciones."),
                    new Producto(null, "Dragonfruit", 2500, null, false, "Frutas", true, 6, 10, "Dr.jpg", "Fruta del dragón fresca, rica en antioxidantes y vitamina C."),
                    new Producto(null, "Passionfruit", 1800, null, false, "Frutas", true, 30, 10, "PA.jpg", "Maracuyá fresco, perfecto para jugos y postres ácidos."),
                    new Producto(null, "Plátano", 1000, 850, true, "Frutas", true, 60, 15, "Ba.jpg", "Plátanos maduros y llenos de potasio para tu día a día."),
                    new Producto(null, "Fresa", 2200, null, false, "Frutas", true, 25, 10, "F.jpg", "Fresas dulces de temporada, seleccionadas a mano."),
                    new Producto(null, "Naranja", 1500, null, false, "Frutas", true, 45, 10, "N.jpg", "Naranjas jugosas, ideales para exprimir en el desayuno."),
                    new Producto(null, "Piña", 3000, 2490, true, "Frutas", true, 8, 10, "P.jpg", "Piña tropical entera, muy dulce y refrescante."),
                    new Producto(null, "Sandía", 4500, null, false, "Frutas", true, 12, 5, "S.jpg", "Sandía de gran tamaño, pura hidratación para la familia."),

                    // Vegetales
                    new Producto(null, "Espinaca", 1200, null, false, "Vegetales", true, 35, 10, "espinaca.jpg", "Hojas de espinaca fresca, ideales para ensaladas o guisos."),
                    new Producto(null, "Zapallo", 2000, null, false, "Vegetales", true, 25, 10, "zapallo.jpg", "Trozos de zapallo camote, perfectos para sopas y puré."),
                    new Producto(null, "Arvejas", 1500, 1200, true, "Vegetales", true, 40, 10, "peas.jpg", "Arvejas verdes desgranadas, muy tiernas y sabrosas."),
                    new Producto(null, "Zanahoria", 1000, null, false, "Vegetales", true, 55, 15, "zanahoria.jpg", "Zanahorias crujientes, ricas en betacaroteno."),
                    new Producto(null, "Broccoli", 1800, null, false, "Vegetales", true, 7, 10, "brocoli.jpg", "Brócoli verde y firme, excelente fuente de fibra."),
                    new Producto(null, "Tomate", 1500, null, false, "Vegetales", true, 50, 15, "tomate.jpg", "Tomates de primera selección, ideales para pebre o ensalada."),
                    new Producto(null, "Lechuga", 1000, null, false, "Vegetales", true, 40, 10, "lechuga.jpg", "Lechuga escarola fresca y crujiente, directa del huerto."),

                    // Carnes
                    new Producto(null, "Lomo Vetado (Vacuno)", 9990, 8490, true, "Carnes", true, 18, 8, "Lo.jpg", "Corte premium de vacuno, ideal para la parrilla o al horno."),
                    new Producto(null, "Pechuga de Pollo", 4990, null, false, "Carnes", true, 30, 10, "PO.jpg", "Pechuga deshuesada sin piel, carne blanca y magra."),
                    new Producto(null, "Costillar de Cerdo", 6500, null, false, "Carnes", true, 22, 8, "C.jpg", "Costillar con excelente proporción de carne y grasa."),
                    new Producto(null, "Carne Molida 10%", 5490, null, false, "Carnes", true, 28, 10, "MO.jpg", "Carne molida baja en grasa, perfecta para salsas y empanadas."),
                    new Producto(null, "Filete de Salmón", 11990, 9990, true, "Carnes", true, 5, 8, "sa.jpg", "Porción de salmón fresco, rico en Omega-3."),

                    // Lácteos
                    new Producto(null, "Leche Entera 1L", 1190, null, false, "Lacteos", true, 80, 20, "leche_entera_1l.jpg", "Leche entera de vaca, fortificada con vitaminas A y D."),
                    new Producto(null, "Queso Gauda 500g", 4500, 3990, true, "Lacteos", true, 35, 10, "queso_gauda_500.jpg", "Queso gauda laminado, excelente para derretir."),
                    new Producto(null, "Yogurt Batido 1L", 1800, null, false, "Lacteos", true, 45, 10, "yogurt_batido_1l.jpg", "Yogurt sabor Batido, ideal para el desayuno."),
                    new Producto(null, "Mantequilla 250g", 2200, null, false, "Lacteos", true, 40, 10, "mantequilla_250g.jpg", "Mantequilla con sal de textura suave y cremosa."),
                    new Producto(null, "Queso Crema", 3200, null, false, "Lacteos", true, 25, 10, "queso_crema.jpg", "Queso crema tradicional, perfecto para untar o repostería.")
            ));
        }

        if (usuarioRepository.count() == 0) {
            usuarioRepository.saveAll(List.of(
                    new Usuario(null, "Benyamin", "Arcapio", "admin@duocuc.cl", passwordEncoder.encode("admin123"), "+56912345678", "Av. Esquina Blanca 501", "Maipú", "Región Metropolitana de Santiago", "ADMIN", true, LocalDateTime.now()),
                    new Usuario(null, "Carlos", "Vendedor", "vendedor@duocuc.cl", passwordEncoder.encode("vendedor123"), "+56922223333", "Av. Pajaritos 500", "Maipú", "Región Metropolitana de Santiago", "VENDEDOR", true, LocalDateTime.now()),
                    new Usuario(null, "Ignacio", "Álvarez", "ignacio@duocuc.cl", passwordEncoder.encode("123456"), "+56987654321", "Los Crisantemos 603", "Cerrillos", "Región Metropolitana de Santiago", "CLIENTE", true, LocalDateTime.now()),
                    new Usuario(null, "Alejandro", "Lazon", "alejandro@duocuc.cl", passwordEncoder.encode("123456"), "+56955554444", "Av. Pajaritos 1200", "Maipú", "Región Metropolitana de Santiago", "CLIENTE", true, LocalDateTime.now())
            ));
        }

        if (boletaRepository.count() == 0) {
            BoletaRequest demo = new BoletaRequest();
            demo.setNombre("Ignacio");
            demo.setApellidos("Álvarez");
            demo.setCorreo("ignacio@duocuc.cl");
            demo.setCalle("Los Crisantemos, Edificio Norte");
            demo.setDepartamento("Depto 603");
            demo.setRegion("Región Metropolitana de Santiago");
            demo.setComuna("Cerrillos");
            demo.setIndicaciones("Dejar en conserjería");
            demo.setEstado("PAGADO");

            ItemBoletaRequest item1 = new ItemBoletaRequest();
            item1.setProductoId(1L);
            item1.setNombreProducto("Manzana");
            item1.setPrecioUnitario(1200);
            item1.setCantidad(3);

            ItemBoletaRequest item2 = new ItemBoletaRequest();
            item2.setProductoId(16L);
            item2.setNombreProducto("Lomo Vetado (Vacuno)");
            item2.setPrecioUnitario(9990);
            item2.setCantidad(1);

            demo.setItems(List.of(item1, item2));
            boletaService.procesarCompra(demo);
        }
    }
}