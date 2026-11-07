import re

files = [
    'src/main/java/com/prepai/util/Messages.java',
    'src/main/java/com/prepai/util/Validator.java',
    'src/main/java/com/prepai/service/AuthService.java',
    'src/main/java/com/prepai/controller/auth/SignInController.java',
    'src/main/java/com/prepai/controller/auth/CreateAccountController.java',
    'src/main/java/com/prepai/controller/dashboard/DashboardController.java',
    'src/main/java/com/prepai/dao/sqlite/SqliteQuizAttemptDao.java',
    'src/main/java/com/prepai/service/DashboardService.java',
    'src/main/resources/fxml/dashboard/dashboard.fxml',
    'src/test/java/com/prepai/dao/AnalyticsDaoTest.java',
    'src/test/java/com/prepai/service/AuthServiceTest.java',
    'src/test/java/com/prepai/service/DashboardServiceTest.java'
]

comment_pattern = re.compile(r'(//.*?$|/\*.*?\*/|<!--.*?-->)', re.DOTALL | re.MULTILINE)
found_any = False
for f in files:
    content = open(f, encoding='utf-8').read()
    content_no_strings = re.sub(r'"(?:\\.|[^"\\])*"', '""', content)
    matches = comment_pattern.findall(content_no_strings)
    if matches:
        print(f"COMMENT FOUND IN {f}: {matches}")
        found_any = True

if not found_any:
    print("ZERO comments found in modified files!")
