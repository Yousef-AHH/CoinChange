package com.mycompany.coinchange;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class BranchAndBoundSolver implements CoinChangeSolver {

    private static final int INF = Integer.MAX_VALUE;   // "no solution found yet"
    // sorted[i]       = the coins, largest first
    // currentCount[i] = how many of sorted[i] the branch we are exploring uses
    // bestCount[i]    = how many of sorted[i] the best solution so far uses
    // best            = number of coins in the best solution so far (the upper bound)
    private int[] sorted;
    private int[] currentCount;
    private int[] bestCount;
    private int best;

    @Override
    public Result solve(int[] coins, int amount) {
        // 1. Sort the coins largest first, so the first branch we explore is
        //    the greedy one and gives us a good upper bound straight away
        sorted = coins.clone();
        Arrays.sort(sorted);
        for (int i = 0; i < sorted.length / 2; i++) {
            int temp = sorted[i];
            sorted[i] = sorted[sorted.length - 1 - i];
            sorted[sorted.length - 1 - i] = temp;
        }
        // 2. Quick check: every reachable amount is a multiple of the gcd of the coins
        if (amount % CurrencyLoader.gcdOf(sorted) != 0) {
            return Result.impossible();
        }
        currentCount = new int[sorted.length];
        bestCount = new int[sorted.length];
        best = INF;
        // 3. Depth-first search over "how many of each coin", pruning with the lower bound
        search(0, amount, 0);
        // 4. If no branch ever reached 0, the amount is impossible
        if (best == INF) {
            return Result.impossible();
        }
        // 5. Turn the counts of the best solution into the list of coins used
        List<Integer> used = new ArrayList<>();
        for (int i = 0; i < sorted.length; i++) {
            for (int k = 0; k < bestCount[i]; k++) {
                used.add(sorted[i]);
            }
        }
        return new Result(true, best, used);
    }
    // index      = which coin we are deciding on now
    // remaining  = amount still left to pay
    // coinsSoFar = coins used on this branch so far
    private void search(int index, int remaining, int coinsSoFar) {
        // Amount paid exactly: keep it if it beats the best so far
        if (remaining == 0) {
            if (coinsSoFar < best) {
                best = coinsSoFar;
                for (int i = 0; i < sorted.length; i++) {
                    bestCount[i] = currentCount[i];
                }
            }
            return;
        }
        // No coin types left but still something to pay: dead end
        if (index == sorted.length) {
            return;
        }
        int coin = sorted[index];
        // Lower bound: sorted[index] is the largest coin we can still use,
        // so we need at least ceil(remaining / coin) more coins.
        // If that can't beat the best, prune this whole branch.
        int lowerBound = coinsSoFar + (remaining + coin - 1) / coin;
        if (lowerBound >= best) {
            return;
        }
        // Try using as many of this coin as fit, then one fewer, and so on
        int maxUse = remaining / coin;
        for (int k = maxUse; k >= 0; k--) {
            int rest = remaining - k * coin;
            int usedHere = coinsSoFar + k;
            if (rest > 0) {
                if (index + 1 == sorted.length) {
                    break;                      // no smaller coins left to pay the rest
                }
                int nextCoin = sorted[index + 1];
                int bound = usedHere + (rest + nextCoin - 1) / nextCoin;
                if (bound >= best) {
                    break;                      // fewer of this coin can only make the bound worse
                }
            }
            currentCount[index] = k;
            search(index + 1, rest, usedHere);
        }
        currentCount[index] = 0;                // undo before going back up
    }

    @Override
    public String name() {
        return "Branch and Bound";
    }
}