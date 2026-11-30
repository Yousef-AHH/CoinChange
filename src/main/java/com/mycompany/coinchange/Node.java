package com.mycompany.coinchange;

public class Node {

    private final int state;        // amount still to pay
    private final Node parent;      // the node we came from (null for the root)
    private final int action;       // the coin paid to get here (0 for the root)
    private final int pathCost;     // number of coins used so far

    public Node(int state, Node parent, int action, int pathCost) {
        this.state = state;
        this.parent = parent;
        this.action = action;
        this.pathCost = pathCost;
    }

    public int getState() {
        return state;
    }

    public Node getParent() {
        return parent;
    }

    public int getAction() {
        return action;
    }

    public int getPathCost() {
        return pathCost;
    }
}