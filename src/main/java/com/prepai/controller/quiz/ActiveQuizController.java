package com.prepai.controller.quiz;

import com.prepai.component.ModalOverlay;
import com.prepai.component.QuestionTextView;
import com.prepai.config.AppConfig;
import com.prepai.config.AppContext;
import com.prepai.controller.BaseController;
import com.prepai.controller.shell.AppShellController;
import com.prepai.exception.DatabaseException;
import com.prepai.model.AnswerOption;
import com.prepai.model.Category;
import com.prepai.model.McqQuestion;
import com.prepai.model.QuizSession;
import com.prepai.model.User;
import com.prepai.service.QuizService.AttemptSubmission;
import com.prepai.service.QuizTimer;
import com.prepai.util.DisplayFormat;
import com.prepai.util.Icons;
import com.prepai.util.TimeUtil;
import javafx.application.Platform;
import javafx.concurrent.Task;
import javafx.event.EventHandler;
import javafx.fxml.FXML;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressBar;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.shape.SVGPath;
import javafx.stage.WindowEvent;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.atomic.AtomicReference;
import java.util.logging.Level;
import java.util.logging.Logger;

public class ActiveQuizController extends BaseController {

    private static final Logger LOGGER = Logger.getLogger(ActiveQuizController.class.getName());

    @FXML private StackPane quizRootStackPane;
    @FXML private Button exitQuizButton;
    @FXML private Label subjectSummaryLabel;
    @FXML private HBox timerBox;
    @FXML private Label timerLabel;

    @FXML private Label progressTextLabel;
    @FXML private ProgressBar quizProgressBar;

    @FXML private Label questionNumberLabel;
    @FXML private QuestionTextView questionTextView;
    @FXML private VBox optionsContainer;

    @FXML private Button prevButton;
    @FXML private Button clearButton;
    @FXML private Button nextButton;

    @FXML private GridPane navigatorGrid;
    @FXML private Label legendAnsweredCountLabel;
    @FXML private Label legendUnansweredCountLabel;
    @FXML private Button submitQuizButton;

    @FXML private ModalOverlay modalOverlay;

    private QuizSession session;
    private QuizTimer timer;
    private long startNanos;
    private final SubmitGuard submitGuard = new SubmitGuard();
    private AttemptSubmission cachedSubmission;
    private int savedAttemptId = -1;

    private final List<Button> navigatorButtons = new ArrayList<>();
    private EventHandler<KeyEvent> keyFilter;
    private EventHandler<WindowEvent> closeFilter;

    @Override
    public void onInit() {
    }

    public void initQuizSession(QuizSession session) {
        this.session = Objects.requireNonNull(session, "QuizSession cannot be null");
        this.startNanos = System.nanoTime();
        this.cachedSubmission = null;
        this.savedAttemptId = -1;

        setupSubjectSummary();
        setupNavigatorGrid();
        renderCurrentQuestion();
        setupKeyboardShortcuts();
        setupWindowCloseHandler();
        startQuizTimer(session.getTimeLimitSeconds());
    }

    private void setupSubjectSummary() {
        if (subjectSummaryLabel == null || session == null) {
            return;
        }

        AppContext context = appContext != null ? appContext : AppContext.getInstance();
        List<String> catNames = new ArrayList<>();
        try {
            List<Category> all = context.getCategoryDao().findAll();
            for (Category c : all) {
                if (session.getSetup().categoryIds().contains(c.getId())) {
                    catNames.add(c.getName());
                }
            }
        } catch (DatabaseException e) {
            catNames.add("Quiz");
        }

        String diff = session.getSetup().difficulty().name();
        String summary;
        if (catNames.size() <= 2) {
            summary = String.join(" · ", catNames) + " · " + diff;
        } else {
            summary = catNames.get(0) + " · " + catNames.get(1) + " · +" + (catNames.size() - 2) + " · " + diff;
        }
        subjectSummaryLabel.setText(summary);
    }

