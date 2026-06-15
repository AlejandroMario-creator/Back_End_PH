package com.example.services;

import com.example.models.Review;
import com.example.repositories.ReviewRepository;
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

@DisplayName("Pruebas TDD - ReviewService")
@SuppressWarnings("null")
class ReviewServiceTest {

    @Mock
    private ReviewRepository repository;

    @InjectMocks
    private ReviewService service;

    private Review review;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        review = new Review();
        review.setId(1);
    }

    // Fase RED / GREEN / REFACTOR
    @Test
    @DisplayName("Listar Reviews")
    void testListar() {
        List<Review> list = new ArrayList<>();
        list.add(review);
        when(repository.findAll()).thenReturn(list);

        List<Review> resultado = service.listarReviews();

        assertEquals(1, resultado.size());
        verify(repository, times(1)).findAll();
    }

    @Test
    @DisplayName("Crear Review")
    void testCrear() {
        when(repository.save(any(Review.class))).thenReturn(review);
        Review resultado = service.crearReview(review);
        assertNotNull(resultado);
        verify(repository, times(1)).save(review);
    }

    @Test
    @DisplayName("Obtener por ID")
    void testObtenerPorId() {
        when(repository.findById(1)).thenReturn(Optional.of(review));
        Optional<Review> result = service.obtenerPorId(1);
        assertTrue(result.isPresent());
        verify(repository, times(1)).findById(1);
    }

    @Test
    @DisplayName("Actualizar Review")
    void testActualizar() {
        when(repository.findById(1)).thenReturn(Optional.of(review));
        when(repository.save(any(Review.class))).thenReturn(review);
        Review result = service.actualizarReview(1, review);
        assertNotNull(result);
        verify(repository, times(1)).findById(1);
        verify(repository, times(1)).save(review);
    }

    @Test
    @DisplayName("Eliminar Review")
    void testEliminar() {
        when(repository.existsById(1)).thenReturn(true);
        doNothing().when(repository).deleteById(1);
        service.eliminarReview(1);
        verify(repository, times(1)).existsById(1);
        verify(repository, times(1)).deleteById(1);
    }
}
