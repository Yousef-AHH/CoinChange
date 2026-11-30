package com.mycompany.coinchange;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.List;

public class BFSVerifier implements CoinChangeSolver {

    public enum Verdict { CORRECT, SUBOPTIMAL, MISSED_SOLUTION, INVALID }

    private int numOfStates;    // states expanded in the last solve (for the report)

    @Override
    public Result solve(int[] coins, int amount) {
        ArrayDeque<Node> queue = new ArrayDeque<>();
        boolean[] visited = new boolean[amount + 1];
        queue.addLast(new Node(amount, null, 0, 0));
        visited[amount] = true;
        numOfStates = 0;

        while (!queue.isEmpty()) {
            Node current = queue.removeFirst();
            numOfStates++;

            if (current.getState() == 0) {              // goal: follow parents back to collect the coins
                List<Integer> used = new ArrayList<>();
                for (Node n = current; n.getParent() != null; n = n.getParent()) {
                    used.add(n.getAction());
                }
                return new Result(true, current.getPathCost(), used);
            }
            for (int coin : coins) {                    // actions: pay any coin that fits
                int next = current.getState() - coin;
                if (next >= 0 && !visited[next]) {
                    visited[next] = true;
                    queue.addLast(new Node(next, current, coin, current.getPathCost() + 1));
                }
            }
        }
        return Result.impossible();                     // all reachable states expanded, 0 never reached
    }

    public int getNumOfStates() {
        return numOfStates;
    }

    @Override
    public String name() {
        return "BFS";
    }

    /** Grades another solver's answer against the BFS optimum. */
    public static Verdict verify(Result r, int[] coins, int amount) {
        return verify(r, coins, amount, new BFSVerifier().solve(coins, amount));
    }

    /** Same, but reuses an optimum you already computed (faster in loops). */
    public static Verdict verify(Result r, int[] coins, int amount, Result optimum) {
        if (!r.possible) {
            if (optimum.possible) {
                return Verdict.MISSED_SOLUTION;
            }
            return Verdict.CORRECT;
        }
        if (r.coinsUsed == null || r.coinsUsed.size() != r.coinCount) {
            return Verdict.INVALID;
        }
        long sum = 0;
        for (int c : r.coinsUsed) {
            boolean known = false;
            for (int k : coins) {
                if (k == c) {
                    known = true;
                }
            }
            if (!known) {
                return Verdict.INVALID;                 // a coin that isn't in the currency
            }
            sum += c;
        }
        if (sum != amount || r.coinCount < optimum.coinCount) {
            return Verdict.INVALID;                     // wrong total, or "better than optimal"
        }
        if (r.coinCount == optimum.coinCount) {
            return Verdict.CORRECT;
        }
        return Verdict.SUBOPTIMAL;
    }
}