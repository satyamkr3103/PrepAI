package com.prepai.controller.practice;

import com.prepai.config.AppContext;
import com.prepai.controller.BaseController;
import com.prepai.exception.DatabaseException;
import com.prepai.exception.QuizException;
import com.prepai.model.Difficulty;
import com.prepai.model.QuizSession;
import com.prepai.model.QuizSetup;
import com.prepai.model.User;
import com.prepai.service.PracticeService;
import com.prepai.service.PracticeService.PracticeCategoryItem;
import com.prepai.service.QuizService.PreparedQuiz;
import com.prepai.util.DisplayFormat;
import com.prepai.util.Icons;
import javafx.application.Platform;
import javafx.concurrent.Task;
import javafx.fxml.FXML;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressBar;
import javafx.scene.input.KeyCode;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.shape.SVGPath;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.logging.Level;
import java.util.logging.Logger;

public class PracticeSetupController extends BaseController {

    private static final Logger LOGGER = Logger.getLogger(PracticeSetupController.class.getName());

    @FXML private Label selectedCountLabel;
    @FXML private GridPane subjectGrid;

    @FXML private VBox difficultyEasyCard;
    @FXML private VBox difficultyMediumCard;
    @FXML private VBox difficultyHardCard;

    @FXML private Button quickPick10;
    @FXML private Button quickPick20;
    @FXML private Button quickPick30;
    @FXML private Label questionCountValueLabel;

    @FXML private Label receiptSubjectsLabel;
    @FXML private Label receiptDifficultyLabel;
    @FXML private Label receiptQuestionsLabel;
    @FXML private Label receiptTimeLimitLabel;

    @FXML private VBox shortfallPane;
    @FXML private Label shortfallMessageLabel;
    @FXML private VBox errorBanner;
    @FXML private Label errorMessageLabel;

    @FXML private Button beginQuizButton;
    @FXML private Label hintLabel;

    private final Set<Integer> selectedCategoryIds = new LinkedHashSet<>();
    private Difficulty selectedDifficulty = Difficulty.MEDIUM;
    private int selectedCount = 20;

    private List<PracticeCategoryItem> categoryItems = new ArrayList<>();
    private final Map<Integer, VBox> categoryTileNodes = new LinkedHashMap<>();
    private final Map<Integer, StackPane> checkContainers = new LinkedHashMap<>();
    private final Map<Integer, Label> questionCountLabels = new LinkedHashMap<>();

    @Override
    public void onInit() {
        AppContext context = appContext != null ? appContext : AppContext.getInstance();
        User currentUser = context.getSessionManager().getCurrentUser();
        int userId = (currentUser != null) ? currentUser.getId() : 1;

        try {
            this.categoryItems = context.getPracticeService().loadPractice(userId);
        } catch (DatabaseException e) {
            LOGGER.log(Level.SEVERE, "Failed to load practice category metrics", e);
            showError("Could not load subject catalog. Please try again.");
        }

        QuizSetup pending = context.getNavigationState().getPendingQuizSetup();
        if (pending != null) {
            selectedCategoryIds.clear();
            if (pending.categoryIds() != null) {
                selectedCategoryIds.addAll(pending.categoryIds());
            }
            if (pending.difficulty() != null) {
                selectedDifficulty = pending.difficulty();
            }
            selectedCount = pending.questionCount();
            context.getNavigationState().setPendingQuizSetup(null);
        } else {
            selectedCategoryIds.clear();
            selectedDifficulty = Difficulty.MEDIUM;
            selectedCount = 20;
        }

        buildSubjectGrid();
        updateDifficultyUi();
        updateCountUi();
        updateReceipt();
        setupKeyboardNavigation();
    }

    private void setupKeyboardNavigation() {
        if (difficultyEasyCard != null) {
            difficultyEasyCard.setOnKeyPressed(e -> {
                if (e.getCode() == KeyCode.ENTER || e.getCode() == KeyCode.SPACE) {
                    onSelectEasy();
                    e.consume();
                }
            });
        }
        if (difficultyMediumCard != null) {
            difficultyMediumCard.setOnKeyPressed(e -> {
                if (e.getCode() == KeyCode.ENTER || e.getCode() == KeyCode.SPACE) {
                    onSelectMedium();
                    e.consume();
                }
            });
        }
        if (difficultyHardCard != null) {
            difficultyHardCard.setOnKeyPressed(e -> {
                if (e.getCode() == KeyCode.ENTER || e.getCode() == KeyCode.SPACE) {
                    onSelectHard();
                    e.consume();
                }
            });
        }
    }