    private void setupNavigatorGrid() {
        if (navigatorGrid == null || session == null) {
            return;
        }
        navigatorGrid.getChildren().clear();
        navigatorButtons.clear();

        int total = session.getTotalQuestions();
        for (int i = 0; i < total; i++) {
            final int index = i;
            int row = i / 5;
            int col = i % 5;

            Button btn = new Button(String.format("%02d", i + 1));
            btn.getStyleClass().add("navigator-btn");
            btn.setOnAction(e -> goToQuestion(index));

            navigatorGrid.add(btn, col, row);
            navigatorButtons.add(btn);
        }
    }

    private void cancelQuizTimer() {
        if (timer != null) {
            timer.cancel();
            if (appContext != null) {
                appContext.unregisterActiveQuizTimer(timer);
            }
        }
    }

    private void startQuizTimer(int seconds) {
        cancelQuizTimer();
        timer = new QuizTimer(seconds, this::onTimerTick, this::onTimerExpired);
        if (appContext != null) {
            appContext.registerActiveQuizTimer(timer);
        }
        timer.start();
        updateTimerDisplay(seconds);
    }

    private void onTimerTick(int remainingSeconds) {
        updateTimerDisplay(remainingSeconds);
    }

    private void updateTimerDisplay(int remainingSeconds) {
        if (timerLabel != null) {
            timerLabel.setText(DisplayFormat.formatMmSs(remainingSeconds));
        }
        if (timerBox != null) {
            if (remainingSeconds <= AppConfig.TIMER_WARNING_SECONDS) {
                if (!timerBox.getStyleClass().contains("timer-box-warning")) {
                    timerBox.getStyleClass().add("timer-box-warning");
                }
            } else {
                timerBox.getStyleClass().remove("timer-box-warning");
            }
        }
    }

    private void onTimerExpired() {
        showTimesUpDialog();
    }

    private void renderCurrentQuestion() {
        if (session == null) {
            return;
        }

        int curIdx = session.getCurrentIndex();
        int total = session.getTotalQuestions();
        McqQuestion q = session.getCurrentQuestion();

        if (questionNumberLabel != null) {
            questionNumberLabel.setText(String.format("QUESTION %02d / %02d", curIdx + 1, total));
        }

        if (questionTextView != null) {
            questionTextView.setText(q.getText());
        }

        renderOptionCards(q, curIdx + 1);

        if (prevButton != null) {
            prevButton.setDisable(session.isFirst());
        }
        if (nextButton != null) {
            nextButton.setDisable(session.isLast());
        }

        updateProgressUi();
        updateNavigatorUi();
    }

    private void renderOptionCards(McqQuestion q, int position) {
        if (optionsContainer == null) {
            return;
        }
        optionsContainer.getChildren().clear();

        AnswerOption selected = session.getSelectedAnswer(position);

        Map<AnswerOption, String> options = new LinkedHashMap<>();
        options.put(AnswerOption.A, q.getOptionA());
        options.put(AnswerOption.B, q.getOptionB());
        options.put(AnswerOption.C, q.getOptionC());
        options.put(AnswerOption.D, q.getOptionD());

        for (Map.Entry<AnswerOption, String> entry : options.entrySet()) {
            AnswerOption opt = entry.getKey();
            String text = entry.getValue();
            boolean isSelected = (selected == opt);

            HBox card = new HBox();
            card.setAlignment(Pos.CENTER_LEFT);
            card.setSpacing(14.0);
            card.setPadding(new Insets(14.0, 18.0, 14.0, 18.0));
            card.getStyleClass().add("answer-option-row");
            if (isSelected) {
                card.getStyleClass().add("answer-option-selected");
            }

            StackPane badge = new StackPane();
            badge.getStyleClass().add("answer-letter-badge");
            if (isSelected) {
                badge.getStyleClass().add("answer-letter-badge-selected");
            }
            badge.setMinSize(28.0, 28.0);
            badge.setMaxSize(28.0, 28.0);
            Label letterLabel = new Label(opt.name());
            letterLabel.getStyleClass().add("label-mono-sm");
            badge.getChildren().add(letterLabel);

            Label textLabel = new Label(text);
            textLabel.getStyleClass().add("answer-option-text");
            textLabel.setWrapText(true);
            HBox.setHgrow(textLabel, Priority.ALWAYS);

            card.getChildren().addAll(badge, textLabel);

            if (isSelected) {
                Label selTag = new Label("SELECTED");
                selTag.getStyleClass().addAll("label-mono-sm", "text-vermilion");
                card.getChildren().add(selTag);
            }

            card.setFocusTraversable(true);
            card.setOnKeyPressed(e -> {
                if (e.getCode() == KeyCode.ENTER || e.getCode() == KeyCode.SPACE) {
                    selectOption(opt);
                    e.consume();
                }
            });
            card.setOnMouseClicked(e -> selectOption(opt));
            optionsContainer.getChildren().add(card);
        }
    }

