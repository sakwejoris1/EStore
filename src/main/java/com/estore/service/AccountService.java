package com.estore.service;

import com.estore.model.UserAccount;
import com.estore.repository.UserAccountRepository;
import java.util.Optional;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AccountService {

    private final UserAccountRepository userAccountRepository;
    private final PasswordService passwordService;

    public AccountService(UserAccountRepository userAccountRepository, PasswordService passwordService) {
        this.userAccountRepository = userAccountRepository;
        this.passwordService = passwordService;
    }

    public Optional<UserAccount> findById(Long id) {
        if (id == null) {
            return Optional.empty();
        }
        return userAccountRepository.findById(id);
    }

    public Optional<UserAccount> findByEmail(String email) {
        if (email == null || email.isBlank()) {
            return Optional.empty();
        }
        return userAccountRepository.findByEmailIgnoreCase(email.trim());
    }

    @Transactional
    public UserAccount register(String firstName, String lastName, String email, String rawPassword, String phone) {
        if (email == null || email.isBlank()) {
            throw new IllegalArgumentException("Email is required.");
        }
        if (rawPassword == null || rawPassword.length() < 6) {
            throw new IllegalArgumentException("Password must be at least 6 characters.");
        }
        String normalizedEmail = email.trim().toLowerCase();
        if (userAccountRepository.existsByEmailIgnoreCase(normalizedEmail)) {
            throw new IllegalArgumentException("An account with that email already exists.");
        }

        UserAccount user = new UserAccount();
        user.setFirstName(firstName.trim());
        user.setLastName(lastName.trim());
        user.setEmail(normalizedEmail);
        user.setPasswordHash(passwordService.hash(rawPassword));
        user.setPhone(phone == null ? null : phone.trim());
        return userAccountRepository.save(user);
    }

    public Optional<UserAccount> authenticate(String email, String rawPassword) {
        if (email == null || email.isBlank() || rawPassword == null) {
            return Optional.empty();
        }
        return userAccountRepository.findByEmailIgnoreCase(email.trim())
                .filter(user -> passwordService.matches(rawPassword, user.getPasswordHash()));
    }

    @Transactional
    public UserAccount updateProfile(
            UserAccount user,
            String firstName,
            String lastName,
            String phone,
            String address,
            String country,
            String city,
            String state,
            String zipCode) {
        user.setFirstName(firstName.trim());
        user.setLastName(lastName.trim());
        user.setPhone(trimOrNull(phone));
        user.setAddress(trimOrNull(address));
        user.setCountry(trimOrNull(country));
        user.setCity(trimOrNull(city));
        user.setState(trimOrNull(state));
        user.setZipCode(trimOrNull(zipCode));
        return userAccountRepository.save(user);
    }

    private String trimOrNull(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        return value.trim();
    }
}
