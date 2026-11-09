package com.prepai.util;

public final class Messages {

    public static final String NAME_REQUIRED = "Enter your full name";
    public static final String EMAIL_INVALID = "Enter a valid email address";
    public static final String PASSWORD_INVALID = "Password doesn't meet the requirements";
    public static final String PASSWORDS_DONT_MATCH = "Passwords don't match";
    public static final String EMAIL_EXISTS = "An account with this email already exists";
    public static final String LOGIN_FAILED = "Incorrect email or password.";
    public static final String PASSWORD_BLANK = "Enter your password";
    public static final String GENERIC_ERROR = "Something went wrong. Please try again.";
    public static final String STARTUP_DB_ERROR = "PrepAI could not start because the database could not be initialized.\n\nFolder: %s\n\nPlease check folder permissions and try again.";

    public static final String NOT_FOUND = "We couldn't find that quiz.";
    public static final String YOUR_SCORE = "YOUR SCORE";
    public static final String CORRECT = "Correct";
    public static final String INCORRECT = "Incorrect";
    public static final String NOT_ANSWERED_COUNT = "%d not answered";
    public static final String TIME_TAKEN = "Time taken";
    public static final String OF_TIME_ALLOWED = "of %s allowed";
    public static final String SUBMITTED_AUTOMATICALLY = "Submitted automatically when time ran out.";
    public static final String REVIEW_ANSWERS = "Review answers →";
    public static final String START_ANOTHER_QUIZ = "Start another quiz";
    public static final String BACK_TO_DASHBOARD = "Back to dashboard";
    public static final String QUESTION_TOOLTIP = "Question %d · %s";
    public static final String STATUS_CORRECT = "Correct";
    public static final String STATUS_INCORRECT = "Incorrect";
    public static final String STATUS_NOT_ANSWERED = "Not answered";

    public static final String POINT_SINGULAR = "point";
    public static final String POINTS_PLURAL = "points";
    public static final String ABOVE_YOUR_AVERAGE = "above your average of";
    public static final String BELOW_YOUR_AVERAGE = "below your average of";
    public static final String IN_LINE_WITH_YOUR_AVERAGE = "In line with your average of";

    public static final String BACK_TO_RESULTS = "← Results";
    public static final String FILTER_ALL = "All (%d)";
    public static final String FILTER_INCORRECT = "Incorrect (%d)";
    public static final String FILTER_CORRECT = "Correct (%d)";
    public static final String QUESTION_POSITION = "QUESTION %d OF %d";
    public static final String TAG_CORRECT_ANSWER = "CORRECT ANSWER";
    public static final String TAG_YOUR_ANSWER = "YOUR ANSWER";
    public static final String BANNER_NOT_ANSWERED = "NOT ANSWERED";
    public static final String EXPLANATION_TITLE = "Explanation";
    public static final String PREVIOUS_QUESTION = "← Previous";
    public static final String NEXT_QUESTION = "Next →";
    public static final String NO_QUESTIONS_IN_FILTER = "No questions in this filter.";

    public static final String PAST_ATTEMPTS_TITLE = "Past attempts";

    public static final String AI_ERROR_NOT_CONFIGURED = "Groq API key is not configured. Add your key to config/groq.properties or set the GROQ_API_KEY environment variable.";
    public static final String AI_ERROR_INVALID_KEY = "Your Groq API key is invalid or unauthorized. Please verify your key in config/groq.properties.";
    public static final String AI_ERROR_MODEL_UNAVAILABLE = "The configured Groq model is unavailable. Change groq.model in config/groq.properties.";
    public static final String AI_ERROR_RATE_LIMITED = "Groq API rate limit reached. Please wait a few moments and try again.";
    public static final String AI_ERROR_SERVER_ERROR = "Groq server encountered an error. Please try again shortly.";
    public static final String AI_ERROR_NETWORK = "Could not connect to Groq. Please check your internet connection.";
    public static final String AI_ERROR_TIMEOUT = "The request to Groq timed out. Please try again.";
    public static final String AI_ERROR_OFF_TOPIC = "The requested topic does not match the chosen subject. Please try a relevant topic.";
    public static final String AI_ERROR_BAD_RESPONSE = "Received an invalid question response from Groq. Please try again.";
    public static final String SUMMARY_STRIP = "%d QUIZZES · AVERAGE %s · BEST %s";
    public static final String SUMMARY_STRIP_EMPTY = "0 QUIZZES · AVERAGE — · BEST —";
    public static final String ALL_SUBJECTS = "All subjects";
    public static final String ALL_DIFFICULTIES = "All difficulties";
    public static final String COL_DATE = "DATE";
    public static final String COL_SUBJECT = "SUBJECT";
    public static final String COL_DIFFICULTY = "DIFFICULTY";
    public static final String COL_SCORE = "SCORE";
    public static final String COL_CORRECT = "CORRECT";
    public static final String COL_TIME_TAKEN = "TIME TAKEN";
    public static final String REVIEW_ARROW = "Review →";
    public static final String PAGINATION_FORMAT = "%d–%d of %d";
    public static final String PREVIOUS_PAGE = "Previous";
    public static final String NEXT_PAGE = "Next";
    public static final String NO_QUIZZES_YET = "No quizzes yet.";
    public static final String NO_QUIZZES_MATCH = "No quizzes match these filters.";
    public static final String CLEAR_FILTERS = "Clear filters";

