package com.prepai.service;

import com.prepai.dao.UserDao;
import com.prepai.exception.AuthenticationException;
import com.prepai.exception.DatabaseException;
import com.prepai.exception.ValidationException;
import com.prepai.model.User;
import com.prepai.util.PasswordHasher;
import com.prepai.util.TimeUtil;
import com.prepai.util.Validator;

import java.util.Objects;
import java.util.Optional;

public class AuthService {

    private final UserDao userDao;
    private final PasswordHasher passwordHasher;

    public AuthService(UserDao userDao) {
        this(userDao, new PasswordHasher());
    }

    public AuthService(UserDao userDao, PasswordHasher passwordHasher) {
        this.userDao = Objects.requireNonNull(userDao, "UserDao cannot be null");
        this.passwordHasher = Objects.requireNonNull(passwordHasher, "PasswordHasher cannot be null");
    }

    public User register(String fullName, String email, String password, String confirmPassword)
            throws ValidationException, AuthenticationException, DatabaseException {
        Validator.validateFullName(fullName);
        Validator.validateEmail(email);
        Validator.validatePassword(password);
        Validator.validatePasswordConfirmation(password, confirmPassword);

        String trimmedName = fullName.trim();
        String trimmedEmail = email.trim();

        if (userDao.emailExists(trimmedEmail)) {
            throw new ValidationException("email", "An account with this email already exists.");
        }

        String passwordHash = passwordHasher.hash(password);
        String createdAt = TimeUtil.nowUtc();

        User user = userDao.insert(trimmedName, trimmedEmail, passwordHash, createdAt);
        return user.withoutPasswordHash();
    }

    public User login(String email, String password)
            throws ValidationException, AuthenticationException, DatabaseException {
        if (email == null || email.trim().isEmpty()) {
            throw new ValidationException("email", "Email cannot be empty.");
        }
        if (password == null || password.isEmpty()) {
            throw new ValidationException("password", "Password cannot be empty.");
        }

        String trimmedEmail = email.trim();
        Optional<User> optionalUser = userDao.findByEmail(trimmedEmail);

        if (optionalUser.isEmpty()) {
            throw new AuthenticationException("Incorrect email or password.");
        }

        User user = optionalUser.get();
        boolean valid = passwordHasher.verify(password, user.getPasswordHash());
        if (!valid) {
            throw new AuthenticationException("Incorrect email or password.");
        }

        return user.withoutPasswordHash();
    }
}
