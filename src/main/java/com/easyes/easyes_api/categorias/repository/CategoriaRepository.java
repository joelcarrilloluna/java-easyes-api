package com.easyes.easyes_api.categorias.repository;
import com.easyes.easyes_api.categorias.model.Categoria;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface CategoriaRepository extends JpaRepository<Categoria, Integer> {

    List<Categoria> findByTenantIdAndActiveTrue(Integer tenantId);

}
