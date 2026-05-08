package com.mygdx.guiscardgame.utils;

import com.badlogic.gdx.utils.Array;
import com.mygdx.guiscardgame.objects.Card;

public final class GameRules {

    private GameRules() {}

    public static final int NUM_BASIC     = 20;
    public static final int NUM_ATTACK    = 4;
    public static final int NUM_CHARACTER = 6;
    public static final int NUM_ITEM      = 6;

    public static final Card.Color[] STANDARD_COLORS = { Card.Color.BLUE, Card.Color.GREEN, Card.Color.RED };
    public static final Card.Color[] SPECIAL_COLORS  = { Card.Color.WHITE, Card.Color.BLACK };

    public static final int INITIAL_HAND_SIZE = 6;
    public static final int MAX_HAND_SIZE     = 15;
    public static final int DEFAULT_PLAYERS   = 4;
    public static final int ATTACK_DAMAGE     = 2;

    public static boolean isValidPlay(Card attempt, Card topCard, Card.Color activeColor,
                                      int attackStack, boolean firstCardWildcard) {
        if (attackStack > 0) return attempt.getType() == Card.Type.ATTACK;
        if (firstCardWildcard || topCard == null) return true;

        Card.Color target = (activeColor != null) ? activeColor : topCard.getColor();
        boolean isWildcard = attempt.getColor() == Card.Color.WHITE
                          || attempt.getColor() == Card.Color.BLACK;
        boolean isAttackOnAttack = attempt.getType() == Card.Type.ATTACK
                                && topCard.getType() == Card.Type.ATTACK;

        return isWildcard || attempt.getColor() == target || isAttackOnAttack;
    }

    public static boolean hasAnyValidCard(Array<Card> hand, Card topCard, Card.Color activeColor,
                                          int attackStack, boolean firstCardWildcard) {
        if (topCard == null || firstCardWildcard) return true;
        for (Card c : hand)
            if (isValidPlay(c, topCard, activeColor, attackStack, firstCardWildcard)) return true;
        return false;
    }

    public static boolean hasDefenseCard(Array<Card> hand) {
        for (Card c : hand) if (c.getType() == Card.Type.ATTACK) return true;
        return false;
    }
}
