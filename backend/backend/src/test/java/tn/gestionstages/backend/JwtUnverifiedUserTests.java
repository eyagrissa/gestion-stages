package tn.gestionstages.backend;

import java.io.PrintWriter;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import jakarta.servlet.FilterChain;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import tn.gestionstages.backend.config.JwtAuthenticationFilter;
import tn.gestionstages.backend.entity.AppUser;
import tn.gestionstages.backend.repository.UserRepository;
import tn.gestionstages.backend.service.JwtService;

class JwtUnverifiedUserTests {
    @Test
    void jwtForUnverifiedAccountIsRejected() throws Exception {
        JwtService jwt = mock(JwtService.class);
        UserRepository users = mock(UserRepository.class);
        JwtAuthenticationFilter filter = new JwtAuthenticationFilter(jwt, users);

        HttpServletRequest request = mock(HttpServletRequest.class);
        HttpServletResponse response = mock(HttpServletResponse.class);
        FilterChain chain = mock(FilterChain.class);

        AppUser user = new AppUser();
        user.setId(8L);
        user.setEmail("unverified@example.com");
        user.setEnabled(true);
        user.setEmailVerified(false);

        when(request.getHeader("Authorization")).thenReturn("Bearer valid-format-token");
        when(request.getServletPath()).thenReturn("/api/students/me");
        when(request.getMethod()).thenReturn("GET");
        when(jwt.extractEmail("valid-format-token")).thenReturn("unverified@example.com");
        when(users.findByEmail("unverified@example.com")).thenReturn(Optional.of(user));

        PrintWriter writer = mock(PrintWriter.class);
        when(response.getWriter()).thenReturn(writer);

        filter.doFilter(request, response, chain);

        verify(response).setStatus(401);
        verify(chain, never()).doFilter(request, response);
    }
}
