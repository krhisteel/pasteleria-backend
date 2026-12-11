package cl.duoc.pasteleria.util;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.*;

class RunValidatorTest {

    @ParameterizedTest
    @ValueSource(strings = {"19.011.022-2", "19011022-2", "190110222", "11.111.111-1", "12.345.678-5", "6.345.678-0"})
    void aceptaRunConDigitoVerificadorCorrecto(String run) {
        assertTrue(RunValidator.esValido(run));
    }

    @Test
    void aceptaKMayusculaOMinuscula() {
        // 10.000.013-K: su dígito verificador es K.
        assertTrue(RunValidator.esValido("10000013-K"));
        assertTrue(RunValidator.esValido("10000013-k"));
    }

    @ParameterizedTest
    @ValueSource(strings = {"19.011.022-5", "12345678-9", "abc", "1234-5", "", "123456789012"})
    void rechazaRunInvalido(String run) {
        assertFalse(RunValidator.esValido(run));
    }

    @Test
    void rechazaNulo() {
        assertFalse(RunValidator.esValido(null));
    }
}
