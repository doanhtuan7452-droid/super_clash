/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.super_clash_ver3;

/**
 *
 * @author LENOVO
 */
public class TurnManager {
    private boolean isPlayer1Turn;
    private Seal currentSeal;
    private long turnStartTime;
    private static final int TURN_DURATION = 20;
    private final GameClient client;
    private final int playerId;

    public TurnManager(boolean startTurn, Seal s1, Seal s2, GameClient client, int playerId) {
        this.isPlayer1Turn = startTurn;
        this.currentSeal = isPlayer1Turn ? s1 : s2;
        this.client = client;
        this.playerId = playerId;
        this.turnStartTime = System.currentTimeMillis();
    }

    /**
     * Cập nhật lượt chơi mới khi nhận từ server.
     */
    public void updateTurn(int nextPlayerId, Seal s1, Seal s2, long serverTime) {
        this.isPlayer1Turn = (nextPlayerId == 1);
        this.currentSeal = isPlayer1Turn ? s1 : s2;
        this.currentSeal.stop(); // dừng chuyển động seal khi đến lượt
        this.turnStartTime = serverTime;
    }

    public boolean isMyTurn() {
        return (isPlayer1Turn && playerId == 1) || (!isPlayer1Turn && playerId == 2);
    }

    public boolean isPlayer1Turn() {
        return isPlayer1Turn;
    }

    public Seal getCurrentSeal() {
        return currentSeal;
    }

    public int getRemainingTime() {
        long elapsed = (System.currentTimeMillis() - turnStartTime) / 1000;
        return TURN_DURATION - (int) elapsed;
    }

    public boolean isTimeUp() {
        return getRemainingTime() <= 0;
    }
}