package com.easyes.easyes_api.categorias.mapper;

import com.easyes.easyes_api.categorias.dto.CategoriaCreateDTO;
import com.easyes.easyes_api.categorias.dto.CategoriaResponseDTO;
import com.easyes.easyes_api.categorias.model.Categoria;
import com.easyes.easyes_api.transacciones.dto.TransaccionResponseDTO;
import com.easyes.easyes_api.transacciones.model.Transaccion;
import org.mapstruct.Mapper;

import java.util.List;

@Mapper(componentModel = "spring")
public interface CategoriaMapper {

    //CategoriaResponseDTO toReseponseDTO(Categoria categoria);
    List<CategoriaResponseDTO> toResponseDTOList(List<Categoria> categorias);

    Categoria toEntity(CategoriaCreateDTO dto);
    CategoriaResponseDTO toResponseDTO(Categoria entity);

}
