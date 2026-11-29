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
        
        // trying out greedy algo vs DP
        int[] gbp = CurrencyLoader.load("data/gbp_predecimal.txt");

        Result g = new GreedySolver().solve(gbp, 48);
        Result d = new DPSolver().solve(gbp, 48);

        System.out.println("Greedy: " + g.coinCount + " coins " + g.coinsUsed);
        System.out.println("DP:     " + d.coinCount + " coins " + d.coinsUsed);
        
        
        // trying waysCounter 
        int[] usd = CurrencyLoader.load("data/usd.txt");
        System.out.println("Ways to make $1: " + WaysCounter.count(usd, 100));   // 293

        int[] small = {1, 2};
        System.out.println("Ways to make 4 with {1,2}: " + WaysCounter.count(small, 4));  // 3
    }
}
