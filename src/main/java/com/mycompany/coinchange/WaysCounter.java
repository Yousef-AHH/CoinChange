/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.coinchange;

/**
 *
 * @author yousefelarabielazzouzi
 */

import java.math.BigInteger;

public class WaysCounter {
    
    // Number of different combinations of coins that make exactly 'amount'
    public static BigInteger count(int[] coins, int amount) {
        // ways[i] = number of ways to make amount i
        BigInteger[] ways = new BigInteger[amount + 1];

        ways[0] = BigInteger.ONE;              // one way to make 0: use no coins
        for (int i = 1; i <= amount; i++) {
            ways[i] = BigInteger.ZERO;
        }

        // OUTER loop over coins, INNER loop over amounts (this order matters!)
        for (int j = 0; j < coins.length; j++) {
            int coin = coins[j];
            for (int i = coin; i <= amount; i++) {
                ways[i] = ways[i].add(ways[i - coin]);
            }
        }

        return ways[amount];
    }
}
