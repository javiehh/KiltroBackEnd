package cl.kiltro.usuarios.service;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class ValidadorUsuarioTest {

    @Test
    void runValido_aceptaRunConDigitoVerificadorCorrecto() {
        assertThat(ValidadorUsuario.runValido("123456785")).isTrue();
        assertThat(ValidadorUsuario.runValido("111111111")).isTrue();
        assertThat(ValidadorUsuario.runValido("1000019K")).isTrue(); // dígito verificador K
    }

    @Test
    void runValido_rechazaDigitoVerificadorIncorrecto() {
        assertThat(ValidadorUsuario.runValido("123456786")).isFalse();
    }

    @Test
    void runValido_rechazaLargoFueraDeRangoOCaracteresRaros() {
        assertThat(ValidadorUsuario.runValido("12345")).isFalse();       // muy corto
        assertThat(ValidadorUsuario.runValido("1234567890")).isFalse();  // muy largo
        assertThat(ValidadorUsuario.runValido("12A456785")).isFalse();   // letra en el cuerpo
        assertThat(ValidadorUsuario.runValido(null)).isFalse();
    }

    @Test
    void normalizarRun_quitaPuntosYGuionYPasaLaKAMayuscula() {
        assertThat(ValidadorUsuario.normalizarRun("12.345.678-5")).isEqualTo("123456785");
        assertThat(ValidadorUsuario.normalizarRun(" 1.000.019-k ")).isEqualTo("1000019K");
    }

    @Test
    void calcularDv_coincideConElAlgoritmoModulo11() {
        assertThat(ValidadorUsuario.calcularDv("12345678")).isEqualTo("5");
        assertThat(ValidadorUsuario.calcularDv("1000019")).isEqualTo("K");
    }

    @Test
    void dominioPermitido_soloAceptaGmailSinImportarMayusculas() {
        assertThat(ValidadorUsuario.dominioPermitido("ana@gmail.com")).isTrue();
        assertThat(ValidadorUsuario.dominioPermitido("ANA@GMAIL.COM")).isTrue();
        assertThat(ValidadorUsuario.dominioPermitido("ana@hotmail.com")).isFalse();
        assertThat(ValidadorUsuario.dominioPermitido("sin-arroba")).isFalse();
    }
}
