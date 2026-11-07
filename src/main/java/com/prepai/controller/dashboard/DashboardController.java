package com.prepai.controller.dashboard;

import com.prepai.config.AppConfig;
import com.prepai.config.AppContext;
import com.prepai.controller.BaseController;
import com.prepai.controller.shell.AppShellController;
import com.prepai.model.AttemptSummary;
import com.prepai.model.Category;
import com.prepai.model.Difficulty;
import com.prepai.model.QuizSetup;
import com.prepai.model.User;
import com.prepai.service.DashboardService;
import com.prepai.util.DisplayFormat;
import com.prepai.util.Icons;
import javafx.application.Platform;
import javafx.concurrent.Task;
import javafx.fxml.FXML;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.chart.CategoryAxis;
import javafx.scene.chart.LineChart;
import javafx.scene.chart.NumberAxis;
import javafx.scene.chart.XYChart;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.Tooltip;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.logging.Level;
import java.util.logging.Logger;

public class DashboardController extends BaseController {

    private static final Logger LOGGER = Logger.getLogger(DashboardController.class.getName());

    @FXML private ScrollPane dashboardScrollPane;
    @FXML private StackPane rootStackPane;
    @FXML private VBox loadingPane;
    @FXML private VBox errorPane;
    @FXML private VBox dashboardContent;

    @FXML private Label greetingLabel;
    @FXML private Label subtitleLabel;
    @FXML private Label todayDateLabel;

    @FXML private FlowPane subjectChipsPane;
    @FXML private Button diffEasyBtn;
    @FXML private Button diffMedBtn;
    @FXML private Button diffHardBtn;
    @FXML private Button count10Btn;
    @FXML private Button count20Btn;
    @FXML private Button count30Btn;

    @FXML private StackPane clockIconContainer;
    @FXML private Label timeLimitLabel;
    @FXML private Label subjectHintLabel;
    @FXML private Button beginQuizButton;

    @FXML private Label numQuestionsAttempted;
    @FXML private Label numQuestions7Days;
    @FXML private Label numQuizzesCompleted;
    @FXML private Label numAverageScore;
    @FXML private Label numBestScore;
    @FXML private Label bestScoreSubtext;

    @FXML private Label chartAverageBadge;
    @FXML private Label chartBestBadge;
    @FXML private StackPane chartContainer;
    @FXML private LineChart<String, Number> scoreLineChart;
    @FXML private CategoryAxis chartXAxis;
    @FXML private NumberAxis chartYAxis;
    @FXML private VBox chartEmptyBox;

    @FXML private VBox subjectMapListContainer;

    @FXML private VBox recentAttemptsTableContainer;
    @FXML private VBox recentAttemptsEmptyBox;
    @FXML private Label totalQuizzesFooterLabel;

    private final Set<Integer> selectedCategoryIds = new LinkedHashSet<>();
    private final Map<Integer, Button> categoryButtons = new LinkedHashMap<>();
    private Map<Integer, Map<Difficulty, Integer>> categoryQuestionCounts = new HashMap<>();
    private Difficulty selectedDifficulty = Difficulty.MEDIUM;
    private int selectedCount = 20;
    private DisplayFormat displayFormat = DisplayFormat.getDefault();
    private volatile boolean active = true;
    private AppShellController appShellController;

    @Override
    public void onInit() {
        this.active = true;
        if (navigator != null && navigator.getAppShellController() != null) {
            this.appShellController = navigator.getAppShellController();
        }

        setupStaticVisuals();
        setupSubjectChips();
        updateDifficultyButtons();
        updateCountButtons();
        updateTimeLimit();
        updateBeginButtonState();

        loadDashboardData();
    }

    public void setAppShellController(AppShellController appShellController) {
        this.appShellController = appShellController;
    }

    public void setDisplayFormat(DisplayFormat displayFormat) {
        this.displayFormat = displayFormat;
    }

    public void deactivate() {
        this.active = false;
    }

    private void setupStaticVisuals() {
        if (clockIconContainer != null) {
            clockIconContainer.getChildren().setAll(Icons.create(Icons.IconType.CLOCK, 16, "-color-text-secondary"));
        }
        if (todayDateLabel != null) {
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("d MMM yyyy", Locale.ENGLISH);
            todayDateLabel.setText(formatter.format(LocalDate.now()).toUpperCase(Locale.ENGLISH));
        }
    }