    private void buildSubjectGrid() {
        if (subjectGrid == null) {
            return;
        }
        subjectGrid.getChildren().clear();
        categoryTileNodes.clear();
        checkContainers.clear();
        questionCountLabels.clear();

        for (int i = 0; i < categoryItems.size(); i++) {
            PracticeCategoryItem item = categoryItems.get(i);
            int row = i / 2;
            int col = i % 2;

            VBox tile = createCategoryTile(item);
            subjectGrid.add(tile, col, row);
            categoryTileNodes.put(item.id(), tile);
        }
    }

    private VBox createCategoryTile(PracticeCategoryItem item) {
        VBox tile = new VBox();
        tile.getStyleClass().add("practice-tile");
        tile.setSpacing(10.0);
        tile.setPadding(new Insets(16.0, 16.0, 16.0, 16.0));

        HBox topRow = new HBox();
        topRow.setAlignment(Pos.CENTER_LEFT);
        topRow.setSpacing(8.0);

        Label nameLabel = new Label(item.name());
        nameLabel.getStyleClass().add("practice-tile-name");
        HBox.setHgrow(nameLabel, Priority.ALWAYS);

        StackPane checkContainer = new StackPane();
        checkContainer.getStyleClass().add("practice-tile-check-box");
        checkContainer.setMinSize(20.0, 20.0);
        checkContainer.setMaxSize(20.0, 20.0);
        checkContainers.put(item.id(), checkContainer);

        topRow.getChildren().addAll(nameLabel, checkContainer);

        int count = item.getCountFor(selectedDifficulty);
        Label countLabel = new Label(count + " QUESTIONS");
        countLabel.getStyleClass().addAll("label-mono-sm", "text-muted");
        questionCountLabels.put(item.id(), countLabel);

        VBox statsBox = new VBox();
        statsBox.setSpacing(4.0);

        if (item.isAttempted()) {
            HBox accRow = new HBox();
            accRow.setAlignment(Pos.CENTER_LEFT);
            Label accTitle = new Label("YOUR ACCURACY");
            accTitle.getStyleClass().addAll("label-mono-sm", "text-muted");
            Region accSpacer = new Region();
            HBox.setHgrow(accSpacer, Priority.ALWAYS);
            Label accVal = new Label(DisplayFormat.percent(item.getAccuracyPercent()));
            accVal.getStyleClass().addAll("label-mono-sm");
            accRow.getChildren().addAll(accTitle, accSpacer, accVal);

            ProgressBar bar = new ProgressBar(item.getAccuracyPercent() / 100.0);
            bar.getStyleClass().add("accuracy-progress-bar");
            bar.setMaxWidth(Double.MAX_VALUE);
            bar.setMinHeight(4.0);
            bar.setPrefHeight(4.0);

            statsBox.getChildren().addAll(accRow, bar);
        } else {
            HBox unattRow = new HBox();
            unattRow.setAlignment(Pos.CENTER_LEFT);
            Label statusLabel = new Label("STATUS");
            statusLabel.getStyleClass().addAll("label-mono-sm", "text-muted");
            Region unattSpacer = new Region();
            HBox.setHgrow(unattSpacer, Priority.ALWAYS);
            Label unattVal = new Label("UNATTEMPTED");
            unattVal.getStyleClass().addAll("label-mono-sm", "text-muted");
            unattRow.getChildren().addAll(statusLabel, unattSpacer, unattVal);

            statsBox.getChildren().add(unattRow);
        }

        tile.getChildren().addAll(topRow, countLabel, statsBox);

        tile.setFocusTraversable(true);
        tile.setOnKeyPressed(e -> {
            if (e.getCode() == KeyCode.ENTER || e.getCode() == KeyCode.SPACE) {
                toggleCategory(item.id());
                e.consume();
            }
        });
        tile.setOnMouseClicked(e -> toggleCategory(item.id()));

        updateTileSelection(item.id(), tile, checkContainer);

        return tile;
    }

    private void toggleCategory(int catId) {
        if (selectedCategoryIds.contains(catId)) {
            selectedCategoryIds.remove(catId);
        } else {
            selectedCategoryIds.add(catId);
        }

        VBox tile = categoryTileNodes.get(catId);
        StackPane checkContainer = checkContainers.get(catId);
        if (tile != null && checkContainer != null) {
            updateTileSelection(catId, tile, checkContainer);
        }

        updateReceipt();
    }

