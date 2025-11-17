package Meld;

import ch.aplu.jcardgame.*;

import java.util.*;

public class TenToAceRunMeld extends MeldStrategy
{

    @Override
    public List<String> checkMeld(List<Card> list)
    {
        List<String> cardsToCheck = getTenToAceCards();
        if (checkCardInList(list, cardsToCheck)) {
            return cardsToCheck;
        }
        return null;
    }

    @Override
    public int getScore()
    {
        return 150;
    }
}