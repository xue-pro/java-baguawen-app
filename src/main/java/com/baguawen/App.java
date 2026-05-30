package com.baguawen;

import com.baguawen.controller.LoginController;
import com.baguawen.dao.DatabaseManager;
import com.baguawen.service.DataImportService;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

/**
 * Java 八股文 —— 面试刷题助手
 */
public class App extends Application {

    private Stage primaryStage;

    @Override
    public void start(Stage stage) throws Exception {
        this.primaryStage = stage;

        // 后台初始化数据库
        new Thread(() -> {
            try {
                DatabaseManager.getInstance().init();
                new DataImportService().importPresetDataIfNeeded();
            } catch (Exception e) {
                e.printStackTrace();
            }
        }).start();

        // 显示登录页面
        showLogin();
    }

    private void showLogin() throws Exception {
        FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/LoginLayout.fxml"));
        Parent root = loader.load();

        Scene scene = new Scene(root);
        scene.getStylesheets().add(getClass().getResource("/css/login.css").toExternalForm());

        primaryStage.setTitle("Java 八股文 — 登录");
        primaryStage.setScene(scene);
        primaryStage.setResizable(false);
        primaryStage.show();

        // 监听登录结果
        LoginController controller = loader.getController();
        primaryStage.setOnHidden(e -> {
            if (controller.isLoginSuccess()) {
                Platform.runLater(() -> {
                    try {
                        showMain();
                    } catch (Exception ex) {
                        ex.printStackTrace();
                    }
                });
            }
        });
    }

    private void showMain() throws Exception {
        FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/MainLayout.fxml"));
        Parent root = loader.load();

        Scene scene = new Scene(root);
        scene.getStylesheets().add(getClass().getResource("/css/style.css").toExternalForm());

        Stage mainStage = new Stage();
        mainStage.setTitle("Java 八股文 — 面试刷题助手");
        mainStage.setScene(scene);
        mainStage.setMinWidth(1000);
        mainStage.setMinHeight(650);
        mainStage.setMaximized(true);
        mainStage.setOnHidden(e -> DatabaseManager.getInstance().close());
        mainStage.show();
    }

    @Override
    public void stop() throws Exception {
        DatabaseManager.getInstance().close();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
