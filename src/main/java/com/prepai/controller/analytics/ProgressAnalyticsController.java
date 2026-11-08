package com.prepai.controller.analytics;

import com.prepai.config.AppConfig;
import com.prepai.config.AppContext;
import com.prepai.controller.shell.AppShellController;
import com.prepai.model.AnalyticsData;
import com.prepai.model.SequencedScorePoint;
import com.prepai.model.SubjectRank;
import com.prepai.model.User;
import com.prepai.util.AsyncLoader;
import com.prepai.util.DisplayFormat;
import com.prepai.util.Messages;
import com.prepai.util.ScoreRange;
import com.prepai.util.ScreenNavigator;
import com.prepai.util.SubjectRanking;
import com.prepai.util.TimeUtil;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.geometry.Pos;
import javafx.scene.chart.LineChart;
import javafx.scene.chart.NumberAxis;
import javafx.scene.chart.XYChart;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.Tooltip;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.util.StringConverter;

import java.util.List;
import java.util.Optional;
import java.util.logging.Level;
import java.util.logging.Logger;

public class ProgressAnalyticsController {

    private static final Logger LOGGER = Logger.getLogger(ProgressAnalyticsController.class.getName());

    @FXML private ScrollPane scrollPane;
    @FXML private VBox loadingPane;
    @FXML private Label loadingTextLabel;
    @FXML private VBox errorPane;
    @FXML private Label errorTitleLabel;
    @FXML private Label errorSubtitleLabel;
    @FXML private Button retryButton;

    @FXML private VBox contentPane;
    @FXML private Label titleLabel;
    @FXML private Label subtitleLabel;

    @FXML private Label quizzesCompletedTitle;
    @FXML private Label quizzesCompletedValue;
    @FXML private Label questionsAttemptedTitle;
    @FXML private Label questionsAttemptedValue;
    @FXML private Label averageScoreTitle;
    @FXML private Label averageScoreValue;
    @FXML private Label bestScoreTitle;
    @FXML private Label bestScoreValue;

    @FXML private Label scoreHistoryTitle;
    @FXML private Label averageGuidelineLabel;
    @FXML private Label bestInSliceLabel;
    @FXML private Button btnLast10;
    @FXML private Button btnLast30;
    @FXML private Button btnAll;

    @FXML private VBox chartPlaceholderBox;
    @FXML private Label chartPlaceholderLabel;
    @FXML private LineChart<Number, Number> scoreLineChart;
    @FXML private NumberAxis xAxis;
    @FXML private NumberAxis yAxis;

    @FXML private Label subjectPerformanceTitle;
    @FXML private Label subjectPerformanceSub;
    @FXML private VBox subjectListContainer;

    @FXML private VBox calloutsContainer;
    @FXML private HBox twoCalloutsBox;
    @FXML private Label strongestTitleLabel;
    @FXML private Label strongestDetailLabel;
    @FXML private Label needsWorkTitleLabel;
    @FXML private Label needsWorkDetailLabel;

    @FXML private VBox insufficientDataCard;
    @FXML private Label insufficientDataLabel;

    private ScreenNavigator navigator;
    private AppShellController appShellController;
    private AppContext appContext;
    private AsyncLoader asyncLoader;
    private volatile boolean active = true;

    private AnalyticsData cachedData;
    private ScoreRange currentRange = ScoreRange.LAST_30;
    private int activeMinSeq = 0;
    private int activeMaxSeq = 0;
    private int activeStep = 1;

    public void setNavigator(ScreenNavigator navigator) {
        this.navigator = navigator;
    }

    public void setAppShellController(AppShellController appShellController) {
        this.appShellController = appShellController;
    }

    public void setAppContext(AppContext appContext) {
        this.appContext = appContext;
    }

    public void onInit() {
        this.active = true;
        setupStaticVisuals();
        setupChartAxes();
        loadAnalyticsData();
    }

    public void onDeactivate() {
        this.active = false;
    }

    private void setupStaticVisuals() {
        titleLabel.setText(Messages.ANALYTICS_TITLE);
        quizzesCompletedTitle.setText(Messages.ANALYTICS_QUIZZES_COMPLETED);
        questionsAttemptedTitle.setText(Messages.ANALYTICS_QUESTIONS_ATTEMPTED);
        averageScoreTitle.setText(Messages.ANALYTICS_AVERAGE_SCORE);
        bestScoreTitle.setText(Messages.ANALYTICS_BEST_SCORE);

        scoreHistoryTitle.setText(Messages.ANALYTICS_SCORE_HISTORY);
        btnLast10.setText(Messages.ANALYTICS_RANGE_LAST_10);
        btnLast30.setText(Messages.ANALYTICS_RANGE_LAST_30);
        btnAll.setText(Messages.ANALYTICS_RANGE_ALL);

        subjectPerformanceTitle.setText(Messages.ANALYTICS_SUBJECT_PERFORMANCE);
        subjectPerformanceSub.setText("");

        chartPlaceholderLabel.setText(Messages.ANALYTICS_SCORE_HISTORY_EMPTY);
        insufficientDataLabel.setText(Messages.ANALYTICS_INSUFFICIENT_DATA_CALLOUT);

        loadingTextLabel.setText(Messages.LOADING_PROGRESS);
        errorTitleLabel.setText(Messages.DATA_LOAD_ERROR);
        errorSubtitleLabel.setText(Messages.DATA_LOAD_ERROR);
        retryButton.setText(Messages.TRY_AGAIN);
    }

