package com.mygdx.guiscardgame.utils;

import com.badlogic.gdx.utils.Array;
import com.mygdx.guiscardgame.objects.Card;
import com.mygdx.guiscardgame.objects.Deck;
import com.mygdx.guiscardgame.objects.Player;

public class GameManager {

    private final GameState state;
    private final Deck deck = new Deck();

    public GameManager(Player[] players) {
        state = new GameState(players);
        deck.initializeDeck();
    }

    public int        getCurrentPlayerIndex() { return state.getCurrentPlayerIndex(); }
    public Player     getCurrentPlayer()      { return state.getCurrentPlayer(); }
    public Player     getPlayer(int idx)      { return state.getPlayer(idx); }
    public Player[]   getAllPlayers()         { return state.getAllPlayers(); }
    public boolean    isHumanTurn()           { return state.isHumanTurn(); }
    public boolean    isClockwise()           { return state.isClockwise(); }
    public boolean    isChoosingColor()       { return state.isChoosingColor(); }
    public int        getAttackStack()        { return state.getAttackStack(); }
    public boolean    isHumanHasDrawn()       { return state.isHumanHasDrawn(); }
    public boolean    isEliminated(int idx)   { return state.isEliminated(idx); }
    public boolean    isFirstCardWildcard()   { return state.isFirstCardWildcard(); }

    public void setHumanHasDrawn(boolean v) { state.setHumanHasDrawn(v); }
    public void clearFirstCardWildcard()    { state.setFirstCardWildcard(false); }
    public void clearAttackStack()          { state.clearAttackStack(); }
    public void eliminatePlayer(int idx)    { state.eliminatePlayer(idx); }
    public void advanceTurn()               { state.advanceTurn(); }
    public Card drawCard()                  { return deck.drawCard(); }
    public void returnCardToDeck(Card c)    { deck.returnCard(c); }
    public int  checkForLastSurvivor()      { return state.getSoleSurvivor(); }

    public boolean isValidPlay(Card card, Card topCard) {
        return GameRules.isValidPlay(card, topCard,
            state.getActiveColor(), state.getAttackStack(), state.isFirstCardWildcard());
    }

    public boolean hasValidCards(Array<Card> hand, Card topCard) {
        return GameRules.hasAnyValidCard(hand, topCard,
            state.getActiveColor(), state.getAttackStack(), state.isFirstCardWildcard());
    }

    public boolean hasDefenseCard(Array<Card> hand) {
        return GameRules.hasDefenseCard(hand);
    }

    public CardEffects.EffectResult applyCardEffect(Card card) {
        state.clearActiveColor();
        state.setFirstCardWildcard(false);

        CardEffects.EffectResult r = CardEffects.applyEffect(card);
        if (r.directionChanged)      state.toggleDirection();
        if (r.playAgain)             state.setPlayAgain(true);
        if (r.needsColorChoice)      state.setChoosingColor(true);
        if (r.overrideColor != null) state.setActiveColor(r.overrideColor);

        if (card.getType() == Card.Type.ATTACK)
            state.addToAttackStack(GameRules.ATTACK_DAMAGE);

        return r;
    }

    public void chooseColor(Card.Color color) {
        state.setActiveColor(color);
        state.setChoosingColor(false);
    }

    public CardEffects.EffectResult applyFirstCardRules(Card card) {
        if (card.getType() == Card.Type.CHARACTER) {
            Card.Color col = card.getColor();
            if (col == Card.Color.BLUE || col == Card.Color.WHITE || col == Card.Color.BLACK) {
                state.setFirstCardWildcard(true);
                state.clearActiveColor();
                return null;
            }
            if (col == Card.Color.RED) {
                state.setActiveColor(Card.Color.RED);
                return null;
            }
        }
        return applyCardEffect(card);
    }
}
