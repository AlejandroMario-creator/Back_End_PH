package com.example.controllers;

import com.example.dtos.SessionLogDTO;
import com.example.models.SessionLog;
import com.example.services.SessionLogService;
import com.example.repositories.UsuarioRepository;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/sessions")
@CrossOrigin(origins = "http://localhost:4200")
public class SessionLogController {

    private final SessionLogService sessionLogService;
    private final UsuarioRepository usuarioRepository;

    public SessionLogController(SessionLogService sessionLogService, UsuarioRepository usuarioRepository) {
        this.sessionLogService = sessionLogService;
        this.usuarioRepository = usuarioRepository;
    }

    private List<SessionLogDTO> mapToDTOs(List<SessionLog> sessions) {
        return sessions.stream().map(session -> {
            SessionLogDTO dto = new SessionLogDTO(session);
            if (session.getUserId() != null) {
                usuarioRepository.findById(session.getUserId().longValue())
                    .ifPresent(u -> {
                        String displayName = (u.getName() != null && !u.getName().trim().isEmpty()) 
                                             ? u.getName() 
                                             : u.getEmail();
                        dto.setUserName(displayName);
                    });
            }
            return dto;
        }).collect(Collectors.toList());
    }

    @GetMapping("/activas")
    public ResponseEntity<List<SessionLogDTO>> listarSesionesActivas() {
        List<SessionLog> sessions = sessionLogService.listarSesionesActivas();
        return ResponseEntity.ok(mapToDTOs(sessions));
    }

    @GetMapping("/usuario/{userId}")
    public ResponseEntity<List<SessionLogDTO>> listarPorUsuario(@PathVariable Integer userId) {
        List<SessionLog> sessions = sessionLogService.listarSesionesPorUsuario(userId);
        return ResponseEntity.ok(mapToDTOs(sessions));
    }

    @GetMapping("/usuario/{userId}/activas")
    public ResponseEntity<List<SessionLogDTO>> listarActivasPorUsuario(@PathVariable Integer userId) {
        List<SessionLog> sessions = sessionLogService.listarSesionesActivasPorUsuario(userId);
        return ResponseEntity.ok(mapToDTOs(sessions));
    }

    @GetMapping("/usuario/{userId}/count")
    public ResponseEntity<Map<String, Long>> contarSesionesActivas(@PathVariable Integer userId) {
        Long count = sessionLogService.contarSesionesActivasPorUsuario(userId);
        return ResponseEntity.ok(Map.of("count", count));
    }

    @GetMapping("/usuario/{userId}/ultima")
    public ResponseEntity<SessionLogDTO> obtenerUltimaSesion(@PathVariable Integer userId) {
        Optional<SessionLog> session = sessionLogService.obtenerUltimaSesion(userId);
        if (session.isPresent()) {
            SessionLogDTO dto = new SessionLogDTO(session.get());
            if (session.get().getUserId() != null) {
                usuarioRepository.findById(session.get().getUserId().longValue())
                    .ifPresent(u -> {
                        String displayName = (u.getName() != null && !u.getName().trim().isEmpty()) 
                                             ? u.getName() 
                                             : u.getEmail();
                        dto.setUserName(displayName);
                    });
            }
            return ResponseEntity.ok(dto);
        }
        return ResponseEntity.notFound().build();
    }

    @GetMapping("/ip/{ipAddress}")
    public ResponseEntity<List<SessionLogDTO>> listarPorIP(@PathVariable String ipAddress) {
        List<SessionLog> sessions = sessionLogService.listarSesionesPorIP(ipAddress);
        return ResponseEntity.ok(mapToDTOs(sessions));
    }

    @GetMapping("/rango")
    public ResponseEntity<List<SessionLogDTO>> listarPorRango(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime start,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime end) {
        
        List<SessionLog> sessions = sessionLogService.listarSesionesPorRango(start, end);
        return ResponseEntity.ok(mapToDTOs(sessions));
    }

    @GetMapping("/largas")
    public ResponseEntity<List<SessionLogDTO>> listarSesionesLargas(@RequestParam(defaultValue = "12") int horas) {
        List<SessionLog> sessions = sessionLogService.listarSesionesLargasActivas(horas);
        return ResponseEntity.ok(mapToDTOs(sessions));
    }

    @GetMapping("/{id}")
    public ResponseEntity<SessionLogDTO> obtenerPorId(@PathVariable Long id) {
        Optional<SessionLog> session = sessionLogService.obtenerPorId(id);
        if (session.isPresent()) {
            SessionLogDTO dto = new SessionLogDTO(session.get());
            if (session.get().getUserId() != null) {
                usuarioRepository.findById(session.get().getUserId().longValue())
                    .ifPresent(u -> {
                        String displayName = (u.getName() != null && !u.getName().trim().isEmpty()) 
                                             ? u.getName() 
                                             : u.getEmail();
                        dto.setUserName(displayName);
                    });
            }
            return ResponseEntity.ok(dto);
        }
        return ResponseEntity.notFound().build();
    }

    @PostMapping("/cerrar/{sessionToken}")
    public ResponseEntity<?> cerrarSesion(
            @PathVariable String sessionToken,
            @RequestParam(required = false) String reason) {
        
        SessionLog.LogoutReason logoutReason = SessionLog.LogoutReason.MANUAL;
        if (reason != null) {
            try {
                if (reason.equals("CLOSED_BY_ADMIN")) {
                    logoutReason = SessionLog.LogoutReason.FORCED;
                } else {
                    logoutReason = SessionLog.LogoutReason.valueOf(reason.toUpperCase());
                }
            } catch (IllegalArgumentException e) {
                // Ignore and use default
            }
        }
        
        sessionLogService.cerrarSesion(sessionToken, logoutReason);
        return ResponseEntity.ok().body(Map.of("message", "Sesi\u00f3n cerrada correctamente"));
    }

    @PostMapping("/cerrar-usuario/{userId}")
    public ResponseEntity<?> cerrarSesionesPorUsuario(
            @PathVariable Integer userId,
            @RequestParam(required = false) String reason) {
        
        SessionLog.LogoutReason logoutReason = SessionLog.LogoutReason.FORCED;
        if (reason != null) {
            try {
                if (reason.equals("CLOSED_BY_ADMIN")) {
                    logoutReason = SessionLog.LogoutReason.FORCED;
                } else {
                    logoutReason = SessionLog.LogoutReason.valueOf(reason.toUpperCase());
                }
            } catch (IllegalArgumentException e) {
                // Ignore and use default
            }
        }
        
        sessionLogService.cerrarSesionesPorUsuario(userId, logoutReason);
        return ResponseEntity.ok().body(Map.of("message", "Sesiones cerradas correctamente"));
    }

    @PostMapping("/limpiar-inactivas")
    public ResponseEntity<?> limpiarSesionesInactivas(@RequestParam(defaultValue = "24") int horas) {
        sessionLogService.cerrarSesionesInactivas(horas);
        return ResponseEntity.ok().body(Map.of("message", "Sesiones inactivas cerradas correctamente"));
    }
}

