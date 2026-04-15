package com.dodo;
import com.dodo.service.DodoService;
import javafx.scene.image.Image;
import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Stage;
import java.awt.*;

public class App extends Application {

    private final DodoService dodoService;

    public App() {
        this.dodoService = new DodoService();
    }

    @Override
    public void start(Stage stage) {
        dodoService.start(stage);
    }

    public static void main(String[] args) {
        launch(args);
    }
}