    private void updateTileSelection(int catId, VBox tile, StackPane checkContainer) {
        boolean selected = selectedCategoryIds.contains(catId);
        if (selected) {
            if (!tile.getStyleClass().contains("practice-tile-selected")) {
                tile.getStyleClass().add("practice-tile-selected");
            }
            checkContainer.getChildren().clear();
            checkContainer.getStyleClass().removeAll("practice-tile-check-selected");
            checkContainer.getStyleClass().add("practice-tile-check-selected");
            SVGPath checkIcon = Icons.create(Icons.IconType.CHECK, 12, "-color-vermilion-text");
            checkContainer.getChildren().add(checkIcon);
        } else {
            tile.getStyleClass().remove("practice-tile-selected");
            checkContainer.getChildren().clear();
            checkContainer.getStyleClass().remove("practice-tile-check-selected");
        }
    }

    @FXML
    private void onSelectAllClick() {
        for (PracticeCategoryItem item : categoryItems) {
            selectedCategoryIds.add(item.id());
            VBox tile = categoryTileNodes.get(item.id());
            StackPane check = checkContainers.get(item.id());
            if (tile != null && check != null) {
                updateTileSelection(item.id(), tile, check);
            }
        }
        updateReceipt();
    }

    @FXML
    private void onClearSubjectsClick() {
        selectedCategoryIds.clear();
        for (PracticeCategoryItem item : categoryItems) {
            VBox tile = categoryTileNodes.get(item.id());
            StackPane check = checkContainers.get(item.id());
            if (tile != null && check != null) {
                updateTileSelection(item.id(), tile, check);
            }
        }
        updateReceipt();
    }

    @FXML
    private void onSelectEasy() {
        selectedDifficulty = Difficulty.EASY;
        updateDifficultyUi();
        updateCategoryQuestionCounts();
        updateReceipt();
    }

    @FXML
    private void onSelectMedium() {
        selectedDifficulty = Difficulty.MEDIUM;
        updateDifficultyUi();
        updateCategoryQuestionCounts();
        updateReceipt();
    }

    @FXML
    private void onSelectHard() {
        selectedDifficulty = Difficulty.HARD;
        updateDifficultyUi();
        updateCategoryQuestionCounts();
        updateReceipt();
    }

    private void updateDifficultyUi() {
        setCardActive(difficultyEasyCard, selectedDifficulty == Difficulty.EASY);
        setCardActive(difficultyMediumCard, selectedDifficulty == Difficulty.MEDIUM);
        setCardActive(difficultyHardCard, selectedDifficulty == Difficulty.HARD);
    }

    private void setCardActive(VBox card, boolean active) {
        if (card == null) {
            return;
        }
        if (active) {
            if (!card.getStyleClass().contains("difficulty-card-selected")) {
                card.getStyleClass().add("difficulty-card-selected");
            }
        } else {
            card.getStyleClass().remove("difficulty-card-selected");
        }
    }

    private void updateCategoryQuestionCounts() {
        for (PracticeCategoryItem item : categoryItems) {
            Label lbl = questionCountLabels.get(item.id());
            if (lbl != null) {
                int count = item.getCountFor(selectedDifficulty);
                lbl.setText(count + " QUESTIONS");
            }
        }
    }

    @FXML
    private void onQuickPick10() {
        selectedCount = 10;
        updateCountUi();
        updateReceipt();
    }

    @FXML
    private void onQuickPick20() {
        selectedCount = 20;
        updateCountUi();
        updateReceipt();
    }

    @FXML
    private void onQuickPick30() {
        selectedCount = 30;
        updateCountUi();
        updateReceipt();
    }

    @FXML
    private void onIncrementQuestions() {
        if (selectedCount < 30) {
            selectedCount += 5;
            updateCountUi();
            updateReceipt();
        }
    }

    @FXML
    private void onDecrementQuestions() {
        if (selectedCount > 5) {
            selectedCount -= 5;
            updateCountUi();
            updateReceipt();
        }
    }

    private void updateCountUi() {
        if (questionCountValueLabel != null) {
            questionCountValueLabel.setText(String.valueOf(selectedCount));
        }

        setQuickPickActive(quickPick10, selectedCount == 10);
        setQuickPickActive(quickPick20, selectedCount == 20);
        setQuickPickActive(quickPick30, selectedCount == 30);
    }

