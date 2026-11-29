/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 */

package com.mycompany.coinchange;

import java.io.IOException;

/**
 *
 * @author yousefelarabielazzouzi
 */
public class CoinChange {

    public static void main(String[] args) throws IOException {
        
        System.out.println("hello this is the first commit"); //test
        
        // trying out greedy algo 
        int[] gbp = CurrencyLoader.load("data/gbp_predecimal.txt");
        Result r = new GreedySolver().solve(gbp, 48);
        System.out.println(r.coinCount + " coins: " + r.coinsUsed);
    }
}
