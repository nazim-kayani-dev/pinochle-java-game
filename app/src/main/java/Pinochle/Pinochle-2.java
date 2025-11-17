package Pinochle;

import Meld.*;
import CardEnum.*;
import CardSelector.*;
import ch.aplu.jcardgame.*;
import ch.aplu.jgamegrid.*;

import java.util.*;
import java.util.List;
import java.util.stream.Collectors;

@SuppressWarnings("serial")
public class Pinochle
{
	private List<MeldStrategy> meldStrategies;
	private final List<Card> cardsPlayed = new ArrayList<>();
	private String trumpSuit = null;

	static public final int seed = 30008;
	static final Random random = new Random(seed);
	private final Properties properties;
	private final StringBuilder logResult = new StringBuilder();
	private final List<List<String>> playerAutoMovements = new ArrayList<>();


	private final String version = "1.0";
	public final int nbPlayers = 2;
	public final int nbStartCards = 12;
	private int currentBid = 0;
	private final Deck deck = new Deck(Suit.values(), Rank.values(), "cover");

	private boolean hasHumanBid = false;
	private int humanBid = 0;
	private final int BID_SELECTION_VALUE = 10;
	private final int MAX_SINGLE_BID = 20;
	private final int COMPUTER_PLAYER_INDEX = 0;
	private final int HUMAN_PLAYER_INDEX = 1;
	private boolean hasComputerPassed = false;
	private boolean hasHumanPassed = false;
	private int bidWinPlayerIndex = 0;
	private int computerTotalMelds = 0;
	private final List<Integer> computerAutoBids = new ArrayList<>();
	private final List<Integer> humanAutoBids = new ArrayList<>();
	private int computerAutoBidIndex = 0;
	private int humanAutoBidIndex = 0;
	private final boolean cutThroatEnabled;
	private final boolean smartBid;
	private final boolean additionalMelds;
	public static final String RANDOM_BID = "random";
	public static final String COMPUTER_BID = "computer";
	public static final String HUMAN_BID = "human";

	private Hand[] hands;
	private Hand[] trickWinningHands;

	private final int[] scores = new int[nbPlayers];

	private final int[] autoIndexHands = new int[nbPlayers];
	private boolean isAuto = false;
	private Hand playingArea;
	private Hand pack;

	PinochleDisplayer displayer;

	private void initScores()
	{
		Arrays.fill(scores, 0);
	}


	private int calculateMeldingScore(List<Card> list)
	{
		int score = 0;
		List<String> cardsToRemove;

		// Need to specify meld strategies
		for (MeldStrategy meld: meldStrategies)
		{
			cardsToRemove = meld.checkMeld(list);
			if (cardsToRemove != null)
			{
				score += meld.getScore();
				list = removeCardFromList(list, cardsToRemove);
			}
		}
		return score;
	}

	private Card selected;

	private void initGame()
	{
		hands = new Hand[nbPlayers];
		trickWinningHands = new Hand[nbPlayers];

		for (int i = 0; i < nbPlayers; i++) {
			hands[i] = new Hand(deck);
			trickWinningHands[i] = new Hand(deck);
		}

		playingArea = new Hand(deck);
		displayer.setAllHands(hands, trickWinningHands, playingArea);

		dealingOut(hands, nbPlayers, nbStartCards);
		displayer.setupPlayingArea();
		for (int i = 0; i < nbPlayers; i++) {
			hands[i].sort(Hand.SortType.SUITPRIORITY, false);
		}

		displayer.addClicker(this);
		displayer.setupHands(nbPlayers);
		displayer.setupTrickArea(nbPlayers);

		if (additionalMelds)
		{
			meldStrategies = Arrays.asList(new DoubleRunMeld(), new JacksAboundMeld(),new DoublePinochleMeld(),
					new AceRunRoyalMarriageMeld(),new AceRunExtraKingMeld(),new AceRunExtraQueenMeld(),
					new TenToAceRunMeld(),new AroundAcesMeld(),new RoyalMarriageMeld(),
					new PinochleMeld(),new CommonMarriageMeld(),new DixMeld());
		}
		else
		{
			meldStrategies = Arrays.asList(new AceRunExtraKingMeld(), new AceRunExtraQueenMeld(),
					new TenToAceRunMeld(), new RoyalMarriageMeld());
		}
	}


