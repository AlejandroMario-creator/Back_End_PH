package com.example.services;

import com.example.models.PaymentMethod;
import com.example.repositories.PaymentMethodRepository;
import com.example.repositories.PaymentRepository;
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

@DisplayName("Pruebas TDD - PaymentMethodService")
@SuppressWarnings("null")
class PaymentMethodServiceTest {

    @Mock
    private PaymentMethodRepository repository;

    @Mock
    private PaymentRepository paymentRepository;

    @InjectMocks
    private PaymentMethodService service;

    private PaymentMethod method;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        method = new PaymentMethod();
        method.setId(1);
    }

    // Fase RED / GREEN / REFACTOR
    @Test
    @DisplayName("Listar PaymentMethods")
    void testListar() {
        List<PaymentMethod> list = new ArrayList<>();
        list.add(method);
        when(repository.findAll()).thenReturn(list);

        List<PaymentMethod> resultado = service.obtenerTodos();

        assertEquals(1, resultado.size());
        verify(repository, times(1)).findAll();
    }

    @Test
    @DisplayName("Crear PaymentMethod")
    void testCrear() {
        when(repository.save(any(PaymentMethod.class))).thenReturn(method);
        PaymentMethod resultado = service.crearMetodoPago(method);
        assertNotNull(resultado);
        verify(repository, times(1)).save(method);
    }

    @Test
    @DisplayName("Obtener por ID")
    void testObtenerPorId() {
        when(repository.findById(1)).thenReturn(Optional.of(method));
        Optional<PaymentMethod> result = service.obtenerPorId(1);
        assertTrue(result.isPresent());
        verify(repository, times(1)).findById(1);
    }

    @Test
    @DisplayName("Actualizar PaymentMethod")
    void testActualizar() {
        when(repository.findById(1)).thenReturn(Optional.of(method));
        when(repository.save(any(PaymentMethod.class))).thenReturn(method);
        PaymentMethod result = service.actualizarMetodoPago(1, method);
        assertNotNull(result);
        verify(repository, times(1)).findById(1);
        verify(repository, times(1)).save(method);
    }

    @Test
    @DisplayName("Eliminar PaymentMethod")
    void testEliminar() {
        when(repository.findById(1)).thenReturn(Optional.of(method));
        when(paymentRepository.existsByPaymentMethodId(1)).thenReturn(false);
        boolean result = service.eliminarMetodoPago(1);
        assertTrue(result);
        verify(repository, times(1)).findById(1);
        verify(repository, times(1)).delete(method);
    }
}
