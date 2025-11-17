package Meld;

import CardEnum.Rank;
import CardEnum.Suit;
import ch.aplu.jcardgame.Card;
import java.util.Arrays;
import java.util.List;

public class JacksAboundMeld extends MeldStrategy
{
    public List<String> checkMeld(List<Card> list)
    {
        List<String> cardsToCheck = Arrays.asList(
                Rank.JACK.getRankCardValue() + Suit.SPADES.getSuitShortHand(),
                Rank.JACK.getRankCardValue() + Suit.SPADES.getSuitShortHand(),
                Rank.JACK.getRankCardValue() + Suit.HEARTS.getSuitShortHand(),
                Rank.JACK.getRankCardValue() + Suit.HEARTS.getSuitShortHand(),
                Rank.JACK.getRankCardValue() + Suit.CLUBS.getSuitShortHand(),
                Rank.JACK.getRankCardValue() + Suit.CLUBS.getSuitShortHand(),
                Rank.JACK.getRankCardValue() + Suit.DIAMONDS.getSuitShortHand(),
                Rank.JACK.getRankCardValue() + Suit.DIAMONDS.getSuitShortHand()
        );
        if (checkCardInList(list, cardsToCheck)) {
            return cardsToCheck;
        }
        return null;
    }

    public int getScore()
    {
        return 400;
    }
}
