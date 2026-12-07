package com.financial.transaction;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface TransactionRepository extends JpaRepository<Transaction, Long> {

    @Query("""
            select t from Transaction t
            where t.transactionDate >= :fromInclusive
              and t.transactionDate <= :toInclusive
            order by t.transactionDate asc
            """)
    List<Transaction> findByTransactionDateBetweenInclusive(
            @Param("fromInclusive") LocalDateTime fromInclusive,
            @Param("toInclusive") LocalDateTime toInclusive);
}
