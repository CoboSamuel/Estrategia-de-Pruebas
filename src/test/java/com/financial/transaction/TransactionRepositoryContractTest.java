package com.financial.transaction;

import static org.assertj.core.api.Assertions.assertThat;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

abstract class TransactionRepositoryContractTest {

    @Autowired
    protected TransactionRepository repository;

    @BeforeEach
    void cleanDatabase() {
        repository.deleteAll();
        repository.flush();
    }

    @Test
    void guardar_y_recuperar_transaccion_conserva_sus_campos() {
        // Arrange
        Transaction transaction = transaction(
                "TX-SAVE-001",
                "125.50",
                LocalDateTime.of(2026, 1, 10, 9, 30),
                TransactionStatus.COMPLETED);

        // Act
        Transaction saved = repository.saveAndFlush(transaction);
        Transaction recovered = repository.findById(saved.getId()).orElseThrow();

        // Assert
        assertThat(recovered.getId()).isNotNull();
        assertThat(recovered.getAmount()).isEqualByComparingTo("125.50");
        assertThat(recovered.getTransactionDate()).isEqualTo(transaction.getTransactionDate());
        assertThat(recovered.getStatus()).isEqualTo(TransactionStatus.COMPLETED);
        assertThat(recovered.getReference()).isEqualTo("TX-SAVE-001");
    }

    @Test
    void consultar_por_rango_incluye_ambos_limites_y_excluye_fuera_del_rango() {
        // Arrange
        LocalDateTime fromInclusive = LocalDateTime.of(2026, 1, 10, 0, 0);
        LocalDateTime toInclusive = LocalDateTime.of(2026, 1, 10, 23, 59, 59);
        repository.saveAll(List.of(
                transaction("TX-BEFORE", "10.00", fromInclusive.minusSeconds(1), TransactionStatus.COMPLETED),
                transaction("TX-AFTER", "40.00", toInclusive.plusSeconds(1), TransactionStatus.PENDING),
                transaction("TX-END", "30.00", toInclusive, TransactionStatus.COMPLETED),
                transaction("TX-START", "20.00", fromInclusive, TransactionStatus.COMPLETED)));
        repository.flush();

        // Act
        List<Transaction> result = repository.findByTransactionDateBetweenInclusive(fromInclusive, toInclusive);

        // Assert
        assertThat(result)
                .extracting(Transaction::getReference)
                .containsExactly("TX-START", "TX-END");
        assertThat(result)
                .extracting(Transaction::getTransactionDate)
                .containsExactly(fromInclusive, toInclusive);
    }

    @Test
    void consultar_por_rango_devuelve_los_resultados_ordenados_por_fecha() {
        // Arrange
        LocalDateTime earlier = LocalDateTime.of(2026, 1, 10, 8, 0);
        LocalDateTime later = LocalDateTime.of(2026, 1, 10, 18, 0);
        repository.saveAll(List.of(
                transaction("TX-LATER", "30.00", later, TransactionStatus.COMPLETED),
                transaction("TX-EARLIER", "20.00", earlier, TransactionStatus.COMPLETED)));
        repository.flush();

        // Act
        List<Transaction> result = repository.findByTransactionDateBetweenInclusive(earlier, later);

        // Assert
        assertThat(result)
                .extracting(Transaction::getReference)
                .containsExactly("TX-EARLIER", "TX-LATER");
    }

    @Test
    void consultar_por_rango_sin_coincidencias_devuelve_lista_vacia() {
        // Arrange
        repository.saveAndFlush(transaction(
                "TX-OTHER-DAY",
                "75.00",
                LocalDateTime.of(2026, 1, 5, 12, 0),
                TransactionStatus.COMPLETED));

        // Act
        List<Transaction> result = repository.findByTransactionDateBetweenInclusive(
                LocalDateTime.of(2026, 2, 1, 0, 0),
                LocalDateTime.of(2026, 2, 1, 23, 59, 59));

        // Assert
        assertThat(result).isEmpty();
    }

    @Test
    void cada_escenario_comienza_sin_registros() {
        // Arrange and Act
        List<Transaction> result = repository.findAll();

        // Assert
        assertThat(result).isEmpty();
    }

    private Transaction transaction(
            String reference,
            String amount,
            LocalDateTime transactionDate,
            TransactionStatus status) {
        return new Transaction(new BigDecimal(amount), transactionDate, status, reference);
    }
}
