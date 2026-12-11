package cl.duoc.pasteleria.security;

import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

// Guarda en memoria los refresh tokens vigentes (por su jti).
// Rotación: cada renovación consume el refresh usado y entrega uno nuevo,
// así un refresh robado o reutilizado deja de servir.
// Al reiniciar el servidor se vacía y los usuarios deben iniciar sesión otra vez.
@Component
public class RefreshTokenStore {

    private record Registro(String correo, Instant vence) {}

    private final Map<String, Registro> vigentes = new ConcurrentHashMap<>();

    // Registra un refresh recién emitido.
    public void registrar(String jti, String correo, Instant vence) {
        limpiarVencidos();
        vigentes.put(jti, new Registro(correo.toLowerCase(), vence));
    }

    // Consume el refresh: true solo la primera vez que se usa y si es del mismo usuario.
    public boolean consumir(String jti, String correo) {
        if (jti == null || correo == null) return false;
        Registro registro = vigentes.remove(jti);
        return registro != null
                && registro.correo().equals(correo.toLowerCase())
                && registro.vence().isAfter(Instant.now());
    }

    private void limpiarVencidos() {
        Instant ahora = Instant.now();
        vigentes.values().removeIf(r -> !r.vence().isAfter(ahora));
    }
}
