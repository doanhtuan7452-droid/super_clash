/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.super_clash_ver3;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;

/**
 *
 * @author LENOVO
 */
public class WaterRippleEffect {
    private double x, y, radius;
    private double maxRadius;
    private double opacity;

    public WaterRippleEffect(double x, double y) {
        this.x = x;
        this.y = y;
        this.radius = 5;
        this.maxRadius = 30;
        this.opacity = 0.8;
    }

    public boolean isAlive() {
        return opacity > 0;
    }

    public void update() {
        radius += 2.0;
        opacity = Math.max(0, opacity - 0.01); 
    }

    public void draw(GraphicsContext gc) {
        gc.setStroke(Color.rgb(135, 206, 250, opacity)); // màu xanh nhẹ
        gc.setLineWidth(3);
        gc.strokeOval(x - radius, y - radius, radius * 2, radius * 2);
    }    
}
