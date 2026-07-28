/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.super_clash_ver3;

/**
 *
 * @author LENOVO
 */
import static com.mycompany.super_clash_ver3.GamePanel.HEIGHT;
import static com.mycompany.super_clash_ver3.GamePanel.WIDTH;
import java.util.List;

/**
 * Xử lý logic game: cập nhật di chuyển, xử lý va chạm, gửi trạng thái cho server.
 */
public class GameLogicHandler {
    private final Seal seal1, seal2;
    private final List<Obstacle> obstacles;
    private final int playerId;
    private final GameClient client;

    private boolean hasCollidedThisTurn = false;

    public GameLogicHandler(Seal s1, Seal s2, List<Obstacle> obstacles, int playerId, GameClient client) {
        this.seal1 = s1;
        this.seal2 = s2;
        this.obstacles = obstacles;
        this.playerId = playerId;
        this.client = client;
    }

    /**
     * Gọi mỗi frame để cập nhật vị trí các seal.
     */
    public void update() {

    int prevHp1 = seal1.getHp();
    int prevHp2 = seal2.getHp();

    seal1.update(WIDTH, HEIGHT);
    seal2.update(WIDTH, HEIGHT);

    if (seal1.getHp() != prevHp1 || seal2.getHp() != prevHp2
        || seal1.isDamagedBySpike() || seal2.isDamagedBySpike()) {
        sendHPToServer();
        seal1.setDamagedBySpike(false);
        seal2.setDamagedBySpike(false);
    }

    // kiểm tra hp
    if (seal1.getHp() <= 0) {
        client.getOutput().println("END:Player 2");
        GameServer.setGameOver(true);
    }
    else if (seal2.getHp() <= 0) {
        client.getOutput().println("END:Player 1");
        GameServer.setGameOver(true);
    }

    }

    /**
     * Xử lý va chạm giữa hai seal.
     */
    public boolean handleCollision(boolean isPlayer1Turn, Seal currentSeal) {
        if (seal1.collidesWith(seal2) && !hasCollidedThisTurn) {
            if ((isPlayer1Turn && playerId == 1) || (!isPlayer1Turn && playerId == 2)) {
                Seal attacker = currentSeal;
                Seal defender = (attacker == seal1) ? seal2 : seal1;

                defender.decreaseHp(attacker.getAttack());

                sendHPToServer();
                applyKnockback();

                client.getOutput().println("COLLISION:" + playerId);
                sendStateToServer();

                if (seal1.getHp() <= 0) client.getOutput().println("END:Player 2");
                else if (seal2.getHp() <= 0) client.getOutput().println("END:Player 1");
            }

            hasCollidedThisTurn = true;
            return true;
        }
        return false;
    }

    public void resetCollision() {
        hasCollidedThisTurn = false;
    }

    public boolean hasCollidedThisTurn() {
        return hasCollidedThisTurn;
    }

    private void applyKnockback() {
        double dx = seal2.getX() - seal1.getX();
        double dy = seal2.getY() - seal1.getY();
        double dist = Math.sqrt(dx * dx + dy * dy);
        if (dist == 0) return;

        double ux = dx / dist, uy = dy / dist, force = 5.0;
        seal1.setVelocity(-ux * force, -uy * force);
        seal2.setVelocity(ux * force, uy * force);
    }

    public void sendStateToServer() {
        client.getOutput().println("STATE:" +
            seal1.getX() + ":" + seal1.getY() + ":" +
            seal1.getVelocityX() + ":" + seal1.getVelocityY() + ":" +
            seal2.getX() + ":" + seal2.getY() + ":" +
            seal2.getVelocityX() + ":" + seal2.getVelocityY());
    }

    public void sendHPToServer() {
        client.getOutput().println("HP:" + seal1.getHp() + ":" + seal2.getHp());
    }
}