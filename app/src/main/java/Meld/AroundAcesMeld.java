package Meld;

import CardEnum.Rank;
import CardEnum.Suit;
import ch.aplu.jcardgame.Card;
import java.util.Arrays;
import java.util.List;

public class AroundAcesMeld extends MeldStrategy
{

    @Override
    public List<String> checkMeld(List<Card> list)
    {
        List<String> cardsToCheck = Arrays.asList(
                Rank.ACE.getRankCardValue() + Suit.SPADES.getSuitShortHand(),
                Rank.ACE.getRankCardValue() + Suit.HEARTS.getSuitShortHand(),
                Rank.ACE.getRankCardValue() + Suit.CLUBS.getSuitShortHand(),
                Rank.ACE.getRankCardValue() + Suit.DIAMONDS.getSuitShortHand()
        );
        if (checkCardInList(list, cardsToCheck)) {
            return cardsToCheck;
        }
        return null;
    }

    @Override
    public int getScore()
    {
        return 100;
    }
}
