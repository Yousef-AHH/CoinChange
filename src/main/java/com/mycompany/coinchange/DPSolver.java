/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.coinchange;

/**
 *
 * @author yousefelarabielazzouzi
 */

import java.util.ArrayList;
import java.util.List;

public class DPSolver implements CoinChangeSolver {
    
    private static final int INF = Integer.MAX_VALUE;   // "not reachable"

    @Override
    public Result solve(int[] coins, int amount) {
        int k = coins.length;

        // dp[j][i] = minimum coins to make amount i using only the first j coins
        int[][] dp = new int[k + 1][amount + 1];

        // Row 0: no coins available -> only amount 0 is possible
        dp[0][0] = 0;
        for (int i = 1; i <= amount; i++) {
            dp[0][i] = INF;
        }

        // 1. Fill the table row by row (one row per coin)
        for (int j = 1; j <= k; j++) {
            int coin = coins[j - 1];                // row j uses coin number j-1 of the array

            for (int i = 0; i <= amount; i++) {
                // Option A: don't use this coin -> same as the row above
                dp[j][i] = dp[j - 1][i];                                  
                
                // bikun infinity b3deen it changes it if the condition is true
                if (coin <= i && dp[j][i - coin] != INF) {
                    dp[j][i] = Math.min(dp[j][i], dp[j][i - coin] + 1);   // min(A, B)
                }
            }
        }

        // 2. Answer is in the bottom-right cell
        if (dp[k][amount] == INF) {
            return Result.impossible();
        }

        // 3. Walk back from the bottom-right cell to recover the coins
        List<Integer> used = new ArrayList<>();
        int j = k;
        int i = amount;
        while (i > 0) {
            if (dp[j][i] == dp[j - 1][i]) {
                j--;                                // coin j wasn't needed , move up a row
            } else {
                int coin = coins[j - 1];
                used.add(coin);                     // coin j was used ,, take it, stay in this row
                i = i - coin;
            }
        }

        return new Result(true, dp[k][amount], used);
    }

    @Override
    public String name() {
        return "Dynamic Programming (2D)";
    }             

}
