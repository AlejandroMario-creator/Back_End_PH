package com.example.services;

import com.example.models.Ingredient;
import com.example.repositories.IngredientRepository;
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

@DisplayName("Pruebas TDD - IngredientService")
@SuppressWarnings("null")
class IngredientServiceTest {

    @Mock
    private IngredientRepository ingredientRepository;

    @InjectMocks
    private IngredientService ingredientService;

    private Ingredient ingredient;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        ingredient = new Ingredient();
        ingredient.setId(1);
        ingredient.setName("Tomate");
    }

    // Fase RED / GREEN / REFACTOR
    @Test
    @DisplayName("Listar ingredientes")
    void testListarIngredients() {
        List<Ingredient> list = new ArrayList<>();
        list.add(ingredient);
        when(ingredientRepository.findAll()).thenReturn(list);

        List<Ingredient> resultado = ingredientService.listarIngredientes();

        assertEquals(1, resultado.size());
        verify(ingredientRepository, times(1)).findAll();
    }

    @Test
    @DisplayName("Crear ingrediente")
    void testCrearIngredient() {
        when(ingredientRepository.save(any(Ingredient.class))).thenReturn(ingredient);
        Ingredient resultado = ingredientService.crearIngrediente(ingredient);
        assertNotNull(resultado);
        verify(ingredientRepository, times(1)).save(ingredient);
    }

    @Test
    @DisplayName("Obtener por ID")
    void testObtenerPorId() {
        when(ingredientRepository.findById(1)).thenReturn(Optional.of(ingredient));
        Optional<Ingredient> result = ingredientService.obtenerPorId(1);
        assertTrue(result.isPresent());
        verify(ingredientRepository, times(1)).findById(1);
    }

    @Test
    @DisplayName("Actualizar Ingrediente")
    void testActualizar() {
        when(ingredientRepository.findById(1)).thenReturn(Optional.of(ingredient));
        when(ingredientRepository.save(any(Ingredient.class))).thenReturn(ingredient);
        Ingredient result = ingredientService.actualizarIngrediente(1, ingredient);
        assertNotNull(result);
        verify(ingredientRepository, times(1)).findById(1);
        verify(ingredientRepository, times(1)).save(ingredient);
    }

    @Test
    @DisplayName("Eliminar Ingrediente")
    void testEliminar() {
        when(ingredientRepository.findById(1)).thenReturn(Optional.of(ingredient));
        when(ingredientRepository.save(any(Ingredient.class))).thenReturn(ingredient);
        boolean result = ingredientService.eliminarIngrediente(1);
        assertTrue(result);
        verify(ingredientRepository, times(1)).findById(1);
        verify(ingredientRepository, times(1)).save(ingredient);
    }
}
