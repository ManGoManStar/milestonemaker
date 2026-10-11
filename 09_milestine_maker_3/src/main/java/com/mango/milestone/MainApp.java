package com.mango.milestone;

import com.mango.milestone.ui.MainViewController;
import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.layout.BorderPane;
import javafx.stage.Stage;

public class MainApp extends Application {
    @Override
    public void start(Stage primaryStage) {
        primaryStage.setTitle("모두의 이정표 (Milestone Maker) - 문서(PDF) 기반 AI 일정 수립");
        MainViewController controller = new MainViewController(primaryStage);
        BorderPane root = controller.createRootView();
        Scene scene = new Scene(root, 1080, 720);
        primaryStage.setScene(scene);
        primaryStage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
