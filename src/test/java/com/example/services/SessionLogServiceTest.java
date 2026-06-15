package com.example.services;

import com.example.models.SessionLog;
import com.example.repositories.SessionLogRepository;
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

@DisplayName("Pruebas TDD - SessionLogService")
@SuppressWarnings("null")
class SessionLogServiceTest {

    @Mock
    private SessionLogRepository repository;

    @InjectMocks
    private SessionLogService service;

    private SessionLog sessionLog;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        sessionLog = new SessionLog();
        sessionLog.setId(1L);
    }

    // Fase RED / GREEN / REFACTOR
    @Test
    @DisplayName("Listar Sesiones Activas")
    void testListar() {
        List<SessionLog> list = new ArrayList<>();
        list.add(sessionLog);
        when(repository.findByIsActiveTrueOrderByLoginTimeDesc()).thenReturn(list);

        List<SessionLog> resultado = service.listarSesionesActivas();

        assertEquals(1, resultado.size());
        verify(repository, times(1)).findByIsActiveTrueOrderByLoginTimeDesc();
    }

    @Test
    @DisplayName("Crear Sesion")
    void testCrear() {
        when(repository.save(any(SessionLog.class))).thenReturn(sessionLog);
        SessionLog resultado = service.crearSesion(1, "token123", "127.0.0.1", "Browser");
        assertNotNull(resultado);
        verify(repository, times(1)).save(any(SessionLog.class));
    }

    @Test
    @DisplayName("Obtener por ID")
    void testObtenerPorId() {
        when(repository.findById(1L)).thenReturn(Optional.of(sessionLog));
        Optional<SessionLog> result = service.obtenerPorId(1L);
        assertTrue(result.isPresent());
        verify(repository, times(1)).findById(1L);
    }

    @Test
    @DisplayName("Obtener por Token")
    void testObtenerPorToken() {
        when(repository.findBySessionToken("token")).thenReturn(Optional.of(sessionLog));
        Optional<SessionLog> result = service.obtenerPorToken("token");
        assertTrue(result.isPresent());
        verify(repository, times(1)).findBySessionToken("token");
    }

    @Test
    @DisplayName("Cerrar Sesion")
    void testCerrarSesion() {
        when(repository.findBySessionToken("token")).thenReturn(Optional.of(sessionLog));
        service.cerrarSesion("token", SessionLog.LogoutReason.TIMEOUT);
        verify(repository, times(1)).findBySessionToken("token");
        verify(repository, times(1)).save(sessionLog);
    }
}
