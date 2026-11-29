/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.coinchange;

/**
 *
 * @author yousefelarabielazzouzi
 */
public class DPSolver implements CoinChangeSolver {
    
    @Override
public Result solve(int[] coins, int amount) {
    return Result.impossible();   // placeholder until you write the real logic
}

@Override
public String name() {
    return "Dynamic Programming";              
}
}
