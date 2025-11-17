package CardSelector;

import ch.aplu.jcardgame.*;

import java.util.List;

public interface CardSelector {
    Card selectCard(Hand hand, List<Card> trickCards, List<Card> cardsPlayed, String trumpSuit);
}
