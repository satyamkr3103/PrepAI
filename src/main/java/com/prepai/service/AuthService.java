package com.prepai.service;

import com.prepai.dao.UserDao;
import com.prepai.exception.AuthenticationException;
import com.prepai.exception.DatabaseException;
import com.prepai.exception.ValidationException;
import com.prepai.model.User;
import com.prepai.util.Messages;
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
            throw new ValidationException("email", Messages.EMAIL_EXISTS);
        }

        String passwordHash = passwordHasher.hash(password);
        String createdAt = TimeUtil.nowUtc();

        User user = userDao.insert(trimmedName, trimmedEmail, passwordHash, createdAt);
        return user.withoutPasswordHash();
    }

    public User login(String email, String password)
            throws ValidationException, AuthenticationException, DatabaseException {
        if (email == null || !Validator.isValidEmail(email)) {
            throw new ValidationException("email", Messages.EMAIL_INVALID);
        }
        if (password == null || password.isEmpty()) {
            throw new ValidationException("password", Messages.PASSWORD_BLANK);
        }

        String trimmedEmail = email.trim();
        Optional<User> optionalUser = userDao.findByEmail(trimmedEmail);

        if (optionalUser.isEmpty()) {
            throw new AuthenticationException(Messages.LOGIN_FAILED);
        }

        User user = optionalUser.get();
        boolean valid = passwordHasher.verify(password, user.getPasswordHash());
        if (!valid) {
            throw new AuthenticationException(Messages.LOGIN_FAILED);
        }

        return user.withoutPasswordHash();
    }
}