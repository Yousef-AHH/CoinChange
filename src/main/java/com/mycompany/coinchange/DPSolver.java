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
    
    private static final int INF = Integer.MAX_VALUE;   // "not reachable yet"

    @Override
    public Result solve(int[] coins, int amount) {
        // dp[i]       = minimum number of coins to make amount i
        // lastCoin[i] = the coin used last to reach that minimum
        int[] dp = new int[amount + 1];
        int[] lastCoin = new int[amount + 1];

        dp[0] = 0;                       // 0 coins are needed to make 0

        // 1. Fill the table from 1 up to amount
        for (int i = 1; i <= amount; i++) {
            dp[i] = INF;
            lastCoin[i] = -1;

            for (int j = 0; j < coins.length; j++) {
                int coin = coins[j];

                if (coin <= i && dp[i - coin] != INF) {
                    int candidate = dp[i - coin] + 1;   // use this coin + best way to make the rest
                    if (candidate < dp[i]) {
                        dp[i] = candidate;
                        lastCoin[i] = coin;
                    }
                }
            }
        }

        // 2. If the amount was never reached, it's impossible
        if (dp[amount] == INF) {
            return Result.impossible();
        }

        // 3. Walk backwards through lastCoin to recover which coins were used
        List<Integer> used = new ArrayList<>();
        int current = amount;
        while (current > 0) {
            int coin = lastCoin[current];
            used.add(coin);
            current = current - coin;
        }

        return new Result(true, dp[amount], used);
    }

    @Override
    public String name() {
        return "Dynamic Programming";
    }             

}
