package com.plantcare.plantcare;

import java.io.IOException;

import com.plantcare.plantcare.service.DataStore;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

/**
 * JavaFX App
 */
public class App extends Application {

    private static Scene scene;

    @Override
public void start(Stage stage) throws IOException {

    DataStore.load();

    scene = new Scene(loadFXML("view/plant_management"), 1000, 600);
    stage.setTitle("PlantCare");
    stage.setScene(scene);

    stage.setOnCloseRequest(event -> {
        try {
            DataStore.save();
        } catch (IOException e) {
            event.consume();
            System.out.println("Error saving data.");
        }
    });

    stage.show();
}

    // public: the side menu (SidebarController) uses it to open the other windows
    public static void setRoot(String fxml) throws IOException {
        scene.setRoot(loadFXML(fxml));
    }

    private static Parent loadFXML(String fxml) throws IOException {
        FXMLLoader fxmlLoader = new FXMLLoader(App.class.getResource(fxml + ".fxml"));
        return fxmlLoader.load();
    }

    public static void main(String[] args) {
        launch();
    }

}
