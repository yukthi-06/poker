package com.vypeensoft.poker.engine;

import com.vypeensoft.poker.cards.Card;
import com.vypeensoft.poker.cards.Rank;
import com.vypeensoft.poker.cards.Suit;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Evaluates a poker hand and determines its rank and strength.
 */
public class HandEvaluator {

    public enum HandRank {
        HIGH_CARD(1),
        ONE_PAIR(2),
        TWO_PAIR(3),
        THREE_OF_A_KIND(4),
        STRAIGHT(5),
        FLUSH(6),
        FULL_HOUSE(7),
        FOUR_OF_A_KIND(8),
        STRAIGHT_FLUSH(9),
        ROYAL_FLUSH(10);

        private final int value;

        HandRank(int value) {
            this.value = value;
        }

        public int getValue() {
            return value;
        }
    }

    public static class HandResult implements Comparable<HandResult> {
        public final HandRank rank;
        public final List<Card> tieBreakers;

        public HandResult(HandRank rank, List<Card> tieBreakers) {
            this.rank = rank;
            this.tieBreakers = tieBreakers;
        }

        @Override
        public int compareTo(HandResult o) {
            if (this.rank.getValue() != o.rank.getValue()) {
                return Integer.compare(this.rank.getValue(), o.rank.getValue());
            }
            for (int i = 0; i < Math.min(this.tieBreakers.size(), o.tieBreakers.size()); i++) {
                int comp = Integer.compare(this.tieBreakers.get(i).getRank().getValue(), o.tieBreakers.get(i).getRank().getValue());
                if (comp != 0) return comp;
            }
            return 0;
        }
    }

    /**
     * Evaluates the given hand.
     * @param hand the hand to evaluate
     * @return the result of the evaluation
     */
    public static HandResult evaluate(Hand hand) {
        List<Card> cards = hand.getCards();
        if (cards.size() != 5) {
            throw new IllegalArgumentException("Hand must have exactly 5 cards.");
        }
        
        Collections.sort(cards, Collections.reverseOrder());

        boolean isFlush = checkFlush(cards);
        boolean isStraight = checkStraight(cards);

        Map<Rank, Integer> rankCounts = getRankCounts(cards);
        int maxCount = 0;
        int pairCount = 0;

        for (int count : rankCounts.values()) {
            if (count > maxCount) maxCount = count;
            if (count == 2) pairCount++;
        }

        if (isFlush && isStraight) {
            if (cards.get(0).getRank() == Rank.ACE && cards.get(4).getRank() == Rank.TEN) {
                return new HandResult(HandRank.ROYAL_FLUSH, cards);
            }
            return new HandResult(HandRank.STRAIGHT_FLUSH, cards);
        }

        if (maxCount == 4) {
            return new HandResult(HandRank.FOUR_OF_A_KIND, getSortedTieBreakers(cards, rankCounts, 4));
        }

        if (maxCount == 3 && pairCount == 1) {
            return new HandResult(HandRank.FULL_HOUSE, getSortedTieBreakers(cards, rankCounts, 3));
        }

        if (isFlush) {
            return new HandResult(HandRank.FLUSH, cards);
        }

        if (isStraight) {
            return new HandResult(HandRank.STRAIGHT, cards);
        }

        if (maxCount == 3) {
            return new HandResult(HandRank.THREE_OF_A_KIND, getSortedTieBreakers(cards, rankCounts, 3));
        }

        if (pairCount == 2) {
            return new HandResult(HandRank.TWO_PAIR, getSortedTieBreakers(cards, rankCounts, 2));
        }

        if (pairCount == 1) {
            return new HandResult(HandRank.ONE_PAIR, getSortedTieBreakers(cards, rankCounts, 2));
        }

        return new HandResult(HandRank.HIGH_CARD, cards);
    }

    private static boolean checkFlush(List<Card> cards) {
        Suit firstSuit = cards.get(0).getSuit();
        for (Card card : cards) {
            if (card.getSuit() != firstSuit) return false;
        }
        return true;
    }

    private static boolean checkStraight(List<Card> cards) {
        for (int i = 0; i < cards.size() - 1; i++) {
            if (cards.get(i).getRank().getValue() - 1 != cards.get(i + 1).getRank().getValue()) {
                // Special case: A, 5, 4, 3, 2
                if (i == 0 && cards.get(0).getRank() == Rank.ACE && cards.get(1).getRank() == Rank.FIVE) {
                    continue;
                }
                return false;
            }
        }
        return true;
    }

    private static Map<Rank, Integer> getRankCounts(List<Card> cards) {
        Map<Rank, Integer> counts = new HashMap<>();
        for (Card card : cards) {
            counts.put(card.getRank(), counts.getOrDefault(card.getRank(), 0) + 1);
        }
        return counts;
    }

    private static List<Card> getSortedTieBreakers(List<Card> cards, Map<Rank, Integer> rankCounts, int mainGroupSize) {
        List<Card> mainGroup = new ArrayList<>();
        List<Card> kickers = new ArrayList<>();

        for (Card card : cards) {
            if (rankCounts.get(card.getRank()) == mainGroupSize) {
                mainGroup.add(card);
            } else if (rankCounts.get(card.getRank()) == 2 && mainGroupSize == 2) {
                 mainGroup.add(card); // For two pair
            } else {
                kickers.add(card);
            }
        }
        
        // Sort main groups and kickers appropriately
        mainGroup.addAll(kickers);
        return mainGroup;
    }
}
