package com.mycompany.coinchange;

public class BBNode implements Comparable<BBNode> {

    private final int level;        // index of the next coin type to decide
    private final int remaining;    // amount still to pay
    private final int coinsUsed;    // coins taken so far
    private final int bound;        // lower bound: fewest coins any solution below this node can use
    private final int[] counts;     // counts[i] = how many of coins[i] were taken

    public BBNode(int level, int remaining, int coinsUsed, int bound, int[] counts) {
        this.level = level;
        this.remaining = remaining;
        this.coinsUsed = coinsUsed;
        this.bound = bound;
        this.counts = counts;
    }

    public int getLevel() {
        return level;
    }

    public int getRemaining() {
        return remaining;
    }

    public int getCoinsUsed() {
        return coinsUsed;
    }

    public int getBound() {
        return bound;
    }

    public int[] getCounts() {
        return counts;
    }

    // Lets the PriorityQueue order nodes: the smaller bound comes out first
    @Override
    public int compareTo(BBNode other) {
        return Integer.compare(this.bound, other.bound);
    }
}
