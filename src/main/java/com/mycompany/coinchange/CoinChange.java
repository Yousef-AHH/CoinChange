package com.mycompany.coinchange;

import java.io.File;
import java.io.IOException;
import java.math.BigInteger;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Scanner;

public class CoinChange {

    private static final String DATA_FOLDER = "data";
    private static final int MAX_TABLE = 2_000_000;   // largest (reduced) amount the solvers will run on
    private static final int MAX_WAYS  = 100_000;     // largest (reduced) amount WaysCounter will run on

    public static void main(String[] args) {
        Scanner in = new Scanner(System.in);

        // Every algorithm that finds the minimum number of coins
        List<CoinChangeSolver> solvers = new ArrayList<>();
        solvers.add(new GreedySolver());
        solvers.add(new DPSolver());
        solvers.add(new BranchAndBoundSolver());
        solvers.add(new BFSVerifier());

        System.out.println("=== Coin Change Optimizer ===");

        while (true) {
            String path = chooseFile(in);
            if (path == null) {
                System.out.println("Goodbye!");
                break;
            }
            if (path.equals("BENCHMARK")) {
                runBenchmarks();
                continue;
            }

            int[] coins;
            try {
                coins = CurrencyLoader.load(path);
            } catch (IOException e) {
                System.out.println("Could not read file: " + path);
                continue;
            } catch (IllegalArgumentException e) {
                System.out.println("Bad file: " + e.getMessage());
                continue;
            }

            System.out.println("Coins: " + Arrays.toString(coins));
            int amount = readInt(in, "Amount (in the file's smallest unit, e.g. cents): ", 0, Integer.MAX_VALUE - 1);
            solveAndPrint(solvers, coins, amount);
        }
    }

    // ---------- Menu ----------

    // Returns a file path, "BENCHMARK", or null for Exit
    private static String chooseFile(Scanner in) {
        File[] files = new File(DATA_FOLDER).listFiles();
        List<String> names = new ArrayList<>();
        if (files != null) {
            for (int i = 0; i < files.length; i++) {
                if (files[i].isFile() && files[i].getName().endsWith(".txt")) {
                    names.add(files[i].getName());
                }
            }
        } else {
            System.out.println("(No '" + DATA_FOLDER + "' folder found. Run the program from the project root.)");
        }
        Collections.sort(names);

        System.out.println();
        System.out.println("Choose a currency:");
        for (int i = 0; i < names.size(); i++) {
            System.out.println("  " + (i + 1) + ". " + names.get(i));
        }
        int typeOption      = names.size() + 1;
        int benchmarkOption = names.size() + 2;
        int exitOption      = names.size() + 3;
        System.out.println("  " + typeOption + ". Type a file path");
        System.out.println("  " + benchmarkOption + ". Run benchmarks");
        System.out.println("  " + exitOption + ". Exit");

        int choice = readInt(in, "Your choice: ", 1, exitOption);
        if (choice == exitOption) {
            return null;
        }
        if (choice == benchmarkOption) {
            return "BENCHMARK";
        }
        if (choice == typeOption) {
            System.out.print("File path: ");
            return in.nextLine().trim();
        }
        return DATA_FOLDER + File.separator + names.get(choice - 1);
    }

    // Keeps asking until the user types a whole number between min and max
    private static int readInt(Scanner in, String prompt, int min, int max) {
        while (true) {
            System.out.print(prompt);
            String line = in.nextLine().trim();
            try {
                int value = Integer.parseInt(line);
                if (value >= min && value <= max) {
                    return value;
                }
            } catch (NumberFormatException e) {
                // not a number: fall through and ask again
            }
            System.out.println("Please enter a whole number from " + min + " to " + max + ".");
        }
    }

    private static void runBenchmarks() {
        System.out.println("Running benchmarks (this can take a minute)...");
        try {
            Benchmark.run();
        } catch (IOException e) {
            System.out.println("Benchmark failed: " + e.getMessage());
        }
    }

    // ---------- Solving ----------

