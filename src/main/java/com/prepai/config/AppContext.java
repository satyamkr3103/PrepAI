package com.prepai.config;

import com.prepai.ai.GroqClient;
import com.prepai.dao.AnalyticsDao;
import com.prepai.dao.CategoryDao;
import com.prepai.dao.QuestionDao;
import com.prepai.dao.QuizAttemptDao;
import com.prepai.dao.UserDao;
import com.prepai.dao.UserPreferenceDao;
import com.prepai.dao.sqlite.SqliteAnalyticsDao;
import com.prepai.dao.sqlite.SqliteCategoryDao;
import com.prepai.dao.sqlite.SqliteQuestionDao;
import com.prepai.dao.sqlite.SqliteQuizAttemptDao;
import com.prepai.dao.sqlite.SqliteUserDao;
import com.prepai.dao.sqlite.SqliteUserPreferenceDao;
import com.prepai.database.DatabaseManager;
import com.prepai.model.NavigationState;
import com.prepai.service.AnalyticsService;
import com.prepai.service.AttemptService;
import com.prepai.service.AuthService;
import com.prepai.service.DashboardService;
import com.prepai.service.PracticeService;
import com.prepai.service.QuizService;
import com.prepai.service.SessionManager;
import com.prepai.service.SettingsService;
import com.prepai.util.AppExecutor;
import com.prepai.util.PasswordHasher;

public class AppContext {

    private static AppContext instance;

    private final DatabaseManager databaseManager;
    private final UserDao userDao;
    private final CategoryDao categoryDao;
    private final QuestionDao questionDao;
    private final QuizAttemptDao quizAttemptDao;
    private final AnalyticsDao analyticsDao;
    private final UserPreferenceDao userPreferenceDao;
    private final PasswordHasher passwordHasher;
    private final AuthService authService;
    private final DashboardService dashboardService;
    private final QuizService quizService;
    private final PracticeService practiceService;
    private final AttemptService attemptService;
    private final AnalyticsService analyticsService;
    private final SettingsService settingsService;
    private final SessionManager sessionManager;
    private final AppExecutor appExecutor;
    private final NavigationState navigationState;
    private final GroqConfig groqConfig;
    private final GroqClient groqClient;
    private final com.prepai.service.AiQuizService aiQuizService;

    public AppContext() {
        this(DatabaseManager.getInstance());
    }

    public AppContext(DatabaseManager databaseManager) {
        this.databaseManager = databaseManager;
        this.userDao = new SqliteUserDao(databaseManager);
        this.categoryDao = new SqliteCategoryDao(databaseManager);
        this.questionDao = new SqliteQuestionDao(databaseManager);
        this.quizAttemptDao = new SqliteQuizAttemptDao(databaseManager);
        this.analyticsDao = new SqliteAnalyticsDao(databaseManager, this.quizAttemptDao);
        this.userPreferenceDao = new SqliteUserPreferenceDao(databaseManager);

        this.passwordHasher = new PasswordHasher();
        this.authService = new AuthService(this.userDao, this.passwordHasher);
        this.dashboardService = new DashboardService(this.analyticsDao, this.quizAttemptDao, this.categoryDao);
        this.quizService = new QuizService(this.questionDao, this.quizAttemptDao);
        this.practiceService = new PracticeService(this.categoryDao, this.analyticsDao);
        this.attemptService = new AttemptService(this.quizAttemptDao, this.analyticsDao, this.categoryDao);
        this.analyticsService = new AnalyticsService(this.analyticsDao, this.categoryDao);
        this.settingsService = new SettingsService(this.userDao, this.userPreferenceDao);
        this.sessionManager = new SessionManager();
        this.appExecutor = new AppExecutor();
        this.navigationState = new NavigationState();
        this.groqConfig = GroqConfig.load();
        this.groqClient = new com.prepai.ai.GroqClient(this.groqConfig);
        this.aiQuizService = new com.prepai.service.AiQuizService(this.questionDao, this.categoryDao, this.groqClient);
    }

    public static synchronized AppContext getInstance() {
        if (instance == null) {
            instance = new AppContext();
        }
        return instance;
    }

    public static synchronized void setInstance(AppContext context) {
        instance = context;
    }



    public UserDao getUserDao() {
        return userDao;
    }

    public CategoryDao getCategoryDao() {
        return categoryDao;
    }

    public QuestionDao getQuestionDao() {
        return questionDao;
    }

    public QuizAttemptDao getQuizAttemptDao() {
        return quizAttemptDao;
    }

    public AnalyticsDao getAnalyticsDao() {
        return analyticsDao;
    }





    public AuthService getAuthService() {
        return authService;
    }

    public DashboardService getDashboardService() {
        return dashboardService;
    }

    public QuizService getQuizService() {
        return quizService;
    }

    public PracticeService getPracticeService() {
        return practiceService;
    }

    public AttemptService getAttemptService() {
        return attemptService;
    }

    public AnalyticsService getAnalyticsService() {
        return analyticsService;
    }

    public SettingsService getSettingsService() {
        return settingsService;
    }

    public SessionManager getSessionManager() {
        return sessionManager;
    }

    public AppExecutor getAppExecutor() {
        return appExecutor;
    }

    public NavigationState getNavigationState() {
        return navigationState;
    }

    public GroqConfig getGroqConfig() {
        return groqConfig;
    }

    public com.prepai.ai.GroqClient getGroqClient() {
        return groqClient;
    }

    public com.prepai.service.AiQuizService getAiQuizService() {
        return aiQuizService;
    }

    private volatile com.prepai.service.QuizTimer activeQuizTimer;

    public void registerActiveQuizTimer(com.prepai.service.QuizTimer timer) {
        this.activeQuizTimer = timer;
    }

    public void unregisterActiveQuizTimer(com.prepai.service.QuizTimer timer) {
        if (this.activeQuizTimer == timer) {
            this.activeQuizTimer = null;
        }
    }



    public synchronized void shutdown() {
        if (activeQuizTimer != null) {
            activeQuizTimer.cancel();
            activeQuizTimer = null;
        }
        if (appExecutor != null) {
            appExecutor.shutdown();
        }
    }
}
