package com.prepai.controller.settings;

import com.prepai.config.AppConfig;
import com.prepai.config.AppContext;
import com.prepai.controller.BaseController;
import com.prepai.controller.shell.AppShellController;
import com.prepai.model.SettingsData;
import com.prepai.model.Theme;
import com.prepai.model.User;
import com.prepai.service.SettingsService;
import com.prepai.util.AsyncLoader;
import com.prepai.util.DisplayFormat;
import com.prepai.util.Messages;
import com.prepai.util.ThemeManager;
import com.prepai.util.ThemeSaveCoordinator;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.shape.SVGPath;

import java.util.Objects;
import java.util.logging.Level;
import java.util.logging.Logger;

public class SettingsController extends BaseController {

    private static final Logger LOGGER = Logger.getLogger(SettingsController.class.getName());

    @FXML private Label titleLabel;
    @FXML private Label subtitleLabel;

    @FXML private VBox anchorNavBox;
    @FXML private Button navProfileBtn;
    @FXML private Button navAppearanceBtn;
    @FXML private Button navAboutBtn;
    @FXML private Button navSessionBtn;

    @FXML private ScrollPane settingsScrollPane;
    @FXML private VBox contentBox;
    @FXML private VBox loadingBox;
    @FXML private Label loadingLabel;
    @FXML private VBox errorBox;
    @FXML private Label errorLabel;
    @FXML private Button retryLoadBtn;

    @FXML private VBox sectionsBox;

    @FXML private VBox profileSection;
    @FXML private Label profileHeaderLabel;
    @FXML private Label profileNameTitle;
    @FXML private Label profileNameValue;
    @FXML private Label profileEmailTitle;
    @FXML private Label profileEmailValue;
    @FXML private Label profileMemberSinceTitle;
    @FXML private Label profileMemberSinceValue;

    @FXML private VBox appearanceSection;
    @FXML private Label appearanceHeaderLabel;
    @FXML private Label themeLabel;
    @FXML private HBox saveErrorBox;
    @FXML private Label saveErrorLabel;
    @FXML private Button retrySaveBtn;
    @FXML private VBox lightCardBox;
    @FXML private Label lightOptionLabel;
    @FXML private SVGPath lightCheckIcon;
    @FXML private VBox darkCardBox;
    @FXML private Label darkOptionLabel;
    @FXML private SVGPath darkCheckIcon;
    @FXML private Label themeHelperLabel;

    @FXML private VBox aboutSection;
    @FXML private Label aboutHeaderLabel;
    @FXML private Label aboutAppNameLabel;
    @FXML private Label aboutVersionLabel;
    @FXML private Label aboutTaglineLabel;
    @FXML private Label aboutTechStackLabel;
    @FXML private Label aboutStorageLabel;
    @FXML private Label aboutAiPlannedLabel;

    @FXML private VBox sessionSection;
    @FXML private Label sessionHeaderLabel;
    @FXML private Button logoutButton;
    @FXML private Label logoutSubtextLabel;

    private AppShellController appShellController;
    private AsyncLoader asyncLoader;
    private DisplayFormat displayFormat = DisplayFormat.getDefault();
    private volatile boolean active = true;

    private ThemeSaveCoordinator themeSaveCoordinator;
    private Theme currentSelectedTheme = Theme.LIGHT;
    private int currentUserId = 0;

    public void setAppShellController(AppShellController appShellController) {
        this.appShellController = appShellController;
    }

    @Override
    public void onInit() {
        this.active = true;
        AppContext context = appContext != null ? appContext : AppContext.getInstance();
        this.asyncLoader = new AsyncLoader(context.getAppExecutor(), loadingBox, errorBox, sectionsBox, () -> active);

        setupStaticVisuals();
        setupKeyboardControls();
        setupCoordinator();
        loadSettingsData();
    }

    public void onDeactivate() {
        this.active = false;
    }

