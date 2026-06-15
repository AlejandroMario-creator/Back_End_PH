package com.example.patterns.users.comportamiento;

import com.example.models.Usuario;

/**
 * Patr\u00f3n Specification - Define criterios de b\u00fasqueda/filtrado
 */
public interface UsuarioSpecification {
    boolean isSatisfiedBy(Usuario usuario);
}
