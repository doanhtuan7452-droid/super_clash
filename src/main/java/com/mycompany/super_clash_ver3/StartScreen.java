/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.super_clash_ver3;

/**
 *
 * @author LENOVO
 */
import java.io.*;

import javafx.application.Platform;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.stage.Stage;


public class StartScreen {
    public static void showStartScreen() {
        Platform.runLater(() -> {
            Stage primaryStage = new Stage();
            primaryStage.setTitle("Super Clash");
            primaryStage.setWidth(600);  
            primaryStage.setHeight(400);
            
            // Tạo background image
            BackgroundSize backgroundSize = new BackgroundSize(
                100, 100, true, true, true, true
            );
            BackgroundImage backgroundImage = new BackgroundImage(
                new Image(StartScreen.class.getResource("/images/backgroundstar.png").toExternalForm()),
                BackgroundRepeat.NO_REPEAT,
                BackgroundRepeat.NO_REPEAT,
                BackgroundPosition.CENTER,
                backgroundSize
            );
            
            BorderPane panel = new BorderPane();
            panel.setBackground(new Background(backgroundImage)); // set background

            Label title = new Label("Super Clash");
            title.setFont(new Font("Arial", 36));
            title.setTextFill(Color.DARKBLUE);
            title.setAlignment(Pos.CENTER);

            VBox centerBox = new VBox(10);
            centerBox.setAlignment(Pos.CENTER);

            String savedTempName = readTempName(); // đọc temp nếu có

            Label currentNameLabel = new Label();
            TextField nameField = new TextField();
            nameField.setPromptText("Nhập tên của bạn...");
            nameField.setMaxWidth(250);

            if (savedTempName != null && !savedTempName.isEmpty()) {
                currentNameLabel.setText("Tên hiện tại: " + savedTempName);
                nameField.setText(savedTempName);
            }

            Button saveNameButton = new Button("Lưu tên mới");
            saveNameButton.setFont(new Font(16));

            Button startButton = new Button("Bắt đầu trò chơi");
            startButton.setFont(new Font(18));

            // Lưu tên vào file tạm
            saveNameButton.setOnAction(e -> {
                String name = nameField.getText().trim();
                if (!name.isEmpty()) {
                    saveTempName(name);
                    currentNameLabel.setText("Tên hiện tại: " + name);
                }
            });

            // Bắt đầu game
            startButton.setOnAction(e -> {
                String name = nameField.getText().trim();
                if (!name.isEmpty()) {
                    saveTempName(name);
                    primaryStage.close();
                    GameServer.setGameOver(false);// Reset lại trạng thái để có thể chơi tiếp
                    //new GameFrame("localhost");
                    Platform.runLater(() -> new GameFrame("localhost"));
                }
            });

            centerBox.getChildren().addAll(title, currentNameLabel, nameField, saveNameButton, startButton);
            panel.setCenter(centerBox);
            Scene scene = new Scene(panel);
            primaryStage.setScene(scene);
            primaryStage.show();
        });
    }
    // Lưu tên tạm thời vào temp_name.txt
    private static void saveTempName(String name) {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter("temp_name.txt"))) {
            writer.write(name);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    // Đọc tên từ file tạm
    private static String readTempName() {
        File file = new File("temp_name.txt");
        if (!file.exists()) return null;
        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            return reader.readLine();
        } catch (IOException e) {
            return null;
        }
    }

    // Xóa file tạm
    private static void deleteTempName() {
        File file = new File("temp_name.txt");
        if (file.exists()) file.delete();
    }

    // Xóa tất cả file tên người chơi đã lưu
    private static void deleteAllSavedNames() {
        File currentDir = new File(".");
        File[] files = currentDir.listFiles((dir, name) -> name.startsWith("player_name_") && name.endsWith(".txt"));
        if (files != null) {
            for (File file : files) {
                file.delete();
            }
        }
    }
}