    private void selectOption(AnswerOption option) {
        if (session == null) {
            return;
        }
        int pos = session.getCurrentIndex() + 1;
        session.select(pos, option);
        renderCurrentQuestion();
    }

    @FXML
    private void onPreviousClick() {
        if (session != null && !session.isFirst()) {
            session.previous();
            renderCurrentQuestion();
        }
    }

    @FXML
    private void onNextClick() {
        if (session != null && !session.isLast()) {
            session.next();
            renderCurrentQuestion();
        }
    }

    @FXML
    private void onClearClick() {
        if (session != null) {
            session.clear(session.getCurrentIndex() + 1);
            renderCurrentQuestion();
        }
    }

    private void goToQuestion(int index) {
        if (session != null) {
            session.goTo(index);
            renderCurrentQuestion();
        }
    }

    private void updateProgressUi() {
        if (session == null) {
            return;
        }
        int answered = session.answeredCount();
        int total = session.getTotalQuestions();

        if (progressTextLabel != null) {
            progressTextLabel.setText(answered + " of " + total + " answered");
        }
        if (quizProgressBar != null) {
            quizProgressBar.setProgress((double) answered / (double) total);
        }
        if (legendAnsweredCountLabel != null) {
            legendAnsweredCountLabel.setText(String.valueOf(answered));
        }
        if (legendUnansweredCountLabel != null) {
            legendUnansweredCountLabel.setText(String.valueOf(total - answered));
        }
    }

    private void updateNavigatorUi() {
        if (session == null) {
            return;
        }
        int current = session.getCurrentIndex();

        for (int i = 0; i < navigatorButtons.size(); i++) {
            Button btn = navigatorButtons.get(i);
            btn.getStyleClass().removeAll("navigator-btn-current", "navigator-btn-answered", "navigator-btn-unanswered");

            if (session.isAnswered(i + 1)) {
                btn.getStyleClass().add("navigator-btn-answered");
            } else {
                btn.getStyleClass().add("navigator-btn-unanswered");
            }

            if (i == current) {
                btn.getStyleClass().add("navigator-btn-current");
            }
        }
    }

    private void setupKeyboardShortcuts() {
        removeKeyboardShortcuts();
        keyFilter = event -> {
            if (modalOverlay != null && modalOverlay.isOpen()) {
                return;
            }
            KeyCode code = event.getCode();
            if (code == KeyCode.A) {
                selectOption(AnswerOption.A);
                event.consume();
            } else if (code == KeyCode.B) {
                selectOption(AnswerOption.B);
                event.consume();
            } else if (code == KeyCode.C) {
                selectOption(AnswerOption.C);
                event.consume();
            } else if (code == KeyCode.D) {
                selectOption(AnswerOption.D);
                event.consume();
            } else if (code == KeyCode.N || code == KeyCode.RIGHT) {
                onNextClick();
                event.consume();
            } else if (code == KeyCode.P || code == KeyCode.LEFT) {
                onPreviousClick();
                event.consume();
            }
        };

        if (quizRootStackPane != null && quizRootStackPane.getScene() != null) {
            quizRootStackPane.getScene().addEventFilter(KeyEvent.KEY_PRESSED, keyFilter);
        } else {
            Platform.runLater(() -> {
                if (quizRootStackPane != null && quizRootStackPane.getScene() != null) {
                    quizRootStackPane.getScene().addEventFilter(KeyEvent.KEY_PRESSED, keyFilter);
                }
            });
        }
    }

