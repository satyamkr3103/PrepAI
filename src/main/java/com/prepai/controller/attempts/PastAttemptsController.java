package com.prepai.controller.attempts;

import com.prepai.config.AppContext;
import com.prepai.controller.BaseController;
import com.prepai.controller.shell.AppShellController;
import com.prepai.exception.DatabaseException;
import com.prepai.model.AttemptSort;
import com.prepai.model.AttemptSummary;
import com.prepai.model.Category;
import com.prepai.model.Difficulty;
import com.prepai.model.HistoryPage;
import com.prepai.model.HistoryQuery;
import com.prepai.model.OverallStats;
import com.prepai.model.ReviewFilter;
import com.prepai.model.SortDirection;
import com.prepai.model.User;
import com.prepai.util.AsyncLoader;
import com.prepai.util.DisplayFormat;
import com.prepai.util.HistorySortHelper;
import com.prepai.util.Icons;
import com.prepai.util.Messages;
import javafx.fxml.FXML;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.shape.SVGPath;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.logging.Level;
import java.util.logging.Logger;

public class PastAttemptsController extends BaseController {

    private static final Logger LOGGER = Logger.getLogger(PastAttemptsController.class.getName());

    @FXML private VBox loadingPane;
    @FXML private Label loadingTextLabel;
    @FXML private VBox errorPane;
    @FXML private Label errorTextLabel;
    @FXML private Button retryButton;
    @FXML private VBox contentPane;

    @FXML private Label titleLabel;
    @FXML private Label summaryStripLabel;

    @FXML private ComboBox<String> subjectFilterCombo;
    @FXML private ComboBox<String> difficultyFilterCombo;

    @FXML private VBox noAttemptsEverBox;
    @FXML private Label noAttemptsEverLabel;

    @FXML private VBox noFilterMatchesBox;
    @FXML private Label noFilterMatchesLabel;
    @FXML private Button clearFiltersBtn;

    @FXML private VBox tableContainer;
    @FXML private HBox tableHeaderRow;
    @FXML private Button sortDateBtn;
    @FXML private Label colSubjectLabel;
    @FXML private Button sortDiffBtn;
    @FXML private Button sortScoreBtn;
    @FXML private Button sortCorrectBtn;
    @FXML private Button sortTimeBtn;
    @FXML private VBox rowsContainer;

    @FXML private HBox paginationBox;
    @FXML private Label paginationLabel;
    @FXML private Button prevPageBtn;
    @FXML private Button nextPageBtn;

    private AppShellController appShellController;
    private AsyncLoader asyncLoader;
    private boolean active = true;

    private AttemptSort currentSort = AttemptSort.DATE;
    private SortDirection currentDirection = SortDirection.DESC;
    private int currentPage = 1;
    private static final int PAGE_SIZE = 12;

    private final List<Category> categories = new ArrayList<>();
    private final Map<String, Integer> categoryNameToId = new HashMap<>();
    private Integer selectedCategoryId = null;
    private Difficulty selectedDifficulty = null;
    private boolean suppressFilterEvents = false;

    @FXML
    public void initialize() {
        if (loadingTextLabel != null) {
            loadingTextLabel.setText(Messages.LOADING_QUIZZES);
        }
        if (errorTextLabel != null) {
            errorTextLabel.setText(Messages.DATA_LOAD_ERROR);
        }
        if (retryButton != null) {
            retryButton.setText(Messages.TRY_AGAIN);
        }
        if (titleLabel != null) {
            titleLabel.setText(Messages.PAST_ATTEMPTS_TITLE);
        }
        if (colSubjectLabel != null) {
            colSubjectLabel.setText(Messages.COL_SUBJECT);
        }
        if (noAttemptsEverLabel != null) {
            noAttemptsEverLabel.setText(Messages.NO_QUIZZES_YET);
        }
        if (noFilterMatchesLabel != null) {
            noFilterMatchesLabel.setText(Messages.NO_QUIZZES_MATCH);
        }
        if (clearFiltersBtn != null) {
            clearFiltersBtn.setText(Messages.CLEAR_FILTERS);
        }
        if (prevPageBtn != null) {
            prevPageBtn.setText(Messages.PREVIOUS_PAGE);
        }
        if (nextPageBtn != null) {
            nextPageBtn.setText(Messages.NEXT_PAGE);
        }
    }

    public void setAppShellController(AppShellController appShellController) {
        this.appShellController = appShellController;
    }

    public void deactivate() {
        this.active = false;
    }

    public void onInit() {
        AppContext context = appContext != null ? appContext : AppContext.getInstance();
        this.asyncLoader = new AsyncLoader(context.getAppExecutor(), loadingPane, errorPane, contentPane, () -> active);

        setupFilters();
        loadData();
    }

