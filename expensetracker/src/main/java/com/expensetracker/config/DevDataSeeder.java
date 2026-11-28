
package com.expensetracker.config;

import com.expensetracker.entity.*;
import com.expensetracker.repository.*;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.math.BigDecimal;
import java.time.LocalDate;

@Configuration
@Profile("standalone")
public class DevDataSeeder {

    @Bean
    CommandLineRunner seedData(
            UserRepository userRepository,
            CategoryRepository categoryRepository,
            TransactionRepository transactionRepository,
            PasswordEncoder passwordEncoder) {

        return args -> {

            if (userRepository.findByEmail("demo@demo.com").isPresent()) {
                return;
            }

            User user = User.builder()
                    .name("Demo User")
                    .email("demo@demo.com")
                    .password(passwordEncoder.encode("demo123"))
                    .build();

            user = userRepository.save(user);

            Category food = categoryRepository
                    .findByNameAndTypeAndUserIsNull(
                            "Food", TransactionType.EXPENSE)
                    .orElseThrow();

            Transaction t1 = Transaction.builder()
                    .user(user)
                    .category(food)
                    .amount(new BigDecimal("1500.00"))
                    .type(TransactionType.EXPENSE)
                    .description("Groceries")
                    .date(LocalDate.of(2026, 10, 5))
                    .build();

            Transaction t2 = Transaction.builder()
                    .user(user)
                    .category(food)
                    .amount(new BigDecimal("1000.00"))
                    .type(TransactionType.EXPENSE)
                    .description("Restaurant")
                    .date(LocalDate.of(2026, 10, 12))
                    .build();

            Transaction t3 = Transaction.builder()
                    .user(user)
                    .category(food)
                    .amount(new BigDecimal("1550.00"))
                    .type(TransactionType.EXPENSE)
                    .description("Food shopping")
                    .date(LocalDate.of(2026, 10, 20))
                    .build();

            transactionRepository.save(t1);
            transactionRepository.save(t2);
            transactionRepository.save(t3);

            System.out.println("Demo user and transactions created.");
        };
    }
}