    private void removeKeyboardShortcuts() {
        if (keyFilter != null && quizRootStackPane != null && quizRootStackPane.getScene() != null) {
            quizRootStackPane.getScene().removeEventFilter(KeyEvent.KEY_PRESSED, keyFilter);
            keyFilter = null;
        }
    }

    private void setupWindowCloseHandler() {
        Platform.runLater(() -> {
            if (quizRootStackPane != null && quizRootStackPane.getScene() != null
                    && quizRootStackPane.getScene().getWindow() != null) {
                closeFilter = event -> {
                    if (submitGuard.getState() != SubmitGuard.State.SAVED) {
                        event.consume();
                        showExitConfirmationDialog(true);
                    }
                };
                quizRootStackPane.getScene().getWindow().addEventFilter(WindowEvent.WINDOW_CLOSE_REQUEST, closeFilter);
            }
        });
    }

    private void removeWindowCloseHandler() {
        if (closeFilter != null && quizRootStackPane != null && quizRootStackPane.getScene() != null
                && quizRootStackPane.getScene().getWindow() != null) {
            quizRootStackPane.getScene().getWindow().removeEventFilter(WindowEvent.WINDOW_CLOSE_REQUEST, closeFilter);
            closeFilter = null;
        }
    }

    @FXML
    private void onExitQuizClick() {
        showExitConfirmationDialog(false);
    }

    private void showExitConfirmationDialog(boolean isWindowClose) {
        VBox card = new VBox();
        card.getStyleClass().add("modal-card");
        card.setSpacing(20.0);
        card.setMaxWidth(460.0);

        Label title = new Label("Exit quiz?");
        title.getStyleClass().add("headline-md");

        Label desc = new Label("Your answers won't be saved.");
        desc.getStyleClass().addAll("body-md", "text-muted");

        HBox btnRow = new HBox();
        btnRow.setAlignment(Pos.CENTER_RIGHT);
        btnRow.setSpacing(12.0);

        Button keepGoingBtn = new Button("Keep going");
        keepGoingBtn.getStyleClass().add("btn-secondary");
        keepGoingBtn.setOnAction(e -> modalOverlay.hideModal());

        Button exitBtn = new Button("Exit quiz");
        exitBtn.getStyleClass().add("btn-primary");
        exitBtn.setOnAction(e -> {
            modalOverlay.hideModal();
            cleanupAndLeave(isWindowClose);
        });

        btnRow.getChildren().addAll(keepGoingBtn, exitBtn);
        card.getChildren().addAll(title, desc, btnRow);

        modalOverlay.showModal(card, () -> modalOverlay.hideModal());
    }

    private void cleanupAndLeave(boolean isWindowClose) {
        cancelQuizTimer();
        removeKeyboardShortcuts();
        removeWindowCloseHandler();

        if (isWindowClose) {
            Platform.exit();
        } else {
            if (navigator != null) {
                navigator.showAppShell();
                AppShellController shell = navigator.getAppShellController();
                if (shell != null) {
                    shell.showPractice();
                }
            }
        }
    }

    @FXML
    private void onSubmitQuizClick() {
        showSubmitDialog();
    }

