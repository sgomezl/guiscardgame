package com.mygdx.guiscardgame.utils;

import com.mygdx.guiscardgame.objects.Card;

public final class CardEffects {

    private CardEffects() {}

    public static class EffectResult {
        public boolean directionChanged = false;
        public boolean playAgain = false;
        public boolean needsColorChoice = false;
        public Card.Color overrideColor = null;
    }

    public static EffectResult applyEffect(Card card) {
        EffectResult r = new EffectResult();
        if (card.getType() == Card.Type.CHARACTER) {
            switch (card.getColor()) {
                case GREEN: r.directionChanged = true;  break;
                case RED:   r.playAgain = true;         break;
                case BLUE:
                case WHITE:
                case BLACK: r.needsColorChoice = true;  break;
            }
        } else if (card.getType() == Card.Type.ITEM) {
            switch (card.getColor()) {
                case BLUE:  r.overrideColor = Card.Color.GREEN; break;
                case RED:   r.overrideColor = Card.Color.BLUE;  break;
                case GREEN: r.overrideColor = Card.Color.RED;   break;
                default: break;
            }
        }
        return r;
    }
}
