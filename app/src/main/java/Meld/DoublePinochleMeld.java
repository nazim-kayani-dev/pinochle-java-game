package Meld;

import CardEnum.Rank;
import CardEnum.Suit;
import ch.aplu.jcardgame.Card;
import java.util.Arrays;
import java.util.List;

public class DoublePinochleMeld extends MeldStrategy {

    @Override
    public List<String> checkMeld(List<Card> list)
    {
        List<String> cardsToCheck = Arrays.asList(
                Rank.JACK.getRankCardValue() + Suit.DIAMONDS.getSuitShortHand(),
                Rank.JACK.getRankCardValue() + Suit.DIAMONDS.getSuitShortHand(),
                Rank.QUEEN.getRankCardValue() + Suit.SPADES.getSuitShortHand(),
                Rank.QUEEN.getRankCardValue() + Suit.SPADES.getSuitShortHand()
        );
        if (checkCardInList(list, cardsToCheck)) {
            return cardsToCheck;
        }
        return null;
    }

    @Override
    public int getScore()
    {
        return 300;
    }
}
