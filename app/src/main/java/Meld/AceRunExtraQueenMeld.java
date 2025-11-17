package Meld;

import CardEnum.Rank;
import ch.aplu.jcardgame.Card;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class AceRunExtraQueenMeld extends MeldStrategy
{
    @Override
    public List<String> checkMeld(List<Card> list)
    {
        List<String> cardsToCheck = new ArrayList<>(getTenToAceCards());
        cardsToCheck.add(Rank.QUEEN.getRankCardValue() + trumpSuit);

        if (checkCardInList(list, cardsToCheck)) {
            return cardsToCheck;
        }
        return null;
    }

    public int getScore()
    {
        return 190;
    }
}