	// return random Card from ArrayList
	public static Card randomCard(ArrayList<Card> list)
	{
		int x = random.nextInt(list.size());
		return list.get(x);
	}

	public static String getCardName(Card card)
	{
		Rank rank = (Rank) card.getRank();
		Suit suit = (Suit) card.getSuit();
		return rank.getRankCardValue() + suit.getSuitShortHand();
	}

	public static boolean checkCardInList(List<Card> cardList, List<String> cardsToCheck)
	{
		ArrayList<String> cardsToRemove = new ArrayList<>(cardsToCheck);
		for (Card card : cardList) {
			String cardName = getCardName(card);
			cardsToRemove.remove(cardName);
		}
		return cardsToRemove.isEmpty();
	}

	private List<Card> removeCardFromList(List<Card> cardList, List<String> cardsToRemove)
	{
		List<Card> newCardList = new ArrayList<>();
		List<String> newCardsToRemove = new ArrayList<>(cardsToRemove);
		for (Card card : cardList) {
			String cardName = getCardName(card);
			if (newCardsToRemove.contains(cardName)) {
				newCardsToRemove.remove(cardName);
			} else {
				newCardList.add(card);
			}
		}
		return newCardList;
	}

	public Card getRandomCardForHand(Hand hand)
	{
		List<Card> existingCards = playingArea.getCardList();
		if (existingCards.isEmpty()) {
			int x = random.nextInt(hand.getCardList().size());
			return hand.getCardList().get(x);
		}

		displayer.delayThinking();
		Card existingCard = existingCards.get(0);
		Card higherCard = getHigherCardFromList(existingCard, hand.getCardList());
		if (higherCard != null) {
			return higherCard;
		}

		Card trumpCard = getTrumpCard(hand.getCardList());
		if (trumpCard != null) {
			return trumpCard;
		}

		int x = random.nextInt(hand.getCardList().size());
		return hand.getCardList().get(x);
	}

	private Rank getRankFromString(String cardName)
	{
		String rankString = cardName.substring(0, cardName.length() - 1);
		Integer rankValue = Integer.parseInt(rankString);

		for (Rank rank : Rank.values()) {
			if (rank.getShortHandValue() == rankValue) {
				return rank;
			}
		}

		return Rank.ACE;
	}

	private Suit getSuitFromString(String cardName)
	{
		String rankString = cardName.substring(0, cardName.length() - 1);
		String suitString = cardName.substring(cardName.length() - 1, cardName.length());
		Integer rankValue = Integer.parseInt(rankString);

		for (Suit suit : Suit.values()) {
			if (suit.getSuitShortHand().equals(suitString)) {
				return suit;
			}
		}
		return Suit.CLUBS;
	}


	private Card getCardFromList(List<Card> cards, String cardName)
	{
		Rank existingRank = getRankFromString(cardName);
		Suit existingSuit = getSuitFromString(cardName);
		for (Card card : cards) {
			Suit suit = (Suit) card.getSuit();
			Rank rank = (Rank) card.getRank();
			if (suit.getSuitShortHand().equals(existingSuit.getSuitShortHand())
					&& rank.getRankCardValue() == existingRank.getRankCardValue()) {
				return card;
			}
		}

		return null;
	}

	private Card applyAutoMovement(Hand hand, String nextMovement)
	{
		if (hand.isEmpty()) return null;
		String[] cardStrings = nextMovement.split("-");
		String cardDealtString = cardStrings[0];
		if (nextMovement.isEmpty()) {
			return null;
		}
		Card dealt = getCardFromList(hand.getCardList(), cardDealtString);
		if (dealt == null) {
			System.err.println("cannot draw card: " + cardDealtString + " - hand: " + hand.getCardList());
		}

		return dealt;
	}

	private void dealingOut(Hand[] hands, int nbPlayers, int nbCardsPerPlayer)
	{
		pack = deck.toHand(false);

		// Dealing the card by the game properties
		for (int i = 0; i < nbPlayers; i++) {
			String initialCardsKey = "players." + i + ".initialcards";
			String initialCardsValue = properties.getProperty(initialCardsKey);
			if (initialCardsValue == null) {
				continue;
			}
			String[] initialCards = initialCardsValue.split(",");
			for (String initialCard : initialCards) {
				if (initialCard.length() <= 1) {
					continue;
				}
				Card card = getCardFromList(pack.getCardList(), initialCard);
				if (card != null) {
					card.removeFromHand(false);
					hands[i].insert(card, false);
				}
			}
		}

		// Dealing the card by random
		for (int i = 0; i < nbPlayers; i++) {
			int cardsToDealt = nbCardsPerPlayer - hands[i].getNumberOfCards();

			for (int j = 0; j < cardsToDealt; j++) {
				if (pack.isEmpty()) {
					return;
				}
				Card dealt = randomCard(pack.getCardList());
				dealt.removeFromHand(false);
				hands[i].insert(dealt, false);
			}
		}

	}