    private void setupChartAxes() {
        xAxis.setMinorTickVisible(false);
        xAxis.setTickLabelFormatter(new StringConverter<>() {
            @Override
            public String toString(Number object) {
                if (object == null) {
                    return "";
                }
                int val = object.intValue();
                if (Math.abs(object.doubleValue() - val) > 0.001) {
                    return "";
                }
                if (val < activeMinSeq || val > activeMaxSeq) {
                    return "";
                }
                if (val == activeMinSeq || val == activeMaxSeq) {
                    return "#" + val;
                }
                if (activeStep > 1) {
                    if ((val - activeMinSeq) % activeStep == 0 && (activeMaxSeq - val) >= activeStep) {
                        return "#" + val;
                    }
                    return "";
                }
                return "#" + val;
            }

            @Override
            public Number fromString(String string) {
                if (string == null || !string.startsWith("#")) {
                    return 0;
                }
                try {
                    return Integer.parseInt(string.substring(1));
                } catch (NumberFormatException e) {
                    return 0;
                }
            }
        });

        yAxis.setTickLabelFormatter(new StringConverter<>() {
            @Override
            public String toString(Number object) {
                if (object == null) {
                    return "";
                }
                return object.intValue() + "%";
            }

            @Override
            public Number fromString(String string) {
                if (string == null || !string.endsWith("%")) {
                    return 0;
                }
                try {
                    return Double.parseDouble(string.substring(0, string.length() - 1));
                } catch (NumberFormatException e) {
                    return 0;
                }
            }
        });
    }

    public void loadAnalyticsData() {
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

        final int effectiveUserId = userId;
        if (this.asyncLoader == null) {
            this.asyncLoader = new AsyncLoader(context.getAppExecutor(), loadingPane, errorPane, contentPane, () -> active);
        }
        asyncLoader.load(() -> context.getAnalyticsService().loadAnalytics(effectiveUserId), this::populateData);
    }

    public void loadAnalyticsSync(int userId) {
        try {
            AppContext context = appContext != null ? appContext : AppContext.getInstance();
            if (this.asyncLoader == null) {
                this.asyncLoader = new AsyncLoader(context.getAppExecutor(), loadingPane, errorPane, contentPane, () -> active);
            }
            asyncLoader.loadSync(() -> context.getAnalyticsService().loadAnalytics(userId), this::populateData);
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Failed sync load for progress analytics", e);
        }
    }

    @FXML
    private void onRetryClick() {
        loadAnalyticsData();
    }

    private void populateData(AnalyticsData data) {
        this.cachedData = data;

        if (data.overallStats().attemptsCount() == 0) {
            subtitleLabel.setText(Messages.ANALYTICS_SUBTITLE_EMPTY);
        } else {
            subtitleLabel.setText(Messages.ANALYTICS_SUBTITLE);
        }

        quizzesCompletedValue.setText(String.valueOf(data.overallStats().attemptsCount()));
        questionsAttemptedValue.setText(String.valueOf(data.overallStats().questionsAnswered()));

        if (data.overallStats().attemptsCount() > 0) {
            averageScoreValue.setText(DisplayFormat.percent(data.overallStats().averageScore()));
            bestScoreValue.setText(DisplayFormat.percent(data.overallStats().bestScore()));
        } else {
            averageScoreValue.setText("—");
            bestScoreValue.setText("—");
        }

        renderScoreHistory(currentRange);
        renderSubjectPerformance(data.rankedSubjects());

        if (data.strongest().isPresent() && data.weakest().isPresent()) {
            twoCalloutsBox.setVisible(true);
            twoCalloutsBox.setManaged(true);
            insufficientDataCard.setVisible(false);
            insufficientDataCard.setManaged(false);

            SubjectRank strongest = data.strongest().get();
            strongestTitleLabel.setText(String.format(Messages.ANALYTICS_STRONGEST_CALLOUT, strongest.name(), DisplayFormat.percent(strongest.accuracyPercent())));
            strongestDetailLabel.setText(String.format(Messages.ANALYTICS_CALLOUT_COUNT, strongest.correct(), strongest.answered()));

            SubjectRank weakest = data.weakest().get();
            needsWorkTitleLabel.setText(String.format(Messages.ANALYTICS_NEEDS_WORK_CALLOUT, weakest.name(), DisplayFormat.percent(weakest.accuracyPercent())));
            needsWorkDetailLabel.setText(String.format(Messages.ANALYTICS_CALLOUT_COUNT, weakest.correct(), weakest.answered()));
        } else {
            twoCalloutsBox.setVisible(false);
            twoCalloutsBox.setManaged(false);
            insufficientDataCard.setVisible(true);
            insufficientDataCard.setManaged(true);
        }
    }

