package com.easyes.easyes_api.categorias.service;

import com.easyes.easyes_api.categorias.dto.CategoriaCreateDTO;
import com.easyes.easyes_api.categorias.dto.CategoriaResponseDTO;
import com.easyes.easyes_api.categorias.dto.CategoriaUpdateDTO;
import com.easyes.easyes_api.categorias.mapper.CategoriaMapper;
import com.easyes.easyes_api.categorias.model.Categoria;
import com.easyes.easyes_api.categorias.repository.CategoriaRepository;
import com.easyes.easyes_api.exception.RecursoEnUsoException;
import com.easyes.easyes_api.exception.ResourceNotFoundException;
import com.easyes.easyes_api.transacciones.repository.TransaccionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class CategoriaServiceImpl implements CategoriaService {

    private final CategoriaRepository categoriaRepository;
    private final CategoriaMapper categoriaMapper;
    private final TransaccionRepository transaccionRepository;

    @Override

    @Transactional(readOnly = true)
    public List<CategoriaResponseDTO> obtenerCategoriasActivasByTenantid(Integer tenantId) {
        var categorias = categoriaRepository.findByTenantIdAndActiveTrue(tenantId);

        if (categorias.isEmpty()) {
            throw new ResourceNotFoundException("No se encontró la categoría para el tenant: " + tenantId);
        }

        return categoriaMapper.toResponseDTOList(categorias);
    }

    public CategoriaResponseDTO createCategoria(CategoriaCreateDTO dto) {
        Categoria categoriaEntity = categoriaMapper.toEntity(dto);
        Categoria savedCategoria = categoriaRepository.save(categoriaEntity);
        return categoriaMapper.toResponseDTO(savedCategoria);
    }

    @Override
    @Transactional(readOnly = true)
    public CategoriaResponseDTO obtenerPorId(Integer id) {
        return categoriaRepository.findById(id)
                .map(categoriaMapper::toResponseDTO)
                .orElseThrow(() -> new ResourceNotFoundException("No se encontró la categoria con el id: " + id));
    }

    @Override
    @Transactional
    public CategoriaResponseDTO actualizar(Integer id, CategoriaUpdateDTO dto) {
        //Primero buscar la categoría
        Categoria categoria = categoriaRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("No se encontró la categoria con el id: " + id));

        //Actualizar campos
        categoria.setNombre(dto.nombre());
        categoria.setTipoTransaccion(dto.tipoTransaccion());
        categoria.setDescripcion(dto.descripcion());

        //  Guardar (JPA detecta que es una entidad existente y hace UPDATE)
        Categoria actualizada = categoriaRepository.save(categoria);

        //Retornar el DTO de la respuesta
        return new CategoriaResponseDTO(
                actualizada.getId(),
                actualizada.getNombre(),
                actualizada.getTipoTransaccion(),
                actualizada.getDescripcion(),
                actualizada.getActive()
        );
    }

    @Override
    @Transactional
    public void eliminar(Integer id) {
        Categoria categoria = categoriaRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("No se encontró la categoría con el id: " + id));

        boolean tieneTransacciones = transaccionRepository.existsByCategoriaId(id);

        if(tieneTransacciones){
            //Tiene transacciones entonces no borrar solo poner como inactivo
            categoria.setActive(false);
            categoriaRepository.save(categoria);
        } else {
            //No tiene transacciones entonces sí se puede hacer borrado físico
            categoriaRepository.deleteById(id);
        }
    }
}
