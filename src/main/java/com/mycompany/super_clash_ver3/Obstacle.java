/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.super_clash_ver3;

/**
 *
 * @author LENOVO
 */
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;

public class Obstacle {
    private double x, y, radius;

    public Obstacle(double x, double y, double radius) {
        this.x = x;
        this.y = y;
        this.radius = radius;
    }

    public void draw(GraphicsContext gc) {
        gc.setFill(Color.LIGHTGRAY);
        gc.fillOval(x - radius, y - radius, radius * 2, radius * 2);
    }

    public boolean collidesWith(double cx, double cy, double r) {
        double dx = x - cx;
        double dy = y - cy;
        double distance = Math.sqrt(dx * dx + dy * dy);
        return distance < radius + r;
    }

    public double getX() { return x; }
    public double getY() { return y; }
    public double getRadius() { return radius; }
}