    private void setupFilters() {
        suppressFilterEvents = true;
        AppContext context = appContext != null ? appContext : AppContext.getInstance();
        try {
            categories.clear();
            categoryNameToId.clear();
            categories.addAll(context.getCategoryDao().findAll());

            if (subjectFilterCombo != null) {
                subjectFilterCombo.getItems().clear();
                subjectFilterCombo.getItems().add(Messages.ALL_SUBJECTS);
                for (Category cat : categories) {
                    subjectFilterCombo.getItems().add(cat.getName());
                    categoryNameToId.put(cat.getName(), cat.getId());
                }
                subjectFilterCombo.getSelectionModel().select(0);
            }

            if (difficultyFilterCombo != null) {
                difficultyFilterCombo.getItems().clear();
                difficultyFilterCombo.getItems().add(Messages.ALL_DIFFICULTIES);
                for (Difficulty d : Difficulty.values()) {
                    difficultyFilterCombo.getItems().add(d.name().charAt(0) + d.name().substring(1).toLowerCase());
                }
                difficultyFilterCombo.getSelectionModel().select(0);
            }
        } catch (DatabaseException e) {
            LOGGER.log(Level.SEVERE, "Failed to load categories for past attempts filters", e);
        } finally {
            suppressFilterEvents = false;
        }
    }

    @FXML
    private void onFilterChange() {
        if (suppressFilterEvents) {
            return;
        }

        if (subjectFilterCombo != null) {
            String selected = subjectFilterCombo.getSelectionModel().getSelectedItem();
            if (selected == null || selected.equals(Messages.ALL_SUBJECTS)) {
                selectedCategoryId = null;
            } else {
                selectedCategoryId = categoryNameToId.get(selected);
            }
        }

        if (difficultyFilterCombo != null) {
            int idx = difficultyFilterCombo.getSelectionModel().getSelectedIndex();
            if (idx <= 0) {
                selectedDifficulty = null;
            } else {
                selectedDifficulty = Difficulty.values()[idx - 1];
            }
        }

        currentPage = 1;
        loadData();
    }

    @FXML
    private void onClearFiltersClick() {
        suppressFilterEvents = true;
        if (subjectFilterCombo != null) {
            subjectFilterCombo.getSelectionModel().select(0);
        }
        if (difficultyFilterCombo != null) {
            difficultyFilterCombo.getSelectionModel().select(0);
        }
        selectedCategoryId = null;
        selectedDifficulty = null;
        currentPage = 1;
        suppressFilterEvents = false;
        loadData();
    }

    @FXML
    private void onRetryClick() {
        loadData();
    }

    private void loadData() {
        AppContext context = appContext != null ? appContext : AppContext.getInstance();
        User user = context.getSessionManager().getCurrentUser();
        int userId = (user != null) ? user.getId() : 1;

        HistoryQuery query = new HistoryQuery(
                selectedCategoryId,
                selectedDifficulty,
                currentSort,
                currentDirection,
                currentPage,
                PAGE_SIZE
        );

        asyncLoader.load(() -> context.getAttemptService().loadHistory(userId, query), this::populateData);
    }

    public void loadHistoryDataSync(int userId, HistoryQuery query) {
        AppContext context = appContext != null ? appContext : AppContext.getInstance();
        if (this.asyncLoader == null) {
            this.asyncLoader = new AsyncLoader(context.getAppExecutor(), loadingPane, errorPane, contentPane, () -> active);
        }
        if (categories.isEmpty()) {
            setupFilters();
        }
        this.selectedCategoryId = query.categoryId();
        this.selectedDifficulty = query.difficulty();
        this.currentSort = query.sort();
        this.currentDirection = query.direction();
        this.currentPage = query.page();

        suppressFilterEvents = true;
        if (selectedCategoryId != null && subjectFilterCombo != null) {
            for (Category cat : categories) {
                if (cat.getId() == selectedCategoryId) {
                    subjectFilterCombo.setValue(cat.getName());
                    break;
                }
            }
        } else if (subjectFilterCombo != null) {
            subjectFilterCombo.setValue(Messages.ALL_SUBJECTS);
        }
        if (selectedDifficulty != null && difficultyFilterCombo != null) {
            difficultyFilterCombo.setValue(selectedDifficulty.getDisplayName());
        } else if (difficultyFilterCombo != null) {
            difficultyFilterCombo.setValue(Messages.ALL_DIFFICULTIES);
        }
        suppressFilterEvents = false;

        asyncLoader.loadSync(() -> context.getAttemptService().loadHistory(userId, query), this::populateData);
    }

