package com.digitalhouse.rentacarnow.service;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class PhoneUtilsTest {

    @Test
    void normalize_devuelveNullSiEsNuloOVacio() {
        assertThat(PhoneUtils.normalize(null)).isNull();
        assertThat(PhoneUtils.normalize("   ")).isNull();
    }

    @Test
    void normalize_limpiaSeparadores() {
        assertThat(PhoneUtils.normalize("(011) 15-5555-6666")).isEqualTo("0111555556666");
    }

    @Test
    void normalize_aceptaFormatoInternacional() {
        assertThat(PhoneUtils.normalize("+5491155556666")).isEqualTo("+5491155556666");
    }

    @Test
    void normalize_rechazaFormatosInvalidos() {
        assertThatThrownBy(() -> PhoneUtils.normalize("abc"))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> PhoneUtils.normalize("123"))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void toWaDigits_agregaPrefijoArgentinaAUnNumeroDeDiezDigitos() {
        assertThat(PhoneUtils.toWaDigits("1155556666")).isEqualTo("5491155556666");
    }

    @Test
    void toWaDigits_respetaElNumeroQueYaTienePrefijoDePais() {
        assertThat(PhoneUtils.toWaDigits("+54 9 11 5555-6666")).isEqualTo("5491155556666");
    }

    @Test
    void toWaDigits_quitaCeroInicial() {
        assertThat(PhoneUtils.toWaDigits("01155556666")).isEqualTo("5491155556666");
    }

    @Test
    void toWaLink_incluyeTextoEncodificado() {
        String link = PhoneUtils.toWaLink("1155556666", "Hola mundo");

        assertThat(link).startsWith("https://wa.me/5491155556666?text=");
        assertThat(link).contains("Hola+mundo");
    }

    @Test
    void toWaLink_sinTextoDevuelveSoloElBase() {
        assertThat(PhoneUtils.toWaLink("1155556666", " ")).isEqualTo("https://wa.me/5491155556666");
    }
}
