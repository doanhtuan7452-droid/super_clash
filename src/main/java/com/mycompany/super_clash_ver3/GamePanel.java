/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.super_clash_ver3;

/**
 *
 * @author LENOVO
 */
import javafx.animation.AnimationTimer;
import javafx.application.Platform;
import javafx.geometry.Point2D;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.input.MouseEvent;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;

import java.io.*;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Random;
import javafx.scene.control.Alert;

public class GamePanel extends Canvas {

    public static final int WIDTH = 800, HEIGHT = 600;

    private Seal seal1, seal2; // hai đối tượng
    private Point2D dragStart; // vị trí bắt đầu khi kéo
    private boolean isDragging = false;
    private Point2D mousePosition; // lưu vị trí chuột hiện tại để vẽ đường ngắm
    private final int MAX_DRAG_DISTANCE = 100; // lực kéo tối đa (có thể tùy chỉnh)

    private AnimationTimer timer; // tốc độ khung hình frame

    private Image backgroundImage;
    private List<Obstacle> obstacles = new ArrayList<>();

    private GameClient client;
    private int playerId;

    private GameLogicHandler logicHandler;
    private TurnManager turnManager;

    private Label turnTimerLabel; // hiển thị thời gian còn lại
    private int remainingTime; // thời gian còn lại trong lượt

    private boolean isWaitingAfterTurn = false;

    private String myName;
    private String opponentName = "Ẩn danh";
    
    private boolean endScreenShown = false;
    
    private volatile boolean arenaReceived = false;
    private String serializedArena = "";
    
    private List<WaterRippleEffect> ripples = new ArrayList<>();
    private long lastRippleTime1 = 0;
    private long lastRippleTime2 = 0;
    private static final long RIPPLE_INTERVAL = 50; // đơn vị: milliseconds
    
    private List<Item> items = new ArrayList<>();
    private long lastItemSpawnTime = 0;
    private final long ITEM_SPAWN_INTERVAL = 10000; // ms

    public GamePanel(String serverAddress) {
        super(WIDTH, HEIGHT); // Kích thước canvas

        try {
            
            // Khởi tạo client và kết nối server
            client = new GameClient(serverAddress);

            // Chờ nhận ID từ server (dạng: "PLAYER:1" hoặc "PLAYER:2")
            String init = client.getInput().readLine();
            if (init == null || !init.startsWith("PLAYER:")) {
                throw new IOException("Không nhận được mã player từ server");
            }
            playerId = Integer.parseInt(init.split(":")[1]);

            // Ưu tiên đọc tên từ file tạm lưu StartScreen
            String tempName = null;
            try (BufferedReader reader = new BufferedReader(new FileReader("temp_name.txt"))) {
                tempName = reader.readLine();
            } catch (IOException e) {}

            if (tempName != null && !tempName.isEmpty()) {
                PlayerNameManager.savePlayerName(playerId, tempName);
                myName = tempName;
                client.getOutput().println("NAME:" + myName);
                new File("temp_name.txt").delete(); //  Xoá file tạm
            } else {
                myName = PlayerNameManager.readPlayerName(playerId);
                if (myName != null) {
                    client.getOutput().println("NAME:" + myName);
                }
            }

        } catch (IOException e) {
            e.printStackTrace();
            Platform.runLater(() -> {
                Alert alert = new Alert(Alert.AlertType.ERROR);
                alert.setTitle("Lỗi khởi tạo trò chơi");
                alert.setHeaderText("Không thể bắt đầu trò chơi");
                alert.setContentText("Lỗi: " + e.getMessage() + "\nHãy chắc chắn rằng server đang chạy.");
                alert.showAndWait();
            });
        }
        
        // Tạo background
        backgroundImage = new Image(getClass().getResource("/images/background.jpg").toExternalForm());   

        //nghe sever
        new Thread(this::listenToServer).start();

        // Label hiển thị thời gian
        turnTimerLabel = new Label();
        turnTimerLabel.setTextFill(Color.BLACK);
        turnTimerLabel.setFont(new Font(18));

        // Sự kiện chuột
        setOnMousePressed(this::handleMousePressed);
        setOnMouseReleased(this::handleMouseReleased);
        setOnMouseDragged(this::handleMouseDragged);
        
        
    }

