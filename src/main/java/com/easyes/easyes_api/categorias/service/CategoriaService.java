package com.easyes.easyes_api.categorias.service;

import com.easyes.easyes_api.categorias.dto.CategoriaCreateDTO;
import com.easyes.easyes_api.categorias.dto.CategoriaResponseDTO;
import com.easyes.easyes_api.categorias.dto.CategoriaUpdateDTO;

import java.util.List;

public interface CategoriaService {
    List<CategoriaResponseDTO> obtenerCategoriasActivasByTenantid(Integer tenantId);
    CategoriaResponseDTO createCategoria(CategoriaCreateDTO dto);

    CategoriaResponseDTO obtenerPorId(Integer id);
    CategoriaResponseDTO actualizar(Integer id, CategoriaUpdateDTO dto);
    void eliminar(Integer id);

}

