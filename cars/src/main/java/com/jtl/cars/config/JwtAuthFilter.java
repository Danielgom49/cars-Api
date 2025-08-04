package com.jtl.cars.config;

import com.jtl.cars.Security.JwtService;
import com.jtl.cars.Security.UserDetailsServiceImpl;

import io.jsonwebtoken.JwtException;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.Collections;

@Component
public class JwtAuthFilter extends OncePerRequestFilter {
    private final JwtService jwtService;
    private final UserDetailsService userDetailsService;

    public JwtAuthFilter(JwtService jwtService, UserDetailsService userDetailsService) {
        this.jwtService = jwtService;
        this.userDetailsService = userDetailsService;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                HttpServletResponse response,
                                FilterChain filterChain)
        throws ServletException, IOException { 

        Collections.list(request.getHeaderNames())
            .forEach(header -> System.out.println(header + ": " + request.getHeader(header)));

        // Debug simplificado
        String requestPath = request.getRequestURI();
        if (requestPath.contains("/api/auth/")) {
            filterChain.doFilter(request, response);
            return;
        }
        
        try {
            // Obtener el encabezado de autorización
            final String authHeader = request.getHeader("Authorization");
            // Validar formato del token
            if (authHeader == null || !authHeader.startsWith("Bearer ")) {
                logger.warn("Missing or invalid Authorization header");
                filterChain.doFilter(request, response);
                return;
            }
            
            // Extraer el token JWT
            final String jwt = authHeader.substring(7);
            
            // Extraer id del token
            final Long userId = jwtService.extractUserId(jwt); 
            
            // Validar autenticación
            if (userId != null && SecurityContextHolder.getContext().getAuthentication() == null) {
                UserDetails userDetails = ((UserDetailsServiceImpl) userDetailsService).loadUserById(userId);
                
                UsernamePasswordAuthenticationToken authToken = new UsernamePasswordAuthenticationToken(
                    userDetails,
                    null,
                    userDetails.getAuthorities()
                );
                authToken.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
                SecurityContextHolder.getContext().setAuthentication(authToken);
            }
            
            filterChain.doFilter(request, response);
            
        } catch (JwtException | UsernameNotFoundException e) {
            // Manejo específico de errores JWT
            response.setContentType("application/json");
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            response.getWriter().write("{\"error\": \"" + e.getMessage() + "\"}");
        } catch (Exception e) {
            // Manejo de otros errores inesperados
            response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            logger.error("Error en el filtro JWT", e);
        }
    }

    private void sendError(HttpServletResponse response, String message, int status) throws IOException {
        response.setContentType("application/json");
        response.setStatus(status);
        response.getWriter().write("{\"error\":\"" + message + "\"}");
    }
}