    private void listenToServer() {
        try {
            String message;
            while ((message = client.getInput().readLine()) != null) {
                try {
                    processServerMessage(message);  
                } catch (Exception ex) {
                    System.err.println("Lỗi khi xử lý message từ server: " + message);
                    ex.printStackTrace();
                }
            }
        } catch (IOException e) {
            System.err.println("Mất kết nối tới server.");
            e.printStackTrace();
            Platform.runLater(() -> {
                Alert alert = new Alert(Alert.AlertType.ERROR);
                alert.setTitle("Lỗi kết nối");
                alert.setHeaderText("Kết nối với server bị mất");
                alert.setContentText("Hãy kiểm tra lại kết nối và khởi động lại trò chơi.");
                alert.showAndWait();
                Platform.exit(); // hoặc quay lại màn hình Start
            });
        }
    }


    private void processServerMessage(String message) {
        if (message.startsWith("MOVE:")) {
            String[] parts = message.split(":");
            int player = Integer.parseInt(parts[1]);
            double vx = Double.parseDouble(parts[2]);
            double vy = Double.parseDouble(parts[3]);

            if (player == 1) seal1.setVelocity(vx, vy);
            else seal2.setVelocity(vx, vy);
        }

        else if (message.startsWith("TURN:")) {
            String[] parts = message.split(":");
            int nextPlayer = Integer.parseInt(parts[1]);
            long serverTime = Long.parseLong(parts[2]);

            turnManager.updateTurn(nextPlayer, seal1, seal2, serverTime);
            logicHandler.resetCollision();
        }

        else if (message.startsWith("STATE:")) {
            String[] parts = message.split(":");
            seal1.setPosition(Double.parseDouble(parts[1]), Double.parseDouble(parts[2]));
            seal1.setVelocity(Double.parseDouble(parts[3]), Double.parseDouble(parts[4]));
            seal2.setPosition(Double.parseDouble(parts[5]), Double.parseDouble(parts[6]));
            seal2.setVelocity(Double.parseDouble(parts[7]), Double.parseDouble(parts[8]));
        }
        
            else if (message.startsWith("ARENA:")) {
                System.out.println("Client nhận ARENA mới: " + message);
                serializedArena = message.substring(6);
                obstacles = ArenaManager.deserializeObstacles(serializedArena);
                arenaReceived = true;

                Platform.runLater(() -> {
                    // Gán tên tạm
                    String player1Name = (playerId == 1) ? myName : "ẩn danh";
                    String player2Name = (playerId == 2) ? myName : "ẩn danh";

                    // Tạo seal
                    seal1 = new Seal(100, HEIGHT / 2, Color.BLUE, player1Name, "/images/seal1.png");
                    seal2 = new Seal(WIDTH - 150, HEIGHT / 2, Color.RED, player2Name, "/images/seal2.png");

                    seal1.setObstacles(obstacles);
                    seal2.setObstacles(obstacles);

                    // Tạo logic và turn
                    boolean isStartTurn = new Random().nextBoolean();
                    logicHandler = new GameLogicHandler(seal1, seal2, obstacles, playerId, client);
                    turnManager = new TurnManager(isStartTurn, seal1, seal2, client, playerId);

                    // Bắt đầu vòng lặp game
                    timer = new AnimationTimer() {
                        @Override
                        public void handle(long now) {
                            updateGame();
                            drawGame();
                        }
                    };
                    timer.start();

                    System.out.println("Client đã khởi tạo Game sau khi nhận ARENA.");
                });
            }
        
        else if (message.startsWith("END:")) {
            String winner = message.split(":")[1];

            if (!endScreenShown) {
                endScreenShown = true;

                Platform.runLater(() -> {
                    timer.stop();                         // Dừng game loop
                    this.getScene().getWindow().hide();   // Ẩn cửa sổ game
                    EndScreen.showEndScreen(winner);      // Mở màn hình kết thúc
                });
            }
        }

        else if (message.startsWith("HP:")) {
            String[] parts = message.split(":");
            seal1.setHp(Integer.parseInt(parts[1]));
            seal2.setHp(Integer.parseInt(parts[2]));
        }

        else if (message.startsWith("PLAYER_NAME:")) {
            String[] parts = message.split(":");
            int pid = Integer.parseInt(parts[1]);
            String name = parts[2];

            if (pid != playerId) {
                opponentName = name;
                if (playerId == 1) seal2.setName(opponentName);
                else seal1.setName(opponentName);
            }
        }
    }

