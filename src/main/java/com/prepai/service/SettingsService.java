package com.prepai.service;

import com.prepai.dao.UserDao;
import com.prepai.dao.UserPreferenceDao;
import com.prepai.exception.DatabaseException;
import com.prepai.model.SettingsData;
import com.prepai.model.Theme;
import com.prepai.model.User;

import java.util.Objects;
import java.util.Optional;

public class SettingsService {

    private final UserDao userDao;
    private final UserPreferenceDao userPreferenceDao;

    public SettingsService(UserDao userDao, UserPreferenceDao userPreferenceDao) {
        this.userDao = Objects.requireNonNull(userDao, "UserDao cannot be null");
        this.userPreferenceDao = Objects.requireNonNull(userPreferenceDao, "UserPreferenceDao cannot be null");
    }

    public SettingsData load(int userId) throws DatabaseException {
        User user = userDao.findById(userId)
                .orElseThrow(() -> new DatabaseException("User not found: " + userId));
        Optional<String> themeStr = userPreferenceDao.getTheme(userId);
        Theme theme = themeStr.map(Theme::fromString).orElse(Theme.LIGHT);
        return new SettingsData(user.getFullName(), user.getEmail(), user.getCreatedAt(), theme);
    }

    public void saveTheme(int userId, Theme theme) throws DatabaseException {
        Objects.requireNonNull(theme, "Theme cannot be null");
        userPreferenceDao.saveTheme(userId, theme.name());
    }

    public Theme getUserTheme(int userId) throws DatabaseException {
        return userPreferenceDao.getTheme(userId).map(Theme::fromString).orElse(Theme.LIGHT);
    }
}