	// Adapted function to adapt rule-based bidding
	private void askForBidForPlayerIndex(int playerIndex)
	{
		if (playerIndex == COMPUTER_PLAYER_INDEX) {
			int bidValue = 0;

			if (smartBid) {
				bidValue = smartBidValue();
			} else if (isAuto && computerAutoBids != null && computerAutoBidIndex < computerAutoBids.size()) {
				bidValue = computerAutoBids.get(computerAutoBidIndex);
				computerAutoBidIndex++;
			} else {
				Random random = new Random();
				int randomBidBase = random.nextInt(3);
				bidValue = randomBidBase * 10;
			}
			displayer.updateBidText(playerIndex, currentBid + bidValue, this);

			displayer.delayThinking();
			if (bidValue == 0) {
				hasComputerPassed = true;
				hasHumanBid = false;

				return;
			}

			currentBid += bidValue;
			displayer.updateBidText(playerIndex, 0, this);
			hasHumanBid = false;
		} else {
			displayer.askBidForHumanPlayer(this);
		}
	}

	private int smartBidValue()
	{
		int bidValue;
		List<Card> hand = hands[COMPUTER_PLAYER_INDEX].getCardList();
		Map<String, List<Card>> suitMap = getCardsBySuit(hand);

		// Determine assumed trump suit (most cards in suit) - if tie, random
		int maxCount = 0;
		List<String> candidates = new ArrayList<>();
		for (var entry : suitMap.entrySet()) {
			int count = entry.getValue().size();
			if (count > maxCount) {
				maxCount = count;
				candidates.clear();
				candidates.add(entry.getKey());
			} else if (count == maxCount) {
				candidates.add(entry.getKey());
			}
		}
		trumpSuit = candidates.get(random.nextInt(candidates.size()));
		List<Card> assumedTrumpCards = suitMap.get(trumpSuit);
		updateTrumpCardForMelds();

		computerTotalMelds = calculateMeldingScore(new ArrayList<>(hand)); // Copy hand

		if (currentBid == 0) {
			// First bid
			bidValue = computerTotalMelds;
		} else {
			int increase = (assumedTrumpCards.size() >= 6) ? MAX_SINGLE_BID : BID_SELECTION_VALUE;
			int newBid = currentBid + increase;

			// Check if the bid is worth it
			int majoritySuitValue = getCardValueSum(assumedTrumpCards);
			int highCardSuitValue = 0;
			for (var entry : suitMap.entrySet()) {
				int count = getHighCardCount(entry.getValue());
				if (count > highCardSuitValue) {
					highCardSuitValue = getCardValueSum(entry.getValue());
				}
			}

			int threshold = Math.max(majoritySuitValue, highCardSuitValue);
			// Don't overbid
			bidValue = (newBid < threshold + computerTotalMelds) ? increase : 0;
		}

		return bidValue;
	}

	private void askForBid()
	{
		displayer.drawBidButtons(this);
		displayer.displayBidButtons(false);
		String bidOrder = properties.getProperty("players.bid_first", "computer");
		String player0Bids = properties.getProperty("players.0.bids", "");
		String player1Bids = properties.getProperty("players.1.bids", "");

		if (player0Bids != null) {
			if (!player0Bids.isEmpty()) {
				List<String> bidStrings = Arrays.asList(player0Bids.split(","));
				computerAutoBids.addAll(bidStrings.stream().map(Integer::parseInt).toList());
			}
		}

		if (player1Bids != null) {
			if (!player1Bids.isEmpty()) {
				List<String> bidStrings = Arrays.asList(player1Bids.split(","));
				humanAutoBids.addAll(bidStrings.stream().map(Integer::parseInt).toList());
			}
		}

		boolean isContinueBidding = true;
		displayer.updateBidText(-1, 0, this);
		Random rand = new Random(1);
		int playerIndex = switch (bidOrder) {
			case RANDOM_BID -> rand.nextInt(nbPlayers);
			case COMPUTER_BID -> COMPUTER_PLAYER_INDEX;
			case HUMAN_BID -> HUMAN_PLAYER_INDEX;
			default -> COMPUTER_PLAYER_INDEX;
		};

		do {
			for (int i = 0; i < nbPlayers; i++) {
				askForBidForPlayerIndex(playerIndex);
				playerIndex = (playerIndex + 1) % nbPlayers;
				isContinueBidding = !hasHumanPassed && !hasComputerPassed;
				if (!isContinueBidding) {
					bidWinPlayerIndex = playerIndex;
					break;
				}
			}
		} while (isContinueBidding);

		displayer.removeBids();
		displayer.updateBidResult(bidWinPlayerIndex, this);
		addBidInfoToLog();
	}

