package com.mygdx.guiscardgame.objects;

import com.badlogic.gdx.utils.Array;

public class Player {

    private final Array<Card> hand = new Array<>();

    public Array<Card> getHand() {
        return hand;
    }

    public void addCard(Card card) {
        if (card != null) hand.add(card);
    }

    public void removeCard(Card card) {
        hand.removeValue(card, true);
    }

    public void clearHand() {
        hand.clear();
    }
}
