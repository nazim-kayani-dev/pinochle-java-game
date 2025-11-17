package Meld;

import CardEnum.Rank;
import CardEnum.Suit;
import ch.aplu.jcardgame.Card;

import java.util.Arrays;
import java.util.List;

public class CommonMarriageMeld extends MeldStrategy
{

	@Override
	public List<String> checkMeld(List<Card> list)
	{
		for (Suit suit : Suit.values()) {
			if (!suit.getSuitShortHand().equals(trumpSuit)) {
				List<String> cardsToCheck = Arrays.asList(
						Rank.QUEEN.getRankCardValue() + suit.getSuitShortHand(),
						Rank.KING.getRankCardValue() + suit.getSuitShortHand()
				);
				if (checkCardInList(list, cardsToCheck)) {
					return cardsToCheck;
				}
			}
		}
		return null;
	}

	@Override
	public int getScore()
	{
		return 20;
	}
}