	private void askForTrumpCard()
	{
		if (isAuto) {
			trumpSuit = properties.getProperty("players.trump", "C");
			displayer.updateTrumpCard(this);
			return;
		}

		displayer.addTrumpSelectors();
		if (bidWinPlayerIndex == COMPUTER_PLAYER_INDEX) {
			Suit selectedTrumpSuit = Arrays.stream(Suit.values()).findAny().get();
			trumpSuit = selectedTrumpSuit.getSuitShortHand();
		} else {
			displayer.chooseTrumpCard(this);
		}

		displayer.removeAllTrumpCard();
		displayer.updateTrumpCard(this);
	}

	private void addCardPlayedToLog(int player, Card card)
	{
		logResult.append("P").append(player).append("-");

		Rank cardRank = (Rank) card.getRank();
		Suit cardSuit = (Suit) card.getSuit();
		logResult.append(cardRank.getCardLog()).append(cardSuit.getSuitShortHand());

		logResult.append(",");
	}

	private void addBidInfoToLog()
	{
		logResult.append("Bid:").append(bidWinPlayerIndex).append("-").append(currentBid).append("\n");
	}

	private void addTrumpInfoToLog()
	{
		logResult.append("Trump: ").append(trumpSuit).append("\n");
		logResult.append("Melding Scores: ").append(scores[0]).append("-").append(scores[1]).append("\n");
	}

	private void addRoundInfoToLog(int roundNumber)
	{
		logResult.append("\n");
		logResult.append("Round").append(roundNumber).append(":");
	}

	private void addPlayerCardsToLog()
	{
		logResult.append("Initial Cards:");
		for (int i = 0; i < nbPlayers; i++) {
			logResult.append("P").append(i).append("-");
			logResult.append(convertCardListoString(hands[i]));
		}
	}

	private String convertCardListoString(Hand hand)
	{
		StringBuilder sb = new StringBuilder();
		sb.append(hand.getCardList().stream().map(card ->
		{
			Rank rank = (Rank) card.getRank();
			Suit suit = (Suit) card.getSuit();
			return rank.getCardLog() + suit.getSuitShortHand();
		}).collect(Collectors.joining(",")));
		sb.append("-");
		return sb.toString();
	}

	private void addEndOfGameToLog(List<Integer> winners)
	{
		logResult.append("\n");
		logResult.append("Trick Winning: ");
		for (int i = 0; i < nbPlayers; i++) {
			logResult.append("P").append(i).append(":");
			logResult.append(convertCardListoString(trickWinningHands[i]));
		}
		logResult.append("\n");
		logResult.append("Final Score: ");
		for (int i = 0; i < scores.length; i++) {
			logResult.append(scores[i]).append(",");
		}
		logResult.append("\n");
		logResult.append("Winners: ").append(String.join(", ", winners.stream().map(String::valueOf).collect(Collectors.toList())));
	}


	private boolean isSameSuit(Card card1, Card card2)
	{
		Suit card1Suit = (Suit) card1.getSuit();
		Suit card2Suit = (Suit) card2.getSuit();
		return card1Suit.getSuitShortHand().equals(card2Suit.getSuitShortHand());
	}

	private boolean isHigherRank(Card card1, Card card2)
	{
		Rank card2Rank = (Rank) card2.getRank();
		Rank card1Rank = (Rank) card1.getRank();
		return card1Rank.getRankCardValue() > card2Rank.getRankCardValue();
	}

