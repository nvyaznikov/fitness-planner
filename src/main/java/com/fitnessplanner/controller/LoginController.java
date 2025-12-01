package com.fitnessplanner.controller;

import com.fitnessplanner.dao.UserDAO;
import com.fitnessplanner.model.User;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.stage.Stage;

public class LoginController {

    @FXML private TextField usernameField;
    @FXML private PasswordField passwordField;
    @FXML private Label messageLabel;

    private UserDAO userDAO = new UserDAO();

    @FXML
    public void onLogin() throws Exception {
        String u = usernameField.getText().trim();
        String p = passwordField.getText().trim();
        if (u.isEmpty() || p.isEmpty()) {
            messageLabel.setText("Введите логин и пароль");
            return;
        }
        User user = userDAO.findByUsername(u);
        if (user == null || !user.getPassword().equals(p)) {
            messageLabel.setText("Неверный логин/пароль");
            return;
        }
        FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/main.fxml"));
        Parent root = loader.load();
        MainController mc = loader.getController();
        mc.setCurrentUser(user);
        Stage stage = (Stage) usernameField.getScene().getWindow();
        stage.setTitle("Планировщик тренировок — " + user.getUsername());
        stage.setScene(new Scene(root));
        stage.centerOnScreen();
    }

    @FXML
    public void onRegister() throws Exception {
        TextInputDialog dialog = new TextInputDialog();
        dialog.setHeaderText("Регистрация: введите username,password,role (например: user1,pass,USER)");
        dialog.showAndWait().ifPresent(s -> {
            String[] parts = s.split(",");
            if (parts.length >= 2) {
                String username = parts[0].trim();
                String pass = parts[1].trim();
                String role = parts.length >= 3 ? parts[2].trim().toUpperCase() : "USER";
                User u = new User();
                u.setUsername(username); u.setPassword(pass); u.setRole(role);
                boolean ok = userDAO.create(u);
                if (ok) messageLabel.setText("Пользователь создан: " + username);
                else messageLabel.setText("Ошибка при регистрации (возможно имя занято)");
            } else {
                messageLabel.setText("Неверный формат ввода");
            }
        });
    }
}
