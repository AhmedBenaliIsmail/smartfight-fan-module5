package tn.smartfight;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class Main extends Application {

    @Override
    public void start(Stage primaryStage) throws Exception {
        FXMLLoader loader = new FXMLLoader(
                getClass().getResource("/tn/smartfight/views/HomeView.fxml"));
        Scene scene = new Scene(loader.load(), 1200, 750);

        // Load global CSS
        scene.getStylesheets().add(
                getClass().getResource("/styles/darktheme.css").toExternalForm());

        primaryStage.setTitle("FightSphere AI — Fan Portal");
        primaryStage.setMinWidth(900);
        primaryStage.setMinHeight(600);
        primaryStage.setScene(scene);
        primaryStage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