    private void setQuickPickActive(Button btn, boolean active) {
        if (btn == null) {
            return;
        }
        if (active) {
            if (!btn.getStyleClass().contains("quick-pick-btn-selected")) {
                btn.getStyleClass().add("quick-pick-btn-selected");
            }
        } else {
            btn.getStyleClass().remove("quick-pick-btn-selected");
        }
    }

    private void updateReceipt() {
        if (selectedCountLabel != null) {
            selectedCountLabel.setText(selectedCategoryIds.size() + " SELECTED");
        }

        List<String> chosenNames = new ArrayList<>();
        int totalAvailable = 0;
        for (PracticeCategoryItem item : categoryItems) {
            if (selectedCategoryIds.contains(item.id())) {
                chosenNames.add(item.name());
                totalAvailable += item.getCountFor(selectedDifficulty);
            }
        }

        if (receiptSubjectsLabel != null) {
            if (chosenNames.isEmpty()) {
                receiptSubjectsLabel.setText("None");
            } else if (chosenNames.size() <= 2) {
                receiptSubjectsLabel.setText(String.join(", ", chosenNames));
            } else {
                receiptSubjectsLabel.setText(chosenNames.get(0) + ", " + chosenNames.get(1) + " +" + (chosenNames.size() - 2));
            }
        }

        if (receiptDifficultyLabel != null) {
            receiptDifficultyLabel.setText(selectedDifficulty.name());
        }

        int actualCount = selectedCategoryIds.isEmpty() ? 0 : Math.min(selectedCount, totalAvailable);

        if (receiptQuestionsLabel != null) {
            receiptQuestionsLabel.setText(String.valueOf(actualCount));
        }

        if (receiptTimeLimitLabel != null) {
            receiptTimeLimitLabel.setText(DisplayFormat.timeLimit(actualCount));
        }

        if (shortfallPane != null) {
            boolean hasShortfall = !selectedCategoryIds.isEmpty() && totalAvailable < selectedCount;
            shortfallPane.setVisible(hasShortfall);
            shortfallPane.setManaged(hasShortfall);
            if (hasShortfall && shortfallMessageLabel != null) {
                shortfallMessageLabel.setText("Only " + totalAvailable
                        + " questions are available for this selection. Your quiz will have "
                        + totalAvailable + " questions.");
            }
        }

        boolean canBegin = !selectedCategoryIds.isEmpty() && totalAvailable > 0;
        if (beginQuizButton != null) {
            beginQuizButton.setDisable(!canBegin);
        }
        if (hintLabel != null) {
            hintLabel.setVisible(selectedCategoryIds.isEmpty());
        }
    }

    @FXML
    private void onBeginQuizClick() {
        if (selectedCategoryIds.isEmpty()) {
            return;
        }

        hideError();
        if (beginQuizButton != null) {
            beginQuizButton.setDisable(true);
            beginQuizButton.setText("Preparing your quiz…");
        }

        QuizSetup setup = new QuizSetup(new LinkedHashSet<>(selectedCategoryIds), selectedDifficulty, selectedCount);
        AppContext context = appContext != null ? appContext : AppContext.getInstance();

        Task<PreparedQuiz> prepareTask = new Task<>() {
            @Override
            protected PreparedQuiz call() throws Exception {
                return context.getQuizService().prepare(setup);
            }
        };

        prepareTask.setOnSucceeded(e -> {
            if (beginQuizButton != null) {
                beginQuizButton.setDisable(false);
                beginQuizButton.setText("Begin quiz →");
            }
            PreparedQuiz prepared = prepareTask.getValue();
            if (navigator != null) {
                navigator.startActiveQuiz(prepared.session());
            }
        });

        prepareTask.setOnFailed(e -> {
            if (beginQuizButton != null) {
                beginQuizButton.setDisable(false);
                beginQuizButton.setText("Begin quiz →");
            }
            Throwable ex = prepareTask.getException();
            LOGGER.log(Level.SEVERE, "Failed to prepare quiz session", ex);
            if (ex instanceof QuizException) {
                showError(ex.getMessage());
            } else {
                showError("Could not start quiz. Please try again.");
            }
        });

        context.getAppExecutor().execute(prepareTask);
    }

    private void showError(String message) {
        if (errorBanner != null && errorMessageLabel != null) {
            errorMessageLabel.setText(message);
            errorBanner.setVisible(true);
            errorBanner.setManaged(true);
        }
    }

    private void hideError() {
        if (errorBanner != null) {
            errorBanner.setVisible(false);
            errorBanner.setManaged(false);
        }
    }
}

