package com.prepai.controller.review;

import com.prepai.component.QuestionTextView;
import com.prepai.config.AppContext;
import com.prepai.controller.BaseController;
import com.prepai.controller.shell.AppShellController;
import com.prepai.model.AnswerOption;
import com.prepai.model.Difficulty;
import com.prepai.model.McqQuestion;
import com.prepai.model.ReviewData;
import com.prepai.model.ReviewFilter;
import com.prepai.model.ReviewItem;
import com.prepai.model.User;
import com.prepai.util.AsyncLoader;
import com.prepai.util.Icons;
import com.prepai.util.Messages;
import com.prepai.util.ReviewNavigator;
import com.prepai.util.TimeUtil;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.input.KeyCode;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.shape.SVGPath;

import java.util.List;
import java.util.logging.Logger;

public class AnswerReviewController extends BaseController {

    private static final Logger LOGGER = Logger.getLogger(AnswerReviewController.class.getName());

    @FXML
    private VBox reviewRootNode;
    @FXML
    private VBox loadingPane;
    @FXML
    private Label loadingTextLabel;
    @FXML
    private VBox errorPane;
    @FXML
    private Label errorTextLabel;
    @FXML
    private Button retryButton;
    @FXML
    private VBox contentPane;

    @FXML
    private Button backToResultsBtn;
    @FXML
    private Label sessionTitleLabel;

    @FXML
    private Button filterAllBtn;
    @FXML
    private Button filterIncorrectBtn;
    @FXML
    private Button filterCorrectBtn;

    @FXML
    private VBox navListContainer;

    @FXML
    private Label noQuestionsLabel;
    @FXML
    private VBox questionDetailsBox;
    @FXML
    private Label questionPosLabel;
    @FXML
    private Label notAnsweredBanner;
    @FXML
    private VBox questionTextContainer;
    @FXML
    private VBox optionsContainer;

    @FXML
    private VBox explanationCard;
    @FXML
    private Label explanationTitleLabel;
    @FXML
    private Label explanationBodyLabel;

    @FXML
    private Button prevBtn;
    @FXML
    private Button nextBtn;

    private AppShellController appShellController;
    private AsyncLoader asyncLoader;
    private int attemptId;
    private int initialPosition = 1;
    private ReviewFilter initialFilter = ReviewFilter.ALL;
    private ReviewData currentData;
    private ReviewNavigator navigator;
    private boolean active = true;

    @FXML
    public void initialize() {
        if (loadingTextLabel != null) {
            loadingTextLabel.setText(Messages.LOADING_ANSWERS);
        }
        if (errorTextLabel != null) {
            errorTextLabel.setText(Messages.DATA_LOAD_ERROR);
        }
        if (retryButton != null) {
            retryButton.setText(Messages.TRY_AGAIN);
        }
        if (backToResultsBtn != null) {
            backToResultsBtn.setText(Messages.BACK_TO_RESULTS);
        }
        if (explanationTitleLabel != null) {
            explanationTitleLabel.setText(Messages.EXPLANATION_TITLE);
        }
        if (prevBtn != null) {
            prevBtn.setText(Messages.PREVIOUS_QUESTION);
        }
        if (nextBtn != null) {
            nextBtn.setText(Messages.NEXT_QUESTION);
        }
        if (noQuestionsLabel != null) {
            noQuestionsLabel.setText(Messages.NO_QUESTIONS_IN_FILTER);
        }
        if (notAnsweredBanner != null) {
            notAnsweredBanner.setText(Messages.BANNER_NOT_ANSWERED);
        }

        if (reviewRootNode != null) {
            reviewRootNode.setFocusTraversable(true);
            reviewRootNode.setOnKeyPressed(e -> {
                if (e.getCode() == KeyCode.LEFT) {
                    onPreviousClick();
                    e.consume();
                } else if (e.getCode() == KeyCode.RIGHT) {
                    onNextClick();
                    e.consume();
                }
            });
        }
    }

    public void setAppShellController(AppShellController appShellController) {
        this.appShellController = appShellController;
    }

    public void deactivate() {
        this.active = false;
    }

    public void onInit(int attemptId, int startPosition, ReviewFilter filter) {
        this.attemptId = attemptId;
        this.initialPosition = Math.max(1, startPosition);
        this.initialFilter = (filter != null) ? filter : ReviewFilter.ALL;

        AppContext context = appContext != null ? appContext : AppContext.getInstance();
        this.asyncLoader = new AsyncLoader(context.getAppExecutor(), loadingPane, errorPane, contentPane, () -> active);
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

        asyncLoader.load(() -> context.getAttemptService().loadReview(userId, attemptId), this::populateData);
    }

