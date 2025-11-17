package Pinochle;

import CardEnum.Suit;
import ch.aplu.jcardgame.*;
import ch.aplu.jgamegrid.*;

import java.awt.*;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class PinochleDisplayer extends CardGame
{
	Font bigFont = new Font("Arial", Font.BOLD, 36);
	Font smallFont = new Font("Arial", Font.BOLD, 18);

	// Game values
	private final int handWidth = 400;
	private final int trickWidth = 40;
	private final int COMPUTER_PLAYER_INDEX = 0;
	private final int HUMAN_PLAYER_INDEX = 1;
	private final int BID_SELECTION_VALUE = 10;
	private final int MAX_SINGLE_BID = 20;
	// Card section
	private Card selected;
	private final int delayingTime;
	private final int thinkingTime;

	// Location section
	private final Location[] scoreLocations = {
			new Location(575, 675),
			new Location(25, 25),
	};
	private final Location[] trickHandLocations = {
			new Location(75, 350),
			new Location(625, 350)
	};
	private final Location playingLocation = new Location(350, 350);
	private final Location[] handLocations = {
			new Location(350, 625),
			new Location(350, 75),
	};
	private final Location textLocation = new Location(350, 450);
	private final Location bidSelectionLocation = new Location(600, 100);
	private final Location bidConfirmLocation = new Location(660, 100);
	private final Location bidPassLocation = new Location(630, 150);
	private final Location playerBidLocation = new Location(550, 30);
	private final Location currentBidLocation = new Location(550, 50);
	private final Location newBidLocation = new Location(550, 75);
	private final Location trumpInstructionLocation = new Location(550, 80);
	private final Location clubTrumpLocation = new Location(580, 100);
	private final Location spadeTrumpLocation = new Location(610, 100);
	private final Location diamondTrumpLocation = new Location(640, 100);
	private final Location heartTrumpLocation = new Location(670, 100);
	private final Location trumpLocation = new Location(620, 120);

	private final GGButton bidSelectionActor = new GGButton("sprites/bid_10.gif", false);
	private final GGButton bidConfirmActor = new GGButton("sprites/done30.gif", false);
	private final GGButton bidPassActor = new GGButton("sprites/bid_pass.gif", false);
	private final GGButton clubTrumpActor = new GGButton("sprites/clubs_item.png", false);
	private final GGButton spadeTrumpActor = new GGButton("sprites/spades_item.png", false);
	private final GGButton diamondTrumpActor = new GGButton("sprites/diamonds_item.png", false);
	private final GGButton heartTrumpActor = new GGButton("sprites/hearts_item.png", false);


	// Text actor section
	private final TextActor trumpInstructionActor = new TextActor("Trump Selection", Color.white, bgColor, smallFont);
	private TextActor playerBidActor = new TextActor("Bidding", Color.white, bgColor, smallFont);
	private TextActor currentBidActor = new TextActor("Current Bid: ", Color.white, bgColor, smallFont);
	private TextActor newBidActor = new TextActor("New Bid: ", Color.white, bgColor, smallFont);
	private final TextActor[] scoreActors = {null, null, null, null};

	// Hand section
	private Hand playingArea;
	private Hand[] hands;
	private Hand[] trickWinningHands;

	private final Map<String, String> trumpImages = new HashMap<>(Map.of(
			Suit.SPADES.getSuitShortHand(), "sprites/bigspade.gif",
			Suit.CLUBS.getSuitShortHand(), "sprites/bigclub.gif",
			Suit.DIAMONDS.getSuitShortHand(), "sprites/bigdiamond.gif",
			Suit.HEARTS.getSuitShortHand(), "sprites/bigheart.gif"));
	private Actor trumpActor;

	public PinochleDisplayer(int delayingTime, int thinkingTime)
	{
		super(700, 700, 30);
		this.delayingTime = delayingTime;
		this.thinkingTime = thinkingTime;

	}

	public void setStatus(String string)
	{
		setStatusText(string);
	}

	public void displayTitle(String version)
	{
		setTitle("Pinochle.Pinochle  (V" + version + ") Constructed for UofM SWEN30006 with JGameGrid (www.aplu.ch)");
		setStatusText("Initializing...");
	}

	public void setScoreLabel(int nbPlayers, int[] scores)
	{
		for (int i = 0; i < nbPlayers; i++) {
			String text = "[" + scores[i] + "]";
			scoreActors[i] = new TextActor(text, Color.WHITE, bgColor, bigFont);
			addActor(scoreActors[i], scoreLocations[i]);
		}
	}
	public void setAllHands(Hand[] hands, Hand[] trickWinningHands, Hand playingArea)
	{
		this.hands = hands;
		this.trickWinningHands = trickWinningHands;
		this.playingArea = playingArea;
	}

	public void setupPlayingArea()
	{
		playingArea.setView(this, new RowLayout(playingLocation, (playingArea.getNumberOfCards() + 3)
				* trickWidth));
		playingArea.draw();
	}

	public void addClicker(Pinochle pinochle)
	{
		CardListener cardListener = new CardAdapter()  // Human Player plays card
		{
			public void leftDoubleClicked(Card card)
			{
				if (!pinochle.checkValidTrick(card, hands[HUMAN_PLAYER_INDEX].getCardList(), playingArea.getCardList())) {
					setStatus("Card is not valid. Player needs to choose higher card of the same suit or trump suit");
					return;
				}
				pinochle.setSelected(card);
				hands[HUMAN_PLAYER_INDEX].setTouchEnabled(false);
			}
		};
		hands[HUMAN_PLAYER_INDEX].addCardListener(cardListener);
	}

	public void setupHands(int nbPlayers)
	{
		RowLayout[] layouts = new RowLayout[nbPlayers];
		for (int i = 0; i < nbPlayers; i++) {
			layouts[i] = new RowLayout(handLocations[i], handWidth);
			layouts[i].setRotationAngle(180 * i);
			hands[i].setView(this, layouts[i]);
			hands[i].setTargetArea(new TargetArea(playingLocation));
			hands[i].draw();
		}
	}

	public void setupTrickArea(int nbPlayers)
	{
		RowLayout[] trickHandLayouts = new RowLayout[nbPlayers];

		for (int i = 0; i < nbPlayers; i++) {
			trickHandLayouts[i] = new RowLayout(trickHandLocations[i], handWidth);
			trickHandLayouts[i].setRotationAngle(90 + 180 * i);
			trickWinningHands[i].setView(this, trickHandLayouts[i]);
			trickWinningHands[i].draw();
		}
	}

	public void drawBidButtons(Pinochle pinochle)
	{
		addActor(bidSelectionActor, bidSelectionLocation);
		addActor(bidConfirmActor, bidConfirmLocation);
		addActor(bidPassActor, bidPassLocation);

		addActor(playerBidActor, playerBidLocation);
		addActor(currentBidActor, currentBidLocation);
		addActor(newBidActor, newBidLocation);

		setActorOnTop(bidSelectionActor);
		setActorOnTop(bidConfirmActor);
		setActorOnTop(bidPassActor);

		bidSelectionActor.setActEnabled(false);
		bidConfirmActor.setActEnabled(false);
		bidPassActor.setActEnabled(false);

		pinochle.setHasComputerPassed(false);

		System.out.println("init bids");
		bidSelectionActor.addButtonListener(new GGButtonListener()
		{
			@Override
			public void buttonPressed(GGButton ggButton)
			{
//				hasHumanBid = false;
				pinochle.setHasHumanBid(false);
				int humanBid = pinochle.getHumanBid();
				if (humanBid >= MAX_SINGLE_BID) {
					bidSelectionActor.setActEnabled(false);
					setStatus("Maximum amount of a single bid reached");
				} else {
					humanBid += BID_SELECTION_VALUE;
					pinochle.setHumanBid(pinochle.getHumanBid() + BID_SELECTION_VALUE);
				}
				updateBidText(HUMAN_PLAYER_INDEX, humanBid + pinochle.getCurrentBid(), pinochle);
			}

			@Override
			public void buttonReleased(GGButton ggButton)
			{
			}

			@Override
			public void buttonClicked(GGButton ggButton)
			{
			}
		});

		bidConfirmActor.addButtonListener(new GGButtonListener()
		{
			@Override
			public void buttonPressed(GGButton ggButton)
			{

				pinochle.setCurrentBid(pinochle.getCurrentBid() + pinochle.getHumanBid());
				pinochle.setHasHumanBid(true);
				pinochle.setHumanBid(0);
				updateBidText(HUMAN_PLAYER_INDEX, pinochle.getCurrentBid(), pinochle);
				setStatus("");
			}

			@Override
			public void buttonReleased(GGButton ggButton)
			{
			}

			@Override
			public void buttonClicked(GGButton ggButton)
			{
			}
		});

		bidPassActor.addButtonListener(new GGButtonListener()
		{
			@Override
			public void buttonPressed(GGButton ggButton)
			{
				updateBidText(HUMAN_PLAYER_INDEX, 0, pinochle);
				pinochle.setHumanBid(0);
				pinochle.setHasHumanPassed(true);
				setStatus("");
			}

			@Override
			public void buttonReleased(GGButton ggButton)
			{
			}

			@Override
			public void buttonClicked(GGButton ggButton)
			{
			}
		});
	}

	public void updateBidText(int playerIndex, int newBid, Pinochle pinochle)
	{
		String playerBidString = switch (playerIndex) {
			case -1 -> "Bid";
			case 0 -> "Computer Bid";
			case 1 -> "Human Bid";
			default -> "";
		};

		removeBidText();
		currentBidActor = new TextActor("Current Bid: " + pinochle.getCurrentBid(), Color.WHITE, bgColor, smallFont);
		addActor(currentBidActor, currentBidLocation);

		String newBidString = newBid == 0 ? "" : String.valueOf(newBid);
		newBidActor = new TextActor("New Bid: " + newBidString, Color.WHITE, bgColor, smallFont);
		addActor(newBidActor, newBidLocation);

		playerBidActor = new TextActor(playerBidString, Color.WHITE, bgColor, smallFont);
		addActor(playerBidActor, playerBidLocation);

		delay(delayingTime);
	}

	private void removeBidText()
	{
		removeActor(currentBidActor);
		removeActor(newBidActor);
		removeActor(playerBidActor);
	}

	public void displayBidButtons(boolean isShown)
	{
		bidSelectionActor.setActEnabled(isShown);
		bidConfirmActor.setActEnabled(isShown);
		bidPassActor.setActEnabled(isShown);
	}

	public void askBidForHumanPlayer(Pinochle pinochle)
	{
		boolean isAuto = pinochle.getIsAuto();
		List<Integer> humanAutoBids = pinochle.getHumanAutoBids();
		int humanAutoBidIndex = pinochle.getHumanAutoBidIndex();

		displayBidButtons(true);
		updateBidText(HUMAN_PLAYER_INDEX, 0, pinochle);

		if (isAuto && humanAutoBids != null && humanAutoBidIndex < humanAutoBids.size())
		{
			pinochle.setHumanBid(humanAutoBids.get(humanAutoBidIndex));
			pinochle.setCurrentBid(pinochle.getHumanBid()+pinochle.getCurrentBid());
			pinochle.setHumanAutoBidIndex(humanAutoBidIndex+1);
			if (pinochle.getHumanBid() == 0) {
				pinochle.setHasHumanPassed(true);
			}
			updateBidText(HUMAN_PLAYER_INDEX, pinochle.getCurrentBid(), pinochle);
		} else {
			while (!pinochle.getHasHumanBid() && !pinochle.getHasHumanPassed()) {
				delay(delayingTime);
			}
		}
		pinochle.setHasHumanBid(true);
	}

	public void removeBids()
	{
		removeActor(bidSelectionActor);
		removeActor(bidConfirmActor);
		removeActor(bidPassActor);

		removeActor(newBidActor);
	}

	public void updateBidResult(int bidWinPlayerIndex, Pinochle pinochle)
	{
		removeActor(playerBidActor);
		removeActor(currentBidActor);

		currentBidActor = new TextActor("Current Bid: " + pinochle.getCurrentBid(), Color.WHITE, bgColor, smallFont);
		addActor(currentBidActor, currentBidLocation);

		String playerBidString = bidWinPlayerIndex == COMPUTER_PLAYER_INDEX ? "Computer Win" : "Human Win";
		playerBidActor = new TextActor(playerBidString, Color.WHITE, bgColor, smallFont);
		addActor(playerBidActor, playerBidLocation);
	}

	public void chooseTrumpCard(Pinochle pinochle)
	{
		addActor(clubTrumpActor, clubTrumpLocation);
		addActor(spadeTrumpActor, spadeTrumpLocation);
		addActor(heartTrumpActor, heartTrumpLocation);
		addActor(diamondTrumpActor, diamondTrumpLocation);

		GGButtonListener buttonListener = new GGButtonListener()
		{
			@Override
			public void buttonPressed(GGButton ggButton)
			{
				if (ggButton.equals(clubTrumpActor)) {
					pinochle.setTrumpSuit(Suit.CLUBS.getSuitShortHand());
				} else if (ggButton.equals(spadeTrumpActor)) {
					pinochle.setTrumpSuit(Suit.SPADES.getSuitShortHand());
				} else if (ggButton.equals(heartTrumpActor)) {
					pinochle.setTrumpSuit(Suit.HEARTS.getSuitShortHand());
				} else if (ggButton.equals(diamondTrumpActor)) {
					pinochle.setTrumpSuit(Suit.DIAMONDS.getSuitShortHand());
				}
			}

			@Override
			public void buttonReleased(GGButton ggButton)
			{
			}

			@Override
			public void buttonClicked(GGButton ggButton)
			{
			}
		};

		clubTrumpActor.addButtonListener(buttonListener);
		spadeTrumpActor.addButtonListener(buttonListener);
		heartTrumpActor.addButtonListener(buttonListener);
		diamondTrumpActor.addButtonListener(buttonListener);

		while (pinochle.getTrumpSuit() == null) delay(delayingTime);
	}

	public void removeAllTrumpCard()
	{
		removeActor(clubTrumpActor);
		removeActor(spadeTrumpActor);
		removeActor(heartTrumpActor);
		removeActor(diamondTrumpActor);
	}

	public void updateTrumpCard(Pinochle pinochle)
	{
		String trumpImage = trumpImages.get(pinochle.getTrumpSuit());
		trumpActor = new Actor(trumpImage);
		addActor(trumpActor, trumpLocation);
	}

	public void displayTwoTopCards(Hand middleCards)
	{
		// Draw the middle cards
		RowLayout layout = new RowLayout(playingLocation, 600);
		middleCards.setView(this, layout);
		middleCards.setTargetArea(new TargetArea(playingLocation));
		middleCards.draw();
	}

	public void humanSelect(Hand middleCards, int bidWinPlayerIndex, Pinochle pinochle)
	{
		CardListener cardListener = new CardAdapter()  // Human Player plays card
		{
			public void leftDoubleClicked(Card card)
			{
				pinochle.setSelected(card);
				selected = card;
				hands[HUMAN_PLAYER_INDEX].setTouchEnabled(false);
			}
		};

		middleCards.addCardListener(cardListener);
		middleCards.setTouchEnabled(true);

		setStatus("Player " + bidWinPlayerIndex + " is choosing. Please double click on a card to discard");
		selected = null;
		while (null == selected)
		{
			delay(delayingTime);
		}
		selected.removeFromHand(false);
		hands[HUMAN_PLAYER_INDEX].insert(selected, false);
	}

	public void displayHands()
	{
		hands[HUMAN_PLAYER_INDEX].draw();
		hands[COMPUTER_PLAYER_INDEX].draw();
	}

	public void updateScore(int player, int[] scores)
	{
		removeActor(scoreActors[player]);
		int displayScore = Math.max(scores[player], 0);
		String text = "P" + player + "[" + displayScore + "]";
		scoreActors[player] = new TextActor(text, Color.WHITE, bgColor, bigFont);
		addActor(scoreActors[player], scoreLocations[player]);
	}

	public void transferCardsToWinner(int trickWinPlayerIndex, int nbPlayers)
	{
		for (Card card : playingArea.getCardList()) {
			trickWinningHands[trickWinPlayerIndex].insert(card, true);
		}
		playingArea.removeAll(true);
		RowLayout[] trickHandLayouts = new RowLayout[nbPlayers];
		delay(delayingTime);
		for (int i = 0; i < nbPlayers; i++) {
			trickHandLayouts[i] = new RowLayout(trickHandLocations[i], handWidth);
			trickHandLayouts[i].setRotationAngle(90);
			trickWinningHands[i].setView(this, trickHandLayouts[i]);
			trickWinningHands[i].draw();
		}

		delay(delayingTime);
	}

	public void displayEnd(String winText)
	{
		addActor(new Actor("sprites/gameover.gif"), textLocation);
		setStatusText(winText);
		refresh();
	}

	public void addTrumpSelectors()
	{
		this.addActor(trumpInstructionActor, trumpInstructionLocation);
	}

	public void delayTime()
	{
		delay(delayingTime);
	}

	public void delayThinking()
	{
		delay(thinkingTime);
	}
}
