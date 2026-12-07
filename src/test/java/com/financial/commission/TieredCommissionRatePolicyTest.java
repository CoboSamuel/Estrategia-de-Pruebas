package com.financial.commission;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.math.BigDecimal;

import org.junit.jupiter.api.Test;

class TieredCommissionRatePolicyTest {

    private final TieredCommissionRatePolicy policy = new TieredCommissionRatePolicy();

    @Test
    void monto_cero_usa_el_primer_tramo() {
        // Arrange
        BigDecimal monto = new BigDecimal("0.00");

        // Act
        BigDecimal tasa = policy.rateFor(monto);

        // Assert
        assertThat(tasa).isEqualByComparingTo("0.01");
    }

    @Test
    void monto_dentro_del_primer_tramo_usa_un_por_ciento() {
        // Arrange
        BigDecimal monto = new BigDecimal("500.00");

        // Act
        BigDecimal tasa = policy.rateFor(monto);

        // Assert
        assertThat(tasa).isEqualByComparingTo("0.01");
    }

    @Test
    void monto_inmediatamente_anterior_a_mil_usa_el_primer_tramo() {
        // Arrange
        BigDecimal monto = new BigDecimal("999.99");

        // Act
        BigDecimal tasa = policy.rateFor(monto);

        // Assert
        assertThat(tasa).isEqualByComparingTo("0.01");
    }

    @Test
    void mil_exacto_usa_el_primer_tramo() {
        // Arrange
        BigDecimal monto = new BigDecimal("1000.00");

        // Act
        BigDecimal tasa = policy.rateFor(monto);

        // Assert
        assertThat(tasa).isEqualByComparingTo("0.01");
    }

    @Test
    void monto_inmediatamente_posterior_a_mil_usa_el_segundo_tramo() {
        // Arrange
        BigDecimal monto = new BigDecimal("1000.01");

        // Act
        BigDecimal tasa = policy.rateFor(monto);

        // Assert
        assertThat(tasa).isEqualByComparingTo("0.008");
    }

    @Test
    void monto_inmediatamente_anterior_a_cinco_mil_usa_el_segundo_tramo() {
        // Arrange
        BigDecimal monto = new BigDecimal("4999.99");

        // Act
        BigDecimal tasa = policy.rateFor(monto);

        // Assert
        assertThat(tasa).isEqualByComparingTo("0.008");
    }

    @Test
    void cinco_mil_exacto_usa_el_segundo_tramo() {
        // Arrange
        BigDecimal monto = new BigDecimal("5000.00");

        // Act
        BigDecimal tasa = policy.rateFor(monto);

        // Assert
        assertThat(tasa).isEqualByComparingTo("0.008");
    }

    @Test
    void monto_posterior_a_cinco_mil_usa_el_tercer_tramo() {
        // Arrange
        BigDecimal monto = new BigDecimal("5000.01");

        // Act
        BigDecimal tasa = policy.rateFor(monto);

        // Assert
        assertThat(tasa).isEqualByComparingTo("0.005");
    }

    @Test
    void monto_negativo_lanza_excepcion() {
        // Arrange
        BigDecimal monto = new BigDecimal("-0.01");

        // Act and Assert
        assertThatThrownBy(() -> policy.rateFor(monto))
                .isInstanceOf(IllegalArgumentException.class);
    }
}
