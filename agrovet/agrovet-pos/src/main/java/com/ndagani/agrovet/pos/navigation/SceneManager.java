package com.ndagani.agrovet.pos.navigation;

import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;
import org.springframework.context.ConfigurableApplicationContext;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.net.URL;

@Component
public class SceneManager {

    private final ConfigurableApplicationContext applicationContext;

    public SceneManager(ConfigurableApplicationContext applicationContext) {
        this.applicationContext = applicationContext;
    }

    public void showLogin(Stage stage) {
        showStage(stage, "/fxml/login.fxml", "Ndagani Agrovet POS - Login", 420, 360);
    }

    public void showMain(Stage stage) {
        showStage(stage, "/fxml/main.fxml", "Ndagani Agrovet POS", 900, 600);
    }

    public void showMainAndClose(Stage loginStage) {
        Stage mainStage = new Stage();
        showMain(mainStage);
        if (loginStage != null) {
            loginStage.close();
        }
    }

    public void showSaleWindow() {
        Stage saleStage = new Stage();
        showStage(saleStage, "/fxml/sale.fxml", "Ndagani Agrovet POS - Sales", 1100, 760);
    }

    private void showStage(Stage stage, String fxmlPath, String title, double width, double height) {
        try {
            URL resource = getClass().getResource(fxmlPath);
            if (resource == null) {
                throw new IllegalStateException("FXML not found: " + fxmlPath);
            }
            FXMLLoader loader = new FXMLLoader(resource);
            loader.setControllerFactory(applicationContext::getBean);
            Parent root = loader.load();

            Scene scene = new Scene(root, width, height);
            URL css = getClass().getResource("/css/pos.css");
            if (css != null) {
                scene.getStylesheets().add(css.toExternalForm());
            }

            stage.setTitle(title);
            stage.setScene(scene);
            stage.show();
        } catch (IOException e) {
            throw new RuntimeException("Failed to load FXML: " + fxmlPath, e);
        }
    }
}
