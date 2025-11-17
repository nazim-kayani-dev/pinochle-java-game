package Meld;

import CardEnum.Rank;
import ch.aplu.jcardgame.Card;
import java.util.Collections;
import java.util.List;

public class DixMeld extends MeldStrategy {

    @Override
    public List<String> checkMeld(List<Card> list)
    {
        List<String> cardsToCheck = List.of(Rank.NINE.getRankCardValue() + trumpSuit);
        if (checkCardInList(list, cardsToCheck)) {
            return cardsToCheck;
        }
        return null;
    }

    @Override
    public int getScore()
    {
        return 10;
    }
}