    private void setupSubjectChips() {
        if (subjectChipsPane == null) {
            return;
        }
        subjectChipsPane.getChildren().clear();
        categoryButtons.clear();

        AppContext context = appContext != null ? appContext : AppContext.getInstance();
        try {
            this.categoryQuestionCounts = context.getCategoryDao().questionCountsByCategoryAndDifficulty();
            List<Category> categories = context.getCategoryDao().findAll();
            for (Category cat : categories) {
                Button chip = new Button(cat.getName());
                chip.getStyleClass().add("topic-chip");
                chip.setOnAction(e -> toggleCategory(cat.getId(), chip));
                categoryButtons.put(cat.getId(), chip);
                subjectChipsPane.getChildren().add(chip);
            }
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Failed to load categories for subject chips", e);
        }
    }

    private void toggleCategory(int catId, Button chip) {
        if (selectedCategoryIds.contains(catId)) {
            selectedCategoryIds.remove(catId);
            chip.getStyleClass().remove("topic-chip-selected");
        } else {
            selectedCategoryIds.add(catId);
            if (!chip.getStyleClass().contains("topic-chip-selected")) {
                chip.getStyleClass().add("topic-chip-selected");
            }
        }
        updateBeginButtonState();
    }

    @FXML
    private void onSelectAllSubjects() {
        for (Map.Entry<Integer, Button> entry : categoryButtons.entrySet()) {
            selectedCategoryIds.add(entry.getKey());
            if (!entry.getValue().getStyleClass().contains("topic-chip-selected")) {
                entry.getValue().getStyleClass().add("topic-chip-selected");
            }
        }
        updateBeginButtonState();
    }

    @FXML
    private void onClearSubjects() {
        selectedCategoryIds.clear();
        for (Button btn : categoryButtons.values()) {
            btn.getStyleClass().remove("topic-chip-selected");
        }
        updateBeginButtonState();
    }

    private void updateBeginButtonState() {
        boolean hasSelection = !selectedCategoryIds.isEmpty();
        if (beginQuizButton != null) {
            beginQuizButton.setDisable(!hasSelection);
        }
        if (subjectHintLabel != null) {
            subjectHintLabel.setVisible(!hasSelection);
            subjectHintLabel.setManaged(!hasSelection);
        }
        updateTimeLimit();
    }

    @FXML
    private void onDiffEasyClick() {
        selectedDifficulty = Difficulty.EASY;
        updateDifficultyButtons();
    }

    @FXML
    private void onDiffMedClick() {
        selectedDifficulty = Difficulty.MEDIUM;
        updateDifficultyButtons();
    }

    @FXML
    private void onDiffHardClick() {
        selectedDifficulty = Difficulty.HARD;
        updateDifficultyButtons();
    }

    private void updateDifficultyButtons() {
        setSegmentedActive(diffEasyBtn, selectedDifficulty == Difficulty.EASY);
        setSegmentedActive(diffMedBtn, selectedDifficulty == Difficulty.MEDIUM);
        setSegmentedActive(diffHardBtn, selectedDifficulty == Difficulty.HARD);
        updateTimeLimit();
    }

    @FXML
    private void onCount10Click() {
        selectedCount = 10;
        updateCountButtons();
        updateTimeLimit();
    }

    @FXML
    private void onCount20Click() {
        selectedCount = 20;
        updateCountButtons();
        updateTimeLimit();
    }

    @FXML
    private void onCount30Click() {
        selectedCount = 30;
        updateCountButtons();
        updateTimeLimit();
    }

    private void updateCountButtons() {
        setSegmentedActive(count10Btn, selectedCount == 10);
        setSegmentedActive(count20Btn, selectedCount == 20);
        setSegmentedActive(count30Btn, selectedCount == 30);
    }

    private void setSegmentedActive(Button btn, boolean active) {
        if (btn == null) {
            return;
        }
        if (active) {
            if (!btn.getStyleClass().contains("segmented-btn-selected")) {
                btn.getStyleClass().add("segmented-btn-selected");
            }
        } else {
            btn.getStyleClass().remove("segmented-btn-selected");
        }
    }

