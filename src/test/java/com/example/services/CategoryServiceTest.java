package com.example.services;

import com.example.models.Category;
import com.example.repositories.CategoryRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@DisplayName("Pruebas de Gestión de Categorías - TDD")
@SuppressWarnings("null")
class CategoryServiceTest {

    @Mock
    private CategoryRepository categoryRepository;

    @InjectMocks
    private CategoryService categoryService;

    private Category categoryTest;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        
        categoryTest = new Category();
        categoryTest.setId(1);
        categoryTest.setName("Pizzas Clásicas");
        categoryTest.setDescription("Las de toda la vida");
        categoryTest.setDisplayOrder(1);
    }

    // Fase RED: Escribimos el comportamiento deseado
    // Fase GREEN: El servicio ya implementa listarCategorias llamando a findAll
    // Fase REFACTOR: Limpiamos las aserciones
    @Test
    @DisplayName("TDD - Listar Categorías")
    void testListarCategorias() {
        List<Category> categorias = new ArrayList<>();
        categorias.add(categoryTest);
        when(categoryRepository.findAll()).thenReturn(categorias);

        List<Category> resultado = categoryService.listarCategorias();

        assertEquals(1, resultado.size());
        assertEquals("Pizzas Clásicas", resultado.get(0).getName());
        verify(categoryRepository, times(1)).findAll();
    }

    // Fase RED: Queremos obtener por ID
    // Fase GREEN: Se usa findById
    @Test
    @DisplayName("TDD - Obtener Categoría por ID")
    void testObtenerPorId() {
        when(categoryRepository.findById(1)).thenReturn(Optional.of(categoryTest));

        Optional<Category> resultado = categoryService.obtenerPorId(1);

        assertTrue(resultado.isPresent());
        assertEquals("Pizzas Clásicas", resultado.get().getName());
        verify(categoryRepository, times(1)).findById(1);
    }

    // Fase RED: Queremos crear una nueva categoría
    // Fase GREEN: Se usa save()
    @Test
    @DisplayName("TDD - Crear Categoría")
    void testCrearCategoria() {
        when(categoryRepository.save(any(Category.class))).thenReturn(categoryTest);

        Category resultado = categoryService.crearCategoria(categoryTest);

        assertNotNull(resultado);
        assertEquals("Pizzas Clásicas", resultado.getName());
        verify(categoryRepository, times(1)).save(categoryTest);
    }

    // Fase RED: Actualizar categoría existente
    // Fase GREEN: Verificar que se busque con findById y luego se guarde
    @Test
    @DisplayName("TDD - Actualizar Categoría Existente")
    void testActualizarCategoriaExistente() {
        when(categoryRepository.findById(1)).thenReturn(Optional.of(categoryTest));
        when(categoryRepository.save(any(Category.class))).thenReturn(categoryTest);

        Category actualizada = new Category();
        actualizada.setName("Pizzas Premium");
        
        Category resultado = categoryService.actualizarCategoria(1, actualizada);

        assertNotNull(resultado);
        verify(categoryRepository, times(1)).findById(1);
        verify(categoryRepository, times(1)).save(any(Category.class));
    }

    // Fase RED: Eliminar categoría lógicamente (soft delete)
    // Fase GREEN: Encuentra por ID y luego hace un save con fecha de borrado
    @Test
    @DisplayName("TDD - Eliminar Categoría")
    void testEliminarCategoria() {
        when(categoryRepository.findById(1)).thenReturn(Optional.of(categoryTest));
        when(categoryRepository.save(any(Category.class))).thenReturn(categoryTest);

        boolean resultado = categoryService.eliminarCategoria(1);

        assertTrue(resultado);
        verify(categoryRepository, times(1)).findById(1);
        verify(categoryRepository, times(1)).save(categoryTest);
    }
}
