package com.example.patterns.users.comportamiento;

import com.example.models.Usuario;

/**
 * Patr\u00f3n Specification - Filtra usuarios activos (no eliminados)
 */
public class ActiveUsuarioSpecification implements UsuarioSpecification {
    
    @Override
    public boolean isSatisfiedBy(Usuario usuario) {
        return usuario.getDeletedAt() == null;
    }
}
