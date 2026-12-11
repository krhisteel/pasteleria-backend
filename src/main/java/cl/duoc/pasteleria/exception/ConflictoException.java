package cl.duoc.pasteleria.exception;

// Error 409: el dato ya existe (correo, RUN, código de producto o categoría repetidos).
public class ConflictoException extends RuntimeException {
    public ConflictoException(String mensaje) {
        super(mensaje);
    }
}