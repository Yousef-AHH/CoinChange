package com.mycompany.coinchange;

import java.io.IOException;

public class CoinChange {

    public static void main(String[] args) throws IOException {

        // Greedy vs DP vs Branch and Bound vs BFS on a non-canonical currency
        int[] gbp = CurrencyLoader.load("data/gbp_predecimal.txt");
        int amount = 48;

        CoinChangeSolver[] solvers = {
            new GreedySolver(), new DPSolver(), new BranchAndBoundSolver(), new BFSVerifier()
        };

        for (CoinChangeSolver solver : solvers) {
            Result r = solver.solve(gbp, amount);
            System.out.printf("%-20s %d coins %-14s %s%n", solver.name(), r.coinCount,
                r.coinsUsed, BFSVerifier.verify(r, gbp, amount));
        }

        // Ways counter
        int[] usd = CurrencyLoader.load("data/usd.txt");
        System.out.println("Ways to make $1: " + WaysCounter.count(usd, 100));   // 293 (292 if usd.txt has no 100)

        int[] small = {1, 2};
        System.out.println("Ways to make 4 with {1,2}: " + WaysCounter.count(small, 4));  // 3

        // Benchmark (comment out if you just want the quick demo)
        System.out.println();
        Benchmark.run();
    }
}