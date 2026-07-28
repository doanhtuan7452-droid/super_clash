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
import java.net.*;
import java.util.*;

public class GameServer {
    private static final int PORT = 12345;
    private static List<ClientHandler> clients = Collections.synchronizedList(new ArrayList<>());
    public static boolean isGameOver = false;
    private static String serializedArena = "";

    public static void main(String[] args) throws IOException {
        ServerSocket serverSocket = new ServerSocket(PORT);
        System.out.println("Server đang chờ kết nối...");

        while (true) {
            if (clients.size() < 2) {
                Socket socket = serverSocket.accept();
                System.out.println("Một người chơi đã kết nối.");

                ClientHandler client = new ClientHandler(socket, clients.size() + 1);
                clients.add(client);
                new Thread(client).start();

                // Khi đủ 2 client mới, tạo lại sân mới và gửi ARENA
                if (clients.size() == 2) {
                    List<Obstacle> arena = ArenaManager.generateRandomArena(800, 600);
                    serializedArena = ArenaManager.serializeObstacles(arena);
                    broadcast("ARENA:" + serializedArena);
                    System.out.println(" Đã gửi ARENA mới tới client: " + serializedArena);
                }

            } else {
                try {
                    Thread.sleep(50);
                } catch (InterruptedException e) {
                    e.printStackTrace();
                }
            }
        }
    }

    public static void broadcast(String message) {
        synchronized (clients) {
            for (ClientHandler client : clients) {
                client.sendMessage(message);
            }
        }
    }

    public static void removeClient(ClientHandler client) {
        clients.remove(client);
        System.out.println("Client đã ngắt kết nối. Số client còn lại: " + clients.size());
    }

    public static void setGameOver(boolean value) {
        isGameOver = value;
    }
    
    public static String getSerializedArena() {
        return serializedArena;
    }
    
    public static int getClientsSize() {
        return clients.size();
    }
    
    public static void resetArena() {
        serializedArena = "";
    }

}


