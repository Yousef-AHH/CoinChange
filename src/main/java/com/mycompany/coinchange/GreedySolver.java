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
import java.util.Arrays;
import java.util.List;

public class GreedySolver implements CoinChangeSolver {
    
    @Override
    public Result solve(int[] coins, int amount) {
        // 1. Copy the array so we don't change the caller's data
        int[] sorted = coins.clone();

        // 2. Sort ascending: {1, 5, 10, 25, ...}
        Arrays.sort(sorted);

        List<Integer> used = new ArrayList<>();
        int remaining = amount;

        // 3. Walk from the largest coin down to the smallest
        for (int i = sorted.length - 1; i >= 0; i--) {
            int coin = sorted[i];

            // How many of this coin fit into what's left?
            int count = remaining / coin;

            // Add this coin 'count' times to the answer
            for (int j = 0; j < count; j++) {
                used.add(coin);
            }

            remaining = remaining - count * coin;

            if (remaining == 0) {
                break;                  // already paid in full, stop early
            }
        }

        // 4. If something is left over, greedy couldn't pay the exact amount
        if (remaining > 0) {
            return Result.impossible();
        }

        return new Result(true, used.size(), used);
    }

    @Override
    public String name() {
        return "Greedy";
    }
}
