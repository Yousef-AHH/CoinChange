/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.coinchange;

/**
 *
 * @author yousefelarabielazzouzi
 */
import java.util.List;

public class Result {
    
    public final boolean possible;
    public final int coinCount;
    public final List<Integer> coinsUsed;

    public Result(boolean possible, int coinCount, List<Integer> coinsUsed) {
        this.possible = possible;
        this.coinCount = coinCount;
        this.coinsUsed = coinsUsed;
    }

    public static Result impossible() {
        return new Result(false, -1, List.of());
    }
}
