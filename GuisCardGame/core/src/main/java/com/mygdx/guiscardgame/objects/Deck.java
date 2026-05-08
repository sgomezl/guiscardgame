package com.mygdx.guiscardgame.objects;

import com.mygdx.guiscardgame.utils.GameRules;
import java.util.ArrayList;
import java.util.Collections;

public class Deck {

    private final ArrayList<Card> cards = new ArrayList<>();

    public void initializeDeck() {
        for (Card.Color color : GameRules.STANDARD_COLORS) {
            addCards(Card.Type.BASIC,     color, GameRules.NUM_BASIC);
            addCards(Card.Type.ATTACK,    color, GameRules.NUM_ATTACK);
            addCards(Card.Type.CHARACTER, color, GameRules.NUM_CHARACTER);
            addCards(Card.Type.ITEM,      color, GameRules.NUM_ITEM);
        }
        for (Card.Color color : GameRules.SPECIAL_COLORS) {
            addCards(Card.Type.CHARACTER, color, GameRules.NUM_CHARACTER - 2);
        }
        Collections.shuffle(cards);
    }

    private void addCards(Card.Type type, Card.Color color, int amount) {
        for (int i = 0; i < amount; i++) cards.add(new Card(type, color));
    }

    public Card drawCard() {
        return cards.isEmpty() ? null : cards.remove(0);
    }

    public void returnCard(Card card) {
        cards.add(card);
    }
}