    @FXML
    public void onLast10Click() {
        setRange(ScoreRange.LAST_10);
    }

    @FXML
    public void onLast30Click() {
        setRange(ScoreRange.LAST_30);
    }

    @FXML
    public void onAllClick() {
        setRange(ScoreRange.ALL);
    }

    private void setRange(ScoreRange range) {
        this.currentRange = range;
        btnLast10.getStyleClass().remove("segmented-btn-selected");
        btnLast30.getStyleClass().remove("segmented-btn-selected");
        btnAll.getStyleClass().remove("segmented-btn-selected");

        if (range == ScoreRange.LAST_10) {
            btnLast10.getStyleClass().add("segmented-btn-selected");
        } else if (range == ScoreRange.LAST_30) {
            btnLast30.getStyleClass().add("segmented-btn-selected");
        } else {
            btnAll.getStyleClass().add("segmented-btn-selected");
        }

        if (cachedData != null) {
            renderScoreHistory(range);
        }
    }

    private void renderScoreHistory(ScoreRange range) {
        if (cachedData == null) {
            return;
        }

        List<SequencedScorePoint> allPoints = cachedData.scorePoints();
        List<SequencedScorePoint> slice = range.apply(allPoints);

        if (slice.size() < 2) {
            chartPlaceholderBox.setVisible(true);
            chartPlaceholderBox.setManaged(true);
            scoreLineChart.setVisible(false);
            scoreLineChart.setManaged(false);
            averageGuidelineLabel.setText("");
            bestInSliceLabel.setText("");
            return;
        }

        chartPlaceholderBox.setVisible(false);
        chartPlaceholderBox.setManaged(false);
        scoreLineChart.setVisible(true);
        scoreLineChart.setManaged(true);

        scoreLineChart.getData().clear();

        int minSeq = slice.get(0).sequenceNumber();
        int maxSeq = slice.get(slice.size() - 1).sequenceNumber();
        this.activeMinSeq = minSeq;
        this.activeMaxSeq = maxSeq;
        int span = maxSeq - minSeq;
        if (span <= 10) {
            this.activeStep = 2;
        } else if (span <= 30) {
            this.activeStep = 5;
        } else if (span <= 70) {
            this.activeStep = 10;
        } else {
            this.activeStep = 20;
        }
        xAxis.setLowerBound(minSeq);
        xAxis.setUpperBound(maxSeq);
        xAxis.setTickUnit(1);

        Optional<SequencedScorePoint> bestOpt = ScoreRange.findBest(slice);
        if (bestOpt.isPresent()) {
            bestInSliceLabel.setText(String.format(Messages.ANALYTICS_BEST_IN_SLICE, DisplayFormat.percent(bestOpt.get().scorePercent())));
        } else {
            bestInSliceLabel.setText("");
        }

        if (cachedData.allTimeAverage().isPresent()) {
            averageGuidelineLabel.setText(String.format(Messages.ANALYTICS_AVERAGE_GUIDELINE, DisplayFormat.percent(cachedData.allTimeAverage().getAsDouble())));
            double avgVal = cachedData.allTimeAverage().getAsDouble();

            XYChart.Series<Number, Number> avgSeries = new XYChart.Series<>();
            avgSeries.getData().add(new XYChart.Data<>(minSeq, avgVal));
            avgSeries.getData().add(new XYChart.Data<>(maxSeq, avgVal));
            scoreLineChart.getData().add(avgSeries);

            if (avgSeries.getNode() != null) {
                avgSeries.getNode().getStyleClass().add("chart-average-line");
            }
            for (XYChart.Data<Number, Number> d : avgSeries.getData()) {
                if (d.getNode() != null) {
                    d.getNode().getStyleClass().add("chart-average-symbol");
                }
            }
        } else {
            averageGuidelineLabel.setText("");
        }

        XYChart.Series<Number, Number> scoreSeries = new XYChart.Series<>();
        for (SequencedScorePoint pt : slice) {
            XYChart.Data<Number, Number> d = new XYChart.Data<>(pt.sequenceNumber(), pt.scorePercent());
            scoreSeries.getData().add(d);
        }
        scoreLineChart.getData().add(scoreSeries);

        Platform.runLater(() -> {
            for (int i = 0; i < scoreSeries.getData().size(); i++) {
                XYChart.Data<Number, Number> d = scoreSeries.getData().get(i);
                SequencedScorePoint pt = slice.get(i);
                if (d.getNode() != null) {
                    if (bestOpt.isPresent() && bestOpt.get().sequenceNumber() == pt.sequenceNumber()) {
                        d.getNode().getStyleClass().add("chart-point-best");
                    }
                    Tooltip tooltip = new Tooltip(String.format(
                            Messages.ANALYTICS_TOOLTIP_FORMAT,
                            pt.sequenceNumber(),
                            TimeUtil.formatDateShort(pt.submittedAt()),
                            DisplayFormat.percent(pt.scorePercent())
                    ));
                    Tooltip.install(d.getNode(), tooltip);
                }
            }
        });
    }

