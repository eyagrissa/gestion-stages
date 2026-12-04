package tn.gestionstages.backend.config;

import java.io.IOException;
import java.util.List;

import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import tn.gestionstages.backend.entity.AppUser;
import tn.gestionstages.backend.repository.UserRepository;
import tn.gestionstages.backend.service.JwtService;

@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private final JwtService jwtService;
    private final UserRepository userRepository;

    public JwtAuthenticationFilter(
            JwtService jwtService,
            UserRepository userRepository) {
        this.jwtService = jwtService;
        this.userRepository = userRepository;
    }

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        String path = request.getServletPath();

        return path.startsWith("/api/auth/")
                || request.getMethod().equals("OPTIONS");
    }

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain)
            throws ServletException, IOException {

        String authHeader = request.getHeader("Authorization");

        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            response.setContentType("application/json");
            response.setCharacterEncoding("UTF-8");
            response.getWriter().write(
                    "{\"status\":401,\"error\":\"Unauthorized\",\"message\":\""
                            + "Jeton invalide ou expiré" + "\"}"
            );
            return;
        }

        String token = authHeader.substring(7);
        String email;

        // 1. Validate the JWT
        try {
            email = jwtService.extractEmail(token);

            if (email == null || !jwtService.isTokenValid(token, email)) {
                rejectUnauthorized(response, "Jeton invalide ou expiré");
                return;
            }

        } catch (Exception e) {
            rejectUnauthorized(response, "Jeton invalide");
            return;
        }

        // 2. Load and verify the authenticated user
        AppUser user = userRepository.findByEmail(email).orElse(null);

        if (user == null || !user.isEnabled() || !user.isEmailVerified()) {
            rejectUnauthorized(response,
                    "Jeton invalide ou compte désactivé");
            return;
        }

        // 3. Set the security context using the database role
        var authentication = new UsernamePasswordAuthenticationToken(
                user,
                null,
                List.of(new SimpleGrantedAuthority(
                        "ROLE_" + user.getRole().name()
                ))
        );

        authentication.setDetails(
                new WebAuthenticationDetailsSource()
                        .buildDetails(request)
        );

        SecurityContextHolder.getContext()
                .setAuthentication(authentication);
        response.setHeader("X-STAGIA-JWT-Authenticated", "true");

        // 4. Execute the request OUTSIDE the JWT try/catch
        filterChain.doFilter(request, response);
    }

    private void rejectUnauthorized(
            HttpServletResponse response,
            String message) throws IOException {

        SecurityContextHolder.clearContext();
        response.setHeader("X-STAGIA-JWT-Rejected", "true");

        response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");
        response.getWriter().write(
                "{\"status\":401,\"error\":\"Unauthorized\",\"message\":\""
                        + message + "\"}"
        );
    }
}
