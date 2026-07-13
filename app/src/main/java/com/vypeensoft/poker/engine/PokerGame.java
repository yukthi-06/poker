package com.vypeensoft.poker.engine;

import com.vypeensoft.poker.ai.AIPlayer;
import com.vypeensoft.poker.cards.Card;
import com.vypeensoft.poker.players.Player;

import java.util.ArrayList;
import java.util.List;

/**
 * Main game engine orchestrating the Poker game.
 */
public class PokerGame {
    private final List<Player> players;
    private final Dealer dealer;
    private final Pot pot;
    private final BetManager betManager;
    private GameState currentState;
    private int currentPlayerIndex;
    
    public interface GameListener {
        void onStateChanged(GameState newState);
        void onPlayerAction(Player player, String action);
        void onShowdown(List<Player> winners);
    }

    private GameListener listener;

    public PokerGame(Player human, AIPlayer ai) {
        players = new ArrayList<>();
        players.add(human);
        players.add(ai);
        
        dealer = new Dealer(new com.vypeensoft.poker.cards.Deck());
        pot = new Pot();
        betManager = new BetManager(pot);
        currentState = GameState.MENU;
    }

    public void setGameListener(GameListener listener) {
        this.listener = listener;
    }

    public void startNewGame() {
        pot.reset();
        betManager.reset();
        dealer.dealStartingHands(players);
        changeState(GameState.FIRST_BETTING);
        currentPlayerIndex = 0; // Human starts
    }

    private void changeState(GameState newState) {
        currentState = newState;
        if (listener != null) {
            listener.onStateChanged(newState);
        }
    }

    public void playerActionCall(Player player) {
        int callAmount = betManager.getCallAmount(player);
        if (betManager.processBet(player, callAmount)) {
            notifyAction(player, callAmount == 0 ? "Check" : "Call");
            nextPlayerTurn();
        }
    }

    public void playerActionRaise(Player player, int raiseAmount) {
        int total = betManager.getCallAmount(player) + raiseAmount;
        if (betManager.processBet(player, total)) {
            notifyAction(player, "Raise " + raiseAmount);
            nextPlayerTurn();
        }
    }

    public void playerActionFold(Player player) {
        player.setFolded(true);
        notifyAction(player, "Fold");
        checkWinCondition();
    }
    
    public void replaceCards(Player player, List<Card> discards) {
        for (Card c : discards) {
            player.getHand().removeCard(c);
        }
        dealer.dealReplacementCards(player, discards.size());
        
        if (player instanceof AIPlayer) {
            nextPlayerTurn();
        } else {
            // After human draws, AI draws
            currentPlayerIndex = 1;
            aiDrawPhase();
            changeState(GameState.SECOND_BETTING);
            currentPlayerIndex = 0;
        }
    }

    private void aiDrawPhase() {
        AIPlayer ai = (AIPlayer) players.get(1);
        List<Card> discards = ai.decideDiscards();
        replaceCards(ai, discards);
    }

    private void nextPlayerTurn() {
        currentPlayerIndex = (currentPlayerIndex + 1) % players.size();
        
        // Simplified flow for 2 players
        if (currentPlayerIndex == 0) {
            // Round complete
            if (currentState == GameState.FIRST_BETTING) {
                changeState(GameState.DRAW);
            } else if (currentState == GameState.SECOND_BETTING) {
                changeState(GameState.SHOWDOWN);
                performShowdown();
            }
        } else {
            // AI Turn
            if (currentState == GameState.FIRST_BETTING || currentState == GameState.SECOND_BETTING) {
                AIPlayer ai = (AIPlayer) players.get(currentPlayerIndex);
                int callAmount = betManager.getCallAmount(ai);
                int bet = ai.decideBet(callAmount, pot.getAmount());
                
                if (bet == 0 && callAmount > 0) {
                    playerActionFold(ai);
                } else if (bet == callAmount) {
                    playerActionCall(ai);
                } else {
                    playerActionRaise(ai, bet - callAmount);
                }
            }
        }
    }

    private void checkWinCondition() {
        List<Player> active = new ArrayList<>();
        for (Player p : players) {
            if (!p.isFolded()) active.add(p);
        }
        
        if (active.size() == 1) {
            active.get(0).addChips(pot.getAmount());
            if (listener != null) listener.onShowdown(active);
            changeState(GameState.GAME_OVER);
        }
    }

    private void performShowdown() {
        Player p1 = players.get(0);
        Player p2 = players.get(1);
        
        HandEvaluator.HandResult r1 = HandEvaluator.evaluate(p1.getHand());
        HandEvaluator.HandResult r2 = HandEvaluator.evaluate(p2.getHand());
        
        int comp = r1.compareTo(r2);
        List<Player> winners = new ArrayList<>();
        if (comp > 0) {
            winners.add(p1);
            p1.addChips(pot.getAmount());
        } else if (comp < 0) {
            winners.add(p2);
            p2.addChips(pot.getAmount());
        } else {
            winners.add(p1);
            winners.add(p2);
            int split = pot.getAmount() / 2;
            p1.addChips(split);
            p2.addChips(split);
        }
        
        if (listener != null) {
            listener.onShowdown(winners);
        }
        changeState(GameState.GAME_OVER);
    }

    private void notifyAction(Player p, String action) {
        if (listener != null) {
            listener.onPlayerAction(p, action);
        }
    }

    public GameState getCurrentState() {
        return currentState;
    }

    public List<Player> getPlayers() {
        return players;
    }

    public Pot getPot() {
        return pot;
    }
}
