package cl.duoc.pasteleria.config;

import cl.duoc.pasteleria.entity.Categoria;
import cl.duoc.pasteleria.entity.Producto;
import cl.duoc.pasteleria.repository.CategoriaRepository;
import cl.duoc.pasteleria.repository.ProductoRepository;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

// Carga el catálogo de ejemplo (8 categorías y 16 productos) la primera vez que arranca
// la aplicación, para que la tienda no parta vacía. Solo actúa si NO hay ningún producto:
// nunca modifica ni duplica datos existentes. Se desactiva con DEMO_CATALOGO=false.
// Las imágenes (/images/productos/CODIGO.jpg) están en la carpeta public del frontend.
@Component
@RequiredArgsConstructor
public class CatalogoInitializer implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(CatalogoInitializer.class);

    private final CategoriaRepository categoriaRepository;
    private final ProductoRepository productoRepository;

    @Value("${app.demo.catalogo:true}")
    private boolean cargarCatalogo;

    record ProductoInicial(String codigo, String categoria, String nombre, String descripcion,
                           int precio, int stock, int stockCritico, int descuento) {}

    // Mismos datos que el catálogo original del frontend (src/data/productos.js).
    static final List<ProductoInicial> PRODUCTOS = List.of(
            new ProductoInicial("TC001", "Tortas Cuadradas", "Torta Cuadrada de Chocolate",
                    "Deliciosa torta de chocolate con capas de ganache y un toque de avellanas. Personalizable con mensajes especiales.",
                    45000, 25, 6, 0),
            new ProductoInicial("TC002", "Tortas Cuadradas", "Torta Cuadrada de Frutas",
                    "Una mezcla de frutas frescas y crema chantilly sobre un suave bizcocho de vainilla, ideal para celebraciones.",
                    50000, 4, 6, 15),
            new ProductoInicial("TT001", "Tortas Circulares", "Torta Circular de Vainilla",
                    "Bizcocho de vainilla clásico relleno con crema pastelera y cubierto con un glaseado dulce, perfecto para cualquier ocasión.",
                    40000, 0, 5, 0),
            new ProductoInicial("TT002", "Tortas Circulares", "Torta Circular de Manjar",
                    "Torta tradicional chilena con manjar y nueces, un deleite para los amantes de los sabores dulces y clásicos.",
                    42000, 18, 5, 0),
            new ProductoInicial("PI001", "Postres Individuales", "Mousse de Chocolate",
                    "Postre individual cremoso y suave, hecho con chocolate de alta calidad, ideal para los amantes del chocolate.",
                    5000, 40, 10, 0),
            new ProductoInicial("PI002", "Postres Individuales", "Tiramisú Clásico",
                    "Un postre italiano individual con capas de café, mascarpone y cacao, perfecto para finalizar cualquier comida.",
                    5500, 35, 10, 10),
            new ProductoInicial("PSA001", "Productos Sin Azúcar", "Torta Sin Azúcar de Naranja",
                    "Torta ligera y deliciosa, endulzada naturalmente, ideal para quienes buscan opciones más saludables.",
                    48000, 12, 5, 0),
            new ProductoInicial("PSA002", "Productos Sin Azúcar", "Cheesecake Sin Azúcar",
                    "Suave y cremoso, este cheesecake es una opción perfecta para disfrutar sin culpa.",
                    47000, 4, 8, 0),
            new ProductoInicial("PT001", "Pastelería Tradicional", "Empanada de Manzana",
                    "Pastelería tradicional rellena de manzanas especiadas, perfecta para un dulce desayuno o merienda.",
                    3000, 50, 10, 0),
            new ProductoInicial("PT002", "Pastelería Tradicional", "Tarta de Santiago",
                    "Tradicional tarta española hecha con almendras, azúcar, y huevos, una delicia para los amantes de los postres clásicos.",
                    6000, 22, 6, 0),
            new ProductoInicial("PG001", "Productos Sin Gluten", "Brownie Sin Gluten",
                    "Rico y denso, este brownie es perfecto para quienes necesitan evitar el gluten sin sacrificar el sabor.",
                    4000, 30, 8, 20),
            new ProductoInicial("PG002", "Productos Sin Gluten", "Pan Sin Gluten",
                    "Suave y esponjoso, ideal para sándwiches o para acompañar cualquier comida.",
                    3500, 15, 6, 0),
            new ProductoInicial("PV001", "Productos Veganos", "Torta Vegana de Chocolate",
                    "Torta de chocolate húmeda y deliciosa, hecha sin productos de origen animal, perfecta para veganos.",
                    50000, 10, 5, 0),
            new ProductoInicial("PV002", "Productos Veganos", "Galletas Veganas de Avena",
                    "Crujientes y sabrosas, estas galletas son una excelente opción para un snack saludable y vegano.",
                    4500, 28, 8, 0),
            new ProductoInicial("TE001", "Tortas Especiales", "Torta Especial de Cumpleaños",
                    "Diseñada especialmente para celebraciones, personalizable con decoraciones y mensajes únicos.",
                    55000, 6, 6, 0),
            new ProductoInicial("TE002", "Tortas Especiales", "Torta Especial de Boda",
                    "Elegante y deliciosa, esta torta está diseñada para ser el centro de atención en cualquier boda.",
                    60000, 9, 5, 10)
    );

    @Override
    @Transactional
    public void run(String... args) {
        if (!cargarCatalogo || productoRepository.count() > 0) {
            return;
        }

        // Crea cada categoría una sola vez (o reutiliza la que ya existe con ese nombre).
        Map<String, Categoria> categorias = new LinkedHashMap<>();
        for (ProductoInicial p : PRODUCTOS) {
            categorias.computeIfAbsent(p.categoria(), nombre -> categoriaRepository.findByNombreIgnoreCase(nombre)
                    .orElseGet(() -> categoriaRepository.save(Categoria.builder().nombre(nombre).build())));
        }

        for (ProductoInicial p : PRODUCTOS) {
            productoRepository.save(Producto.builder()
                    .codigo(p.codigo())
                    .nombre(p.nombre())
                    .descripcion(p.descripcion())
                    .precio(BigDecimal.valueOf(p.precio()))
                    .stock(p.stock())
                    .stockCritico(p.stockCritico())
                    .descuento(BigDecimal.valueOf(p.descuento()))
                    .imagenUrl("/images/productos/" + p.codigo() + ".jpg")
                    .categoria(categorias.get(p.categoria()))
                    .activo(true)
                    .build());
        }

        log.info("Catálogo de ejemplo cargado: {} categorías y {} productos.", categorias.size(), PRODUCTOS.size());
    }
}
