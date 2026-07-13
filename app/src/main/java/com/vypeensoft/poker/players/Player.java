package com.vypeensoft.poker.players;

import com.vypeensoft.poker.engine.Hand;

/**
 * Base class for a Poker player.
 */
public class Player {
    private final String name;
    private int chips;
    private int currentBet;
    private final Hand hand;
    private boolean folded;
    private boolean isAllIn;

    public Player(String name, int startingChips) {
        this.name = name;
        this.chips = startingChips;
        this.hand = new Hand();
        resetForNewRound();
    }

    public void resetForNewRound() {
        this.hand.clear();
        this.currentBet = 0;
        this.folded = false;
        this.isAllIn = false;
    }

    public String getName() {
        return name;
    }

    public int getChips() {
        return chips;
    }

    public void addChips(int amount) {
        this.chips += amount;
    }

    public void deductChips(int amount) {
        if (amount >= chips) {
            this.chips = 0;
            this.isAllIn = true;
        } else {
            this.chips -= amount;
        }
    }

    public int getCurrentBet() {
        return currentBet;
    }

    public void setCurrentBet(int currentBet) {
        this.currentBet = currentBet;
    }

    public Hand getHand() {
        return hand;
    }

    public boolean isFolded() {
        return folded;
    }

    public void setFolded(boolean folded) {
        this.folded = folded;
    }

    public boolean isAllIn() {
        return isAllIn;
    }
}
