package Meld;

import CardEnum.Rank;
import ch.aplu.jcardgame.Card;

import java.util.ArrayList;
import java.util.List;

public class DoubleRunMeld extends MeldStrategy
{
	public List<String> checkMeld(List<Card> list)
	{
		List<String> cardsToCheck = new ArrayList<>();
		cardsToCheck.addAll(getTenToAceCards());
		cardsToCheck.addAll(getTenToAceCards());  // duplicate for double run
		if (checkCardInList(list, cardsToCheck)) {
			return cardsToCheck;
		}
		return null;
	}

	public int getScore()
	{
		return 1500;
	}
}
