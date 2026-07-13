package com.vypeensoft.poker.engine;

/**
 * Represents the main pot for chips.
 */
public class Pot {
    private int amount;

    public Pot() {
        this.amount = 0;
    }

    public void addChips(int chips) {
        if (chips > 0) {
            this.amount += chips;
        }
    }

    public void reset() {
        this.amount = 0;
    }

    public int getAmount() {
        return amount;
    }
}