    private void setupStaticVisuals() {
        titleLabel.setText(Messages.SETTINGS_TITLE);
        subtitleLabel.setText(Messages.SETTINGS_SUBTITLE);

        navProfileBtn.setText("01. " + Messages.SETTINGS_NAV_PROFILE.toUpperCase());
        navAppearanceBtn.setText("02. " + Messages.SETTINGS_NAV_APPEARANCE.toUpperCase());
        navAboutBtn.setText("03. " + Messages.SETTINGS_NAV_ABOUT.toUpperCase());
        navSessionBtn.setText("04. " + Messages.SETTINGS_NAV_SESSION.toUpperCase());

        profileHeaderLabel.setText(Messages.SETTINGS_NAV_PROFILE);
        profileNameTitle.setText(Messages.SETTINGS_PROFILE_NAME);
        profileEmailTitle.setText(Messages.SETTINGS_PROFILE_EMAIL);
        profileMemberSinceTitle.setText(Messages.SETTINGS_PROFILE_MEMBER_SINCE);

        appearanceHeaderLabel.setText(Messages.SETTINGS_NAV_APPEARANCE);
        themeLabel.setText(Messages.SETTINGS_THEME_LABEL);
        lightOptionLabel.setText(Messages.SETTINGS_THEME_LIGHT);
        darkOptionLabel.setText(Messages.SETTINGS_THEME_DARK);
        themeHelperLabel.setText(Messages.SETTINGS_THEME_HELPER);

        saveErrorLabel.setText(Messages.SETTINGS_SAVE_ERROR);
        retrySaveBtn.setText(Messages.TRY_AGAIN);

        aboutHeaderLabel.setText(Messages.SETTINGS_NAV_ABOUT);
        aboutAppNameLabel.setText(AppConfig.APP_NAME);
        aboutVersionLabel.setText(String.format(Messages.SETTINGS_ABOUT_VERSION, AppConfig.VERSION));
        aboutTaglineLabel.setText(AppConfig.APP_SUBTITLE);
        aboutTechStackLabel.setText(Messages.SETTINGS_ABOUT_TECH_STACK);
        aboutStorageLabel.setText(Messages.SETTINGS_ABOUT_STORAGE);
        aboutAiPlannedLabel.setText(Messages.SETTINGS_ABOUT_AI_PLANNED);

        sessionHeaderLabel.setText(Messages.SETTINGS_NAV_SESSION);
        logoutButton.setText(Messages.SETTINGS_LOGOUT_BUTTON);
        logoutSubtextLabel.setText(Messages.SETTINGS_LOGOUT_SUBTEXT);

        loadingLabel.setText(Messages.SETTINGS_LOADING);
        errorLabel.setText(Messages.DATA_LOAD_ERROR);
        retryLoadBtn.setText(Messages.TRY_AGAIN);
    }

    private void setupKeyboardControls() {
        lightCardBox.setOnKeyPressed(event -> handleCardKeyPress(event, Theme.LIGHT));
        darkCardBox.setOnKeyPressed(event -> handleCardKeyPress(event, Theme.DARK));
    }

    private void handleCardKeyPress(KeyEvent event, Theme cardTheme) {
        if (event.getCode() == KeyCode.ENTER || event.getCode() == KeyCode.SPACE) {
            selectTheme(cardTheme);
            event.consume();
        } else if (event.getCode() == KeyCode.RIGHT || event.getCode() == KeyCode.DOWN) {
            if (cardTheme == Theme.LIGHT) {
                darkCardBox.requestFocus();
                event.consume();
            }
        } else if (event.getCode() == KeyCode.LEFT || event.getCode() == KeyCode.UP) {
            if (cardTheme == Theme.DARK) {
                lightCardBox.requestFocus();
                event.consume();
            }
        }
    }

    private void setupCoordinator() {
        AppContext context = appContext != null ? appContext : AppContext.getInstance();
        SettingsService service = context.getSettingsService();

        this.themeSaveCoordinator = new ThemeSaveCoordinator(
                (userId, theme) -> service.saveTheme(userId, theme),
                context.getAppExecutor().getExecutorService(),
                new ThemeSaveCoordinator.ThemeSaveListener() {
                    @Override
                    public void onSaveSuccess(Theme savedTheme) {
                        Platform.runLater(() -> {
                            if (active && saveErrorBox != null) {
                                saveErrorBox.setVisible(false);
                                saveErrorBox.setManaged(false);
                            }
                        });
                    }

                    @Override
                    public void onSaveFailure(Theme attemptedTheme, Throwable error) {
                        Platform.runLater(() -> {
                            if (active && saveErrorBox != null) {
                                saveErrorBox.setVisible(true);
                                saveErrorBox.setManaged(true);
                            }
                        });
                    }
                }
        );
    }

    public void loadSettingsData() {
        AppContext context = appContext != null ? appContext : AppContext.getInstance();
        User currentUser = context.getSessionManager() != null ? context.getSessionManager().getCurrentUser() : null;

        if (currentUser == null) {
            if (AppConfig.isDevMode()) {
                currentUserId = 1;
                populateFromData(new SettingsData("Demo User", "demo@example.com", "2026-10-01T10:00:00Z", Theme.LIGHT));
            }
            return;
        }

        currentUserId = currentUser.getId();
        if (this.asyncLoader == null) {
            this.asyncLoader = new AsyncLoader(context.getAppExecutor(), loadingBox, errorBox, sectionsBox, () -> active);
        }
        asyncLoader.load(
                () -> context.getSettingsService().load(currentUserId),
                this::populateFromData
        );
    }

