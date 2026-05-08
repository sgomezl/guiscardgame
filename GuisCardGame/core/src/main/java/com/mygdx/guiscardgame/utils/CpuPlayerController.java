package com.mygdx.guiscardgame.utils;

import com.badlogic.gdx.utils.Array;
import com.mygdx.guiscardgame.objects.Card;
import com.mygdx.guiscardgame.objects.Player;

public final class CpuPlayerController {

    private CpuPlayerController() {}

    public static Card decidePlay(Player cpu, Card topCard, GameManager manager) {
        Array<Card> valid = new Array<>();
        for (Card c : cpu.getHand())
            if (manager.isValidPlay(c, topCard)) valid.add(c);
        return valid.isEmpty() ? null : valid.random();
    }

    public static Card.Color chooseBestColor(Player cpu) {
        int blue = 0, green = 0, red = 0;
        for (Card c : cpu.getHand()) {
            if (c.getColor() == Card.Color.BLUE)  blue++;
            else if (c.getColor() == Card.Color.GREEN) green++;
            else if (c.getColor() == Card.Color.RED)   red++;
        }
        if (blue >= green && blue >= red)  return Card.Color.BLUE;
        if (green >= red)                  return Card.Color.GREEN;
        return Card.Color.RED;
    }
}
