
package cl.duoc.pasteleria.controller;

import cl.duoc.pasteleria.entity.Producto;
import cl.duoc.pasteleria.service.ProductoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirements;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/productos")
@RequiredArgsConstructor
@Tag(name = "Productos", description = "Catálogo de la tienda: cualquiera lo consulta, solo ADMIN lo modifica")
public class ProductoController {

    private final ProductoService productoService;

    // Listar productos activos para el catálogo
    @GetMapping
    @SecurityRequirements
    @Operation(summary = "Lista los productos activos",
            description = "Devuelve el catálogo que ve la tienda (solo productos activos). Público, no requiere token.")
    @ApiResponse(responseCode = "200", description = "Lista de productos activos")
    public ResponseEntity<List<Producto>> listar() {
        return ResponseEntity.ok(
                productoService.listarActivos()
        );
    }

    // Obtener un producto por ID
    @GetMapping("/{id}")
    @SecurityRequirements
    @Operation(summary = "Obtiene un producto por ID",
            description = "Devuelve el detalle de un producto, incluida su categoría. Público.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Producto encontrado"),
            @ApiResponse(responseCode = "404", description = "No existe un producto con ese ID")
    })
    public ResponseEntity<Producto> buscarPorId(
            @PathVariable Long id) {

        return ResponseEntity.ok(
                productoService.buscarPorId(id)
        );
    }

    // Buscar productos por nombre
    @GetMapping("/buscar")
    @SecurityRequirements
    @Operation(summary = "Busca productos por nombre",
            description = "Busca productos cuyo nombre contenga el texto, sin importar mayúsculas. Ej: ?nombre=torta. Público.")
    @ApiResponse(responseCode = "200", description = "Productos que coinciden (puede ser una lista vacía)")
    public ResponseEntity<List<Producto>> buscar(
            @RequestParam String nombre) {

        return ResponseEntity.ok(
                productoService.buscarPorNombre(nombre)
        );
    }

    // Filtrar productos activos por categoría
    @GetMapping("/categoria/{categoriaId}")
    @SecurityRequirements
    @Operation(summary = "Lista los productos activos de una categoría",
            description = "Filtra el catálogo por el ID de la categoría. Público.")
    @ApiResponse(responseCode = "200", description = "Productos activos de esa categoría")
    public ResponseEntity<List<Producto>> porCategoria(
            @PathVariable Long categoriaId) {

        return ResponseEntity.ok(
                productoService.buscarPorCategoria(categoriaId)
        );
    }

    // Crear un producto
    @PostMapping
    @Operation(summary = "Crea un producto (solo ADMIN)",
            description = "Valida nombre, precio mayor que 0, stock y descuento (0 a 100) y que exista la categoría. "
                    + "El código se guarda en mayúsculas y no se puede repetir.")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Producto creado"),
            @ApiResponse(responseCode = "400", description = "Datos inválidos (precio, stock, descuento o categoría)"),
            @ApiResponse(responseCode = "401", description = "Falta el token o expiró"),
            @ApiResponse(responseCode = "403", description = "El rol no es ADMIN"),
            @ApiResponse(responseCode = "409", description = "Ya existe un producto con ese código")
    })
    public ResponseEntity<Producto> crear(
            @Valid @RequestBody Producto producto) {

        Producto nuevo = productoService.crear(producto);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(nuevo);
    }

    // Actualizar un producto
    @PutMapping("/{id}")
    @Operation(summary = "Actualiza un producto (solo ADMIN)",
            description = "Reemplaza los datos del producto con las mismas validaciones de la creación.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Producto actualizado"),
            @ApiResponse(responseCode = "400", description = "Datos inválidos (precio, stock, descuento o categoría)"),
            @ApiResponse(responseCode = "401", description = "Falta el token o expiró"),
            @ApiResponse(responseCode = "403", description = "El rol no es ADMIN"),
            @ApiResponse(responseCode = "404", description = "No existe un producto con ese ID"),
            @ApiResponse(responseCode = "409", description = "Ya existe un producto con ese código")
    })
    public ResponseEntity<Producto> actualizar(
            @PathVariable Long id,
            @Valid @RequestBody Producto producto) {

        return ResponseEntity.ok(
                productoService.actualizar(id, producto)
        );
    }

    // Desactivar un producto
    @DeleteMapping("/{id}")
    @Operation(summary = "Desactiva un producto (solo ADMIN)",
            description = "Eliminación lógica: el producto queda inactivo y deja de verse en la tienda, "
                    + "pero se conserva para no perder el historial de las boletas.")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Producto desactivado"),
            @ApiResponse(responseCode = "401", description = "Falta el token o expiró"),
            @ApiResponse(responseCode = "403", description = "El rol no es ADMIN"),
            @ApiResponse(responseCode = "404", description = "No existe un producto con ese ID")
    })
    public ResponseEntity<Void> eliminar(
            @PathVariable Long id) {

        productoService.eliminar(id);

        return ResponseEntity.noContent().build();
    }
}
