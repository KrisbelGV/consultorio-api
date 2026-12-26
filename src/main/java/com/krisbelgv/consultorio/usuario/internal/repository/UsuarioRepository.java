package com.krisbelgv.consultorio.usuario.internal.repository;

import com.krisbelgv.consultorio.usuario.Usuario;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface UsuarioRepository extends JpaRepository<Usuario, Long> {
    @Query("""
        SELECT u FROM Usuario u
        WHERE (:nombre IS NULL OR LOWER(u.nombre) LIKE LOWER(CONCAT('%', :nombre, '%')))
            AND (:correo IS NULL OR LOWER(u.correo) LIKE LOWER(CONCAT('%', :correo, '%')))
    """)
    Page<Usuario> buscarConFiltros(
            @Param("nombre") String nombre,
            @Param("correo") String correo,
            Pageable pageable
    );
    Optional<Usuario> findByCorreo(String correo);
}
