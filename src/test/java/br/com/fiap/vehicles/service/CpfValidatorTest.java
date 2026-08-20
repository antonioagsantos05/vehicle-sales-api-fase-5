package br.com.fiap.vehicles.service;

import org.junit.jupiter.api.Test;
import static org.assertj.core.api.Assertions.*;

class CpfValidatorTest {
    @Test void acceptsAndNormalizesFormattedCpf() {
        assertThat(CpfValidator.normalizeAndValidate("123.456.789-09"))
                .isEqualTo("12345678909");
    }

    @Test void rejectsWrongCheckDigits() {
        assertThatThrownBy(() -> CpfValidator.normalizeAndValidate("12345678901"))
                .isInstanceOf(BusinessException.class)
                .hasMessage("CPF inválido.");
    }

    @Test void rejectsRepeatedDigits() {
        assertThatThrownBy(() -> CpfValidator.normalizeAndValidate("00000000000"))
                .isInstanceOf(BusinessException.class);
    }

    @Test void rejectsNullCpf() {
        assertThatThrownBy(() -> CpfValidator.normalizeAndValidate(null))
                .isInstanceOf(BusinessException.class);
    }
}
