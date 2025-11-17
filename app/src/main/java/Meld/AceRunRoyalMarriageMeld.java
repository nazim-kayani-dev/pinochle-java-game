package Meld;

import CardEnum.Rank;
import ch.aplu.jcardgame.Card;

import java.util.ArrayList;
import java.util.List;

public class AceRunRoyalMarriageMeld extends MeldStrategy
{
	@Override
	public List<String> checkMeld(List<Card> list)
	{
		List<String> cardsToCheck = new ArrayList<>(getTenToAceCards());
		cardsToCheck.add(Rank.QUEEN.getRankCardValue() + trumpSuit);
		cardsToCheck.add(Rank.KING.getRankCardValue() + trumpSuit);
		if (checkCardInList(list, cardsToCheck)) {
			return cardsToCheck;
		}
		return null;
	}

	@Override
	public int getScore()
	{
		return 230;
	}
}