    private void showSubmitDialog() {
        VBox card = new VBox();
        card.getStyleClass().add("modal-card");
        card.setSpacing(20.0);
        card.setMaxWidth(480.0);

        Label title = new Label("Submit quiz?");
        title.getStyleClass().add("headline-md");

        int answered = session.answeredCount();
        int total = session.getTotalQuestions();
        List<Integer> unans = session.unansweredPositions();

        VBox infoBox = new VBox();
        infoBox.setSpacing(6.0);

        if (unans.isEmpty()) {
            Label msg = new Label("You've answered all " + total + " questions.");
            msg.getStyleClass().addAll("body-md");
            infoBox.getChildren().add(msg);
        } else {
            Label msg = new Label("You've answered " + answered + " of " + total + " questions.");
            msg.getStyleClass().addAll("body-md");

            String unansText = formatUnansweredPositions(unans);
            Label unansLabel = new Label("Unanswered: " + unansText);
            unansLabel.getStyleClass().addAll("body-sm", "text-vermilion");

            infoBox.getChildren().addAll(msg, unansLabel);
        }

        Label notice = new Label("Once submitted, your responses will be scored and saved.");
        notice.getStyleClass().addAll("body-sm", "text-muted");
        notice.setWrapText(true);

        VBox statusBox = new VBox();
        statusBox.setSpacing(6.0);
        Label statusLabel = new Label();
        statusLabel.getStyleClass().addAll("body-sm", "text-vermilion");
        statusLabel.setVisible(false);
        statusLabel.setManaged(false);
        statusBox.getChildren().add(statusLabel);

        HBox btnRow = new HBox();
        btnRow.setAlignment(Pos.CENTER_RIGHT);
        btnRow.setSpacing(12.0);

        Button reviewBtn = new Button("Keep reviewing");
        reviewBtn.getStyleClass().add("btn-secondary");
        reviewBtn.setOnAction(e -> modalOverlay.hideModal());

        Button submitBtn = new Button("Submit now");
        submitBtn.getStyleClass().add("btn-primary");
        submitBtn.setOnAction(e -> {
            reviewBtn.setDisable(true);
            submitBtn.setDisable(true);
            submitBtn.setText("Submitting…");
            statusLabel.setVisible(false);
            statusLabel.setManaged(false);

            executeSaveWorkflow(false, new SaveCallback() {
                @Override
                public void onSuccess(int attemptId) {
                    modalOverlay.hideModal();
                    navigateToResultsPlaceholder(attemptId);
                }

                @Override
                public void onFailure(String errorMsg) {
                    reviewBtn.setDisable(false);
                    submitBtn.setDisable(false);
                    submitBtn.setText("Try again");
                    statusLabel.setText("We couldn't save your quiz.");
                    statusLabel.setVisible(true);
                    statusLabel.setManaged(true);
                }
            });
        });

        btnRow.getChildren().addAll(reviewBtn, submitBtn);
        card.getChildren().addAll(title, infoBox, notice, statusBox, btnRow);

        modalOverlay.showModal(card, () -> {
            if (submitGuard.getState() != SubmitGuard.State.SAVING) {
                modalOverlay.hideModal();
            }
        });
    }

    private String formatUnansweredPositions(List<Integer> unans) {
        if (unans.isEmpty()) {
            return "";
        }
        if (unans.size() <= 8) {
            List<String> list = new ArrayList<>();
            for (int p : unans) {
                list.add("Q" + p);
            }
            return String.join(", ", list);
        } else {
            List<String> list = new ArrayList<>();
            for (int i = 0; i < 8; i++) {
                list.add("Q" + unans.get(i));
            }
            return String.join(", ", list) + " +" + (unans.size() - 8) + " more";
        }
    }

