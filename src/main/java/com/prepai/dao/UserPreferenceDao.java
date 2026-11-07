package com.prepai.dao;

import com.prepai.exception.DatabaseException;

import java.util.Optional;

public interface UserPreferenceDao {

    Optional<String> getTheme(int userId) throws DatabaseException;

    void saveTheme(int userId, String theme) throws DatabaseException;
}

