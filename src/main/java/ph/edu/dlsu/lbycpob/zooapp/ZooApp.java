package ph.edu.dlsu.lbycpob.zooapp;

import ph.edu.dlsu.lbycpob.zooapp.controller.ZooController;
import javafx.application.Application;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class ZooApp extends Application {

    @Override
    public void start(Stage primaryStage) throws Exception {
        ZooController controller = new ZooController();
        Scene scene = new Scene(controller.getView(), 1200, 880);

        // Apply CSS styles
        scene.getStylesheets().add(getClass().getResource("/styles.css").toExternalForm());

        primaryStage.setTitle("LBYCPOB Zoo App");
        primaryStage.setScene(scene);
        primaryStage.setResizable(false);
        primaryStage.setOnCloseRequest(e -> controller.cleanup());
        primaryStage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}