    private void updateTimeLimit() {
        if (timeLimitLabel != null) {
            int available = 0;
            for (Integer catId : selectedCategoryIds) {
                Map<Difficulty, Integer> diffMap = categoryQuestionCounts.get(catId);
                if (diffMap != null) {
                    available += diffMap.getOrDefault(selectedDifficulty, 0);
                }
            }
            int effectiveQuestions = selectedCategoryIds.isEmpty() ? selectedCount : Math.min(selectedCount, available);
            timeLimitLabel.setText(DisplayFormat.timeLimit(effectiveQuestions));
        }
    }

    @FXML
    private void onBeginQuizClick() {
        if (selectedCategoryIds.isEmpty()) {
            return;
        }
        QuizSetup setup = new QuizSetup(new HashSet<>(selectedCategoryIds), selectedDifficulty, selectedCount);
        AppContext context = appContext != null ? appContext : AppContext.getInstance();
        context.getNavigationState().setPendingQuizSetup(setup);

        if (appShellController != null) {
            appShellController.showPractice();
        }
    }

    @FXML
    private void onViewAllAttemptsClick() {
        if (appShellController != null) {
            appShellController.showHistoryPlaceholder();
        }
    }

    @FXML
    private void onRetryClick() {
        loadDashboardData();
    }

    public void loadDashboardData() {
        AppContext context = appContext != null ? appContext : AppContext.getInstance();
        User currentUser = context.getSessionManager().getCurrentUser();
        int userId;
        if (currentUser != null) {
            userId = currentUser.getId();
        } else if (AppConfig.isDevMode()) {
            try {
                User demo = context.getUserDao().findByEmail("demo@example.com").orElse(null);
                userId = demo != null ? demo.getId() : 1;
            } catch (Exception e) {
                userId = 1;
            }
        } else {
            userId = 1;
        }

        if (loadingPane != null) {
            loadingPane.setVisible(true);
            loadingPane.setManaged(true);
        }
        if (errorPane != null) {
            errorPane.setVisible(false);
            errorPane.setManaged(false);
        }
        if (dashboardContent != null) {
            dashboardContent.setVisible(false);
            dashboardContent.setManaged(false);
        }

        final int effectiveUserId = userId;
        Task<DashboardService.DashboardData> task = new Task<>() {
            @Override
            protected DashboardService.DashboardData call() throws Exception {
                return context.getDashboardService().loadDashboard(effectiveUserId);
            }
        };

        task.setOnSucceeded(e -> {
            if (!active) {
                return;
            }
            DashboardService.DashboardData data = task.getValue();
            populateData(data, currentUser);

            if (loadingPane != null) {
                loadingPane.setVisible(false);
                loadingPane.setManaged(false);
            }
            if (dashboardContent != null) {
                dashboardContent.setVisible(true);
                dashboardContent.setManaged(true);
            }
        });

        task.setOnFailed(e -> {
            if (!active) {
                return;
            }
            LOGGER.log(Level.SEVERE, "Failed to load dashboard data", task.getException());
            if (loadingPane != null) {
                loadingPane.setVisible(false);
                loadingPane.setManaged(false);
            }
            if (errorPane != null) {
                errorPane.setVisible(true);
                errorPane.setManaged(true);
            }
        });

        context.getAppExecutor().execute(task);
    }

    public void loadDashboardDataSync(int userId) {
        try {
            AppContext context = appContext != null ? appContext : AppContext.getInstance();
            User user = context.getUserDao().findById(userId).orElse(null);
            DashboardService.DashboardData data = context.getDashboardService().loadDashboard(userId);
            populateData(data, user);
            if (loadingPane != null) {
                loadingPane.setVisible(false);
                loadingPane.setManaged(false);
            }
            if (dashboardContent != null) {
                dashboardContent.setVisible(true);
                dashboardContent.setManaged(true);
            }
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Failed sync load for dashboard", e);
        }
    }

