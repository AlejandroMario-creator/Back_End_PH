package com.example.services;

import com.example.repositories.CategoryRepository;
import com.example.models.Category;

import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
@SuppressWarnings("null")
public class CategoryService {

    private final CategoryRepository categoryRepository;

    public CategoryService(CategoryRepository categoryRepository) {
        this.categoryRepository = categoryRepository;
    }

    public List<Category> listarCategorias() {
        return categoryRepository.findAll();
    }

    public Optional<Category> obtenerPorId(Integer id) {
        return categoryRepository.findById(id);
    }

    public Category crearCategoria(Category category) {
        return categoryRepository.save(category);
    }

    public Category actualizarCategoria(Integer id, Category categoryActualizada) {
        Optional<Category> categoryOpt = categoryRepository.findById(id);
        if (categoryOpt.isPresent()) {
            Category category = categoryOpt.get();
            category.setName(categoryActualizada.getName());
            category.setDescription(categoryActualizada.getDescription());
            category.setImageUrl(categoryActualizada.getImageUrl());
            category.setDisplayOrder(categoryActualizada.getDisplayOrder());
            category.setUpdatedAt(java.time.LocalDateTime.now());
            category.setDeletedAt(categoryActualizada.getDeletedAt());
            return categoryRepository.save(category);
        }
        return null;
    }

    public boolean eliminarCategoria(Integer id) {
        Optional<Category> categoryOpt = categoryRepository.findById(id);
        if (categoryOpt.isPresent()) {
            Category category = categoryOpt.get();
            category.setDeletedAt(java.time.LocalDateTime.now());
            categoryRepository.save(category);
            return true;
        }
        return false;
    }

    public boolean existsByName(String name) {
        return categoryRepository.existsByName(name);
    }
}




