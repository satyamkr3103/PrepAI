package com.prepai.controller.mock;

import com.prepai.controller.BaseController;
import com.prepai.controller.shell.AppShellController;
import com.prepai.util.Messages;
import javafx.fxml.FXML;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.Tooltip;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;

import java.util.List;

public class MockInterviewController extends BaseController {

    @FXML private Label titleLabel;
    @FXML private Label plannedBadgeLabel;
    @FXML private Label descriptionLabel;
    @FXML private Button startInterviewButton;
    @FXML private Tooltip buttonTooltip;
    @FXML private GridPane capabilitiesGrid;

    private AppShellController appShellController;

    public void setAppShellController(AppShellController appShellController) {
        this.appShellController = appShellController;
    }

    @Override
    public void onInit() {
        titleLabel.setText(Messages.MOCK_TITLE);
        plannedBadgeLabel.setText(Messages.MOCK_BADGE);
        descriptionLabel.setText(Messages.MOCK_PARAGRAPH);
        startInterviewButton.setText(Messages.MOCK_START_BUTTON);
        buttonTooltip.setText(Messages.MOCK_BUTTON_TOOLTIP);

        populateCapabilities();
    }

    private void populateCapabilities() {
        capabilitiesGrid.getChildren().clear();

        List<String> capabilities = List.of(
                Messages.MOCK_CAP_1,
                Messages.MOCK_CAP_2,
                Messages.MOCK_CAP_3,
                Messages.MOCK_CAP_4,
                Messages.MOCK_CAP_5,
                Messages.MOCK_CAP_6,
                Messages.MOCK_CAP_7,
                Messages.MOCK_CAP_8,
                Messages.MOCK_CAP_9,
                Messages.MOCK_CAP_10
        );

        for (int i = 0; i < capabilities.size(); i++) {
            int col = i % 2;
            int row = i / 2;

            HBox card = new HBox(12.0);
            card.setAlignment(Pos.CENTER_LEFT);
            card.getStyleClass().add("mock-card");

            Label numLabel = new Label(String.format("%02d", i + 1));
            numLabel.getStyleClass().addAll("label-mono-sm", "text-muted");
            numLabel.setMinWidth(Region.USE_PREF_SIZE);

            Label textLabel = new Label(capabilities.get(i));
            textLabel.getStyleClass().add("body-sm");
            textLabel.setWrapText(true);
            HBox.setHgrow(textLabel, Priority.ALWAYS);

            Label badgeLabel = new Label(Messages.MOCK_CARD_TAG);
            badgeLabel.getStyleClass().add("mock-planned-badge");
            badgeLabel.setMinWidth(Region.USE_PREF_SIZE);

            card.getChildren().addAll(numLabel, textLabel, badgeLabel);
            capabilitiesGrid.add(card, col, row);
        }
    }
}