    private void showTimesUpDialog() {
        modalOverlay.hideModal();

        VBox card = new VBox();
        card.getStyleClass().add("modal-card");
        card.setSpacing(20.0);
        card.setMaxWidth(480.0);

        Label title = new Label("Time's up");
        title.getStyleClass().add("headline-md");

        Label desc = new Label("Time has expired. Your answers have been submitted automatically.");
        desc.getStyleClass().addAll("body-md", "text-muted");
        desc.setWrapText(true);

        VBox progressBox = new VBox();
        progressBox.setSpacing(8.0);
        progressBox.setAlignment(Pos.CENTER_LEFT);

        ProgressBar line = new ProgressBar();
        line.getStyleClass().add("quiz-progress-bar");
        line.setMaxWidth(Double.MAX_VALUE);
        line.setProgress(ProgressBar.INDETERMINATE_PROGRESS);

        Label calcLabel = new Label("CALCULATING YOUR SCORE…");
        calcLabel.getStyleClass().addAll("label-mono-sm", "text-muted");

        progressBox.getChildren().addAll(line, calcLabel);

        Label errorLabel = new Label("We couldn't save your quiz.");
        errorLabel.getStyleClass().addAll("body-sm", "text-vermilion");
        errorLabel.setVisible(false);
        errorLabel.setManaged(false);

        HBox btnRow = new HBox();
        btnRow.setAlignment(Pos.CENTER_RIGHT);

        Button viewResultsBtn = new Button("View results →");
        viewResultsBtn.getStyleClass().add("btn-primary");
        viewResultsBtn.setDisable(true);
        viewResultsBtn.setOnAction(e -> {
            if (savedAttemptId > 0) {
                modalOverlay.hideModal();
                navigateToResultsPlaceholder(savedAttemptId);
            }
        });

        Button tryAgainBtn = new Button("Try again");
        tryAgainBtn.getStyleClass().add("btn-primary");
        tryAgainBtn.setVisible(false);
        tryAgainBtn.setManaged(false);
        tryAgainBtn.setOnAction(e -> {
            errorLabel.setVisible(false);
            errorLabel.setManaged(false);
            tryAgainBtn.setVisible(false);
            tryAgainBtn.setManaged(false);
            progressBox.setVisible(true);
            progressBox.setManaged(true);

            executeSaveWorkflow(true, new SaveCallback() {
                @Override
                public void onSuccess(int attemptId) {
                    savedAttemptId = attemptId;
                    progressBox.setVisible(false);
                    progressBox.setManaged(false);
                    viewResultsBtn.setVisible(true);
                    viewResultsBtn.setManaged(true);
                    viewResultsBtn.setDisable(false);
                }

                @Override
                public void onFailure(String errorMsg) {
                    progressBox.setVisible(false);
                    progressBox.setManaged(false);
                    errorLabel.setVisible(true);
                    errorLabel.setManaged(true);
                    tryAgainBtn.setVisible(true);
                    tryAgainBtn.setManaged(true);
                }
            });
        });

        btnRow.getChildren().addAll(tryAgainBtn, viewResultsBtn);
        card.getChildren().addAll(title, desc, progressBox, errorLabel, btnRow);

        modalOverlay.showModal(card, () -> {});

        executeSaveWorkflow(true, new SaveCallback() {
            @Override
            public void onSuccess(int attemptId) {
                savedAttemptId = attemptId;
                progressBox.setVisible(false);
                progressBox.setManaged(false);
                viewResultsBtn.setDisable(false);
            }

            @Override
            public void onFailure(String errorMsg) {
                progressBox.setVisible(false);
                progressBox.setManaged(false);
                errorLabel.setVisible(true);
                errorLabel.setManaged(true);
                viewResultsBtn.setVisible(false);
                viewResultsBtn.setManaged(false);
                tryAgainBtn.setVisible(true);
                tryAgainBtn.setManaged(true);
            }
        });
    }

    private interface SaveCallback {
        void onSuccess(int attemptId);
        void onFailure(String errorMsg);
    }

