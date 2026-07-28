/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.super_clash_ver3;

/**
 *
 * @author LENOVO
 */
public class AttackItem extends Item {
    public AttackItem(double x, double y) {
        super(x, y, "/images/attack.png");
    }

    @Override
    public void applyEffect(Seal target) {
        target.setAttack(target.getAttack() + 1);
        System.out.println(target.getName() + " nhận +1 tấn công!");
    }
}

