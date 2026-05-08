package com.mygdx.guiscardgame.utils;

import com.mygdx.guiscardgame.objects.Card;
import com.mygdx.guiscardgame.objects.Player;

import java.util.Random;

public class GameState {

    private final Player[] players;
    private final boolean[] eliminated;
    private int currentPlayerIndex;
    private boolean clockwise = true;
    private Card.Color activeColor = null;
    private boolean choosingColor = false;
    private boolean firstCardWildcard = false;
    private int attackStack = 0;
    private boolean playAgain = false;
    private boolean humanHasDrawn = false;

    public GameState(Player[] players) {
        this.players = players;
        this.eliminated = new boolean[players.length];
        this.currentPlayerIndex = new Random().nextInt(players.length);
    }

    public void advanceTurn() {
        humanHasDrawn = false;
        if (playAgain) {
            playAgain = false;
            if (!eliminated[currentPlayerIndex]) return;
        }
        do {
            currentPlayerIndex = clockwise
                ? (currentPlayerIndex + 1) % players.length
                : (currentPlayerIndex - 1 + players.length) % players.length;
        } while (eliminated[currentPlayerIndex]);
    }

    public void toggleDirection() { clockwise = !clockwise; }

    public int      getCurrentPlayerIndex() { return currentPlayerIndex; }
    public Player   getCurrentPlayer()      { return players[currentPlayerIndex]; }
    public Player[] getAllPlayers()         { return players; }
    public Player   getPlayer(int idx)      { return players[idx]; }
    public boolean  isHumanTurn()           { return currentPlayerIndex == 0; }
    public boolean  isClockwise()           { return clockwise; }

    public void    eliminatePlayer(int idx) { eliminated[idx] = true; }
    public boolean isEliminated(int idx)    { return eliminated[idx]; }

    public int getSoleSurvivor() {
        int last = -1;
        for (int i = 0; i < players.length; i++) {
            if (!eliminated[i]) {
                if (last != -1) return -1;
                last = i;
            }
        }
        return last;
    }

    public Card.Color getActiveColor()             { return activeColor; }
    public void       setActiveColor(Card.Color c) { activeColor = c; }
    public void       clearActiveColor()           { activeColor = null; }

    public boolean isChoosingColor()           { return choosingColor; }
    public void    setChoosingColor(boolean v) { choosingColor = v; }

    public boolean isFirstCardWildcard()           { return firstCardWildcard; }
    public void    setFirstCardWildcard(boolean v) { firstCardWildcard = v; }

    public int  getAttackStack()        { return attackStack; }
    public void addToAttackStack(int n) { attackStack += n; }
    public void clearAttackStack()      { attackStack = 0; }

    public void setPlayAgain(boolean v) { playAgain = v; }

    public boolean isHumanHasDrawn()           { return humanHasDrawn; }
    public void    setHumanHasDrawn(boolean v) { humanHasDrawn = v; }
}