    // Vòng lặp game
    private void updateGame() {
        logicHandler.update();

        if (turnManager.isMyTurn()) {
            Seal currentSeal = turnManager.getCurrentSeal();
            if (!logicHandler.hasCollidedThisTurn() &&
                (Math.abs(currentSeal.getVelocityX()) > 0.1 || Math.abs(currentSeal.getVelocityY()) > 0.1)) {
                logicHandler.sendStateToServer();
            }

            logicHandler.handleCollision(turnManager.isPlayer1Turn(), currentSeal);

            if (turnManager.isTimeUp()) {
                client.getOutput().println("TIMEOUT:" + playerId);
            }
        }
        
        // Sinh item ngẫu nhiên mỗi khoảng thời gian
        if (System.currentTimeMillis() - lastItemSpawnTime > ITEM_SPAWN_INTERVAL) {
            spawnRandomItem();
            lastItemSpawnTime = System.currentTimeMillis();
        }

        // Kiểm tra va chạm với item
        Iterator<Item> iter = items.iterator();
        while (iter.hasNext()) {
            Item item = iter.next();
            if (item.collidesWith(seal1)) {
                item.applyEffect(seal1);
                iter.remove();
            } else if (item.collidesWith(seal2)) {
                item.applyEffect(seal2);
                iter.remove();
            }
        }
       
        // Tạo hiệu ứng sóng tại vị trí seal nếu đang di chuyển (có kiểm soát tần suất)
        long now = System.currentTimeMillis();

        ripples.add(new WaterRippleEffect(seal1.getX() + 30, seal1.getY() + 30));
        ripples.add(new WaterRippleEffect(seal2.getX() + 30, seal2.getY() + 30));

        // Cập nhật hiệu ứng sóng và xóa sóng đã mờ
        ripples.removeIf(r -> !r.isAlive());

        // Giới hạn tối đa ripple để tránh đầy bộ nhớ
        if (ripples.size() > 300) {
            ripples = ripples.subList(ripples.size() - 150, ripples.size());
        }

        ripples.forEach(WaterRippleEffect::update);

        remainingTime = turnManager.getRemainingTime();
    }

    // Vẽ game
    private void drawGame() {
        GraphicsContext gc = getGraphicsContext2D();
        gc.drawImage(backgroundImage, 0, 0, WIDTH, HEIGHT);

        for (Obstacle obs : obstacles) obs.draw(gc);
        
        for (WaterRippleEffect ripple : ripples) {
            ripple.draw(gc);
        }
        
        for (Item item : items) {
            item.draw(gc);
        }


        seal1.draw(gc);
        seal2.draw(gc);

        gc.setFill(Color.BLACK);
        gc.setFont(new Font(20));
        gc.fillText(seal1.getName() + " HP: " + seal1.getHp(), 10, 20);
        gc.fillText(seal2.getName() + " HP: " + seal2.getHp(), WIDTH - 200, 20);

        if (isDragging && dragStart != null && mousePosition != null) {
            double dx = dragStart.getX() - mousePosition.getX();
            double dy = dragStart.getY() - mousePosition.getY();

            double distance = Math.sqrt(dx * dx + dy * dy);
            if (distance > MAX_DRAG_DISTANCE) {
                double scale = MAX_DRAG_DISTANCE / distance;
                dx *= scale;
                dy *= scale;
            }

            double vx = dx / 10.0;
            double vy = dy / 10.0;

            double distanceTraveled = calculateDistance(vx, vy);

            double vectorLength = Math.sqrt(dx * dx + dy * dy);
            double unitX = dx / vectorLength;
            double unitY = dy / vectorLength;

            double aimX = dragStart.getX() + unitX * distanceTraveled;
            double aimY = dragStart.getY() + unitY * distanceTraveled;

            drawDashedLine(gc, dragStart.getX(), dragStart.getY(), aimX, aimY);

            if (willCollideWithWall(dragStart.getX(), dragStart.getY(), vx, vy)) {
                drawFullReflectingAimLine(gc, dragStart.getX(), dragStart.getY(), vx, vy);
            }
        }

        if (turnManager.isMyTurn()) {
            Font font = new Font("Arial", 24);
            gc.setFont(font);

            String timeText = "Thời gian còn lại: " + remainingTime + " giây";
            gc.setFill(remainingTime <= 5 ? Color.RED : Color.BLACK);

            javafx.scene.text.Text text = new javafx.scene.text.Text(timeText);
            text.setFont(font);
            double textWidth = text.getLayoutBounds().getWidth();
            gc.fillText(timeText, (WIDTH - textWidth) / 2, 40);

            String turnNotice = "Đến lượt của bạn!";
            Font noticeFont = new Font("Arial", 28);
            gc.setFont(noticeFont);
            gc.setFill(Color.GREEN);

            javafx.scene.text.Text noticeText = new javafx.scene.text.Text(turnNotice);
            noticeText.setFont(noticeFont);
            double noticeWidth = noticeText.getLayoutBounds().getWidth();
            gc.fillText(turnNotice, (WIDTH - noticeWidth) / 2, 75);
        }
    }