    private void renderSubjectPerformance(List<SubjectRank> ranked) {
        if (subjectListContainer == null) {
            return;
        }
        subjectListContainer.getChildren().clear();

        subjectPerformanceSub.setText(String.format(Messages.ANALYTICS_SUBJECT_PERFORMANCE_SUB, ranked != null ? ranked.size() : 0));

        if (ranked == null) {
            return;
        }

        for (int i = 0; i < ranked.size(); i++) {
            SubjectRank item = ranked.get(i);
            VBox row = new VBox(6.0);

            HBox topRow = new HBox(8.0);
            topRow.setAlignment(Pos.CENTER_LEFT);

            Label idxLabel = new Label(String.format("%02d", i + 1));
            idxLabel.getStyleClass().addAll("label-mono-sm", "text-muted");
            topRow.getChildren().add(idxLabel);

            Label nameLabel = new Label(item.name());
            nameLabel.getStyleClass().add("body-md");
            nameLabel.setMinWidth(Region.USE_PREF_SIZE);
            topRow.getChildren().add(nameLabel);

            if (SubjectRanking.TAG_STRONGEST.equals(item.tag())) {
                Label tag = new Label(SubjectRanking.TAG_STRONGEST);
                tag.getStyleClass().addAll("pill-tag", "tag-strongest");
                topRow.getChildren().add(tag);
            } else if (SubjectRanking.TAG_NEEDS_WORK.equals(item.tag())) {
                Label tag = new Label(SubjectRanking.TAG_NEEDS_WORK);
                tag.getStyleClass().addAll("pill-tag", "tag-needs-work");
                topRow.getChildren().add(tag);
            }

            Region spacer = new Region();
            HBox.setHgrow(spacer, Priority.ALWAYS);
            topRow.getChildren().add(spacer);

            Label statLabel = new Label();
            statLabel.getStyleClass().add("label-mono-sm");
            statLabel.setMinWidth(Region.USE_PREF_SIZE);
            if (!item.isAttempted()) {
                statLabel.setText(Messages.ANALYTICS_NOT_ATTEMPTED);
                statLabel.getStyleClass().add("text-muted");
            } else {
                statLabel.setText(DisplayFormat.percent(item.accuracyPercent())
                        + "   " + String.format(Messages.ANALYTICS_ANSWERED_SUMMARY, item.correct(), item.answered()));
            }
            topRow.getChildren().add(statLabel);

            StackPane track = new StackPane();
            track.getStyleClass().add("analytics-subject-bar-track");
            track.setMinHeight(6.0);
            track.setPrefHeight(6.0);
            track.setMaxHeight(6.0);
            track.setAlignment(Pos.CENTER_LEFT);

            if (item.isAttempted()) {
                Region bar = new Region();
                bar.setMinHeight(6.0);
                bar.setPrefHeight(6.0);
                bar.setMaxHeight(6.0);
                if (SubjectRanking.TAG_STRONGEST.equals(item.tag())) {
                    bar.getStyleClass().add("analytics-subject-bar-lime");
                } else if (SubjectRanking.TAG_NEEDS_WORK.equals(item.tag())) {
                    bar.getStyleClass().add("analytics-subject-bar-vermilion");
                } else {
                    bar.getStyleClass().add("analytics-subject-bar-ink");
                }
                double fraction = Math.min(1.0, Math.max(0.0, item.accuracyPercent() / 100.0));
                bar.prefWidthProperty().bind(track.widthProperty().multiply(fraction));
                track.getChildren().add(bar);
            }

            row.getChildren().addAll(topRow, track);
            subjectListContainer.getChildren().add(row);
        }
    }
}
