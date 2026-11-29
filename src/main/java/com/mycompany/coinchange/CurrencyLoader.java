/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.coinchange;

/**
 *
 * @author yousefelarabielazzouzi
 */

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class CurrencyLoader {
    
    // Reads one coin per line from a file, e.g. "data/usd.txt"
    public static int[] load(String path) throws IOException {
        List<String> lines = Files.readAllLines(Path.of(path));
        List<Integer> values = new ArrayList<>();
        Set<Integer> seen = new HashSet<>();

        for (int i = 0; i < lines.size(); i++) {
            String line = lines.get(i);
            String trimmed = line.trim();
            if (trimmed.isEmpty()) {
                continue;                       // skip blank lines
            }

            int value;
            try {
                value = Integer.parseInt(trimmed);
            } catch (NumberFormatException e) {
                throw new IllegalArgumentException(
                    "Invalid coin '" + trimmed + "' in " + path);
            }

            if (value <= 0) {
                throw new IllegalArgumentException(
                    "coins must be positive, found " + value + " in " + path);
            }
            if (!seen.add(value)) {
                throw new IllegalArgumentException(
                    "Duplicate coins " + value + " in " + path);
            }

            values.add(value);
        }

        if (values.isEmpty()) {
            throw new IllegalArgumentException("No coins found in " + path);
        }

        int[] coins = new int[values.size()];
        for (int i = 0; i < coins.length; i++) {
            coins[i] = values.get(i);
        }
        return coins;
    }

    // Euclid's algorithm: gcd(a, b) = gcd(b, a % b), until b becomes 0
    public static int gcd(int a, int b) {
        while (b != 0) {
            int remainder = a % b;
            a = b;
            b = remainder;
        }
        return a;
    }

    // GCD of the whole array
    public static int gcdOf(int[] coins) {
        int g = coins[0];
        for (int i = 1; i < coins.length; i++) {
            g = gcd(g, coins[i]);
            if (g == 1) {
                break;                          // can't get smaller than 1
            }
        }
        return g;
    }
}
