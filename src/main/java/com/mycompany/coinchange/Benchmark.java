package com.mycompany.coinchange;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;

public class Benchmark {

    private static final String[] FILES = {"data/usd.txt", "data/eur.txt", "data/lbp.txt", "data/gbp_predecimal.txt"};
    private static final int[] AMOUNTS = {1_000, 10_000, 100_000, 1_000_000};
    private static final int WARMUP_RUNS = 10, TIMED_RUNS = 25;
    private static final String ROW = "%-10s %-26s %10s %12s %12s %12s %8s  %-16s%n";
    private static long sink = 0;       // results summed here so the JIT can't skip the work

    public static void main(String[] args) throws IOException {
        run();
    }

    public static void run() throws IOException {
        List<String> csv = new ArrayList<>(List.of("currency,solver,amount,median_ms,avg_ms,min_ms,coin_count,verdict"));
        System.out.printf(ROW, "Currency", "Solver", "Amount", "Median (ms)", "Avg (ms)", "Min (ms)", "Coins", "Verdict");

        for (String file : FILES) {
            if (!Files.exists(Path.of(file))) {
                System.out.println("Skipping " + file + " (file not found)");
                continue;
            }
            int[] coins = CurrencyLoader.load(file);
            String currency = Path.of(file).getFileName().toString().replace(".txt", "");

            for (int amount : AMOUNTS) {
                Result optimum = new BFSVerifier().solve(coins, amount);   // the correct answer
                BranchAndBoundSolver bb = new BranchAndBoundSolver();

                for (CoinChangeSolver solver : new CoinChangeSolver[] {new GreedySolver(), new DPSolver(), bb, new BFSVerifier()}) {
                    String[] m = measure(solver, coins, amount, optimum);   // median, avg, min, coins, verdict
                    System.out.printf(ROW, currency, solver.name(), amount, m[0], m[1], m[2], m[3], m[4]);
                    csv.add(String.join(",", currency, solver.name(), String.valueOf(amount), m[0], m[1], m[2], m[3], m[4]));
                }
            }
            System.out.println();
        }

        Files.createDirectories(Path.of("results"));
        Files.write(Path.of("results/benchmark.csv"), csv);
        System.out.println("Saved " + (csv.size() - 1) + " rows to results/benchmark.csv (checksum " + sink + ")");
    }

    // Returns {median ms, average ms, min ms, coin count, verdict}
    private static String[] measure(CoinChangeSolver solver, int[] coins, int amount, Result optimum) {
        System.gc();    // clean up first, so a garbage collection is less likely mid-measurement
        for (int i = 0; i < WARMUP_RUNS; i++) {
            sink += solver.solve(coins, amount).coinCount;
        }
        long[] times = new long[TIMED_RUNS];
        Result r = null;
        for (int i = 0; i < TIMED_RUNS; i++) {
            long start = System.nanoTime();
            r = solver.solve(coins, amount);
            times[i] = System.nanoTime() - start;
            sink += r.coinCount;
        }
        Arrays.sort(times);

        String coinCount = "impossible";
        if (r.possible) {
            coinCount = String.valueOf(r.coinCount);
        }
        return new String[] {ms(times[TIMED_RUNS / 2]), ms(Arrays.stream(times).average().getAsDouble()), ms(times[0]),
            coinCount, BFSVerifier.verify(r, coins, amount, optimum).toString()};
    }

    private static String ms(double nanos) {
        return String.format(Locale.ROOT, "%.4f", nanos / 1e6);
    }
}