    public static final String LOADING_RESULTS = "Loading your results…";
    public static final String LOADING_ANSWERS = "Loading your answers…";
    public static final String LOADING_QUIZZES = "Loading your quizzes…";
    public static final String LOADING_PROGRESS = "Loading your progress…";
    public static final String DATA_LOAD_ERROR = "Something went wrong while reading your data. Please try again.";
    public static final String TRY_AGAIN = "Try again";

    public static final String ANALYTICS_TITLE = "Your progress";
    public static final String ANALYTICS_SUBTITLE = "Based on the quizzes you've completed.";
    public static final String ANALYTICS_SUBTITLE_EMPTY = "Complete a quiz to see your progress here.";
    public static final String ANALYTICS_QUIZZES_COMPLETED = "QUIZZES COMPLETED";
    public static final String ANALYTICS_QUESTIONS_ATTEMPTED = "QUESTIONS ATTEMPTED";
    public static final String ANALYTICS_AVERAGE_SCORE = "AVERAGE SCORE";
    public static final String ANALYTICS_BEST_SCORE = "BEST SCORE";
    public static final String ANALYTICS_SCORE_HISTORY = "Score history";
    public static final String ANALYTICS_SCORE_HISTORY_EMPTY = "Your score history appears here after your second quiz.";
    public static final String ANALYTICS_AVERAGE_GUIDELINE = "Your average %s";
    public static final String ANALYTICS_BEST_IN_SLICE = "Best · %s";
    public static final String ANALYTICS_RANGE_LAST_10 = "Last 10";
    public static final String ANALYTICS_RANGE_LAST_30 = "Last 30";
    public static final String ANALYTICS_RANGE_ALL = "All";
    public static final String ANALYTICS_TOOLTIP_FORMAT = "Quiz #%d · %s · %s";
    public static final String ANALYTICS_SUBJECT_PERFORMANCE = "Subject performance";
    public static final String ANALYTICS_SUBJECT_PERFORMANCE_SUB = "%d SUBJECTS · RANKED BY ACCURACY";
    public static final String ANALYTICS_NOT_ATTEMPTED = "NOT ATTEMPTED";
    public static final String ANALYTICS_ANSWERED_SUMMARY = "%d of %d answered";
    public static final String ANALYTICS_STRONGEST_CALLOUT = "Strongest: %s %s";
    public static final String ANALYTICS_NEEDS_WORK_CALLOUT = "Needs work: %s %s";
    public static final String ANALYTICS_CALLOUT_COUNT = "(%d of %d answered)";
    public static final String ANALYTICS_INSUFFICIENT_DATA_CALLOUT = "Answer at least 5 questions in two subjects to see your strongest and weakest subjects.";

    public static final String SETTINGS_TITLE = "Settings";
    public static final String SETTINGS_SUBTITLE = "Your account and how PrepAI looks.";
    public static final String SETTINGS_NAV_PROFILE = "Profile";
    public static final String SETTINGS_NAV_APPEARANCE = "Appearance";
    public static final String SETTINGS_NAV_ABOUT = "About";
    public static final String SETTINGS_NAV_SESSION = "Session";
    public static final String SETTINGS_PROFILE_NAME = "Full name";
    public static final String SETTINGS_PROFILE_EMAIL = "Email";
    public static final String SETTINGS_PROFILE_MEMBER_SINCE = "Member since";
    public static final String SETTINGS_THEME_LABEL = "Theme";
    public static final String SETTINGS_THEME_LIGHT = "Light";
    public static final String SETTINGS_THEME_DARK = "Dark";
    public static final String SETTINGS_THEME_HELPER = "Applies immediately and is saved to your account.";
    public static final String SETTINGS_SAVE_ERROR = "Theme changed, but we couldn't save it.";
    public static final String SETTINGS_ABOUT_VERSION = "Version %s";
    public static final String SETTINGS_ABOUT_TECH_STACK = "Built with Java, JavaFX and SQLite.";
    public static final String SETTINGS_ABOUT_STORAGE = "Your quizzes and results are stored only on this computer.";
    public static final String SETTINGS_ABOUT_AI_PLANNED = "AI features are planned for a future version.";
    public static final String SETTINGS_LOGOUT_BUTTON = "Log out";
    public static final String SETTINGS_LOGOUT_SUBTEXT = "You'll return to the sign-in screen.";
    public static final String SETTINGS_LOADING = "Loading your settings…";

    public static final String MOCK_TITLE = "Mock Interview";
    public static final String MOCK_BADGE = "PLANNED — NEXT PHASE";
    public static final String MOCK_PARAGRAPH = "A future feature for rehearsing a full interview, with follow-up questions based on your answers.";
    public static final String MOCK_CARD_TAG = "PLANNED";
    public static final String MOCK_CAP_1 = "AI-generated technical and aptitude questions";
    public static final String MOCK_CAP_2 = "AI evaluation of descriptive answers";
    public static final String MOCK_CAP_3 = "Personalised feedback and improvement suggestions";
    public static final String MOCK_CAP_4 = "AI-powered mock interviews";
    public static final String MOCK_CAP_5 = "Follow-up questions based on your previous answers";
    public static final String MOCK_CAP_6 = "Resume upload and analysis";
    public static final String MOCK_CAP_7 = "Interview questions based on your resume";
    public static final String MOCK_CAP_8 = "Question difficulty that adapts to you";
    public static final String MOCK_CAP_9 = "Personalised study plans";
    public static final String MOCK_CAP_10 = "Coding question evaluation";
    public static final String MOCK_START_BUTTON = "Start interview";
    public static final String MOCK_BUTTON_TOOLTIP = "Not available yet";

    private Messages() {
    }
}
