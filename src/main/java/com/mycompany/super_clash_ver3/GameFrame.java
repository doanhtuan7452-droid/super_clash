/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.super_clash_ver3;

/**
 *
 * @author LENOVO
 */
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.stage.Stage;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.control.Slider;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;

public class GameFrame {

    private Stage stage;

    public GameFrame(String serverAddress) {
        stage = new Stage();
        stage.setTitle("Hải cẩu cưng đụng độ");
        stage.setResizable(false);

        // Thêm GamePanel vào Stage
        GamePanel gamePanel = new GamePanel(serverAddress);
        //️ Tạo thanh điều chỉnh âm lượng
        Slider volumeSlider = new Slider(0, 100, 50);
        volumeSlider.setPrefWidth(200);

        Label volumeLabel = new Label("Âm lượng: 50%");
        volumeLabel.setStyle("-fx-font-size: 14px;");

        volumeSlider.valueProperty().addListener((obs, oldVal, newVal) -> {
            double volume = newVal.doubleValue();
            SoundManager.setVolume(volume / 100.0);
            volumeLabel.setText("Âm lượng: " + (int) volume + "%");
        });

        // Bố trí Slider + Label trong một HBox
        HBox volumeBox = new HBox(10, volumeLabel, volumeSlider);
        volumeBox.setPadding(new Insets(10));
        volumeBox.setAlignment(Pos.CENTER);

        //  Dùng BorderPane để dễ bố trí layout
        BorderPane root = new BorderPane();
        root.setCenter(gamePanel);       // sân đấu ở giữa
        root.setBottom(volumeBox);       // thanh âm lượng bên dưới

        Scene scene = new Scene(root, GamePanel.WIDTH, GamePanel.HEIGHT + 50);
        stage.setScene(scene);
        stage.centerOnScreen();
        stage.show();
        
        SoundManager.playBackgroundMusic();
        
    }
}