    private void populateData(HistoryPage page) {
        if (page == null) {
            return;
        }

        this.currentPage = page.page();

        populateSummaryStrip(page.overallStats());
        updateSortHeaderButtons();

        boolean hasFilters = (selectedCategoryId != null || selectedDifficulty != null);

        if (page.overallStats().attemptsCount() == 0) {
            showEmptyEver();
            return;
        }

        if (page.totalFiltered() == 0 && hasFilters) {
            showEmptyFilter();
            return;
        }

        showTableContent();
        renderRows(page.rows());
        renderPagination(page.totalFiltered(), page.page(), page.pageCount());
    }

    private void populateSummaryStrip(OverallStats overall) {
        if (summaryStripLabel == null) {
            return;
        }
        if (overall == null || overall.attemptsCount() == 0) {
            summaryStripLabel.setText(Messages.SUMMARY_STRIP_EMPTY);
            return;
        }
        String avgStr = Math.round(overall.averageScore()) + "%";
        String bestStr = Math.round(overall.bestScore()) + "%";
        summaryStripLabel.setText(String.format(Messages.SUMMARY_STRIP, overall.attemptsCount(), avgStr, bestStr));
    }

    private void showEmptyEver() {
        setNodeVisible(tableContainer, false);
        setNodeVisible(paginationBox, false);
        setNodeVisible(noFilterMatchesBox, false);
        setNodeVisible(noAttemptsEverBox, true);
    }

    private void showEmptyFilter() {
        setNodeVisible(tableContainer, false);
        setNodeVisible(paginationBox, false);
        setNodeVisible(noAttemptsEverBox, false);
        setNodeVisible(noFilterMatchesBox, true);
    }

    private void showTableContent() {
        setNodeVisible(noAttemptsEverBox, false);
        setNodeVisible(noFilterMatchesBox, false);
        setNodeVisible(tableContainer, true);
        setNodeVisible(paginationBox, true);
    }

    private void setNodeVisible(javafx.scene.Node node, boolean visible) {
        if (node != null) {
            node.setVisible(visible);
            node.setManaged(visible);
        }
    }

    private void updateSortHeaderButtons() {
        setupHeaderButton(sortDateBtn, Messages.COL_DATE, AttemptSort.DATE);
        setupHeaderButton(sortDiffBtn, Messages.COL_DIFFICULTY, AttemptSort.DIFFICULTY);
        setupHeaderButton(sortScoreBtn, Messages.COL_SCORE, AttemptSort.SCORE);
        setupHeaderButton(sortCorrectBtn, Messages.COL_CORRECT, AttemptSort.CORRECT);
        setupHeaderButton(sortTimeBtn, Messages.COL_TIME_TAKEN, AttemptSort.TIME);
    }

    private void setupHeaderButton(Button btn, String title, AttemptSort sort) {
        if (btn == null) {
            return;
        }
        btn.setText(title);
        btn.setGraphic(null);

        if (currentSort == sort) {
            Icons.IconType iconType = (currentDirection == SortDirection.ASC) ? Icons.IconType.ARROW_UP : Icons.IconType.ARROW_DOWN;
            SVGPath arrow = Icons.create(iconType, 12, "-color-text-primary");
            btn.setGraphic(arrow);
            btn.setAlignment(Pos.CENTER_LEFT);
        } else {
            btn.setAlignment(Pos.CENTER_LEFT);
        }
    }

    @FXML
    private void onSortDateClick() {
        toggleSort(AttemptSort.DATE);
    }

    @FXML
    private void onSortDiffClick() {
        toggleSort(AttemptSort.DIFFICULTY);
    }

    @FXML
    private void onSortScoreClick() {
        toggleSort(AttemptSort.SCORE);
    }

    @FXML
    private void onSortCorrectClick() {
        toggleSort(AttemptSort.CORRECT);
    }

    @FXML
    private void onSortTimeClick() {
        toggleSort(AttemptSort.TIME);
    }

    private void toggleSort(AttemptSort sort) {
        currentDirection = HistorySortHelper.toggleOrSelect(currentSort, currentDirection, sort);
        currentSort = sort;
        currentPage = 1;
        loadData();
    }

