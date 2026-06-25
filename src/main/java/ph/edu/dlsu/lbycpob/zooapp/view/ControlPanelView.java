package ph.edu.dlsu.lbycpob.zooapp.view;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

public class ControlPanelView extends VBox {
    private Slider masterVolumeSlider;
    private Label volumeLabel;
    private Label activeSoundsLabel;
    private Label playingSoundsLabel;
    private Button stopAllButton;
    private Button playAllButton;
    private TextArea logArea;

    public ControlPanelView() {
        initializeComponents();
        setupLayout();
        setupStyling();
    }

    private void initializeComponents() {
        masterVolumeSlider = new Slider(0, 100, 100);
        volumeLabel = new Label("100%");
        activeSoundsLabel = new Label("Active Sounds: 0");
        playingSoundsLabel = new Label("Playing Sounds: 0");
        stopAllButton = new Button("Stop All");
        playAllButton = new Button("Play All");
        logArea = new TextArea();
        logArea.setEditable(false);
        logArea.setPrefHeight(400);
    }

    private void setupLayout() {
        setPrefWidth(280);
        setSpacing(10);
        setPadding(new Insets(20));

        // Title
        Label titleLabel = new Label("Sound Controls");
        titleLabel.getStyleClass().add("section-title");

        // Volume section
        Label volumeTitle = new Label("Master Volume:");
        VBox volumeBox = new VBox(5, volumeTitle, masterVolumeSlider, volumeLabel);

        // Status section
        Label statusTitle = new Label("Status:");
        statusTitle.getStyleClass().add("section-title");
        VBox statusBox = new VBox(5, statusTitle, activeSoundsLabel, playingSoundsLabel);

        // Control buttons
        HBox buttonBox = new HBox(10, playAllButton, stopAllButton);
        buttonBox.setAlignment(Pos.CENTER);

        // Log section
        Label logTitle = new Label("Activity Log:");
        logTitle.getStyleClass().add("section-title");

        // Add separators
        Separator sep1 = new Separator();
        Separator sep2 = new Separator();
        Separator sep3 = new Separator();

        getChildren().addAll(
                titleLabel, sep1,
                volumeBox, sep2,
                statusBox,
                buttonBox, sep3,
                logTitle, logArea
        );
    }

    private void setupStyling() {
        getStyleClass().add("control-panel");
        volumeLabel.getStyleClass().add("volume-label");
        activeSoundsLabel.getStyleClass().add("info-label");
        playingSoundsLabel.getStyleClass().add("info-label");
        playAllButton.getStyleClass().add("control-button");
        stopAllButton.getStyleClass().addAll("control-button", "stop-button");
        logArea.getStyleClass().add("log-area");
    }

    // Getters for controller access
    public Slider getMasterVolumeSlider() { return masterVolumeSlider; }
    public Label getVolumeLabel() { return volumeLabel; }
    public Label getActiveSoundsLabel() { return activeSoundsLabel; }
    public Label getPlayingSoundsLabel() { return playingSoundsLabel; }
    public Button getStopAllButton() { return stopAllButton; }
    public Button getPlayAllButton() { return playAllButton; }
    public TextArea getLogArea() { return logArea; }
}