package com.ndagani.agrovet.pos;

import com.ndagani.agrovet.pos.config.PosConfig;
import com.ndagani.agrovet.pos.navigation.SceneManager;
import javafx.application.Application;
import javafx.stage.Stage;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;

public class PosApp extends Application {

    private AnnotationConfigApplicationContext context;

    @Override
    public void init() {
        context = new AnnotationConfigApplicationContext(PosConfig.class);
    }

    @Override
    public void start(Stage primaryStage) {
        SceneManager sceneManager = context.getBean(SceneManager.class);
        sceneManager.showLogin(primaryStage);
    }

    @Override
    public void stop() {
        if (context != null) {
            context.close();
        }
    }

    public static void main(String[] args) {
        launch(args);
    }
}
