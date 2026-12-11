package cl.duoc.pasteleria.exception;

import org.junit.jupiter.api.Test;
import org.springframework.dao.DataIntegrityViolationException;

import static org.junit.jupiter.api.Assertions.*;

class GlobalExceptionHandlerTest {

    private final GlobalExceptionHandler handler = new GlobalExceptionHandler();

    @Test
    void conflictoResponde409() {
        assertEquals(409, handler.conflicto(new ConflictoException("Ya existe")).getStatusCode().value());
    }

    @Test
    void datoUnicoRepetidoEnLaBaseResponde409YNo500() {
        var respuesta = handler.datoDuplicado(new DataIntegrityViolationException("Duplicate entry 'TC001'"));
        assertEquals(409, respuesta.getStatusCode().value());
    }

    @Test
    void recursoNoEncontradoResponde404() {
        assertEquals(404, handler.noEncontrado(new RecursoNoEncontradoException("No existe")).getStatusCode().value());
    }
}
