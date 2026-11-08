import os

concepts = {
    "BaseController": ("src/main/java/com/prepai/controller/BaseController.java", "public abstract class BaseController"),
    "McqQuestion": ("src/main/java/com/prepai/model/McqQuestion.java", "public class McqQuestion"),
    "UserDao": ("src/main/java/com/prepai/dao/UserDao.java", "public interface UserDao"),
    "SqliteUserDao": ("src/main/java/com/prepai/dao/sqlite/SqliteUserDao.java", "public class SqliteUserDao implements UserDao"),
    "AppExecutor": ("src/main/java/com/prepai/util/AppExecutor.java", "public class AppExecutor"),
    "AsyncLoader": ("src/main/java/com/prepai/util/AsyncLoader.java", "public class AsyncLoader"),
    "QuizTimer": ("src/main/java/com/prepai/service/QuizTimer.java", "public class QuizTimer"),
    "SubmitGuard": ("src/main/java/com/prepai/util/SubmitGuard.java", "public final class SubmitGuard"),
    "ThemeSaveCoordinator": ("src/main/java/com/prepai/util/ThemeSaveCoordinator.java", "public final class ThemeSaveCoordinator"),
    "PasswordHasher": ("src/main/java/com/prepai/util/PasswordHasher.java", "public final class PasswordHasher"),
    "ScoreCalculator": ("src/main/java/com/prepai/service/ScoreCalculator.java", "public final class ScoreCalculator"),
    "DatabaseException": ("src/main/java/com/prepai/exception/DatabaseException.java", "public class DatabaseException"),
    "PrepAIException": ("src/main/java/com/prepai/exception/PrepAIException.java", "public class PrepAIException"),
    "SqliteQuizAttemptDao.saveAttempt": ("src/main/java/com/prepai/dao/sqlite/SqliteQuizAttemptDao.java", "public int saveAttempt("),
    "DatabaseManager.getConnection": ("src/main/java/com/prepai/database/DatabaseManager.java", "public Connection getConnection("),
}

for name, (path, query) in concepts.items():
    if os.path.exists(path):
        with open(path, "r", encoding="utf-8") as f:
            for i, line in enumerate(f):
                if query in line:
                    print(f"{name:35} -> {path}:{i+1} : {line.strip()[:60]}")
                    break
    else:
        print(f"NOT FOUND: {path}")

