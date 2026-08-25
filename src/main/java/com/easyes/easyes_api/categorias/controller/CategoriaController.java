package com.easyes.easyes_api.categorias.controller;

import com.easyes.easyes_api.categorias.dto.CategoriaCreateDTO;
import com.easyes.easyes_api.categorias.dto.CategoriaResponseDTO;
import com.easyes.easyes_api.categorias.dto.CategoriaUpdateDTO;
import com.easyes.easyes_api.categorias.service.CategoriaService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/categorias")
@RequiredArgsConstructor
@CrossOrigin(origins = "http://localhost:4200")
public class CategoriaController {

    private final CategoriaService categoriaService;

    @GetMapping("/tenant/{tenantId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'USER')")
    public ResponseEntity<List<CategoriaResponseDTO>> obtenerCategorias(@PathVariable Integer tenantId){
        List<CategoriaResponseDTO> categorias = categoriaService.obtenerCategoriasActivasByTenantid(tenantId);
        return ResponseEntity.ok(categorias);
    }

    //CREAR
    @PostMapping
    //@PreAuthorize("hasAnyRole('ADMIN', 'USER')")
    public ResponseEntity<CategoriaResponseDTO> createCategoria(@Valid @RequestBody CategoriaCreateDTO dto){
        CategoriaResponseDTO response = categoriaService.createCategoria(dto);
        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }

    //Obtener por ID
    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'USER')")
    public ResponseEntity<CategoriaResponseDTO> obtenerPorId(@PathVariable Integer id){
        CategoriaResponseDTO categoria = categoriaService.obtenerPorId(id);
        return ResponseEntity.ok(categoria);
    }

    //ACTUALIZAR
    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'USER')")
    public ResponseEntity<CategoriaResponseDTO> actualizar(@PathVariable Integer id, @Valid @RequestBody CategoriaUpdateDTO dto){
        CategoriaResponseDTO actualizada = categoriaService.actualizar(id, dto);
        return ResponseEntity.ok(actualizada);

    }

    //ELIMINAR
    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN')")
    public ResponseEntity<Void> eliminar(@PathVariable Integer id){
        categoriaService.eliminar(id);
        return ResponseEntity.noContent().build();
    }

}