    private void renderRows(List<AttemptSummary> rows) {
        if (rowsContainer == null) {
            return;
        }
        rowsContainer.getChildren().clear();

        if (rows == null || rows.isEmpty()) {
            return;
        }

        DisplayFormat format = DisplayFormat.getDefault();

        for (int i = 0; i < rows.size(); i++) {
            AttemptSummary att = rows.get(i);
            HBox row = new HBox(0);
            row.setAlignment(Pos.CENTER_LEFT);
            row.getStyleClass().add("attempts-table-row");
            row.setPadding(new Insets(12, 20, 12, 20));

            Label dateLabel = new Label(format.relativeDate(att.submittedAt()));
            dateLabel.getStyleClass().add("label-mono-sm");
            dateLabel.setMinWidth(150);
            dateLabel.setPrefWidth(160);

            Label subjectLabel = new Label(formatCategoryList(att.categoryNames()));
            subjectLabel.getStyleClass().add("body-md");
            subjectLabel.setMinWidth(180);
            HBox.setHgrow(subjectLabel, Priority.ALWAYS);
            subjectLabel.setMaxWidth(Double.MAX_VALUE);

            Label diffLabel = new Label(att.difficulty().name());
            diffLabel.getStyleClass().addAll("pill-tag", "label-mono-sm");
            diffLabel.setMinWidth(110);
            diffLabel.setPrefWidth(120);

            HBox scoreBox = new HBox(8);
            scoreBox.setAlignment(Pos.CENTER_LEFT);
            scoreBox.setMinWidth(130);
            scoreBox.setPrefWidth(140);
            Label scoreLabel = new Label(Math.round(att.scorePercent()) + "%");
            scoreLabel.getStyleClass().add("label-mono-sm");
            scoreLabel.setMinWidth(40);

            StackPane barTrack = new StackPane();
            barTrack.getStyleClass().add("attempts-score-bar-track");
            barTrack.setPrefWidth(50);
            barTrack.setMaxWidth(50);
            barTrack.setPrefHeight(4);
            barTrack.setMaxHeight(4);
            barTrack.setAlignment(Pos.CENTER_LEFT);

            Region barFill = new Region();
            barFill.getStyleClass().add("attempts-score-bar-fill");
            double fillWidth = Math.max(0, Math.min(50.0, (50.0 * att.scorePercent()) / 100.0));
            barFill.setPrefWidth(fillWidth);
            barFill.setMaxWidth(fillWidth);
            barFill.setPrefHeight(4);
            barFill.setMaxHeight(4);
            barTrack.getChildren().add(barFill);

            scoreBox.getChildren().addAll(scoreLabel, barTrack);

            Label correctLabel = new Label(att.correct() + " / " + att.total());
            correctLabel.getStyleClass().add("label-mono-sm");
            correctLabel.setMinWidth(100);
            correctLabel.setPrefWidth(110);

            Label timeLabel = new Label(DisplayFormat.duration(att.timeTaken()));
            timeLabel.getStyleClass().add("label-mono-sm");
            timeLabel.setMinWidth(110);
            timeLabel.setPrefWidth(120);

            Button reviewBtn = new Button(Messages.REVIEW_ARROW);
            reviewBtn.getStyleClass().add("btn-link");
            reviewBtn.setMinWidth(90);
            reviewBtn.setPrefWidth(100);
            reviewBtn.setAlignment(Pos.CENTER_RIGHT);
            final int attemptId = att.id();
            reviewBtn.setOnAction(e -> {
                if (appShellController != null) {
                    appShellController.showReview(attemptId, 1, ReviewFilter.ALL);
                }
            });

            row.getChildren().addAll(dateLabel, subjectLabel, diffLabel, scoreBox, correctLabel, timeLabel, reviewBtn);
            rowsContainer.getChildren().add(row);
        }
    }

    private String formatCategoryList(List<String> names) {
        if (names == null || names.isEmpty()) {
            return "";
        }
        if (names.size() == 1) {
            return names.get(0);
        }
        if (names.size() == 2) {
            return names.get(0) + ", " + names.get(1);
        }
        return names.get(0) + ", " + names.get(1) + " (+" + (names.size() - 2) + ")";
    }

    private void renderPagination(int total, int page, int pageCount) {
        if (paginationLabel != null) {
            int start = (page - 1) * PAGE_SIZE + 1;
            int end = Math.min(page * PAGE_SIZE, total);
            if (total == 0) {
                paginationLabel.setText("0 of 0");
            } else {
                paginationLabel.setText(String.format(Messages.PAGINATION_FORMAT, start, end, total));
            }
        }

        if (prevPageBtn != null) {
            prevPageBtn.setDisable(page <= 1);
        }
        if (nextPageBtn != null) {
            nextPageBtn.setDisable(page >= pageCount);
        }
    }

    @FXML
    private void onPrevPageClick() {
        if (currentPage > 1) {
            currentPage--;
            loadData();
        }
    }

    @FXML
    private void onNextPageClick() {
        currentPage++;
        loadData();
    }
}