	private Card getHigherCardFromList(Card existingCard, List<Card> cards)
	{
		return cards.stream().filter(playerCard ->
		{
			return isSameSuit(existingCard, playerCard) && isHigherRank(playerCard, existingCard);
		}).findAny().orElse(null);
	}

	private Card getTrumpCard(List<Card> cards)
	{
		return cards.stream().filter(playerCard ->
		{
			Suit playerCardSuit = (Suit) playerCard.getSuit();
			return playerCardSuit.getSuitShortHand().equals(trumpSuit);
		}).findAny().orElse(null);
	}

	public boolean checkValidTrick(Card playingCard, List<Card> playerCards, List<Card> existingCards)
	{
		if (existingCards.isEmpty()) {
			return true;
		}

		Suit playingSuit = (Suit) playingCard.getSuit();
		Rank playingRank = (Rank) playingCard.getRank();
		Card existingCard = existingCards.get(0);
		Suit existingSuit = (Suit) existingCard.getSuit();
		Rank existingRank = (Rank) existingCard.getRank();

		if (playingSuit.getSuitShortHand().equals(existingSuit.getSuitShortHand()) && playingRank.getRankCardValue() > existingRank.getRankCardValue()) {
			return true;
		}

		Card higherCard = getHigherCardFromList(existingCard, playerCards);
		if (higherCard != null) {
			return false;
		}

		boolean isExistingTrump = existingSuit.getSuitShortHand().equals(trumpSuit);
		boolean isPlayingTrump = playingSuit.getSuitShortHand().equals(trumpSuit);

		if (isExistingTrump && isPlayingTrump) {
			return false;
		}

		if (isPlayingTrump) {
			return true;
		}

		Card trumpCard = getTrumpCard(playerCards);

		return trumpCard == null;
	}

	private int checkWinner(int playerIndex)
	{
		assert (playingArea.getCardList().size() == 2);
		int previousPlayerIndex = Math.abs(playerIndex - 1) % 2;
		Card card1 = playingArea.getCardList().get(0);
		Card card2 = playingArea.getCardList().get(1);

		boolean isHigherRankSameSuit = isSameSuit(card1, card2) && isHigherRank(card2, card1);
		if (isHigherRankSameSuit) {
			return playerIndex;
		}

		Suit card1Suit = (Suit) card1.getSuit();
		if (card1Suit.getSuitShortHand().equals(trumpSuit)) {
			return previousPlayerIndex;
		}

		Suit card2Suit = (Suit) card2.getSuit();
		if (card2Suit.getSuitShortHand().equals(trumpSuit)) {
			return playerIndex;
		}

		return previousPlayerIndex;
	}


	private void updateTrickScore()
	{
		for (int i = 0; i < nbPlayers; i++) {
			List<Card> cards = trickWinningHands[i].getCardList();
			int score = 0;
			for (Card card : cards) {
				Rank rank = (Rank) card.getRank();
				Suit suit = (Suit) card.getSuit();
				boolean isNineCard = rank.getRankCardValue() == Rank.NINE.getRankCardValue();
				boolean isTrumpCard = suit.getSuitShortHand().equals(trumpSuit);
				if (isNineCard && isTrumpCard) {
					score += Rank.NINE_TRUMP;
				} else {
					score += rank.getScoreValue();
				}
			}

			scores[i] += score;
			if (i == bidWinPlayerIndex) {
				if (scores[i] < currentBid) {
					scores[i] = 0;
				}
			}
		}
	}

	// Function to count cards by suit
	private Map<String, List<Card>> getCardsBySuit(List<Card> cards)
	{
		Map<String, List<Card>> suitMap = new HashMap<>();
		for (Card card : cards) {
			String suit = ((Suit) card.getSuit()).getSuitShortHand();
			suitMap.putIfAbsent(suit, new ArrayList<>());
			suitMap.get(suit).add(card);
		}
		return suitMap;
	}

	// Function to calculate total point value of a suit
	private int getCardValueSum(List<Card> cards)
	{
		int sum = 0;
		for (Card card : cards) {
			Rank rank = (Rank) card.getRank();
			boolean isTrumpNine = trumpSuit != null && rank == Rank.NINE && ((Suit) card.getSuit()).getSuitShortHand().equals(trumpSuit);
			sum += isTrumpNine ? Rank.NINE_TRUMP : rank.getScoreValue();
		}
		return sum;
	}

