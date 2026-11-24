package cl.kiltro.usuarios.service;

import java.util.List;
import java.util.Locale;

/**
 * Reglas de formato del RUN y del correo. Son las mismas que valida el frontend (utils/validators.js):
 * si el frontend se salta una validación, el backend igual la rechaza.
 */
public final class ValidadorUsuario {

    /** Dominios de correo aceptados por el negocio (igual que DOMINIOS_PERMITIDOS del frontend). */
    public static final List<String> DOMINIOS_PERMITIDOS = List.of("gmail.com");

    private ValidadorUsuario() {
    }

    /** Deja solo números y K en mayúscula: "12.345.678-k" pasa a "12345678K". Es como el frontend guarda el RUN. */
    public static String normalizarRun(String run) {
        return run == null ? null : run.trim().toUpperCase(Locale.ROOT).replaceAll("[^0-9K]", "");
    }

    /** Valida largo (7 a 9) y dígito verificador (módulo 11) de un RUN ya normalizado. */
    public static boolean runValido(String run) {
        if (run == null || run.length() < 7 || run.length() > 9) {
            return false;
        }
        String cuerpo = run.substring(0, run.length() - 1);
        String dv = run.substring(run.length() - 1);
        return cuerpo.matches("\\d+") && calcularDv(cuerpo).equals(dv);
    }

    static String calcularDv(String cuerpo) {
        int suma = 0;
        int multiplicador = 2;
        for (int i = cuerpo.length() - 1; i >= 0; i--) {
            suma += Character.getNumericValue(cuerpo.charAt(i)) * multiplicador;
            multiplicador = multiplicador == 7 ? 2 : multiplicador + 1;
        }
        int resto = 11 - (suma % 11);
        if (resto == 11) return "0";
        if (resto == 10) return "K";
        return String.valueOf(resto);
    }

    public static boolean dominioPermitido(String correo) {
        if (correo == null || !correo.contains("@")) {
            return false;
        }
        String dominio = correo.substring(correo.lastIndexOf('@') + 1).toLowerCase(Locale.ROOT);
        return DOMINIOS_PERMITIDOS.contains(dominio);
    }
}
