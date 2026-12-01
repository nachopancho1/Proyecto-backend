package duoc.ecommerce.controller;

import duoc.ecommerce.exception.RecursoNoEncontradoException;
import duoc.ecommerce.model.Categoria;
import duoc.ecommerce.repository.CategoriaRepository;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/categorias")
@RequiredArgsConstructor
@Tag(name = "Categorías", description = "Gestión de categorías del catálogo")
public class CategoriaController {

    private final CategoriaRepository categoriaRepository;

    @GetMapping
    @Operation(summary = "Listar todas las categorías")
    public List<Categoria> listar() {
        return categoriaRepository.findAll();
    }

    @PostMapping
    @Operation(summary = "Crear nueva categoría (Solo Admin)")
    public ResponseEntity<Categoria> crear(@RequestBody Categoria categoria) {
        if (categoria.getActiva() == null) {
            categoria.setActiva(true);
        }
        return ResponseEntity.status(HttpStatus.CREATED).body(categoriaRepository.save(categoria));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Actualizar categoría (Solo Admin)")
    public Categoria actualizar(@PathVariable Long id, @RequestBody Categoria datos) {
        Categoria existente = categoriaRepository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("Categoría no encontrada con ID: " + id));
        existente.setNombre(datos.getNombre());
        existente.setDescripcion(datos.getDescripcion());
        existente.setIcono(datos.getIcono());
        if (datos.getActiva() != null) {
            existente.setActiva(datos.getActiva());
        }
        return categoriaRepository.save(existente);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Eliminar categoría (Solo Admin)")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        if (!categoriaRepository.existsById(id)) {
            throw new RecursoNoEncontradoException("Categoría no encontrada con ID: " + id);
        }
        categoriaRepository.deleteById(id);
        return ResponseEntity.noContent().build();
    }
}