package Meld;

import CardEnum.Rank;
import ch.aplu.jcardgame.Card;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import Pinochle.Pinochle;

public abstract class MeldStrategy
{
    protected String trumpSuit;
    public abstract List<String> checkMeld(List<Card> hand);
    public abstract int getScore();

    public List<String> getTenToAceCards()
    {
        return Arrays.asList(
                Rank.ACE.getRankCardValue() + trumpSuit,
                Rank.JACK.getRankCardValue() + trumpSuit,
                Rank.QUEEN.getRankCardValue() + trumpSuit,
                Rank.KING.getRankCardValue() + trumpSuit,
                Rank.TEN.getRankCardValue() + trumpSuit);
    }

    public boolean checkCardInList(List<Card> cardList, List<String> cardsToCheck)
    {
        ArrayList<String> cardsToRemove = new ArrayList<>(cardsToCheck);
        for (Card card : cardList) {
            String cardName = Pinochle.getCardName(card);
            cardsToRemove.remove(cardName);
        }
        return cardsToRemove.isEmpty();
    }

    public void setTrumpSuitForMeld(String trumpSuit)
    {
        this.trumpSuit = trumpSuit;
    }
}
