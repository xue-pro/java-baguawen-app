package com.baguawen.controller;

import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.stage.Stage;

import java.io.*;
import java.util.Properties;

/**
 * 登录控制器
 */
public class LoginController {

    @FXML private TextField usernameField;
    @FXML private PasswordField passwordField;
    @FXML private CheckBox rememberCheckBox;
    @FXML private Label errorLabel;

    private boolean loginSuccess = false;
    private static final String CONFIG_DIR = System.getProperty("user.home") + File.separator + ".baguawen";
    private static final String CONFIG_FILE = CONFIG_DIR + File.separator + "login.properties";

    @FXML
    public void initialize() {
        loadSavedCredentials();
        passwordField.setOnAction(e -> onLogin());
        usernameField.setOnAction(e -> passwordField.requestFocus());
    }

    @FXML
    private void onLogin() {
        String username = usernameField.getText().trim();
        String password = passwordField.getText();

        if (username.isEmpty() || password.isEmpty()) {
            showError("请输入账号和密码");
            return;
        }

        if ("tyy".equals(username) && "123456".equals(password)) {
            loginSuccess = true;
            if (rememberCheckBox.isSelected()) {
                saveCredentials(username, password);
            } else {
                clearCredentials();
            }
            closeWindow();
        } else {
            showError("账号或密码错误");
            passwordField.clear();
            passwordField.requestFocus();
        }
    }

    @FXML
    private void onWechatLogin() {
        showError("微信登录即将开放，敬请期待");
    }

    @FXML
    private void onQQLogin() {
        showError("QQ登录即将开放，敬请期待");
    }

    public boolean isLoginSuccess() {
        return loginSuccess;
    }

    private void showError(String msg) {
        errorLabel.setText(msg);
        errorLabel.setVisible(true);
        errorLabel.setManaged(true);
    }

    private void closeWindow() {
        Stage stage = (Stage) usernameField.getScene().getWindow();
        stage.close();
    }

    private void saveCredentials(String username, String password) {
        try {
            new File(CONFIG_DIR).mkdirs();
            Properties props = new Properties();
            props.setProperty("username", username);
            props.setProperty("password", password);
            props.setProperty("remember", "true");
            try (FileOutputStream fos = new FileOutputStream(CONFIG_FILE)) {
                props.store(fos, "Login Credentials");
            }
        } catch (IOException ignored) {
        }
    }

    private void clearCredentials() {
        File file = new File(CONFIG_FILE);
        if (file.exists()) {
            file.delete();
        }
    }

    private void loadSavedCredentials() {
        File file = new File(CONFIG_FILE);
        if (!file.exists()) return;
        try {
            Properties props = new Properties();
            try (FileInputStream fis = new FileInputStream(file)) {
                props.load(fis);
            }
            String user = props.getProperty("username", "");
            String pass = props.getProperty("password", "");
            String remember = props.getProperty("remember", "false");
            if (!user.isEmpty()) {
                usernameField.setText(user);
            }
            if (!pass.isEmpty()) {
                passwordField.setText(pass);
            }
            rememberCheckBox.setSelected("true".equals(remember));
        } catch (IOException ignored) {
        }
    }
}
