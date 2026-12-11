package cl.duoc.pasteleria.service;

import cl.duoc.pasteleria.dto.AuthResponse;
import cl.duoc.pasteleria.dto.LoginRequest;
import cl.duoc.pasteleria.entity.Rol;
import cl.duoc.pasteleria.entity.Usuario;
import cl.duoc.pasteleria.repository.UsuarioRepository;
import cl.duoc.pasteleria.security.JwtService;
import cl.duoc.pasteleria.security.RefreshTokenStore;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

// Rotación del refresh token: cada renovación entrega uno nuevo y el anterior deja de servir.
class AuthServiceTest {

    private static final String SECRETO = "cGFzdGVsZXJpYS0xMDAwLXNhYm9yZXMtY2xhdmUtc2VjcmV0YS1qd3QtMjAyNi1kdW9j";

    private final UsuarioRepository usuarioRepository = mock(UsuarioRepository.class);
    private final UsuarioService usuarioService = mock(UsuarioService.class);
    private final JwtService jwtService = new JwtService(SECRETO, 3_600_000, 604_800_000);
    private AuthService authService;

    @BeforeEach
    void preparar() {
        Usuario cliente = Usuario.builder().id(3L).correo("cliente@gmail.com").rol(Rol.CLIENTE).build();
        when(usuarioRepository.findByCorreoIgnoreCase("cliente@gmail.com")).thenReturn(Optional.of(cliente));
        authService = new AuthService(mock(AuthenticationManager.class), usuarioRepository,
                usuarioService, jwtService, new RefreshTokenStore());
    }

    private AuthResponse iniciarSesion() {
        return authService.login(new LoginRequest("cliente@gmail.com", "cliente1"));
    }

    @Test
    void cadaRenovacionEntregaUnRefreshNuevo() {
        AuthResponse login = iniciarSesion();

        AuthResponse renovada = authService.refrescar(login.refreshToken());

        assertNotEquals(login.refreshToken(), renovada.refreshToken());
        assertTrue(jwtService.esAccessTokenValido(renovada.token()));
    }

    @Test
    void unRefreshYaUsadoSeRechaza() {
        AuthResponse login = iniciarSesion();
        authService.refrescar(login.refreshToken());

        assertThrows(BadCredentialsException.class, () -> authService.refrescar(login.refreshToken()));
    }

    @Test
    void elRefreshNuevoSiSirveParaLaSiguienteRenovacion() {
        AuthResponse renovada = authService.refrescar(iniciarSesion().refreshToken());

        assertDoesNotThrow(() -> authService.refrescar(renovada.refreshToken()));
    }

    @Test
    void unTokenDeAccesoNoSirveParaRenovar() {
        AuthResponse login = iniciarSesion();

        assertThrows(BadCredentialsException.class, () -> authService.refrescar(login.token()));
        verify(usuarioService, atLeastOnce()).aRespuesta(any());
    }
}
