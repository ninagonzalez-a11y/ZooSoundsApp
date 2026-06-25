package ph.edu.dlsu.lbycpob.zooapp.view;

// ==================== VIEW CLASSES ====================

import javafx.scene.layout.*;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import ph.edu.dlsu.lbycpob.zooapp.model.animals.Animal;

import java.net.URL;

// Custom ph.edu.dlsu.lbycpob.zooapp.view components
public class AnimalCardView extends VBox {
    private Animal animal;
    private ImageView imageView;
    private Label nameLabel;
    private Label speciesLabel;
    private Label soundLabel;
    private Button playButton;
    private Button loopButton;
    private Button stopButton;

    public AnimalCardView(Animal animal) {
        this.animal = animal;
        initializeComponents();
        setupLayout();
        setupStyling();
    }

    private void initializeComponents() {
        // Image ph.edu.dlsu.lbycpob.zooapp.view
        imageView = new ImageView();
        imageView.setFitWidth(140);
        imag eView.setFitHeight(140);
        imageView.setPreserveRatio(true);

        // Try to load image
        loadAnimalImage();

        // Labels
        nameLabel = new Label(animal.getName());
        speciesLabel = new Label(animal.getSpecies());
        soundLabel = new Label("\"" + animal.getSound() + "\"");

        // Buttons
        playButton = new Button("Play");
        loopButton = new Button("Loop");
        stopButton = new Button("Stop");
        stopButton.setDisable(true);
    }

    private void loadAnimalImage() {
        try {
            // Try to load from resources
            URL imageUrl = getClass().getResource(animal.getImagePath());
            if (imageUrl != null) {
                Image image = new Image(imageUrl.toExternalForm());
                imageView.setImage(image);
            } else {
                // Create a placeholder
                createPlaceholderImage();
            }
        } catch (Exception e) {
            System.out.println("Could not load image for " + animal.getName() + ": " + e.getMessage());
            createPlaceholderImage();
        }
    }

    private void createPlaceholderImage() {
        // Create a simple colored rectangle as placeholder
        imageView.setStyle("-fx-background-color: linear-gradient(to bottom, #e3f2fd, #bbdefb); " +
                "-fx-background-radius: 10px; " +
                "-fx-border-color: #90caf9; " +
                "-fx-border-radius: 10px; " +
                "-fx-border-width: 2px;");
    }

    private void setupLayout() {
        setSpacing(10);
        setAlignment(Pos.CENTER);
        setPadding(new Insets(15));

        // Button container
        HBox buttonBox = new HBox(5);
        buttonBox.setAlignment(Pos.CENTER);
        buttonBox.getChildren().addAll(playButton, loopButton);

        getChildren().addAll(imageView, nameLabel, speciesLabel, soundLabel, buttonBox, stopButton);
    }

    private void setupStyling() {
        getStyleClass().add("animal-card");
        nameLabel.getStyleClass().add("animal-name");
        speciesLabel.getStyleClass().add("animal-species");
        soundLabel.getStyleClass().add("animal-sound");
        playButton.getStyleClass().add("play-button");
        loopButton.getStyleClass().add("loop-button");
        stopButton.getStyleClass().add("stop-button");
    }

    public Button getPlayButton() { return playButton; }
    public Button getLoopButton() { return loopButton; }
    public Button getStopButton() { return stopButton; }
    public Animal getAnimal() { return animal; }
}