    private void executeSaveWorkflow(boolean autoSubmitted, SaveCallback callback) {
        if (!submitGuard.tryAcquire()) {
            if (submitGuard.getState() == SubmitGuard.State.SAVED) {
                callback.onSuccess(savedAttemptId);
            }
            return;
        }

        cancelQuizTimer();
        removeKeyboardShortcuts();

        AppContext context = appContext != null ? appContext : AppContext.getInstance();
        User user = context.getSessionManager().getCurrentUser();
        int userId = (user != null) ? user.getId() : 1;

        if (cachedSubmission == null) {
            Map<Integer, AnswerOption> snapshot = session.getAnswersSnapshot();
            int elapsedSeconds = (int) Math.ceil((System.nanoTime() - startNanos) / 1_000_000_000.0);
            String submittedAt = TimeUtil.nowUtc();
            cachedSubmission = context.getQuizService().buildAttempt(
                    session, snapshot, userId, autoSubmitted, elapsedSeconds, submittedAt
            );
        }

        Task<Integer> saveTask = new Task<>() {
            @Override
            protected Integer call() throws Exception {
                return context.getQuizService().submit(cachedSubmission);
            }
        };

        saveTask.setOnSucceeded(e -> {
            savedAttemptId = saveTask.getValue();
            submitGuard.markSaved();
            context.getNavigationState().setLastAttemptId(savedAttemptId);
            callback.onSuccess(savedAttemptId);
        });

        saveTask.setOnFailed(e -> {
            submitGuard.markFailed();
            Throwable ex = saveTask.getException();
            LOGGER.log(Level.SEVERE, "Failed to save quiz attempt", ex);
            callback.onFailure("Database error");
        });

        context.getAppExecutor().execute(saveTask);
    }

    private void navigateToResultsPlaceholder(int attemptId) {
        removeWindowCloseHandler();
        if (navigator != null) {
            navigator.showAppShell();
            AppShellController shell = navigator.getAppShellController();
            if (shell != null) {
                shell.showResults(attemptId);
            }
        }
    }

    public void setSnapshotState(int remainingSeconds) {
        cancelQuizTimer();
        updateTimerDisplay(remainingSeconds);
    }

    public void showSubmitDialogForSnapshot() {
        cancelQuizTimer();
        showSubmitDialog();
    }

    public void showExitConfirmationForSnapshot() {
        cancelQuizTimer();
        showExitConfirmationDialog(false);
    }

    public void showTimesUpCalculatingForSnapshot() {
        cancelQuizTimer();
        VBox card = createTimesUpSnapshotCard(true);
        modalOverlay.showModal(card, () -> {});
    }

    public void showTimesUpFinishedForSnapshot() {
        cancelQuizTimer();
        VBox card = createTimesUpSnapshotCard(false);
        modalOverlay.showModal(card, () -> {});
    }

    private VBox createTimesUpSnapshotCard(boolean calculating) {
        VBox card = new VBox();
        card.getStyleClass().add("modal-card");
        card.setSpacing(20.0);
        card.setMaxWidth(480.0);

        Label title = new Label("Time's up");
        title.getStyleClass().add("headline-md");

        Label desc = new Label("Time has expired. Your answers have been submitted automatically.");
        desc.getStyleClass().addAll("body-md", "text-muted");
        desc.setWrapText(true);

        VBox progressBox = new VBox();
        progressBox.setSpacing(8.0);
        progressBox.setAlignment(Pos.CENTER_LEFT);

        ProgressBar line = new ProgressBar();
        line.getStyleClass().add("quiz-progress-bar");
        line.setMaxWidth(Double.MAX_VALUE);
        line.setProgress(ProgressBar.INDETERMINATE_PROGRESS);

        Label calcLabel = new Label("CALCULATING YOUR SCORE…");
        calcLabel.getStyleClass().addAll("label-mono-sm", "text-muted");
        progressBox.getChildren().addAll(line, calcLabel);

        progressBox.setVisible(calculating);
        progressBox.setManaged(calculating);

        HBox btnRow = new HBox();
        btnRow.setAlignment(Pos.CENTER_RIGHT);

        Button viewResultsBtn = new Button("View results →");
        viewResultsBtn.getStyleClass().add("btn-primary");
        viewResultsBtn.setDisable(calculating);

        btnRow.getChildren().add(viewResultsBtn);
        card.getChildren().addAll(title, desc, progressBox, btnRow);
        return card;
    }

    public SubmitGuard getSubmitGuard() {
        return submitGuard;
    }
}
