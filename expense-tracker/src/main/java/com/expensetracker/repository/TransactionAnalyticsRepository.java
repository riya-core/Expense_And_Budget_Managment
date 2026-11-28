package com.expensetracker.repository;

import com.expensetracker.dto.*;
import com.expensetracker.entity.Transaction;
import com.expensetracker.entity.TransactionType;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.Repository;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

/**
 * Read-only aggregate queries over Person 1's Transaction entity.
 * Kept separate so we never edit Person 1's TransactionRepository (no merge conflicts).
 */
public interface TransactionAnalyticsRepository extends Repository<Transaction, Long> {

    @Query("""
           select coalesce(sum(t.amount), 0) from Transaction t
           where t.user.id = :uid and t.type = :type
             and t.date between :start and :end
           """)
    BigDecimal sumByType(@Param("uid") Long uid, @Param("type") TransactionType type,
                         @Param("start") LocalDate start, @Param("end") LocalDate end);

    @Query("""
           select coalesce(sum(t.amount), 0) from Transaction t
           where t.user.id = :uid and t.category.id = :cid and t.type = :type
             and t.date between :start and :end
           """)
    BigDecimal sumByTypeAndCategory(@Param("uid") Long uid, @Param("cid") Long categoryId,
                                    @Param("type") TransactionType type,
                                    @Param("start") LocalDate start, @Param("end") LocalDate end);

    @Query("""
           select new com.expensetracker.dto.CategorySpendDto(c.name, sum(t.amount))
           from Transaction t join t.category c
           where t.user.id = :uid and t.type = :type
             and t.date between :start and :end
           group by c.name
           order by sum(t.amount) desc
           """)
    List<CategorySpendDto> spendByCategory(@Param("uid") Long uid, @Param("type") TransactionType type,
                                           @Param("start") LocalDate start, @Param("end") LocalDate end);

    @Query("""
           select new com.expensetracker.dto.TrendRow(year(t.date), month(t.date), t.type, sum(t.amount))
           from Transaction t
           where t.user.id = :uid and t.date between :start and :end
           group by year(t.date), month(t.date), t.type
           order by year(t.date), month(t.date)
           """)
    List<TrendRow> trendRows(@Param("uid") Long uid,
                             @Param("start") LocalDate start, @Param("end") LocalDate end);

    @Query("""
           select t from Transaction t left join fetch t.category
           where t.user.id = :uid and t.date between :start and :end
           order by t.date asc, t.id asc
           """)
    List<Transaction> findForReport(@Param("uid") Long uid,
                                    @Param("start") LocalDate start, @Param("end") LocalDate end);
}
