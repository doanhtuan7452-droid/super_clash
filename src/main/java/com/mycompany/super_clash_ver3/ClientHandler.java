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
import java.net.Socket;

/**
 * Xử lý riêng từng client được kết nối đến server.
 */
public class ClientHandler implements Runnable {
    private Socket socket;
    private PrintWriter out;
    private BufferedReader in;
    private int playerId;

    public ClientHandler(Socket socket, int playerId) {
        this.socket = socket;
        this.playerId = playerId;
    }

    @Override
    public void run() {
        try {
            out = new PrintWriter(socket.getOutputStream(), true);
            in = new BufferedReader(new InputStreamReader(socket.getInputStream()));

            out.println("PLAYER:" + playerId);
            new Thread(() -> {
                try {
                    while (GameServer.getClientsSize() < 2 || GameServer.getSerializedArena().isEmpty()) {
                        Thread.sleep(50); // đợi các client khác
                    }
                    out.println("ARENA:" + GameServer.getSerializedArena());
                } catch (InterruptedException e) {
                    e.printStackTrace();
                }
            }).start();

            String inputLine;
            while ((inputLine = in.readLine()) != null) {
                System.out.println("Nhận từ client " + playerId + ": " + inputLine);

                if (inputLine.startsWith("NAME:")) {
                    String name = inputLine.substring(5);
                    System.out.println("Client " + playerId + " có tên: " + name);
                    GameServer.broadcast("PLAYER_NAME:" + playerId + ":" + name);
                }

                else if (inputLine.startsWith("MOVE:")) {
                    GameServer.broadcast(inputLine);
                    int nextPlayer = (playerId == 1) ? 2 : 1;
                    GameServer.broadcast("TURN:" + nextPlayer + ":" + System.currentTimeMillis());
                }

                else if (inputLine.startsWith("COLLISION:")) {
                    if (!GameServer.isGameOver) {
                        GameServer.broadcast(inputLine);
                        int nextPlayer = (playerId == 1) ? 2 : 1;
                        GameServer.broadcast("TURN:" + nextPlayer + ":" + System.currentTimeMillis());
                    }
                }

                else if (inputLine.startsWith("TIMEOUT:")) {
                    int nextPlayer = (playerId == 1) ? 2 : 1;
                    System.out.println("Client " + playerId + " hết giờ. Chuyển lượt cho Player " + nextPlayer);
                    GameServer.broadcast("TURN:" + nextPlayer + ":" + System.currentTimeMillis());
                }

                else if (inputLine.startsWith("STATE:") || inputLine.startsWith("HP:") || inputLine.startsWith("END:")) {
                    GameServer.broadcast(inputLine);
                    if (inputLine.startsWith("END:")) {
                        GameServer.setGameOver(true);
                    }
                }

                else {
                    GameServer.broadcast(inputLine);
                }
            }

        } catch (IOException e) {
            e.printStackTrace();
        } finally {
            GameServer.removeClient(this);
        }
    }

    public void sendMessage(String message) {
        out.println(message);
    }
}
