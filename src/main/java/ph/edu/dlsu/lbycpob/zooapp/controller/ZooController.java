package ph.edu.dlsu.lbycpob.zooapp.controller;

// ==================== CONTROLLER CLASS ====================

import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.scene.Parent;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.VBox;
import ph.edu.dlsu.lbycpob.zooapp.model.ZooModel;
import ph.edu.dlsu.lbycpob.zooapp.model.animals.Animal;
import ph.edu.dlsu.lbycpob.zooapp.utils.AudioPlayable;
import ph.edu.dlsu.lbycpob.zooapp.utils.SoundLoadCallback;
import ph.edu.dlsu.lbycpob.zooapp.view.AnimalCardView;
import ph.edu.dlsu.lbycpob.zooapp.view.ControlPanelView;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.Map;

public class ZooController {
    private final ZooModel zooModel;
    private BorderPane mainView;
    private GridPane animalGrid;
    private ControlPanelView controlPanel;
    private final Map<Animal, AnimalCardView> animalCards;
    private final Map<Animal, AudioPlayable> activeAnimalSounds;

    public ZooController() {
        zooModel = new ZooModel();
        animalCards = new HashMap<>();
        activeAnimalSounds = new HashMap<>();
        initializeView();
        setupEventHandlers();
        updateStatusLabels();
    }

    private void initializeView() {
        mainView = new BorderPane();

        // Header
        VBox header = createHeader();
        mainView.setTop(header);

        // Center - Animal grid
        createAnimalGrid();
        ScrollPane scrollPane = new ScrollPane(animalGrid);
        scrollPane.setFitToWidth(true);
        scrollPane.getStyleClass().add("main-content");
        mainView.setCenter(scrollPane);

        // Right - Control panel
        controlPanel = new ControlPanelView();
        mainView.setRight(controlPanel);
    }

    private VBox createHeader() {
        VBox header = new VBox(10);
        header.setPadding(new Insets(20));
        header.getStyleClass().add("header-section");

        Label titleLabel = new Label("LBYCPOB Zoo Sounds");
        titleLabel.getStyleClass().add("title");

        Label subtitleLabel = new Label("Click on cards and play their sounds to create amazing mixes!");
        subtitleLabel.getStyleClass().add("subtitle");

        header.getChildren().addAll(titleLabel, subtitleLabel);
        return header;
    }

    private void createAnimalGrid() {
        animalGrid = new GridPane();
        animalGrid.setHgap(20);
        animalGrid.setVgap(20);
        animalGrid.setPadding(new Insets(20));
        animalGrid.getStyleClass().add("animal-grid");

        java.util.List<Animal> animals = zooModel.getAnimals();
        int col = 0, row = 0;

        for (Animal animal : animals) {
            AnimalCardView cardView = new AnimalCardView(animal);
            animalCards.put(animal, cardView);
            animalGrid.add(cardView, col, row);

            setupAnimalCardHandlers(cardView);

            col++;
            if (col > 2) {
                col = 0;
                row++;
            }
        }
    }

    private void setupAnimalCardHandlers(AnimalCardView cardView) {
        Animal animal = cardView.getAnimal();

        cardView.getPlayButton().setOnAction(e -> {
            logMessage("Playing " + animal.getName() + "'s sound...");
            zooModel.playAnimalSound(animal, new SoundLoadCallback() {
                @Override
                public void onSoundLoaded(AudioPlayable player) {
                    Platform.runLater(() -> {
                        activeAnimalSounds.put(animal, player);
                        cardView.getStopButton().setDisable(false);
                        updateStatusLabels();
                        logMessage("INFO: " + animal.getName() + " sound loaded and playing");
                        animal.displayInfo();
                    });
                }

                @Override
                public void onSoundLoadFailed(String error) {
                    Platform.runLater(() -> logMessage("ERROR: Failed to load " + animal.getName() + " sound: " + error));
                }
            });
        });

        cardView.getLoopButton().setOnAction(e -> {
            logMessage("Looping " + animal.getName() + "'s sound...");
            zooModel.loopAnimalSound(animal, new SoundLoadCallback() {
                @Override
                public void onSoundLoaded(AudioPlayable player) {
                    Platform.runLater(() -> {
                        activeAnimalSounds.put(animal, player);
                        cardView.getStopButton().setDisable(false);
                        updateStatusLabels();
                        logMessage("LOOP: " + animal.getName() + " sound loaded and looping");
                    });
                }

                @Override
                public void onSoundLoadFailed(String error) {
                    Platform.runLater(() -> logMessage("ERROR: Failed to loop " + animal.getName() + " sound: " + error));
                }
            });
        });

        cardView.getStopButton().setOnAction(e -> {
            AudioPlayable player = activeAnimalSounds.get(animal);
            if (player != null) {
                zooModel.getSoundMixer().removeSound(player);
                activeAnimalSounds.remove(animal);
                cardView.getStopButton().setDisable(true);
                updateStatusLabels();
                logMessage("INFO: Stopped " + animal.getName() + " sound");
            }
        });
    }

    private void setupEventHandlers() {
        // Master volume slider
        controlPanel.getMasterVolumeSlider().valueProperty().addListener((obs, oldVal, newVal) -> {
            double volume = newVal.doubleValue() / 100.0;
            zooModel.getSoundMixer().setMasterVolume(volume);
            controlPanel.getVolumeLabel().setText(String.format("%.0f%%", newVal.doubleValue()));
            logMessage("SOUND: Master volume set to " + String.format("%.0f%%", newVal.doubleValue()));
        });

        // Stop all button
        controlPanel.getStopAllButton().setOnAction(e -> {
            zooModel.getSoundMixer().stopAll();
            activeAnimalSounds.clear();

            // Disable all stop buttons
            for (AnimalCardView cardView : animalCards.values()) {
                cardView.getStopButton().setDisable(true);
            }

            updateStatusLabels();
            logMessage("INFO: All sounds stopped");
        });

        // Play all button
        controlPanel.getPlayAllButton().setOnAction(e -> {
            zooModel.getSoundMixer().playAll();
            logMessage("INFO: Playing all active sounds");
        });
    }

    private void updateStatusLabels() {
        Platform.runLater(() -> {
            int activeCount = zooModel.getSoundMixer().getActiveSoundCount();
            int playingCount = zooModel.getSoundMixer().getPlayingSoundCount();

            controlPanel.getActiveSoundsLabel().setText("Active Sounds: " + activeCount);
            controlPanel.getPlayingSoundsLabel().setText("Playing Sounds: " + playingCount);
        });
    }

    private void logMessage(String message) {
        Platform.runLater(() -> {
            String timestamp = LocalTime.now().format(DateTimeFormatter.ofPattern("HH:mm:ss"));
            String logEntry = "[" + timestamp + "] " + message + "\n";
            controlPanel.getLogArea().appendText(logEntry);

            // Auto-scroll to bottom
            controlPanel.getLogArea().setScrollTop(Double.MAX_VALUE);
        });
    }

    public Parent getView() {
        return mainView;
    }

    public void cleanup() {
        logMessage("INFO: Cleaning up resources...");
        zooModel.cleanup();
    }
}
