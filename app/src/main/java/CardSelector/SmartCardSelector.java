package CardSelector;

import CardEnum.Rank;
import CardEnum.Suit;
import ch.aplu.jcardgame.*;

import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

public class SmartCardSelector implements CardSelector
{

    @Override
    public Card selectCard(Hand hand, List<Card> trickCards, List<Card> cardsPlayed, String trumpSuit)
    {
        List<Card> handCards = hand.getCardList();
        if (handCards.isEmpty())
        {
            return null;
        }

        // If starting the trick
        if (trickCards.isEmpty())
        {
            // Play lowest non-trump card
            return handCards.stream()
                    .sorted(Comparator.comparingInt(card -> {
                        Rank r = (Rank) card.getRank();
                        Suit s = (Suit) card.getSuit();
                        int base = r.getScoreValue();
                        return s.getSuitShortHand().equals(trumpSuit) ? base + 100 : base;
                    }))
                    .findFirst()
                    .orElse(handCards.get(0));
        }

        // Following another player's lead
        Card leadCard = trickCards.get(0);
        Suit leadSuit = (Suit) leadCard.getSuit();
        Rank leadRank = (Rank) leadCard.getRank();

        List<Card> matchingSuit = handCards.stream()
                .filter(c -> ((Suit) c.getSuit()).getSuitShortHand().equals(leadSuit.getSuitShortHand()))
                .collect(Collectors.toList());

        List<Card> trumpCards = handCards.stream()
                .filter(c -> ((Suit) c.getSuit()).getSuitShortHand().equals(trumpSuit))
                .collect(Collectors.toList());

        // Can follow suit?
        if (!matchingSuit.isEmpty()) {
            // Play lowest card that can win
            List<Card> winningCards = matchingSuit.stream()
                    .filter(c -> ((Rank) c.getRank()).getRankCardValue() > leadRank.getRankCardValue())
                    .collect(Collectors.toList());

            if (!winningCards.isEmpty()) {
                return winningCards.stream()
                        .min(Comparator.comparingInt(c -> ((Rank) c.getRank()).getRankCardValue()))
                        .get();
            }

            // Can't win, play lowest in suit
            return matchingSuit.stream()
                    .min(Comparator.comparingInt(c -> ((Rank) c.getRank()).getRankCardValue()))
                    .get();
        }

        // Can't follow suit: play the lowest trump to try win
        if (!trumpCards.isEmpty()) {
            return trumpCards.stream()
                    .min(Comparator.comparingInt(c -> ((Rank) c.getRank()).getRankCardValue()))
                    .get();
        }

        // No options, throw away lowest card
        return handCards.stream()
                .min(Comparator.comparingInt(c -> ((Rank) c.getRank()).getRankCardValue()))
                .get();
    }
}
