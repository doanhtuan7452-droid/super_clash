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

public class PlayerNameManager {
    private static final String BASE_NAME = "player_name_";

    // Đọc tên theo ID người chơi
    public static String readPlayerName(int playerId) {
        File file = new File(BASE_NAME + playerId + ".txt");
        if (!file.exists()) return null;
        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            return reader.readLine();
        } catch (IOException e) {
            e.printStackTrace();
            return null;
        }
    }

    // Lưu tên theo ID người chơi
    public static void savePlayerName(int playerId, String name) {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(BASE_NAME + playerId + ".txt"))) {
            writer.write(name);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    // Xóa tên theo ID người chơi
    public static void deletePlayerName(int playerId) {
        File file = new File(BASE_NAME + playerId + ".txt");
        if (file.exists()) file.delete();
    }
}



