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

public class GameClient {
    private Socket socket;              // Kết nối socket với server
    private BufferedReader in;          // Nhận dữ liệu từ server
    private PrintWriter out;            // Gửi dữ liệu tới server

    // Khởi tạo client và kết nối đến server
    public GameClient(String serverAddress) throws IOException {
    socket = new Socket(serverAddress, 12345);
    in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
    out = new PrintWriter(socket.getOutputStream(), true);

}

    // Trả về luồng nhận dữ liệu
    public BufferedReader getInput() {
        return in;
    }

    // Trả về luồng gửi dữ liệu
    public PrintWriter getOutput() {
        return out;
    }
    
    //đóng tài nguyên, ngắt kết nối
    public void close() throws IOException {
        try {
            if (out != null) {
                out.close();
            }
            if (in != null) {
                in.close();
            }
            if (socket != null && !socket.isClosed()) {
                socket.close();
            }
        } finally {
            out = null;
            in = null;
            socket = null;
        }
    }
}