	// Function to calculate total point value of special cards
	private int getHighCardCount(List<Card> cards)
	{
		int count = 0;
		for (Card card : cards) {
			Rank rank = (Rank) card.getRank();
			if (rank == Rank.ACE || rank == Rank.TEN || rank == Rank.KING) {
				count++;
			}
		}
		return count;
	}

	private void playGame()
	{
		askForBid();
		askForTrumpCard();
		updateTrumpCardForMelds();
		if (cutThroatEnabled) {
			cutThroatMode();
		}

		for (int i = 0; i < nbPlayers; i++) {
			scores[i] = calculateMeldingScore(hands[i].getCardList());
			displayer.updateScore(i, scores);
			displayer.delayTime();
		}

		addTrumpInfoToLog();

		int nextPlayer = bidWinPlayerIndex;
		CardSelector cardSelector = new SmartCardSelector();
		int numberOfCards = hands[COMPUTER_PLAYER_INDEX].getNumberOfCards();
		addPlayerCardsToLog();
		for (int i = 0; i < numberOfCards; i++) {
			addRoundInfoToLog(i);
			for (int j = 0; j < nbPlayers; j++) {
				if (isAuto) {
					int nextPlayerAutoIndex = autoIndexHands[nextPlayer];
					List<String> nextPlayerMovement = playerAutoMovements.get(nextPlayer);
					String nextMovement = "";

					if (nextPlayerMovement.size() > nextPlayerAutoIndex && !nextPlayerMovement.equals("")) {
						nextMovement = nextPlayerMovement.get(nextPlayerAutoIndex);
						nextPlayerAutoIndex++;

						autoIndexHands[nextPlayer] = nextPlayerAutoIndex;
						Hand nextHand = hands[nextPlayer];

						// Apply movement for player
						selected = applyAutoMovement(nextHand, nextMovement);
						displayer.delayTime();
						if (selected != null) {
							selected.removeFromHand(true);
						} else {
							selected = getRandomCardForHand(hands[nextPlayer]);
							selected.removeFromHand(true);
						}
					} else {
						selected = getRandomCardForHand(hands[nextPlayer]);
						selected.removeFromHand(true);
					}
				}

				if (!isAuto) {
					if (HUMAN_PLAYER_INDEX == nextPlayer) {
						hands[HUMAN_PLAYER_INDEX].setTouchEnabled(true);

						displayer.setStatus("Player " + nextPlayer + " is playing. Please double click on a card to discard");
						selected = null;
						while (null == selected) {
							displayer.delayTime();
						}
						selected.removeFromHand(true);
					} else {
						displayer.setStatus("Player " + nextPlayer + " thinking...");
						if (nextPlayer == COMPUTER_PLAYER_INDEX) {
							selected = cardSelector.selectCard(hands[COMPUTER_PLAYER_INDEX], playingArea.getCardList(),
									cardsPlayed, trumpSuit);
						} else {
							selected = getRandomCardForHand(hands[nextPlayer]);
						}

						selected.removeFromHand(true);
					}
				}

				addCardPlayedToLog(nextPlayer, selected);
				playingArea.insert(selected, true);
				cardsPlayed.add(selected);

				displayer.setupPlayingArea();
				if (playingArea.getCardList().size() == 2) {
					displayer.delayTime();
					int trickWinPlayerIndex = checkWinner(nextPlayer);

					displayer.transferCardsToWinner(trickWinPlayerIndex, nbPlayers);

					nextPlayer = trickWinPlayerIndex;
				} else {
					nextPlayer = (nextPlayer + 1) % nbPlayers;
				}
			}
		}

		updateTrickScore();
	}

	private void updateTrumpCardForMelds()
	{
		for(MeldStrategy meld : meldStrategies)
		{
			meld.setTrumpSuitForMeld(trumpSuit);

		}
	}

	private void cutThroatMode()
	{
		// Display two cards
		if (!isAuto) {
			Hand middleCards = getTwoTopCards();
		 	displayer.displayTwoTopCards(middleCards);
			// Pick top two cards
			pickTwoTopCards(middleCards);
		}
		// Deal the rest of the stockpile
		dealingOutTheRest(nbPlayers, nbStartCards);
		// Redisplay again
	 	displayer.displayHands();

		pickTheBest();

		// Redisplay again
		displayer.displayHands();
	}

