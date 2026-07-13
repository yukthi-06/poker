package com.vypeensoft.poker.engine;

import com.vypeensoft.poker.players.Player;

import java.util.List;

/**
 * Manages betting rounds.
 */
public class BetManager {
    private final Pot pot;
    private int currentBet;

    public BetManager(Pot pot) {
        this.pot = pot;
        this.currentBet = 0;
    }

    public void reset() {
        currentBet = 0;
    }

    public boolean processBet(Player player, int amount) {
        if (amount < 0 || player.getChips() < amount) {
            return false;
        }
        player.deductChips(amount);
        pot.addChips(amount);
        player.setCurrentBet(player.getCurrentBet() + amount);
        
        if (player.getCurrentBet() > currentBet) {
            currentBet = player.getCurrentBet();
        }
        return true;
    }

    public int getCallAmount(Player player) {
        return currentBet - player.getCurrentBet();
    }

    public int getCurrentBet() {
        return currentBet;
    }
}
