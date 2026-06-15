package com.example.patterns.users.comportamiento;

import com.example.models.Usuario;

/**
 * Patr\u00f3n Specification - Filtra usuarios administradores
 */
public class AdminUsuarioSpecification implements UsuarioSpecification {
    
    @Override
    public boolean isSatisfiedBy(Usuario usuario) {
        return usuario.getRole() == Usuario.Role.ADMIN;
    }
}
