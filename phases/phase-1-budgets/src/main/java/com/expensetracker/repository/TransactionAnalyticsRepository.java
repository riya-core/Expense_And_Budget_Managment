package com.expensetracker.repository;

import com.expensetracker.entity.Transaction;
import com.expensetracker.entity.TransactionType;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.Repository;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * PHASE 1 version: only what BudgetService needs (spent per category).
 * Phase 3 REPLACES this file with the full version (same name, same method).
 */
public interface TransactionAnalyticsRepository extends Repository<Transaction, Long> {

    @Query("""
           select coalesce(sum(t.amount), 0) from Transaction t
           where t.user.id = :uid and t.category.id = :cid and t.type = :type
             and t.date between :start and :end
           """)
    BigDecimal sumByTypeAndCategory(@Param("uid") Long uid, @Param("cid") Long categoryId,
                                    @Param("type") TransactionType type,
                                    @Param("start") LocalDate start, @Param("end") LocalDate end);
}
