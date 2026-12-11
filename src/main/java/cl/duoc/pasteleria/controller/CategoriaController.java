
package cl.duoc.pasteleria.controller;

import cl.duoc.pasteleria.entity.Categoria;
import cl.duoc.pasteleria.service.CategoriaService;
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
@RequestMapping("/api/v1/categorias")
@RequiredArgsConstructor
@Tag(name = "Categorías", description = "Categorías del catálogo: cualquiera las consulta, solo ADMIN las modifica")
public class CategoriaController {

    private final CategoriaService categoriaService;

    // Obtener todas las categorías
    @GetMapping
    @SecurityRequirements
    @Operation(summary = "Lista las categorías",
            description = "Devuelve todas las categorías ordenadas por nombre. Público.")
    @ApiResponse(responseCode = "200", description = "Lista de categorías")
    public ResponseEntity<List<Categoria>> listar() {
        return ResponseEntity.ok(categoriaService.listar());
    }

    // Obtener una categoría por ID
    @GetMapping("/{id}")
    @SecurityRequirements
    @Operation(summary = "Obtiene una categoría por ID", description = "Público.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Categoría encontrada"),
            @ApiResponse(responseCode = "404", description = "No existe una categoría con ese ID")
    })
    public ResponseEntity<Categoria> buscarPorId(
            @PathVariable Long id) {

        return ResponseEntity.ok(
                categoriaService.buscarPorId(id)
        );
    }

    // Crear una nueva categoría
    @PostMapping
    @Operation(summary = "Crea una categoría (solo ADMIN)",
            description = "El nombre es obligatorio y no se puede repetir, sin importar mayúsculas.")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Categoría creada"),
            @ApiResponse(responseCode = "400", description = "Nombre vacío o demasiado largo"),
            @ApiResponse(responseCode = "401", description = "Falta el token o expiró"),
            @ApiResponse(responseCode = "403", description = "El rol no es ADMIN"),
            @ApiResponse(responseCode = "409", description = "Ya existe una categoría con ese nombre")
    })
    public ResponseEntity<Categoria> crear(
            @Valid @RequestBody Categoria categoria) {

        Categoria nueva = categoriaService.crear(categoria);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(nueva);
    }

    // Actualizar una categoría
    @PutMapping("/{id}")
    @Operation(summary = "Actualiza una categoría (solo ADMIN)",
            description = "Cambia el nombre y la descripción. El nombre nuevo no puede ser el de otra categoría.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Categoría actualizada"),
            @ApiResponse(responseCode = "400", description = "Nombre vacío o demasiado largo"),
            @ApiResponse(responseCode = "401", description = "Falta el token o expiró"),
            @ApiResponse(responseCode = "403", description = "El rol no es ADMIN"),
            @ApiResponse(responseCode = "404", description = "No existe una categoría con ese ID"),
            @ApiResponse(responseCode = "409", description = "Ya existe una categoría con ese nombre")
    })
    public ResponseEntity<Categoria> actualizar(
            @PathVariable Long id,
            @Valid @RequestBody Categoria categoria) {

        return ResponseEntity.ok(
                categoriaService.actualizar(id, categoria)
        );
    }

    // Eliminar una categoría
    @DeleteMapping("/{id}")
    @Operation(summary = "Elimina una categoría (solo ADMIN)",
            description = "Solo se puede eliminar si ningún producto la usa.")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Categoría eliminada"),
            @ApiResponse(responseCode = "400", description = "La categoría tiene productos asociados"),
            @ApiResponse(responseCode = "401", description = "Falta el token o expiró"),
            @ApiResponse(responseCode = "403", description = "El rol no es ADMIN"),
            @ApiResponse(responseCode = "404", description = "No existe una categoría con ese ID")
    })
    public ResponseEntity<Void> eliminar(
            @PathVariable Long id) {

        categoriaService.eliminar(id);

        return ResponseEntity.noContent().build();
    }
}
