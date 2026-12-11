package cl.duoc.pasteleria.util;

// Valida un RUN chileno con el algoritmo módulo 11 (el mismo que usa el frontend).
// Acepta "19.011.022-2", "19011022-2" o "190110222".
public final class RunValidator {

    private RunValidator() {}

    // Deja solo números y la K final: "19.011.022-k" queda "19011022K".
    public static String limpiar(String run) {
        if (run == null) return null;
        return run.replaceAll("[.\\-\\s]", "").toUpperCase();
    }

    public static boolean esValido(String run) {
        String limpio = limpiar(run);
        if (limpio == null || !limpio.matches("\\d{7,8}[0-9K]")) {
            return false;
        }
        String cuerpo = limpio.substring(0, limpio.length() - 1);
        char dv = limpio.charAt(limpio.length() - 1);
        return dv == calcularDv(cuerpo);
    }

    // Multiplica los dígitos de derecha a izquierda por 2, 3, 4, 5, 6, 7, 2, 3...
    private static char calcularDv(String cuerpo) {
        int suma = 0;
        int multiplicador = 2;
        for (int i = cuerpo.length() - 1; i >= 0; i--) {
            suma += Character.getNumericValue(cuerpo.charAt(i)) * multiplicador;
            multiplicador = multiplicador == 7 ? 2 : multiplicador + 1;
        }
        int resultado = 11 - (suma % 11);
        if (resultado == 11) return '0';
        if (resultado == 10) return 'K';
        return (char) ('0' + resultado);
    }
}