    private void handleMousePressed(MouseEvent e) {
        if (isWaitingAfterTurn) return;
        if (!turnManager.isMyTurn()) return;

        if (turnManager.getCurrentSeal().contains(e.getX(), e.getY())) {
            dragStart = new Point2D(e.getX(), e.getY());
            mousePosition = dragStart;
            isDragging = true;
        }
    }

    private void handleMouseReleased(MouseEvent e) {
        if (isDragging && dragStart != null) {
            double dx = dragStart.getX() - e.getX();
            double dy = dragStart.getY() - e.getY();

            double distance = Math.sqrt(dx * dx + dy * dy);
            if (distance > MAX_DRAG_DISTANCE) {
                double scale = MAX_DRAG_DISTANCE / distance;
                dx *= scale;
                dy *= scale;
            }

            double vx = dx / 10.0;
            double vy = dy / 10.0;

            if (turnManager.isMyTurn()) {
                client.getOutput().println("MOVE:" + playerId + ":" + vx + ":" + vy);
            }

            isDragging = false;
            mousePosition = null;
            dragStart = null;
        }
    }

    private void handleMouseDragged(MouseEvent e) {
        if (isDragging) {
            mousePosition = new Point2D(e.getX(), e.getY());
        }
    }

    private void drawDashedLine(GraphicsContext gc, double x1, double y1, double x2, double y2) {
        gc.setStroke(Color.GRAY);
        gc.setLineDashes(10);
        gc.strokeLine(x1, y1, x2, y2);
        gc.setLineDashes(0);
    }

    private boolean willCollideWithWall(double startX, double startY, double vx, double vy) {
        double x = startX, y = startY;
        for (int i = 0; i < 300; i++) {
            x += vx;
            y += vy;
            if (x <= 0 || x >= WIDTH || y <= 0 || y >= HEIGHT) return true;
        }
        return false;
    }

    private void drawFullReflectingAimLine(GraphicsContext gc, double startX, double startY, double vx, double vy) {
        gc.setStroke(Color.GRAY);
        gc.setLineDashes(10);
        double remainingDistance = calculateDistance(vx, vy);
        double x = startX, y = startY;

        while (remainingDistance > 0.1) {
            double tMax = Double.MAX_VALUE;
            double nextX = x, nextY = y;

            if (vx != 0) {
                double t = (vx > 0) ? (WIDTH - x) / vx : -x / vx;
                if (t < tMax) {
                    tMax = t;
                    nextX = (vx > 0) ? WIDTH : 0;
                    nextY = y + vy * t;
                }
            }

            if (vy != 0) {
                double t = (vy > 0) ? (HEIGHT - y) / vy : -y / vy;
                if (t < tMax) {
                    tMax = t;
                    nextX = x + vx * t;
                    nextY = (vy > 0) ? HEIGHT : 0;
                }
            }

            double dx = nextX - x, dy = nextY - y;
            double distToWall = Math.sqrt(dx * dx + dy * dy);

            if (distToWall > remainingDistance) {
                double ratio = remainingDistance / distToWall;
                gc.strokeLine(x, y, x + dx * ratio, y + dy * ratio);
                break;
            } else {
                gc.strokeLine(x, y, nextX, nextY);
                remainingDistance -= distToWall;
                x = nextX; y = nextY;
                if (x <= 0 || x >= WIDTH) vx = -vx;
                if (y <= 0 || y >= HEIGHT) vy = -vy;
            }
        }
        gc.setLineDashes(0);
    }

    private double calculateDistance(double vx, double vy) {
        double x = 0, y = 0;
        while (Math.abs(vx) >= 0.1 || Math.abs(vy) >= 0.1) {
            x += vx; y += vy;
            vx *= 0.98; vy *= 0.98;
        }
        return Math.sqrt(x * x + y * y);
    }

    // Đóng tài nguyên khi thoát game
    public void close() {
        if (timer != null) timer.stop();
        try {
            if (client != null) client.close();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
    
    // Random item
    private void spawnRandomItem() {
        Random rand = new Random();
        double x = 100 + rand.nextDouble() * (WIDTH - 200);
        double y = 100 + rand.nextDouble() * (HEIGHT - 200);

        int type = rand.nextInt(3); // 0: attack, 1: heal, 2: shield
        switch (type) {
            case 0 -> items.add(new AttackItem(x, y));
            case 1 -> items.add(new HealItem(x, y));
            case 2 -> items.add(new ShieldItem(x, y));
        }
    }

}



