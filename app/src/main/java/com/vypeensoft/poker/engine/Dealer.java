package com.vypeensoft.poker.engine;

import com.vypeensoft.poker.cards.Deck;
import com.vypeensoft.poker.players.Player;
import java.util.List;

/**
 * Handles dealing cards to players.
 */
public class Dealer {
    private final Deck deck;

    public Dealer(Deck deck) {
        this.deck = deck;
    }

    public void dealStartingHands(List<Player> players) {
        deck.resetAndShuffle();
        for (Player p : players) {
            p.resetForNewRound();
        }
        for (int i = 0; i < 5; i++) {
            for (Player p : players) {
                p.getHand().addCard(deck.dealCard());
            }
        }
        for (Player p : players) {
            p.getHand().sort();
        }
    }

    public void dealReplacementCards(Player player, int count) {
        for (int i = 0; i < count; i++) {
            player.getHand().addCard(deck.dealCard());
        }
        player.getHand().sort();
    }
}
