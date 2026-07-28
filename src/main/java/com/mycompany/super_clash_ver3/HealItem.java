/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.super_clash_ver3;

/**
 *
 * @author LENOVO
 */
public class HealItem extends Item {
    public HealItem(double x, double y) {
        super(x, y, "/images/heal.png");
    }

    @Override
    public void applyEffect(Seal target) {
        target.setHp(target.getHp() + 1);
        System.out.println(target.getName() + " hồi +1 HP!");
    }
}

