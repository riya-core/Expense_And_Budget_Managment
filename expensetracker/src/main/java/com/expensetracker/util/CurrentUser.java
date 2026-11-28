
package com.expensetracker.util;

import com.expensetracker.entity.User;
import com.expensetracker.repository.UserRepository;
import jakarta.annotation.PostConstruct;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ResponseStatusException;

@Component
public class CurrentUser {

    private static UserRepository userRepository;

    private final UserRepository repository;

    public CurrentUser(UserRepository repository) {
        this.repository = repository;
    }

    @PostConstruct
    public void init() {
        CurrentUser.userRepository = repository;
    }

    public static User get() {

        Authentication authentication =
                SecurityContextHolder.getContext().getAuthentication();

        if (authentication == null ||
                !authentication.isAuthenticated()) {
            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "User not authenticated"
            );
        }

        String email = authentication.getName();

        return userRepository.findByEmail(email)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "User not found"
                ));
    }

    public static Long id() {
        return get().getId();
    }
}
