package com.example.patterns.users.estructurales;

import com.example.patterns.users.comportamiento.UsuarioSpecification;
import com.example.models.Usuario;
import java.util.ArrayList;
import java.util.List;

/**
 * Patr\u00f3n Specification - Permite combinar m\u00faltiples especificaciones
 */
public class UsuarioSpecificationComposite implements UsuarioSpecification {
    
    private List<UsuarioSpecification> specifications;

    public UsuarioSpecificationComposite() {
        this.specifications = new ArrayList<>();
    }

    public void add(UsuarioSpecification spec) {
        this.specifications.add(spec);
    }

    @Override
    public boolean isSatisfiedBy(Usuario usuario) {
        // Todas las especificaciones deben cumplirse (AND l\u00f3gico)
        return specifications.stream()
                .allMatch(spec -> spec.isSatisfiedBy(usuario));
    }

    public static UsuarioSpecificationComposite and(UsuarioSpecification... specs) {
        UsuarioSpecificationComposite composite = new UsuarioSpecificationComposite();
        for (UsuarioSpecification spec : specs) {
            composite.add(spec);
        }
        return composite;
    }
}