    private static void solveAndPrint(List<CoinChangeSolver> solvers, int[] coins, int amount) {
        // 1. GCD step: shrink the problem without changing the answer
        int g = CurrencyLoader.gcdOf(coins);
        if (amount % g != 0) {
            System.out.println("Impossible: every coin is a multiple of " + g + ", but " + amount + " is not.");
            return;
        }

        int[] reduced = new int[coins.length];
        for (int i = 0; i < coins.length; i++) {
            reduced[i] = coins[i] / g;
        }
        int reducedAmount = amount / g;

        if (g > 1) {
            System.out.println("(All coins are multiples of " + g + ", so we solve for "
                    + reducedAmount + " instead of " + amount + ")");
        }
        if (reducedAmount > MAX_TABLE) {
            System.out.println("Amount too large: the DP table would need too much memory. Try a smaller amount.");
            return;
        }

        // 2. Run every solver and time it
        Result[] results = new Result[solvers.size()];
        double[] times = new double[solvers.size()];
        Result optimum = null;           // BFS's answer = the reference for checking
        int bfsStates = -1;

        for (int s = 0; s < solvers.size(); s++) {
            CoinChangeSolver solver = solvers.get(s);
            long start = System.nanoTime();
            results[s] = solver.solve(reduced, reducedAmount);
            times[s] = (System.nanoTime() - start) / 1_000_000.0;

            if (solver instanceof BFSVerifier) {
                optimum = results[s];
                bfsStates = ((BFSVerifier) solver).getNumOfStates();
            }
        }
        if (optimum == null) {
            optimum = new BFSVerifier().solve(reduced, reducedAmount);
        }

        // 3. Print each result with BFS's verdict
        System.out.println();
        System.out.printf("%-26s %-7s %-11s %-16s %s%n", "Algorithm", "Coins", "Time (ms)", "Verdict", "Coins used");
        BFSVerifier.Verdict greedyVerdict = null;
        Result greedy = null;

        for (int s = 0; s < solvers.size(); s++) {
            Result r = results[s];
            BFSVerifier.Verdict verdict = BFSVerifier.verify(r, reduced, reducedAmount, optimum);

            String count = r.possible ? String.valueOf(r.coinCount) : "-";
            String used  = r.possible ? describe(r.coinsUsed, g) : "impossible";
            System.out.printf("%-26s %-7s %-11.3f %-16s %s%n", solvers.get(s).name(), count, times[s], verdict, used);

            if (solvers.get(s) instanceof GreedySolver) {
                greedy = r;
                greedyVerdict = verdict;
            }
        }
        if (bfsStates >= 0) {
            System.out.println("(BFS explored " + bfsStates + " states)");
        }

        // 4. Was greedy optimal?
        System.out.println();
        if (!optimum.possible) {
            System.out.println("No combination of these coins makes this amount.");
        } else if (greedyVerdict == BFSVerifier.Verdict.CORRECT) {
            System.out.println("Greedy was optimal for this amount.");
        } else if (greedyVerdict == BFSVerifier.Verdict.SUBOPTIMAL) {
            System.out.println("Greedy was NOT optimal: " + greedy.coinCount
                    + " coins instead of " + optimum.coinCount + ".");
        } else if (greedyVerdict == BFSVerifier.Verdict.MISSED_SOLUTION) {
            System.out.println("Greedy FAILED: it could not pay the amount, but an exact answer uses "
                    + optimum.coinCount + " coins.");
        }

        // 5. Number of ways
        if (reducedAmount <= MAX_WAYS) {
            long start = System.nanoTime();
            BigInteger ways = WaysCounter.count(reduced, reducedAmount);
            double ms = (System.nanoTime() - start) / 1_000_000.0;

            String text = ways.toString();
            if (text.length() > 40) {
                text = "a " + text.length() + "-digit number (" + text.substring(0, 12) + "...)";
            }
            System.out.printf("Number of ways: %s   (%.3f ms)%n", text, ms);
        } else {
            System.out.println("Number of ways: skipped (amount too large to count quickly)");
        }
    }

    // Turns [24, 6, 24] into "2 x 24 + 1 x 6", multiplying back by the GCD
    private static String describe(List<Integer> coinsUsed, int g) {
        if (coinsUsed.isEmpty()) {
            return "(no coins)";
        }
        List<Integer> sorted = new ArrayList<>(coinsUsed);
        Collections.sort(sorted, Collections.reverseOrder());

        StringBuilder sb = new StringBuilder();
        int i = 0;
        while (i < sorted.size()) {
            int coin = sorted.get(i);
            int count = 0;
            while (i < sorted.size() && sorted.get(i) == coin) {
                count++;
                i++;
            }
            if (sb.length() > 0) {
                sb.append(" + ");
            }
            sb.append(count).append(" x ").append(coin * g);
        }
        return sb.toString();
    }
}