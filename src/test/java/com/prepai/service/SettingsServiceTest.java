package com.prepai.service;

import com.prepai.dao.UserDao;
import com.prepai.dao.UserPreferenceDao;
import com.prepai.dao.sqlite.SqliteUserDao;
import com.prepai.dao.sqlite.SqliteUserPreferenceDao;
import com.prepai.database.DatabaseManager;
import com.prepai.exception.DatabaseException;
import com.prepai.model.SettingsData;
import com.prepai.model.Theme;
import com.prepai.model.User;
import com.prepai.util.TimeUtil;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

public class SettingsServiceTest {

    private DatabaseManager dbManager;
    private UserDao userDao;
    private UserPreferenceDao userPreferenceDao;
    private SettingsService settingsService;

    @BeforeEach
    void setup(@TempDir Path tempDir) throws DatabaseException {
        String dbPath = tempDir.resolve("settings_service_test.db").toString();
        dbManager = new DatabaseManager(dbPath);
        dbManager.initialize();

        userDao = new SqliteUserDao(dbManager);
        userPreferenceDao = new SqliteUserPreferenceDao(dbManager);
        settingsService = new SettingsService(userDao, userPreferenceDao);
    }

    @Test
    void testLoadReturnsRightValues() throws DatabaseException {
        String now = TimeUtil.nowUtc();
        User user = userDao.insert("Aarav Patel", "aarav@univ.edu", "hash123", now);
        settingsService.saveTheme(user.getId(), Theme.DARK);

        SettingsData data = settingsService.load(user.getId());
        assertEquals("Aarav Patel", data.fullName());
        assertEquals("aarav@univ.edu", data.email());
        assertEquals(now, data.createdAt());
        assertEquals(Theme.DARK, data.theme());
    }

    @Test
    void testNewUserWithNoRowGetsLight() throws DatabaseException {
        User user = userDao.insert("Diya Sharma", "diya@univ.edu", "hash456", TimeUtil.nowUtc());

        SettingsData data = settingsService.load(user.getId());
        assertEquals(Theme.LIGHT, data.theme());
        assertEquals(Theme.LIGHT, settingsService.getUserTheme(user.getId()));
    }

    @Test
    void testSaveThemeUpserts() throws DatabaseException {
        User user = userDao.insert("Rohan Gupta", "rohan@univ.edu", "hash789", TimeUtil.nowUtc());

        settingsService.saveTheme(user.getId(), Theme.LIGHT);
        assertEquals(Theme.LIGHT, settingsService.getUserTheme(user.getId()));

        settingsService.saveTheme(user.getId(), Theme.DARK);
        assertEquals(Theme.DARK, settingsService.getUserTheme(user.getId()));

        settingsService.saveTheme(user.getId(), Theme.LIGHT);
        assertEquals(Theme.LIGHT, settingsService.getUserTheme(user.getId()));
    }

    @Test
    void testTwoUsersKeepSeparateThemes() throws DatabaseException {
        User u1 = userDao.insert("User One", "one@univ.edu", "hash1", TimeUtil.nowUtc());
        User u2 = userDao.insert("User Two", "two@univ.edu", "hash2", TimeUtil.nowUtc());

        settingsService.saveTheme(u1.getId(), Theme.DARK);
        settingsService.saveTheme(u2.getId(), Theme.LIGHT);

        assertEquals(Theme.DARK, settingsService.getUserTheme(u1.getId()));
        assertEquals(Theme.LIGHT, settingsService.getUserTheme(u2.getId()));

        SettingsData data1 = settingsService.load(u1.getId());
        SettingsData data2 = settingsService.load(u2.getId());
        assertEquals(Theme.DARK, data1.theme());
        assertEquals(Theme.LIGHT, data2.theme());
    }

    @Test
    void testUserNotFoundThrowsException() {
        assertThrows(DatabaseException.class, () -> settingsService.load(99999));
    }
}