    private void populateData(DashboardService.DashboardData data, User user) {
        String firstName = "";
        if (user != null && user.getFirstName() != null) {
            firstName = user.getFirstName();
        } else if (AppConfig.isDevMode()) {
            firstName = "Ananya";
        }

        if (greetingLabel != null) {
            String salutation = displayFormat.greeting();
            if (!firstName.isBlank()) {
                greetingLabel.setText(salutation + ", " + firstName.trim() + ".");
            } else {
                greetingLabel.setText(salutation + ".");
            }
        }

        if (subtitleLabel != null) {
            if (data.overallStats().attemptsCount() == 0) {
                subtitleLabel.setText("Take your first quiz to start tracking your progress.");
            } else {
                subtitleLabel.setText(String.format(
                        Locale.ENGLISH,
                        "You've answered %d questions across %d quizzes. Keep the momentum going.",
                        data.overallStats().questionsAnswered(),
                        data.overallStats().attemptsCount()
                ));
            }
        }

        if (numQuestionsAttempted != null) {
            numQuestionsAttempted.setText(String.valueOf(data.overallStats().questionsAnswered()));
        }

        if (numQuestions7Days != null) {
            if (data.questionsAnsweredLast7Days() > 0) {
                numQuestions7Days.setText("+" + data.questionsAnsweredLast7Days() + " in the last 7 days");
                numQuestions7Days.setVisible(true);
                numQuestions7Days.setManaged(true);
            } else {
                numQuestions7Days.setVisible(false);
                numQuestions7Days.setManaged(false);
            }
        }

        if (numQuizzesCompleted != null) {
            numQuizzesCompleted.setText(String.valueOf(data.overallStats().attemptsCount()));
        }

        if (numAverageScore != null) {
            if (data.overallStats().attemptsCount() == 0) {
                numAverageScore.setText("—");
            } else {
                numAverageScore.setText(DisplayFormat.percent(data.overallStats().averageScore()));
            }
        }

        if (numBestScore != null) {
            if (data.bestAttempt() == null) {
                numBestScore.setText("—");
                if (bestScoreSubtext != null) {
                    bestScoreSubtext.setText("—");
                }
            } else {
                numBestScore.setText(DisplayFormat.percent(data.bestAttempt().scorePercent()));
                if (bestScoreSubtext != null) {
                    String catStr = formatCategories(data.bestAttempt().categoryNames());
                    String diffStr = data.bestAttempt().difficulty().name();
                    String dateStr = displayFormat.relativeDate(data.bestAttempt().submittedAt());
                    bestScoreSubtext.setText(catStr + " · " + diffStr + " · " + dateStr);
                }
            }
        }

        populateScoreHistory(data);
        populateSubjectMap(data.subjectMap());
        populateRecentAttempts(data);
    }

    private void populateScoreHistory(DashboardService.DashboardData data) {
        if (data.scoreHistory().size() < 2) {
            if (scoreLineChart != null) {
                scoreLineChart.setVisible(false);
                scoreLineChart.setManaged(false);
            }
            if (chartEmptyBox != null) {
                chartEmptyBox.setVisible(true);
                chartEmptyBox.setManaged(true);
            }
            if (chartAverageBadge != null) {
                chartAverageBadge.setText("Your average —");
            }
            if (chartBestBadge != null) {
                chartBestBadge.setText("Best · —");
            }
            return;
        }

        if (scoreLineChart != null) {
            scoreLineChart.setVisible(true);
            scoreLineChart.setManaged(true);
        }
        if (chartEmptyBox != null) {
            chartEmptyBox.setVisible(false);
            chartEmptyBox.setManaged(false);
        }

        if (chartAverageBadge != null) {
            chartAverageBadge.setText("Your average " + DisplayFormat.percent(data.overallStats().averageScore()));
        }
        if (chartBestBadge != null) {
            if (data.bestAttempt() != null) {
                chartBestBadge.setText("Best · " + DisplayFormat.percent(data.bestAttempt().scorePercent()));
            } else {
                chartBestBadge.setText("");
            }
        }

        if (scoreLineChart != null) {
            scoreLineChart.getData().clear();
            XYChart.Series<String, Number> series = new XYChart.Series<>();

            double maxScore = -1.0;
            for (DashboardService.SequencedScorePoint pt : data.scoreHistory()) {
                if (pt.scorePercent() > maxScore) {
                    maxScore = pt.scorePercent();
                }
            }

            for (DashboardService.SequencedScorePoint pt : data.scoreHistory()) {
                String label = "#" + pt.sequenceNumber();
                series.getData().add(new XYChart.Data<>(label, pt.scorePercent()));
            }

            scoreLineChart.getData().add(series);

            for (int i = 0; i < series.getData().size(); i++) {
                XYChart.Data<String, Number> item = series.getData().get(i);
                DashboardService.SequencedScorePoint pt = data.scoreHistory().get(i);
                Node node = item.getNode();
                if (node != null) {
                    Tooltip tooltip = new Tooltip(displayFormat.relativeDate(pt.submittedAt()) + " • " + DisplayFormat.percent(pt.scorePercent()));
                    Tooltip.install(node, tooltip);
                    if (Double.compare(pt.scorePercent(), maxScore) == 0) {
                        node.getStyleClass().add("chart-best-symbol");
                    }
                }
            }
        }
    }

