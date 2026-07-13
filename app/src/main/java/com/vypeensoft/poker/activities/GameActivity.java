package com.vypeensoft.poker.activities;

import android.os.Bundle;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;
import android.view.View;

import androidx.appcompat.app.AppCompatActivity;

import com.vypeensoft.poker.R;
import com.vypeensoft.poker.ai.AIPlayer;
import com.vypeensoft.poker.cards.Card;
import com.vypeensoft.poker.engine.GameState;
import com.vypeensoft.poker.engine.PokerGame;
import com.vypeensoft.poker.players.Player;
import com.vypeensoft.poker.storage.SettingsManager;
import com.vypeensoft.poker.storage.StatisticsManager;

import java.util.ArrayList;
import java.util.List;

public class GameActivity extends AppCompatActivity implements PokerGame.GameListener {

    private PokerGame game;
    private Player human;
    private AIPlayer ai;
    

    private View rootContainer;
    private TextView tvPot;
    private TextView tvPlayerInfo;
    private TextView tvAiInfo;
    private TextView tvStatus;
    
    private LinearLayout layoutPlayerCards;
    private LinearLayout layoutAiCards;
    
    private Button btnFold, btnCallCheck, btnRaise, btnDraw, btnDeal;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_game);
        
        rootContainer = findViewById(R.id.rootContainer);
        tvPot = findViewById(R.id.tvPot);
        tvPlayerInfo = findViewById(R.id.tvPlayerInfo);
        tvAiInfo = findViewById(R.id.tvAiInfo);
        tvStatus = findViewById(R.id.tvStatus);
        
        layoutPlayerCards = findViewById(R.id.layoutPlayerCards);
        layoutAiCards = findViewById(R.id.layoutAiCards);
        
        btnFold = findViewById(R.id.btnFold);
        btnCallCheck = findViewById(R.id.btnCallCheck);
        btnRaise = findViewById(R.id.btnRaise);
        btnDraw = findViewById(R.id.btnDraw);
        btnDeal = findViewById(R.id.btnDeal);
        
        SettingsManager.Settings settings = SettingsManager.getInstance().getSettings();
        
        human = new Player("Player", settings.startingChips);
        AIPlayer.Difficulty diff = AIPlayer.Difficulty.valueOf(settings.difficulty);
        ai = new AIPlayer("AI", settings.startingChips, diff);
        
        game = new PokerGame(human, ai);
        game.setGameListener(this);
        
        setupButtons();
        updateUI();
    }

    private void setupButtons() {
        btnDeal.setOnClickListener(v -> {
            tvStatus.setText("");
            rootContainer.setBackgroundColor(android.graphics.Color.BLACK);
            game.startNewGame();
        });
        
        btnFold.setOnClickListener(v -> game.playerActionFold(human));
        
        btnCallCheck.setOnClickListener(v -> game.playerActionCall(human));
        
        btnRaise.setOnClickListener(v -> {
            // Simplified raise (fixed amount 50)
            game.playerActionRaise(human, 50);
        });
        
        btnDraw.setOnClickListener(v -> {
            List<Card> discards = new ArrayList<>();
            for (Card c : human.getHand().getCards()) {
                if (c.isSelected()) {
                    discards.add(c);
                }
            }
            game.replaceCards(human, discards);
        });
    }

    @Override
    public void onStateChanged(GameState newState) {
        updateUI();
    }

    @Override
    public void onPlayerAction(Player player, String action) {
        // No longer logging basic actions as per user request
        updateUI();
    }

    @Override
    public void onShowdown(List<Player> winners) {
        com.vypeensoft.poker.engine.HandEvaluator.HandResult p1Result = com.vypeensoft.poker.engine.HandEvaluator.evaluate(human.getHand());
        com.vypeensoft.poker.engine.HandEvaluator.HandResult p2Result = com.vypeensoft.poker.engine.HandEvaluator.evaluate(ai.getHand());
        
        String p1Hand = p1Result.rank.name().replace("_", " ");
        String p2Hand = p2Result.rank.name().replace("_", " ");

        StringBuilder sb = new StringBuilder();
        
        if (winners.size() == 2) {
            sb.append("Tie! Both players had a ").append(p1Hand).append(".");
            rootContainer.setBackgroundColor(android.graphics.Color.BLUE);
        } else if (winners.contains(human)) {
            sb.append("Your ").append(p1Hand).append(" beats the AI's ").append(p2Hand).append(".");
            StatisticsManager.getInstance().recordWin(game.getPot().getAmount());
            rootContainer.setBackgroundColor(android.graphics.Color.GREEN);
        } else {
            sb.append("The AI's ").append(p2Hand).append(" beats your ").append(p1Hand).append(".");
            StatisticsManager.getInstance().recordLoss(0);
            rootContainer.setBackgroundColor(android.graphics.Color.RED);
        }
        
        tvStatus.setText(sb.toString());
        updateUI();
    }

    private void updateUI() {

        tvPot.setText("Pot: " + game.getPot().getAmount());
        
        tvPlayerInfo.setText(human.getName() + ": " + human.getChips() + " chips (Bet: " + human.getCurrentBet() + ")");
        tvAiInfo.setText(ai.getName() + ": " + ai.getChips() + " chips (Bet: " + ai.getCurrentBet() + ")");
        
        if (human.getHand().getCards().isEmpty()) {
            renderPlaceholderCards(layoutPlayerCards, 5);
        } else {
            renderCards(layoutPlayerCards, human.getHand().getCards(), true);
        }
        
        // Show AI cards only at showdown
        if (ai.getHand().getCards().isEmpty()) {
            renderPlaceholderCards(layoutAiCards, 5);
        } else if (game.getCurrentState() == GameState.GAME_OVER || game.getCurrentState() == GameState.SHOWDOWN) {
            renderCards(layoutAiCards, ai.getHand().getCards(), true);
        } else {
            renderCards(layoutAiCards, ai.getHand().getCards(), false);
        }
        
        // Button states
        GameState state = game.getCurrentState();
        boolean betting = (state == GameState.FIRST_BETTING || state == GameState.SECOND_BETTING);
        btnFold.setEnabled(betting);
        btnCallCheck.setEnabled(betting);
        btnRaise.setEnabled(betting);
        
        btnDraw.setEnabled(state == GameState.DRAW);
        btnDeal.setEnabled(state == GameState.MENU || state == GameState.GAME_OVER);
    }
    
    private void renderCards(LinearLayout layout, List<Card> cards, boolean isFaceUp) {
        layout.removeAllViews();
        for (Card card : cards) {
            Button btnCard = new Button(this);
            
            if (isFaceUp) {
                String rankStr;
                if (card.getRank().ordinal() <= com.vypeensoft.poker.cards.Rank.TEN.ordinal()) {
                    rankStr = String.valueOf(card.getRank().ordinal() + 2);
                } else {
                    rankStr = card.getRank().name().substring(0, 1); // J, Q, K, A
                }
                String suitStr;
                int textColor;
                switch(card.getSuit()) {
                    case HEARTS:
                        suitStr = "♥";
                        textColor = android.graphics.Color.RED;
                        break;
                    case DIAMONDS:
                        suitStr = "♦";
                        textColor = android.graphics.Color.RED;
                        break;
                    case CLUBS:
                        suitStr = "♣";
                        textColor = android.graphics.Color.BLACK;
                        break;
                    case SPADES:
                        suitStr = "♠";
                        textColor = android.graphics.Color.BLACK;
                        break;
                    default:
                        suitStr = card.getSuit().name().substring(0, 1);
                        textColor = android.graphics.Color.BLACK;
                }
                btnCard.setText(rankStr + "\n" + suitStr);
                btnCard.setTextColor(textColor);
                btnCard.setTextSize(18f);
                btnCard.setBackgroundResource(R.drawable.card_front);
            } else {
                btnCard.setText("");
                btnCard.setBackgroundResource(R.drawable.card_back);
            }

            LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(0, 250, 1.0f);
            params.setMargins(4, 4, 4, 4);
            btnCard.setLayoutParams(params);
            
            if (isFaceUp && card.isSelected()) {
                btnCard.setAlpha(0.5f);
            } else {
                btnCard.setAlpha(1.0f);
            }
            
            if (isFaceUp && game.getCurrentState() == GameState.DRAW) {
                btnCard.setOnClickListener(v -> {
                    card.setSelected(!card.isSelected());
                    renderCards(layout, cards, isFaceUp);
                });
            }
            layout.addView(btnCard);
        }
    }
    
    private void renderPlaceholderCards(LinearLayout layout, int count) {
        layout.removeAllViews();
        for (int i = 0; i < count; i++) {
            Button btnCard = new Button(this);
            btnCard.setText("");
            btnCard.setBackgroundResource(R.drawable.card_back);
            
            LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(0, 250, 1.0f);
            params.setMargins(4, 4, 4, 4);
            btnCard.setLayoutParams(params);
            
            layout.addView(btnCard);
        }
    }
}
