/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.super_clash_ver3;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;

/**
 *
 * @author LENOVO
 */
public abstract class Item {
    protected double x, y;
    protected Image image;

    public Item(double x, double y, String imagePath) {
        this.x = x;
        this.y = y;
        try {
            image = new Image(getClass().getResource(imagePath).toExternalForm());
        } catch (Exception e) {
            System.out.println("Không thể tải ảnh item từ " + imagePath);
        }
    }

    public abstract void applyEffect(Seal target);

    public void draw(GraphicsContext gc) {
        if (image != null)
            gc.drawImage(image, x, y, 40, 40);
    }

    public boolean collidesWith(Seal seal) {
        double centerX = seal.getX() + 30; // RADIUS = 30
        double centerY = seal.getY() + 30;
        double distance = Math.sqrt(Math.pow(centerX - x, 2) + Math.pow(centerY - y, 2));
        return distance < 40; // khoảng va chạm
    }

    public double getX() { return x; }
    public double getY() { return y; }
}