    public void loadReviewDataSync(int userId, int attemptId, int startPosition, ReviewFilter filter) {
        this.attemptId = attemptId;
        this.initialPosition = Math.max(1, startPosition);
        this.initialFilter = (filter != null) ? filter : ReviewFilter.ALL;

        AppContext context = appContext != null ? appContext : AppContext.getInstance();
        if (this.asyncLoader == null) {
            this.asyncLoader = new AsyncLoader(context.getAppExecutor(), loadingPane, errorPane, contentPane,
                    () -> active);
        }
        asyncLoader.loadSync(() -> context.getAttemptService().loadReview(userId, attemptId), this::populateData);
    }

    private void populateData(ReviewData data) {
        this.currentData = data;
        if (data == null) {
            return;
        }

        if (sessionTitleLabel != null) {
            sessionTitleLabel.setText(formatTitleLine(data.summary().categoryNames(), data.summary().difficulty(),
                    data.summary().submittedAt()));
        }

        this.navigator = new ReviewNavigator(data.items());
        this.navigator.setFilter(initialFilter);
        this.navigator.selectPosition(initialPosition);

        updateFilterButtons();
        renderView();

        Platform.runLater(() -> {
            if (reviewRootNode != null) {
                reviewRootNode.requestFocus();
            }
        });
    }

