package com.prepai.dao;

import com.prepai.exception.DatabaseException;
import com.prepai.model.User;

import java.util.Optional;

public interface UserDao {

    User insert(String fullName, String email, String passwordHash, String createdAt) throws DatabaseException;

    Optional<User> findByEmail(String email) throws DatabaseException;

    Optional<User> findById(int id) throws DatabaseException;

    boolean emailExists(String email) throws DatabaseException;
}

