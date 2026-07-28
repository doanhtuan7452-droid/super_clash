/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.super_clash_ver3;

/**
 *
 * @author LENOVO
 */

import javafx.geometry.Pos;
import javafx.application.Platform;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.BorderPane;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.stage.Stage;
import javafx.scene.image.Image;
import javafx.scene.layout.Background;
import javafx.scene.layout.BackgroundImage;
import javafx.scene.layout.BackgroundPosition;
import javafx.scene.layout.BackgroundRepeat;
import javafx.scene.layout.BackgroundSize;

public class EndScreen {

    private String winnerName;

    public EndScreen(String winnerName) {
        this.winnerName = winnerName;
    }

    public void show() {
        Stage stage = new Stage();
        stage.setTitle("Kết thúc trò chơi");
        stage.setWidth(800);
        stage.setHeight(600);
        // Tạo background image
            BackgroundSize backgroundSize = new BackgroundSize(
                100, 100, true, true, true, true
            );
            BackgroundImage backgroundImage = new BackgroundImage(
                new Image(StartScreen.class.getResource("/images/backgroundend.png").toExternalForm()),
                BackgroundRepeat.NO_REPEAT,
                BackgroundRepeat.NO_REPEAT,
                BackgroundPosition.CENTER,
                backgroundSize
            );

        BorderPane panel = new BorderPane();
        panel.setBackground(new Background(backgroundImage)); // set background

        Label resultLabel = new Label(winnerName + " chiến thắng!");
        resultLabel.setFont(new Font("Arial", 36));
        resultLabel.setTextFill(Color.RED);
        resultLabel.setAlignment(Pos.CENTER);

        Button backButton = new Button("Quay lại màn hình bắt đầu");
        backButton.setFont(new Font("Arial", 24));
        backButton.setOnAction(e -> {
            stage.close();
            GameServer.setGameOver(false);// Reset lại trạng thái để có thể chơi tiếp
            GameServer.resetArena();
            StartScreen.showStartScreen(); // mở lại màn hình bắt đầu
        });

        panel.setCenter(resultLabel);
        panel.setBottom(backButton);
        BorderPane.setAlignment(backButton, Pos.CENTER);

        Scene scene = new Scene(panel);
        stage.setScene(scene);
        stage.show();
    }

    // Gọi từ nơi khác bằng cách gọi static method
    public static void showEndScreen(String winner) {
        Platform.runLater(() -> {
            SoundManager.stopMusic();
            new EndScreen(winner).show();
        });
    }
}