    public void loadSync(int userId) {
        this.currentUserId = userId;
        AppContext context = appContext != null ? appContext : AppContext.getInstance();
        if (this.asyncLoader == null) {
            this.asyncLoader = new AsyncLoader(context.getAppExecutor(), loadingBox, errorBox, sectionsBox, () -> active);
        }
        asyncLoader.loadSync(
                () -> context.getSettingsService().load(userId),
                this::populateFromData
        );
    }

    public void populateFromData(SettingsData data) {
        if (data == null) return;
        profileNameValue.setText(data.fullName());
        profileEmailValue.setText(data.email());
        profileMemberSinceValue.setText(displayFormat.fullDate(data.createdAt()));
        updateThemeSelectionUi(data.theme());
    }

    private void updateThemeSelectionUi(Theme theme) {
        this.currentSelectedTheme = theme;
        if (theme == Theme.DARK) {
            lightCardBox.getStyleClass().remove("selected");
            lightCheckIcon.setVisible(false);

            if (!darkCardBox.getStyleClass().contains("selected")) {
                darkCardBox.getStyleClass().add("selected");
            }
            darkCheckIcon.setVisible(true);
        } else {
            darkCardBox.getStyleClass().remove("selected");
            darkCheckIcon.setVisible(false);

            if (!lightCardBox.getStyleClass().contains("selected")) {
                lightCardBox.getStyleClass().add("selected");
            }
            lightCheckIcon.setVisible(true);
        }
    }

    private void selectTheme(Theme theme) {
        updateThemeSelectionUi(theme);

        if (settingsScrollPane != null && settingsScrollPane.getScene() != null) {
            ThemeManager.setTheme(settingsScrollPane.getScene(), theme);
        }

        if (currentUserId > 0 && themeSaveCoordinator != null) {
            themeSaveCoordinator.requestSave(currentUserId, theme);
        }
    }

    @FXML
    public void onLightCardClick() {
        selectTheme(Theme.LIGHT);
    }

    @FXML
    public void onDarkCardClick() {
        selectTheme(Theme.DARK);
    }

    @FXML
    public void onRetrySaveClick() {
        if (themeSaveCoordinator != null) {
            themeSaveCoordinator.retry();
        }
    }

    @FXML
    public void onRetryLoadClick() {
        loadSettingsData();
    }

    @FXML
    public void onAnchorProfileClick() {
        setActiveAnchor(navProfileBtn);
        scrollToNode(profileSection, 0.0);
    }

    @FXML
    public void onAnchorAppearanceClick() {
        setActiveAnchor(navAppearanceBtn);
        scrollToNode(appearanceSection, 0.33);
    }

    @FXML
    public void onAnchorAboutClick() {
        setActiveAnchor(navAboutBtn);
        scrollToNode(aboutSection, 0.66);
    }

    @FXML
    public void onAnchorSessionClick() {
        setActiveAnchor(navSessionBtn);
        scrollToNode(sessionSection, 1.0);
    }

    private void setActiveAnchor(Button activeBtn) {
        Button[] buttons = {navProfileBtn, navAppearanceBtn, navAboutBtn, navSessionBtn};
        for (Button btn : buttons) {
            if (btn == activeBtn) {
                if (!btn.getStyleClass().contains("active")) {
                    btn.getStyleClass().add("active");
                }
            } else {
                btn.getStyleClass().remove("active");
            }
        }
    }

    private void scrollToNode(VBox section, double fallbackVvalue) {
        if (settingsScrollPane == null || contentBox == null) return;
        double contentHeight = contentBox.getBoundsInLocal().getHeight();
        double viewportHeight = settingsScrollPane.getViewportBounds().getHeight();
        if (contentHeight > viewportHeight && section != null) {
            double nodeY = section.getBoundsInParent().getMinY();
            double vval = nodeY / (contentHeight - viewportHeight);
            settingsScrollPane.setVvalue(Math.max(0.0, Math.min(1.0, vval)));
        } else {
            settingsScrollPane.setVvalue(fallbackVvalue);
        }
    }

    @FXML
    public void onLogoutClick() {
        if (appShellController != null) {
            appShellController.handleLogout();
        }
    }

    public void showSaveErrorForSnapshot() {
        if (saveErrorBox != null) {
            saveErrorBox.setVisible(true);
            saveErrorBox.setManaged(true);
        }
    }
}
