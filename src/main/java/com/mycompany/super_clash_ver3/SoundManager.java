/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.super_clash_ver3;

/**
 *
 * @author LENOVO
 */
import javafx.scene.media.Media;
import javafx.scene.media.MediaPlayer;

public class SoundManager {
    private static MediaPlayer mediaPlayer;

    public static void playBackgroundMusic() {
        try {
            Media sound = new Media(SoundManager.class.getResource("/audio/audiomain.mp3").toExternalForm());
            mediaPlayer = new MediaPlayer(sound);
            mediaPlayer.setCycleCount(MediaPlayer.INDEFINITE);
            mediaPlayer.setVolume(0.5); // Mức âm lượng khởi đầu: 50%
            mediaPlayer.play();
        } catch (Exception e) {
            System.out.println("Không thể phát nhạc nền: " + e.getMessage());
        }
    }

    public static void setVolume(double volume) {
        if (mediaPlayer != null) {
            mediaPlayer.setVolume(volume); // volume: từ 0.0 đến 1.0
        }
    }

    public static double getVolume() {
        return (mediaPlayer != null) ? mediaPlayer.getVolume() : 0;
    }

    public static void stopMusic() {
        if (mediaPlayer != null) {
            mediaPlayer.stop();
        }
    }
}

