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
import java.util.List;
import javafx.scene.image.Image;

public class Seal {
    private double x, y;
    private double vx = 0, vy = 0;
    private final int RADIUS = 30;
    private final Color color;
    private String name;
    private int hp = 3;
    private int attack = 1;
    private List<Obstacle> obstacles;
    private Image image;
    private boolean damagedBySpike = false;
    private boolean shielded = false;
    public boolean isShielded() { return shielded; }
    public void setShielded(boolean shielded) { this.shielded = shielded; }

    public Seal(int x, int y, Color color, String name, String imagePath) {
        this.x = x;
        this.y = y;
        this.color = color;
        this.name = name;

        try {
            this.image = new Image(getClass().getResource(imagePath).toExternalForm());
        } catch (Exception e) {
            System.out.println("Không thể tải ảnh seal từ: " + imagePath + " - " + e.getMessage());
        }
    }


    // vẽ đối tượng lên canvas
    public void draw(GraphicsContext gc) {
        if (image != null) {
            gc.drawImage(image, x, y, 60, 60);  // vẽ seal theo đúng kích thước
        } else {
            // Fallback nếu không có ảnh
            gc.setFill(color);
            gc.fillOval(x, y, RADIUS, RADIUS);
        }
    }

    // cập nhật vị trí và xử lý va chạm
        public void update(int width, int height) {
            x += vx;
            y += vy;

            // Bật lại khi đụng viền màn hình
            if (x < 0 || x + RADIUS > width) vx = -vx;
            if (y < 0 || y + RADIUS > height) vy = -vy;

            // Xử lý va chạm với vật cản
            if (obstacles != null) {
                for (Obstacle obs : obstacles) {
                    double centerX = x + RADIUS / 2.0;
                    double centerY = y + RADIUS / 2.0;

                    // Va chạm với gai nhọn
                    if (obs instanceof SpikeFence) {
                        SpikeFence spike = (SpikeFence) obs;
                        if (spike.collidesWithSpike(centerX, centerY, RADIUS / 2.0, this)) {
                            double dx = centerX - spike.getX();
                            double dy = centerY - spike.getY();
                            double magnitude = Math.sqrt(dx * dx + dy * dy);
                            if (magnitude != 0) {
                                dx /= magnitude;
                                dy /= magnitude;
                            }

                            x += dx * 10;
                            y += dy * 10;
                            vx = dx * 3;
                            vy = dy * 3;

                            break;
                        }
                    }

                    // Va chạm vật cản thường
                    if (obs.collidesWith(centerX, centerY, RADIUS / 2.0)) {
                        double dx = centerX - obs.getX();
                        double dy = centerY - obs.getY();
                        double magnitude = Math.sqrt(dx * dx + dy * dy);
                        if (magnitude != 0) {
                            dx /= magnitude;
                            dy /= magnitude;
                        }

                        x += dx * 5;
                        y += dy * 5;
                        vx = -vx;
                        vy = -vy;

                        break;
                    }
                }
            }

            // Giữ trong giới hạn màn hình
            x = Math.max(0, Math.min(x, width - RADIUS));
            y = Math.max(0, Math.min(y, height - RADIUS));
            
            // Giảm dần tốc độ (ma sát)
            vx *= 0.98;
            vy *= 0.98;
            if (Math.abs(vx) < 0.1) vx = 0;
            if (Math.abs(vy) < 0.1) vy = 0;
        }

    // kiểm tra vị trí chuột có đúng trùng với đối tượng không
    public boolean contains(double mouseX, double mouseY) {
        double centerX = x + RADIUS / 2.0;
        double centerY = y + RADIUS / 2.0;
        double distance = Math.sqrt(Math.pow(mouseX - centerX, 2) + Math.pow(mouseY - centerY, 2));
        return distance <= RADIUS;
    }

    // kiểm tra va chạm với đối tượng khác
    public boolean collidesWith(Seal other) {
        double dx = (x + RADIUS / 2) - (other.x + RADIUS / 2);
        double dy = (y + RADIUS / 2) - (other.y + RADIUS / 2);
        double distance = Math.sqrt(dx * dx + dy * dy);
        return distance < RADIUS;
    }
    
    // trừ hp nếu trong trạng thái có khiên
    public void decreaseHp(int damage) {
        if (shielded) {
            shielded = false; // dùng lá chắn, không trừ máu
        } else {
            hp -= damage;
            if (hp < 0) hp = 0;
        }
    }

    // cài vận tốc
    public void setVelocity(double dx, double dy) {
        this.vx = dx;
        this.vy = dy;
    }

    // cài vận tốc dừng lại
    public void stop() {
        vx = vy = 0;
    }

    // cài hp
    public int getHp() {
        return hp;
    }
    
    public void setHp(int hp) {
        this.hp = hp;
    }

    // lấy tọa độ hiện tại của hải cẩu
    public double getX() {
        return x;
    }
    public double getY() {
        return y;
    }

    public Color getColor() {
        return color;
    }
    
    public int getAttack() {
    return attack;
    }
    
    public void setAttack(int attack) {
    this.attack = attack;
    }
    
    public void setObstacles(List<Obstacle> obstacles) {
    this.obstacles = obstacles;
    }
    
    public double getVelocityX() {
        return vx;
    }

    public double getVelocityY() {
        return vy;
    }
    
    public void setPosition(double x, double y) {
        this.x = x;
        this.y = y;
    }
    
    public String getName() {
        return name;
    }
    
    public void setName(String name) {
        this.name = name;
    }

    public boolean isDamagedBySpike() {
        return damagedBySpike;
    }

    public void setDamagedBySpike(boolean damaged) {
        this.damagedBySpike = damaged;
    }

}