    private void populateSubjectMap(List<DashboardService.SubjectMapRow> rows) {
        if (subjectMapListContainer == null) {
            return;
        }
        subjectMapListContainer.getChildren().clear();

        for (DashboardService.SubjectMapRow item : rows) {
            VBox row = new VBox(6.0);

            HBox topRow = new HBox(8.0);
            topRow.setAlignment(Pos.CENTER_LEFT);

            Label nameLabel = new Label(item.performance().name());
            nameLabel.getStyleClass().add("body-md");
            topRow.getChildren().add(nameLabel);

            if ("STRONGEST".equals(item.tag())) {
                Label tag = new Label("STRONGEST");
                tag.getStyleClass().addAll("pill-tag", "tag-strongest");
                topRow.getChildren().add(tag);
            } else if ("NEEDS WORK".equals(item.tag())) {
                Label tag = new Label("NEEDS WORK");
                tag.getStyleClass().addAll("pill-tag", "tag-needs-work");
                topRow.getChildren().add(tag);
            }

            Region spacer = new Region();
            HBox.setHgrow(spacer, Priority.ALWAYS);
            topRow.getChildren().add(spacer);

            Label statLabel = new Label();
            statLabel.getStyleClass().add("label-mono-sm");
            if (item.performance().answered() == 0) {
                statLabel.setText("NOT ATTEMPTED");
                statLabel.getStyleClass().add("text-muted");
            } else {
                statLabel.setText(DisplayFormat.percent(item.performance().getAccuracyPercent())
                        + " (" + item.performance().correct() + "/" + item.performance().answered() + ")");
            }
            topRow.getChildren().add(statLabel);

            StackPane track = new StackPane();
            track.getStyleClass().add("subject-progress-track");
            track.setMinHeight(4.0);
            track.setPrefHeight(4.0);
            track.setMaxHeight(4.0);
            track.setAlignment(Pos.CENTER_LEFT);

            if (item.performance().answered() > 0) {
                Region bar = new Region();
                bar.setMinHeight(4.0);
                bar.setPrefHeight(4.0);
                bar.setMaxHeight(4.0);
                if ("STRONGEST".equals(item.tag())) {
                    bar.getStyleClass().add("subject-progress-lime");
                } else if ("NEEDS WORK".equals(item.tag())) {
                    bar.getStyleClass().add("subject-progress-vermilion");
                } else {
                    bar.getStyleClass().add("subject-progress-ink");
                }
                double fraction = Math.min(1.0, Math.max(0.0, item.performance().getAccuracyPercent() / 100.0));
                bar.prefWidthProperty().bind(track.widthProperty().multiply(fraction));
                track.getChildren().add(bar);
            }

            row.getChildren().addAll(topRow, track);
            subjectMapListContainer.getChildren().add(row);
        }
    }

