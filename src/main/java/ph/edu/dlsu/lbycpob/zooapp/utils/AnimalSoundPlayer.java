package ph.edu.dlsu.lbycpob.zooapp.utils;

// Robust audio player implementation with JavaFX MediaPlayer
import javafx.scene.media.Media;
import javafx.scene.media.MediaPlayer;
import javafx.scene.media.MediaException;
import javafx.util.Duration;
import javafx.application.Platform;

import java.io.File;
import java.net.URL;

public class AnimalSoundPlayer extends AudioPlayer {
    private MediaPlayer mediaPlayer;
    private Media media;
    private boolean isCurrentlyPlaying = false;

    public AnimalSoundPlayer(String audioFilePath) {
        super(audioFilePath);
        Platform.runLater(this::initializePlayer);
    }

    @Override
    protected void initializePlayer() {
        try {
            // Try multiple loading strategies
            media = loadMediaFromPath(audioFilePath);

            if (media != null) {
                mediaPlayer = new MediaPlayer(media);
                setupMediaPlayer();
                isLoaded = true;
                System.out.println("Successfully loaded audio: " + audioFilePath);
            } else {
                loadError = "Could not locate audio file: " + audioFilePath;
                System.err.println(loadError);
            }

        } catch (MediaException e) {
            loadError = "Media format not supported: " + e.getMessage();
            System.err.println("Error loading audio: " + loadError);
        } catch (Exception e) {
            loadError = "Unexpected error loading audio: " + e.getMessage();
            System.err.println("Error initializing audio player: " + loadError);
        }
    }

    private Media loadMediaFromPath(String path) {
        Media loadedMedia = null;

        // Strategy 1: Load from resources
        try {
            URL resourceUrl = getClass().getResource(path);
            if (resourceUrl != null) {
                loadedMedia = new Media(resourceUrl.toExternalForm());
                System.out.println("Loaded from resources: " + path);
                return loadedMedia;
            }
        } catch (Exception e) {
            System.out.println("Failed to load from resources: " + e.getMessage());
        }

        // Strategy 2: Load from file system (relative path)
        try {
            File file = new File("src/main/resources" + path);
            if (file.exists()) {
                loadedMedia = new Media(file.toURI().toString());
                System.out.println("Loaded from file system: " + file.getAbsolutePath());
                return loadedMedia;
            }
        } catch (Exception e) {
            System.out.println("Failed to load from file system: " + e.getMessage());
        }

        // Strategy 3: Load from current directory
        try {
            File file = new File("." + path);
            if (file.exists()) {
                loadedMedia = new Media(file.toURI().toString());
                System.out.println("Loaded from current directory: " + file.getAbsolutePath());
                return loadedMedia;
            }
        } catch (Exception e) {
            System.out.println("Failed to load from current directory: " + e.getMessage());
        }

        // Strategy 4: Generate a test tone (fallback)
        try {
            loadedMedia = generateTestTone();
            System.out.println("Using generated test tone for: " + path);
            return loadedMedia;
        } catch (Exception e) {
            System.out.println("Failed to generate test tone: " + e.getMessage());
        }

        return null;
    }

    private Media generateTestTone() {
        // Create a simple test tone file or use a data URI
        // For demo purposes, we'll use a short beep sound data URI
        String testToneDataUri = "data:audio/wav;base64,UklGRnoGAABXQVZFZm10IBAAAAABAAEAQB8AAEAfAAABAAgAZGF0YQoGAACBhYqFbF1fdJivrJBhNjVgodDbq2EcBj+a2/LDciUFLIHO8tiJNwgZaLvt559NEAxQp+PwtmMcBjiR1/LMeSwFJHfH8N2QQAoUXrTp66hVFApGn+DyvmEZBC2ByvLCcygELPfF8NyQQAkUXrTp66hVFApGn+DyvmEZBC2ByvLCcygELPfF8NyQQAkUXrTp66hVFApGn+DyvmEZBC2ByvLCcygELPfF8NyQQAkUXrTp66hVFApGn+DyvmEZBC2ByvLCcygELPfF8NyQQAkUXrTp66hVFApGn+DyvmEZBC2ByvLCcygELPfF8NyQQAkUXrTp66hVFApGn+DyvmEZBC2ByvLCcygELPfF8NyQQAkUXrTp66hVFApGn+DyvmEZBC2ByvLCcygELPfF8NyQQAkUXrTp66hVFApGn+DyvmEZBC2ByvLCcygELA==";

        // For a real implementation, you might want to generate actual audio data
        // or use a default sound file. For now, we'll return null to indicate fallback failed
        return null;
    }

    private void setupMediaPlayer() {
        if (mediaPlayer == null) return;

        // Set up event handlers
        mediaPlayer.setOnReady(() -> {
            System.out.println("Media player ready for: " + audioFilePath);
            applyVolume();
            applyLooping();
        });

        mediaPlayer.setOnEndOfMedia(() -> {
            isCurrentlyPlaying = false;
            if (isLooping) {
                mediaPlayer.seek(Duration.ZERO);
                mediaPlayer.play();
                isCurrentlyPlaying = true;
            }
        });

        mediaPlayer.setOnError(() -> {
            MediaException error = mediaPlayer.getError();
            loadError = "Playback error: " + (error != null ? error.getMessage() : "Unknown error");
            System.err.println(loadError);
            isCurrentlyPlaying = false;
        });

        mediaPlayer.setOnPlaying(() -> isCurrentlyPlaying = true);
        mediaPlayer.setOnPaused(() -> isCurrentlyPlaying = false);
        mediaPlayer.setOnStopped(() -> isCurrentlyPlaying = false);
    }

    @Override
    protected void applyVolume() {
        if (mediaPlayer != null) {
            mediaPlayer.setVolume(volume);
        }
    }

    @Override
    protected void applyLooping() {
        // Looping is handled in the onEndOfMedia event
    }

    @Override
    public void play() {
        if (mediaPlayer != null && isLoaded) {
            try {
                mediaPlayer.play();
                System.out.println("Playing: " + audioFilePath + " at volume: " + volume);
            } catch (Exception e) {
                System.err.println("Error playing audio: " + e.getMessage());
            }
        } else {
            System.out.println("Cannot play - audio not loaded: " + audioFilePath);
        }
    }

    @Override
    public void stop() {
        if (mediaPlayer != null) {
            try {
                mediaPlayer.stop();
                isCurrentlyPlaying = false;
                System.out.println("Stopped: " + audioFilePath);
            } catch (Exception e) {
                System.err.println("Error stopping audio: " + e.getMessage());
            }
        }
    }

    @Override
    public void loop() {
        setLooping(true);
        play();
        System.out.println("Looping: " + audioFilePath);
    }

    @Override
    public boolean isPlaying() {
        return isCurrentlyPlaying && mediaPlayer != null &&
                mediaPlayer.getStatus() == MediaPlayer.Status.PLAYING;
    }

    @Override
    public void dispose() {
        if (mediaPlayer != null) {
            try {
                mediaPlayer.stop();
                mediaPlayer.dispose();
            } catch (Exception e) {
                System.err.println("Error disposing media player: " + e.getMessage());
            }
        }
    }

    @Override
    protected void disposePlayer() {
        dispose();
    }
}