    private void updateFilterButtons() {
        if (navigator == null) {
            return;
        }
        int allCount = navigator.getCount(ReviewFilter.ALL);
        int incorrectCount = navigator.getCount(ReviewFilter.INCORRECT);
        int correctCount = navigator.getCount(ReviewFilter.CORRECT);

        if (filterAllBtn != null) {
            filterAllBtn.setText(String.format(Messages.FILTER_ALL, allCount));
            filterAllBtn.setDisable(allCount == 0);
            setSegmentedActive(filterAllBtn, navigator.getCurrentFilter() == ReviewFilter.ALL);
        }

        if (filterIncorrectBtn != null) {
            filterIncorrectBtn.setText(String.format(Messages.FILTER_INCORRECT, incorrectCount));
            filterIncorrectBtn.setDisable(incorrectCount == 0);
            setSegmentedActive(filterIncorrectBtn, navigator.getCurrentFilter() == ReviewFilter.INCORRECT);
        }

        if (filterCorrectBtn != null) {
            filterCorrectBtn.setText(String.format(Messages.FILTER_CORRECT, correctCount));
            filterCorrectBtn.setDisable(correctCount == 0);
            setSegmentedActive(filterCorrectBtn, navigator.getCurrentFilter() == ReviewFilter.CORRECT);
        }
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

    private void renderView() {
        renderNavigationRail();
        renderCurrentQuestion();
    }

    private void renderNavigationRail() {
        if (navListContainer == null || navigator == null) {
            return;
        }
        navListContainer.getChildren().clear();

        List<ReviewItem> items = navigator.getFilteredItems();
        ReviewItem current = navigator.getCurrentItem();

        for (int i = 0; i < items.size(); i++) {
            ReviewItem item = items.get(i);
            boolean isSelected = (current != null && current.position() == item.position());

            HBox row = new HBox(10);
            row.setAlignment(Pos.CENTER_LEFT);
            row.getStyleClass().add("review-nav-item");
            if (isSelected) {
                row.getStyleClass().add("review-nav-item-selected");
            }

            SVGPath icon;
            if (item.isCorrect()) {
                icon = Icons.create(Icons.IconType.CHECK, 14, "-color-success-ink");
            } else {
                icon = Icons.create(Icons.IconType.CLOSE, 14, "-color-vermilion");
            }

            Label label = new Label("Question " + item.position());
            label.getStyleClass().add("label-mono-sm");

            row.getChildren().addAll(icon, label);

            final int pos = item.position();
            row.setFocusTraversable(true);
            row.setOnKeyPressed(e -> {
                if (e.getCode() == KeyCode.ENTER || e.getCode() == KeyCode.SPACE) {
                    navigator.selectPosition(pos);
                    renderView();
                    e.consume();
                }
            });
            row.setOnMouseClicked(e -> {
                navigator.selectPosition(pos);
                renderView();
            });

            navListContainer.getChildren().add(row);
        }
    }

    private void renderCurrentQuestion() {
        if (navigator == null) {
            return;
        }
        ReviewItem current = navigator.getCurrentItem();

        if (current == null) {
            if (questionDetailsBox != null) {
                questionDetailsBox.setVisible(false);
                questionDetailsBox.setManaged(false);
            }
            if (noQuestionsLabel != null) {
                noQuestionsLabel.setVisible(true);
                noQuestionsLabel.setManaged(true);
            }
            return;
        }

        if (noQuestionsLabel != null) {
            noQuestionsLabel.setVisible(false);
            noQuestionsLabel.setManaged(false);
        }
        if (questionDetailsBox != null) {
            questionDetailsBox.setVisible(true);
            questionDetailsBox.setManaged(true);
        }

        int totalCount = currentData.summary().total();
        if (questionPosLabel != null) {
            questionPosLabel.setText(String.format(Messages.QUESTION_POSITION, current.position(), totalCount));
        }

        boolean isNotAnswered = (current.selectedOption() == null);
        if (notAnsweredBanner != null) {
            notAnsweredBanner.setVisible(isNotAnswered);
            notAnsweredBanner.setManaged(isNotAnswered);
        }

        if (questionTextContainer != null) {
            questionTextContainer.getChildren().setAll(new QuestionTextView(current.question().getText()));
        }

        renderOptions(current);

        if (explanationBodyLabel != null) {
            explanationBodyLabel.setText(current.question().getExplanation());
        }

        if (prevBtn != null) {
            prevBtn.setDisable(!navigator.hasPrevious());
        }
        if (nextBtn != null) {
            nextBtn.setDisable(!navigator.hasNext());
        }
    }

    private void renderOptions(ReviewItem item) {
        if (optionsContainer == null) {
            return;
        }
        optionsContainer.getChildren().clear();

        McqQuestion q = item.question();
        AnswerOption selected = item.selectedOption();
        AnswerOption correct = q.getCorrectOption();

        AnswerOption[] options = AnswerOption.values();
        for (AnswerOption opt : options) {
            String optText = q.getOption(opt);

            boolean isCorrectOpt = (opt == correct);
            boolean isStudentOpt = (opt == selected);

            HBox card = new HBox(14);
            card.setAlignment(Pos.CENTER_LEFT);
            card.getStyleClass().add("review-option-card");

            if (isCorrectOpt) {
                card.getStyleClass().add("review-option-correct");
            } else if (isStudentOpt) {
                card.getStyleClass().add("review-option-wrong");
            } else {
                card.getStyleClass().add("review-option-default");
            }

            StackPane letterBadge = new StackPane();
            letterBadge.getStyleClass().add("answer-letter-badge");
            Label letterLabel = new Label(opt.name());
            letterLabel.getStyleClass().add("label-mono-sm");
            letterBadge.getChildren().add(letterLabel);

            Label textLabel = new Label(optText);
            textLabel.getStyleClass().add("body-md");
            textLabel.setWrapText(true);
            HBox.setHgrow(textLabel, Priority.ALWAYS);

            HBox tagsBox = new HBox(8);
            tagsBox.setAlignment(Pos.CENTER_RIGHT);

            if (isCorrectOpt) {
                Label correctTag = new Label(Messages.TAG_CORRECT_ANSWER);
                correctTag.getStyleClass().addAll("pill-tag", "review-tag-correct");
                tagsBox.getChildren().add(correctTag);
            }

            if (isStudentOpt) {
                Label yourTag = new Label(Messages.TAG_YOUR_ANSWER);
                yourTag.getStyleClass().add("pill-tag");
                if (isCorrectOpt) {
                    yourTag.getStyleClass().add("review-tag-your-correct");
                } else {
                    yourTag.getStyleClass().add("review-tag-wrong");
                }
                tagsBox.getChildren().add(yourTag);
            }

            card.getChildren().addAll(letterBadge, textLabel, tagsBox);
            optionsContainer.getChildren().add(card);
        }
    }

    private String formatTitleLine(List<String> categoryNames, Difficulty difficulty, String submittedAt) {
        String cats;
        if (categoryNames == null || categoryNames.isEmpty()) {
            cats = "";
        } else if (categoryNames.size() == 1) {
            cats = categoryNames.get(0);
        } else if (categoryNames.size() == 2) {
            cats = categoryNames.get(0) + ", " + categoryNames.get(1);
        } else {
            cats = categoryNames.get(0) + ", " + categoryNames.get(1) + " (+" + (categoryNames.size() - 2) + ")";
        }

        String diff = (difficulty != null)
                ? (difficulty.name().charAt(0) + difficulty.name().substring(1).toLowerCase())
                : "";
        String dateStr = TimeUtil.formatDateMedium(submittedAt);
        return cats + " · " + diff + " · " + dateStr;
    }

    @FXML
    private void onFilterAllClick() {
        if (navigator != null) {
            navigator.setFilter(ReviewFilter.ALL);
            updateFilterButtons();
            renderView();
        }
    }

    @FXML
    private void onFilterIncorrectClick() {
        if (navigator != null) {
            navigator.setFilter(ReviewFilter.INCORRECT);
            updateFilterButtons();
            renderView();
        }
    }

    @FXML
    private void onFilterCorrectClick() {
        if (navigator != null) {
            navigator.setFilter(ReviewFilter.CORRECT);
            updateFilterButtons();
            renderView();
        }
    }

    @FXML
    private void onPreviousClick() {
        if (navigator != null && navigator.previous()) {
            renderView();
        }
    }

    @FXML
    private void onNextClick() {
        if (navigator != null && navigator.next()) {
            renderView();
        }
    }

    @FXML
    private void onBackToResultsClick() {
        if (appShellController != null) {
            appShellController.showResults(attemptId);
        }
    }
}