    private void populateRecentAttempts(DashboardService.DashboardData data) {
        if (recentAttemptsTableContainer == null) {
            return;
        }
        recentAttemptsTableContainer.getChildren().clear();

        if (data.recentAttempts().isEmpty()) {
            recentAttemptsTableContainer.setVisible(false);
            recentAttemptsTableContainer.setManaged(false);
            if (recentAttemptsEmptyBox != null) {
                recentAttemptsEmptyBox.setVisible(true);
                recentAttemptsEmptyBox.setManaged(true);
            }
            if (totalQuizzesFooterLabel != null) {
                totalQuizzesFooterLabel.setText("0 quizzes in total");
            }
            return;
        }

        recentAttemptsTableContainer.setVisible(true);
        recentAttemptsTableContainer.setManaged(true);
        if (recentAttemptsEmptyBox != null) {
            recentAttemptsEmptyBox.setVisible(false);
            recentAttemptsEmptyBox.setManaged(false);
        }
        if (totalQuizzesFooterLabel != null) {
            totalQuizzesFooterLabel.setText(data.overallStats().attemptsCount() + " quizzes in total");
        }

        recentAttemptsTableContainer.getChildren().add(createRecentAttemptsHeaderRow());

        for (AttemptSummary att : data.recentAttempts()) {
            HBox row = new HBox(12.0);
            row.setAlignment(Pos.CENTER_LEFT);
            row.getStyleClass().add("hairline-row");
            row.setPadding(new Insets(8.0, 0, 8.0, 0));

            Label dateLbl = new Label(displayFormat.relativeDate(att.submittedAt()));
            dateLbl.getStyleClass().add("label-mono-sm");
            dateLbl.setMinWidth(110.0);
            dateLbl.setPrefWidth(110.0);

            Label subjLbl = new Label(formatCategories(att.categoryNames()));
            subjLbl.getStyleClass().add("body-sm");
            HBox.setHgrow(subjLbl, Priority.ALWAYS);

            Label diffLbl = new Label(att.difficulty().name());
            diffLbl.getStyleClass().addAll("pill-tag", "tag-planned");
            diffLbl.setMinWidth(65.0);

            Label scoreLbl = new Label(DisplayFormat.percent(att.scorePercent()));
            scoreLbl.getStyleClass().add("label-mono-sm");
            scoreLbl.setMinWidth(55.0);

            Label timeLbl = new Label(DisplayFormat.duration(att.timeTaken()));
            timeLbl.getStyleClass().add("label-mono-sm");
            timeLbl.setMinWidth(75.0);

            Button reviewBtn = new Button("Review →");
            reviewBtn.getStyleClass().add("btn-link");
            reviewBtn.setOnAction(e -> {
                AppContext context = appContext != null ? appContext : AppContext.getInstance();
                context.getNavigationState().setTargetAttemptId(att.id());
                if (appShellController != null) {
                    appShellController.showReviewPlaceholder(att.id());
                }
            });

            row.getChildren().addAll(dateLbl, subjLbl, diffLbl, scoreLbl, timeLbl, reviewBtn);
            recentAttemptsTableContainer.getChildren().add(row);
        }
    }

    private HBox createRecentAttemptsHeaderRow() {
        HBox header = new HBox(12.0);
        header.setAlignment(Pos.CENTER_LEFT);
        header.getStyleClass().add("hairline-row");
        header.setPadding(new Insets(4.0, 0, 4.0, 0));

        Label dateH = new Label("DATE");
        dateH.getStyleClass().add("label-mono-sm");
        dateH.setMinWidth(110.0);
        dateH.setPrefWidth(110.0);

        Label subjH = new Label("SUBJECT");
        subjH.getStyleClass().add("label-mono-sm");
        HBox.setHgrow(subjH, Priority.ALWAYS);

        Label diffH = new Label("DIFFICULTY");
        diffH.getStyleClass().add("label-mono-sm");
        diffH.setMinWidth(65.0);

        Label scoreH = new Label("SCORE");
        scoreH.getStyleClass().add("label-mono-sm");
        scoreH.setMinWidth(55.0);

        Label timeH = new Label("TIME TAKEN");
        timeH.getStyleClass().add("label-mono-sm");
        timeH.setMinWidth(75.0);

        Label actionH = new Label("ACTION");
        actionH.getStyleClass().add("label-mono-sm");
        actionH.setMinWidth(70.0);

        header.getChildren().addAll(dateH, subjH, diffH, scoreH, timeH, actionH);
        return header;
    }

    public static String formatCategories(List<String> categories) {
        if (categories == null || categories.isEmpty()) {
            return "—";
        }
        if (categories.size() <= 2) {
            return String.join(", ", categories);
        }
        return categories.get(0) + ", " + categories.get(1) + " +" + (categories.size() - 2);
    }
}