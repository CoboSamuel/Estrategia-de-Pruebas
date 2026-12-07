package com.financial.commission;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class CommissionServiceTest {

    @Mock
    private CommissionRatePolicy ratePolicy;

    private CommissionService service;

    @BeforeEach
    void setUp() {
        service = new CommissionService(ratePolicy);
    }

    @Test
    void calcular_monto_dentro_del_primer_tramo() {
        // Arrange
        BigDecimal monto = new BigDecimal("500.00");
        when(ratePolicy.rateFor(monto)).thenReturn(new BigDecimal("0.01"));

        // Act
        BigDecimal resultado = service.calcular(monto);

        // Assert
        assertThat(resultado).isEqualByComparingTo("5.00");
        verify(ratePolicy, times(1)).rateFor(monto);
    }

    @Test
    void calcular_en_el_limite_superior_del_primer_tramo() {
        // Arrange
        BigDecimal monto = new BigDecimal("1000.00");
        when(ratePolicy.rateFor(monto)).thenReturn(new BigDecimal("0.01"));

        // Act
        BigDecimal resultado = service.calcular(monto);

        // Assert
        assertThat(resultado).isEqualByComparingTo("10.00");
        verify(ratePolicy, times(1)).rateFor(monto);
    }

    @Test
    void calcular_inmediatamente_antes_del_limite_de_mil() {
        // Arrange
        BigDecimal monto = new BigDecimal("999.99");
        when(ratePolicy.rateFor(monto)).thenReturn(new BigDecimal("0.01"));

        // Act
        BigDecimal resultado = service.calcular(monto);

        // Assert
        assertThat(resultado).isEqualByComparingTo("10.00");
        verify(ratePolicy, times(1)).rateFor(monto);
    }

    @Test
    void calcular_inmediatamente_despues_del_limite_de_mil() {
        // Arrange
        BigDecimal monto = new BigDecimal("1000.01");
        when(ratePolicy.rateFor(monto)).thenReturn(new BigDecimal("0.008"));

        // Act
        BigDecimal resultado = service.calcular(monto);

        // Assert
        assertThat(resultado).isEqualByComparingTo("8.00");
        verify(ratePolicy, times(1)).rateFor(monto);
    }

    @Test
    void calcular_en_el_limite_superior_del_segundo_tramo() {
        // Arrange
        BigDecimal monto = new BigDecimal("5000.00");
        when(ratePolicy.rateFor(monto)).thenReturn(new BigDecimal("0.008"));

        // Act
        BigDecimal resultado = service.calcular(monto);

        // Assert
        assertThat(resultado).isEqualByComparingTo("40.00");
        verify(ratePolicy, times(1)).rateFor(monto);
    }

    @Test
    void calcular_inmediatamente_antes_del_limite_de_cinco_mil() {
        // Arrange
        BigDecimal monto = new BigDecimal("4999.99");
        when(ratePolicy.rateFor(monto)).thenReturn(new BigDecimal("0.008"));

        // Act
        BigDecimal resultado = service.calcular(monto);

        // Assert
        assertThat(resultado).isEqualByComparingTo("40.00");
        verify(ratePolicy, times(1)).rateFor(monto);
    }

    @Test
    void calcular_inmediatamente_despues_del_limite_de_cinco_mil() {
        // Arrange
        BigDecimal monto = new BigDecimal("5000.01");
        when(ratePolicy.rateFor(monto)).thenReturn(new BigDecimal("0.005"));

        // Act
        BigDecimal resultado = service.calcular(monto);

        // Assert
        assertThat(resultado).isEqualByComparingTo("25.00");
        verify(ratePolicy, times(1)).rateFor(monto);
    }

    @Test
    void calcular_cero() {
        // Arrange
        BigDecimal monto = new BigDecimal("0.00");
        when(ratePolicy.rateFor(monto)).thenReturn(new BigDecimal("0.01"));

        // Act
        BigDecimal resultado = service.calcular(monto);

        // Assert
        assertThat(resultado).isEqualByComparingTo("0.00");
        verify(ratePolicy, times(1)).rateFor(monto);
    }

    @Test
    void calcular_redondeo_half_up_en_primer_punto_medio() {
        // Arrange
        BigDecimal monto = new BigDecimal("0.50");
        when(ratePolicy.rateFor(monto)).thenReturn(new BigDecimal("0.01"));

        // Act
        BigDecimal resultado = service.calcular(monto);

        // Assert
        assertThat(resultado).isEqualByComparingTo("0.01");
        verify(ratePolicy, times(1)).rateFor(monto);
    }

    @Test
    void calcular_redondeo_half_up_en_segundo_punto_medio() {
        // Arrange
        BigDecimal monto = new BigDecimal("1.50");
        when(ratePolicy.rateFor(monto)).thenReturn(new BigDecimal("0.01"));

        // Act
        BigDecimal resultado = service.calcular(monto);

        // Assert
        assertThat(resultado).isEqualByComparingTo("0.02");
        verify(ratePolicy, times(1)).rateFor(monto);
    }

    @Test
    void calcular_monto_con_mas_de_dos_decimales_redondea_el_resultado() {
        // Arrange
        BigDecimal monto = new BigDecimal("100.005");
        when(ratePolicy.rateFor(monto)).thenReturn(new BigDecimal("0.01"));

        // Act
        BigDecimal resultado = service.calcular(monto);

        // Assert
        assertThat(resultado).isEqualByComparingTo("1.00");
        verify(ratePolicy, times(1)).rateFor(monto);
    }

    @Test
    void calcular_no_redondea_el_monto_antes_de_multiplicar() {
        // Arrange
        BigDecimal monto = new BigDecimal("0.499");
        when(ratePolicy.rateFor(monto)).thenReturn(new BigDecimal("0.01"));

        // Act
        BigDecimal resultado = service.calcular(monto);

        // Assert
        assertThat(resultado).isEqualByComparingTo("0.00");
        verify(ratePolicy, times(1)).rateFor(monto);
    }

    @Test
    void calcular_monto_negativo_lanza_excepcion() {
        // Arrange
        BigDecimal monto = new BigDecimal("-0.01");

        // Act and Assert
        assertThatThrownBy(() -> service.calcular(monto))
                .isInstanceOf(IllegalArgumentException.class);
        verifyNoInteractions(ratePolicy);
    }

    @Test
    void calcular_entrada_nula_lanza_excepcion() {
        // Arrange
        BigDecimal monto = null;

        // Act and Assert
        assertThatThrownBy(() -> service.calcular(monto))
                .isInstanceOf(NullPointerException.class);
        verifyNoInteractions(ratePolicy);
    }
}
