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

public class SpikeFence extends Obstacle {

    private double width, height;
    private int spikeCount;
    private boolean alreadyDamaged = false; // tránh trừ nhiều lần mỗi frame

    public SpikeFence(double x, double y, double width, double height, int spikeCount) {
        super(x, y, 0); // không dùng radius
        this.width = width;
        this.height = height;
        this.spikeCount = spikeCount;
    }
        public double getWidth() { return width; }
        public double getHeight() { return height; }
        public int getSpikeCount() { return spikeCount; }

    @Override
    public void draw(GraphicsContext gc) {
        // Thân hình chữ nhật
        gc.setFill(Color.BEIGE);
        gc.fillRect(getX(), getY(), width, height);

        // Gai nhọn
        gc.setFill(Color.GOLDENROD);
        double spikeWidth = width / spikeCount;
        for (int i = 0; i < spikeCount; i++) {
            double baseX = getX() + i * spikeWidth;
            double[] xPoints = { baseX, baseX + spikeWidth / 2, baseX + spikeWidth };
            double[] yPoints = { getY(), getY() - spikeWidth, getY() };
            gc.fillPolygon(xPoints, yPoints, 3);
        }
    }

    /**
     * Kiểm tra va chạm với vùng thân (không trừ máu)
     */
    @Override
    public boolean collidesWith(double cx, double cy, double r) {
        return (cx + r > getX()) && (cx - r < getX() + width) &&
               (cy + r > getY()) && (cy - r < getY() + height);
    }

    /**
     * Kiểm tra va chạm với vùng GAI và trừ HP nếu cần
     */
    public boolean collidesWithSpike(double cx, double cy, double r, Seal seal) {
        double spikeWidth = width / spikeCount;
        for (int i = 0; i < spikeCount; i++) {
            double baseX = getX() + i * spikeWidth;
            double tipX = baseX + spikeWidth / 2;
            double tipY = getY() - spikeWidth;

            double dx = cx - tipX;
            double dy = cy - tipY;
            double distance = Math.sqrt(dx * dx + dy * dy);

            if (distance < r + 10) {
                if (!alreadyDamaged) {
                    seal.setDamagedBySpike(true); // đánh dấu sẽ cần gửi HP ở logicHandler
                    seal.decreaseHp(1);
                    alreadyDamaged = true;
                }
                return true;
            }
        }

        alreadyDamaged = false;
        return false;
    }
}

