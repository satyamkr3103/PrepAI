package com.prepai.component;

import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;

public class ModalOverlay extends StackPane {

    private Runnable safeAction;

    public ModalOverlay() {
        getStyleClass().add("modal-overlay-scrim");
        setAlignment(Pos.CENTER);
        setVisible(false);
        setManaged(false);

        addEventHandler(KeyEvent.KEY_PRESSED, event -> {
            if (event.getCode() == KeyCode.ESCAPE) {
                event.consume();
                if (safeAction != null) {
                    safeAction.run();
                }
            }
        });
    }

    public void showModal(Node dialogCard, Runnable onSafeAction) {
        this.safeAction = onSafeAction;
        getChildren().clear();
        if (dialogCard != null) {
            if (dialogCard instanceof Region region) {
                region.setMaxHeight(Region.USE_PREF_SIZE);
            }
            StackPane.setAlignment(dialogCard, Pos.CENTER);
            getChildren().add(dialogCard);
        }
        setVisible(true);
        setManaged(true);
        toFront();
        requestFocus();
    }

    public void hideModal() {
        this.safeAction = null;
        getChildren().clear();
        setVisible(false);
        setManaged(false);
    }

    public boolean isOpen() {
        return isVisible();
    }
}
