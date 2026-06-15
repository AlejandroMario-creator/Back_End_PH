package com.example.services;

import com.example.models.Size;
import com.example.repositories.SizeRepository;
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

@DisplayName("Pruebas TDD - SizeService")
@SuppressWarnings("null")
class SizeServiceTest {

    @Mock
    private SizeRepository repository;

    @InjectMocks
    private SizeService service;

    private Size size;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        size = new Size();
        size.setId(1);
    }

    // Fase RED / GREEN / REFACTOR
    @Test
    @DisplayName("Listar Sizes")
    void testListar() {
        List<Size> list = new ArrayList<>();
        list.add(size);
        when(repository.findAll()).thenReturn(list);

        List<Size> resultado = service.listarSizes();

        assertEquals(1, resultado.size());
        verify(repository, times(1)).findAll();
    }

    @Test
    @DisplayName("Crear Size")
    void testCrear() {
        when(repository.existsByName(size.getName())).thenReturn(false);
        when(repository.save(any(Size.class))).thenReturn(size);
        Size resultado = service.crearSize(size);
        assertNotNull(resultado);
        verify(repository, times(1)).save(size);
    }

    @Test
    @DisplayName("Obtener por ID")
    void testObtenerPorId() {
        when(repository.findById(1)).thenReturn(Optional.of(size));
        Optional<Size> result = service.obtenerPorId(1);
        assertTrue(result.isPresent());
        verify(repository, times(1)).findById(1);
    }

    @Test
    @DisplayName("Actualizar Size")
    void testActualizar() {
        when(repository.findById(1)).thenReturn(Optional.of(size));
        when(repository.save(any(Size.class))).thenReturn(size);
        Size result = service.actualizarSize(1, size);
        assertNotNull(result);
        verify(repository, times(1)).findById(1);
        verify(repository, times(1)).save(size);
    }

    @Test
    @DisplayName("Eliminar Size")
    void testEliminar() {
        when(repository.findById(1)).thenReturn(Optional.of(size));
        when(repository.save(any(Size.class))).thenReturn(size);
        service.eliminarSize(1);
        verify(repository, times(1)).findById(1);
        verify(repository, times(1)).save(size);
    }
}
