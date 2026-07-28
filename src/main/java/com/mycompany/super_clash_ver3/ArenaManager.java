/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.super_clash_ver3;

/**
 *
 * @author LENOVO
 */
import java.util.*;

public class ArenaManager {
    public static List<Obstacle> generateRandomArena(int width, int height) {
        Random rand = new Random();
        int arenaType = rand.nextInt(3); // 0, 1, 2 - 3 kiểu sân
        List<Obstacle> obstacles = new ArrayList<>();

        switch (arenaType) {
            case 0:
                obstacles.add(new Obstacle(width / 2 - 60, height / 2, 25));
                obstacles.add(new Obstacle(width / 2, height / 2, 25));
                obstacles.add(new Obstacle(width / 2 + 60, height / 2, 25));
                break;
            case 1:
                for (int i = 0; i < 4; i++) {
                    obstacles.add(new Obstacle(width / 2 - 100 + i * 40, height / 2 - 40, 20));
                }
                for (int i = 0; i < 3; i++) {
                    obstacles.add(new Obstacle(width / 2 + 20, height / 2 - 40 + i * 40, 20));
                }
                break;
            case 2:
                obstacles.add(new SpikeFence(width / 2 - 120, height / 2 + 80, 240, 30, 6));
                obstacles.add(new Obstacle(width / 2, height / 2, 30));
                break;
        }
        return obstacles;
    }

    // Tuần tự hóa danh sách obstacles thành chuỗi
    public static String serializeObstacles(List<Obstacle> obstacles) {
        StringBuilder sb = new StringBuilder();
        for (Obstacle obs : obstacles) {
            if (obs instanceof SpikeFence) {
                SpikeFence spike = (SpikeFence) obs;
                sb.append("SPIKE:").append(spike.getX()).append(":")
                  .append(spike.getY()).append(":").append(spike.getWidth()).append(":")
                  .append(spike.getHeight()).append(":").append(spike.getSpikeCount()).append(";");
            } else {
                sb.append("OBS:").append(obs.getX()).append(":")
                  .append(obs.getY()).append(":").append(obs.getRadius()).append(";");
            }
        }
        return sb.toString();
    }

    // Giải tuần tự chuỗi thành danh sách obstacles
    public static List<Obstacle> deserializeObstacles(String data) {
        List<Obstacle> obstacles = new ArrayList<>();
        if (data == null || data.isEmpty()) return obstacles;

        String[] parts = data.split(";");
        for (String part : parts) {
            String[] fields = part.split(":");
            if (fields[0].equals("OBS") && fields.length == 4) {
                try {
                    double x = Double.parseDouble(fields[1]);
                    double y = Double.parseDouble(fields[2]);
                    double radius = Double.parseDouble(fields[3]);
                    obstacles.add(new Obstacle(x, y, radius));
                } catch (NumberFormatException e) {
                    System.err.println("Lỗi giải tuần tự Obstacle: " + part);
                }
            } else if (fields[0].equals("SPIKE") && fields.length == 6) {
                try {
                    double x = Double.parseDouble(fields[1]);
                    double y = Double.parseDouble(fields[2]);
                    double width = Double.parseDouble(fields[3]);
                    double height = Double.parseDouble(fields[4]);
                    int spikeCount = Integer.parseInt(fields[5]);
                    obstacles.add(new SpikeFence(x, y, width, height, spikeCount));
                } catch (NumberFormatException e) {
                    System.err.println("Lỗi giải tuần tự SpikeFence: " + part);
                }
            }
        }
        return obstacles;
    }
}
