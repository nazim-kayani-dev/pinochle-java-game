package Meld;

import CardEnum.Rank;
import ch.aplu.jcardgame.Card;

import java.util.Arrays;
import java.util.List;

public class RoyalMarriageMeld extends MeldStrategy
{

	@Override
	public List<String> checkMeld(List<Card> list)
	{
		List<String> cardsToCheck = Arrays.asList(
				Rank.QUEEN.getRankCardValue() + trumpSuit,
				Rank.KING.getRankCardValue() + trumpSuit);
		if (checkCardInList(list, cardsToCheck)) {
			return cardsToCheck;
		}
		return null;
	}

	@Override
	public int getScore()
	{
		return 40;
	}
}
