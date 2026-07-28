/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 */

package com.mycompany.super_clash_ver3;

/**
 *
 * @author LENOVO
 */
import javafx.application.Application;
import static javafx.application.Application.launch;
import javafx.stage.Stage;

public class Super_Clash_Ver3 extends Application {
    private static boolean serverStarted = false;

    public static boolean START_SERVER = true;

    @Override
    public void start(Stage primaryStage) {
        System.out.println("Game started!");

        if (START_SERVER && !serverStarted) {
            new Thread(() -> {
                try {
                    GameServer.main(null);
                    System.out.println("Server đã được khởi động.");
                    serverStarted = true;
                } catch (Exception e) {
                    System.err.println("Lỗi khi khởi động server:");
                    e.printStackTrace();
                }
            }).start();
        }

        StartScreen.showStartScreen();
    }

    public static void main(String[] args) {
        launch(args);
    }
}