	private Hand getTwoTopCards()
	{
		// Get the top two cards
		Card firstCard = pack.getCardList().get(0);
		Card secondCard = pack.getCardList().get(1);

		// Add the cards into the middle pile
		Hand middleCards = new Hand(deck);
		firstCard.removeFromHand(false);
		middleCards.insert(firstCard, false);
		secondCard.removeFromHand(false);
		middleCards.insert(secondCard, false);

		return middleCards;
	}

	private void pickTwoTopCards(Hand middleCards)
	{
		// The human player pick the card
		if (bidWinPlayerIndex == HUMAN_PLAYER_INDEX) {
			displayer.humanSelect(middleCards, bidWinPlayerIndex, this);
			computerSelect(middleCards);
		} else {
			computerSelect(middleCards);
			displayer.humanSelect(middleCards, bidWinPlayerIndex, this);
		}
	}

	private void computerSelect(Hand middleCards)
	{
		selected = randomCard(middleCards.getCardList());
		selected.removeFromHand(false);
		hands[COMPUTER_PLAYER_INDEX].insert(selected, false);
	}

	private void dealingOutTheRest(int nbPlayers, int nbCardsPerPlayer)
	{
		// Dealing the card by the game properties
		for (int i = 0; i < nbPlayers; i++) {
			String extraCardsKey = "players." + i + ".extra_cards";
			String extraCardsValue = properties.getProperty(extraCardsKey);
			if (extraCardsValue == null) {
				continue;
			}

			String[] extraCards = extraCardsValue.split(",");
			for (String extraCard : extraCards) {
				if (extraCard.length() <= 1) {
					continue;
				}
				Card card = getCardFromList(pack.getCardList(), extraCard);
				if (card != null) {
					card.removeFromHand(false);
					hands[i].insert(card, false);
				}
			}
		}

		// Dealing the card by random
		for (int i = 0; i < nbPlayers; i++) {
			int cardsToDealt = nbCardsPerPlayer - hands[i].getNumberOfCards();

			for (int j = 0; j < cardsToDealt; j++) {
				if (pack.isEmpty()) {
					return;
				}
				Card dealt = randomCard(pack.getCardList());
				dealt.removeFromHand(false);
				hands[i].insert(dealt, false);
			}
		}


		int cardsToDealt = pack.getNumberOfCards();

		for (int i = 0; i < cardsToDealt / 2; i++) {
			if (pack.isEmpty()) {
				return;
			}

			Card dealt = randomCard(pack.getCardList());
			dealt.removeFromHand(false);

			hands[bidWinPlayerIndex].insert(dealt, false);

			dealt = randomCard(pack.getCardList());
			dealt.removeFromHand(false);
			hands[1 - bidWinPlayerIndex].insert(dealt, false);
		}
	}

	private void pickTheBest()
	{
		// Human player picking
		if (isAuto) {

			// Dealing the card by the game properties
			String finalCardsValue = properties.getProperty("players.1.final_cards");
			if (finalCardsValue == null) {
				return;
			}

			pack.insert(hands[HUMAN_PLAYER_INDEX], false);
			hands[HUMAN_PLAYER_INDEX].removeAll(false);
			String[] finalCards = finalCardsValue.split(",");

			for (String finalCard : finalCards) {
				if (finalCard.length() <= 1) {
					continue;
				}

				Card card = getCardFromList(pack.getCardList(), finalCard);
				if (card != null) {
					card.removeFromHand(false);
					hands[HUMAN_PLAYER_INDEX].insert(card, false);
				}
			}
			pack.removeAll(false);
		} else {
			while (hands[HUMAN_PLAYER_INDEX].getCardList().size() > nbStartCards) {
				Card card = randomCard(hands[HUMAN_PLAYER_INDEX].getCardList());
				card.removeFromHand(false);
			}
		}

		Map<String, List<Card>> suitMap = getCardsBySuit(hands[COMPUTER_PLAYER_INDEX].getCardList());
		List<Card> removeCards = new ArrayList<>();
		while (removeCards.size() < 12) {
			// Maximum number of a suit is 12
			int count = 12;
			String curSmallestSuit = "";
			for (var entry : suitMap.entrySet()) {
				if (trumpSuit.equals(entry.getKey())) {
					continue;
				}


				if (entry.getValue().size() < count) {
					count = entry.getValue().size();
					curSmallestSuit = entry.getKey();
				}
			}
			removeCards.addAll(suitMap.get(curSmallestSuit));
			suitMap.remove(curSmallestSuit);

			while (removeCards.size() > 12) {
				removeCards.remove(random.nextInt(removeCards.size()));
			}
		}

		for (Card card : removeCards) {
			card.removeFromHand(false);
		}
	}

