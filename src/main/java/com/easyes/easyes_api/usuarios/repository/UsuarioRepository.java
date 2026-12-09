package com.easyes.easyes_api.usuarios.repository;

import com.easyes.easyes_api.usuarios.model.Usuario;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface UsuarioRepository extends JpaRepository <Usuario, Integer> {

    Optional<Usuario> findByEmailAndTenantId(String email, Integer tenantId);
    List<Usuario> findByEmailAndActivoTrue(String email);
}
