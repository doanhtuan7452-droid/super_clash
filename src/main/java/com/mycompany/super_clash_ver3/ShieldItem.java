/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.super_clash_ver3;

/**
 *
 * @author LENOVO
 */
public class ShieldItem extends Item {
    public ShieldItem(double x, double y) {
        super(x, y, "/images/shield.png");
    }

    @Override
    public void applyEffect(Seal target) {
        target.setShielded(true);
        System.out.println(target.getName() + " nhận lá chắn!");
    }
}
