package com.example.security;

import com.example.models.Usuario;
import com.example.repositories.UsuarioRepository;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.lang.NonNull;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.List;
import java.util.Optional;

import com.example.repositories.SessionLogRepository;
import com.example.models.SessionLog;

@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private final JwtTokenProvider tokenProvider;

    private final UsuarioRepository usuarioRepository;
    private final SessionLogRepository sessionLogRepository;

    public JwtAuthenticationFilter(JwtTokenProvider tokenProvider, UsuarioRepository usuarioRepository,
            SessionLogRepository sessionLogRepository) {
        this.tokenProvider = tokenProvider;
        this.usuarioRepository = usuarioRepository;
        this.sessionLogRepository = sessionLogRepository;
    }

    @Override
    protected void doFilterInternal(@NonNull HttpServletRequest request, @NonNull HttpServletResponse response,
            @NonNull FilterChain filterChain)
            throws ServletException, IOException {

        String token = getTokenFromRequest(request);

        if (token != null && tokenProvider.validateToken(token)) {
            // VALIDACI\u00f3N DE SESI\u00f3N: Si la sesi\u00f3n fue cerrada (manual o por admin), bloquear
            // acceso.
            Optional<SessionLog> sessionLogOpt = sessionLogRepository.findBySessionToken(token);
            if (sessionLogOpt.isPresent() && !sessionLogOpt.get().getIsActive()) {
                filterChain.doFilter(request, response);
                return;
            }
            String roleFromToken = tokenProvider.getRoleFromToken(token);
            Long userId = tokenProvider.getIdFromToken(token);
            Integer tokenVersionFromToken = tokenProvider.getTokenVersionFromToken(token);

            if (userId != null) {
                // VALIDACI\u00f3N CR\u00edTICA: Verificar que el rol y la versi\u00f3n del token coincidan con
                // la BD
                // Buscamos por ID en lugar de email, porque el email puede ser modificado por
                // el usuario
                Optional<Usuario> usuarioOpt = usuarioRepository.findById(userId);
                if (usuarioOpt.isPresent()) {
                    Usuario usuario = usuarioOpt.get();
                    String roleActual = usuario.getRole().name();
                    Integer tokenVersionActual = usuario.getTokenVersion();

                    // Si el rol cambió O la versión del token no coincide, el token es inválido
                    if (!roleActual.equals(roleFromToken) ||
                            (tokenVersionFromToken != null && !tokenVersionFromToken.equals(tokenVersionActual))) {
                        System.out.println("TOKEN REJECTED! Role match: " + roleActual.equals(roleFromToken) + 
                                         ", TokenVersion from token: " + tokenVersionFromToken + 
                                         ", TokenVersion actual: " + tokenVersionActual);
                        // No autenticar - el token tiene datos desactualizados
                        filterChain.doFilter(request, response);
                        return;
                    }

                    // Crear autoridades basadas en el rol ACTUAL de la BD
                    List<SimpleGrantedAuthority> authorities = List
                            .of(new SimpleGrantedAuthority("ROLE_" + roleActual));

                    // Crear autenticaci\u00f3n con el email ACTUAL de la BD como principal (no el del
                    // token)
                    UsernamePasswordAuthenticationToken authentication = new UsernamePasswordAuthenticationToken(
                            usuario.getEmail(), null, authorities);

                    // Agregar detalles adicionales (opcional)
                    authentication.setDetails(userId);

                    SecurityContextHolder.getContext().setAuthentication(authentication);
                }
            }
        }

        filterChain.doFilter(request, response);
    }

    private String getTokenFromRequest(HttpServletRequest request) {
        String bearerToken = request.getHeader("Authorization");

        if (bearerToken != null && bearerToken.startsWith("Bearer ")) {
            return bearerToken.substring(7);
        }
        return null;
    }
}