	private void setupPlayerAutoMovements()
	{
		String player0AutoMovement = properties.getProperty("players.0.cardsPlayed");
		String player1AutoMovement = properties.getProperty("players.1.cardsPlayed");

		String[] playerMovements = new String[]{"", ""};
		if (player0AutoMovement != null) {
			playerMovements[0] = player0AutoMovement;
		}

		if (player1AutoMovement != null) {
			playerMovements[1] = player1AutoMovement;
		}

		for (int i = 0; i < playerMovements.length; i++) {
			String movementString = playerMovements[i];
			List<String> movements = Arrays.asList(movementString.split(","));
			playerAutoMovements.add(movements);
		}
	}

	// subnet mask - 426
	public String runApp()
	{
		displayer.displayTitle(version);
		initScores();
		displayer.setScoreLabel(nbPlayers, scores);
		setupPlayerAutoMovements();
		initGame();
		playGame();

		for (int i = 0; i < nbPlayers; i++) {
			displayer.updateScore(i, scores);
		}

		int maxScore = 0;
		for (int i = 0; i < nbPlayers; i++) {
			if (scores[i] > maxScore) {
				maxScore = scores[i];
			}
		}

		List<Integer> winners = new ArrayList<Integer>();
		for (int i = 0; i < nbPlayers; i++) {
			if (scores[i] == maxScore) {
				winners.add(i);
			}
		}
		String winText;
		if (winners.size() == 1) {
			winText = "Game over. Winner is player: " + winners.iterator().next();
		} else {
			winText = "Game Over. Drawn winners are players: " +
					String.join(", ", winners.stream().map(String::valueOf).collect(Collectors.toList()));
		}

		displayer.displayEnd(winText);
		addEndOfGameToLog(winners);

		return logResult.toString();
	}

	public Pinochle(Properties properties)
	{
		this.properties = properties;
		isAuto = Boolean.parseBoolean(properties.getProperty("isAuto"));
		int thinkingTime = Integer.parseInt(properties.getProperty("thinkingTime", "200"));
		int delayTime = Integer.parseInt(properties.getProperty("delayTime", "50"));
		this.cutThroatEnabled = Boolean.parseBoolean(properties.getProperty("mode.cutthroat", "false"));
		this.smartBid = Boolean.parseBoolean(properties.getProperty("players.0.smartbids", "false"));
		this.additionalMelds = Boolean.parseBoolean((properties.getProperty("melds.additional", "false")));
		this.displayer = new PinochleDisplayer(delayTime, thinkingTime);

	}

	public void setHasComputerPassed(boolean value)
	{
		this.hasComputerPassed = value;
	}

	public void setHasHumanBid(boolean value)
	{
		this.hasHumanBid = value;
	}

	public boolean getHasHumanBid()
	{
		return hasHumanBid;
	}

	public int getHumanBid()
	{
		return this.humanBid;
	}

	public void setHumanBid(int value)
	{
		this.humanBid = value;
	}

	public boolean getIsAuto()
	{
		return isAuto;
	}

	public List<Integer> getHumanAutoBids()
	{
		return humanAutoBids;
	}

	public int getHumanAutoBidIndex()
	{
		return humanAutoBidIndex;
	}

	public void setHumanAutoBidIndex(int humanAutoBidIndex)
	{
		this.humanAutoBidIndex = humanAutoBidIndex;
	}

	public void setHasHumanPassed(boolean hasHumanPassed)
	{
		this.hasHumanPassed = hasHumanPassed;
	}

	public boolean getHasHumanPassed()
	{
		return hasHumanPassed;
	}

	public void setTrumpSuit(String trumpSuit)
	{
		this.trumpSuit = trumpSuit;
	}

	public String getTrumpSuit()
	{
		return trumpSuit;
	}

	public void setSelected(Card selected)
	{
		this.selected = selected;
	}

	public void setCurrentBid(int currentBid)
	{
		this.currentBid = currentBid;
	}

	public int getCurrentBid()
	{
		return this.currentBid;
	}
}
