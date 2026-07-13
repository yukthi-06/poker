package com.vypeensoft.poker.ai;

import com.vypeensoft.poker.cards.Card;
import com.vypeensoft.poker.engine.HandEvaluator;
import com.vypeensoft.poker.players.Player;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * Represents an AI Poker player.
 */
public class AIPlayer extends Player {
    public enum Difficulty {
        EASY, MEDIUM, HARD
    }

    private final Difficulty difficulty;
    private final Random random;

    public AIPlayer(String name, int startingChips, Difficulty difficulty) {
        super(name, startingChips);
        this.difficulty = difficulty;
        this.random = new Random();
    }

    /**
     * AI logic to decide which cards to discard during the draw phase.
     * @return List of cards to discard.
     */
    public List<Card> decideDiscards() {
        List<Card> discards = new ArrayList<>();
        HandEvaluator.HandResult currentResult = HandEvaluator.evaluate(getHand());
        
        // Simple AI: keep anything that's part of a winning combo
        // Discard high cards if we have nothing.
        if (currentResult.rank == HandEvaluator.HandRank.HIGH_CARD) {
            // Keep top 2 highest cards, discard rest
            List<Card> cards = getHand().getCards();
            cards.sort(java.util.Collections.reverseOrder());
            for (int i = 2; i < cards.size(); i++) {
                discards.add(cards.get(i));
            }
        } else if (currentResult.rank == HandEvaluator.HandRank.ONE_PAIR) {
            // Keep the pair, discard the rest
            List<Card> tieBreakers = currentResult.tieBreakers;
            for (Card card : getHand().getCards()) {
                if (!tieBreakers.contains(card)) {
                    discards.add(card);
                }
            }
        }
        // Higher hands: don't discard anything for simplicity in this basic AI
        return discards;
    }

    /**
     * AI logic to decide betting action.
     * @param callAmount The amount needed to call the current bet.
     * @param potSize The current size of the pot.
     * @return The amount to bet. 0 for fold (if call > 0) or check (if call == 0).
     */
    public int decideBet(int callAmount, int potSize) {
        HandEvaluator.HandResult currentResult = HandEvaluator.evaluate(getHand());
        int strength = currentResult.rank.getValue();

        // Very basic logic based on difficulty
        int riskTolerance = (difficulty == Difficulty.HARD) ? 20 : (difficulty == Difficulty.MEDIUM) ? 10 : 5;
        
        if (strength >= 2 || random.nextInt(100) < riskTolerance) { // Playable hand or bluff
            if (strength >= 3 && getChips() > callAmount * 2) {
                // Raise
                return callAmount + 50; 
            }
            // Call
            return Math.min(getChips(), callAmount);
        }

        // Fold or Check
        return 0;
    }
}
