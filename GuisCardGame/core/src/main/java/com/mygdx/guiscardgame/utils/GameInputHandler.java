package com.mygdx.guiscardgame.utils;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector3;
import com.mygdx.guiscardgame.objects.Card;
import com.mygdx.guiscardgame.screens.GameScreen;
import com.mygdx.guiscardgame.screens.MainMenuScreen;

public class GameInputHandler {

    private final GameScreen screen;
    private final Vector3 touch = new Vector3();

    public GameInputHandler(GameScreen screen) {
        this.screen = screen;
    }

    public void handleGlobalInput() {
        if (!Gdx.input.justTouched()) return;

        if (screen.mensajeAlJugador != null) {
            screen.game.setScreen(new MainMenuScreen(screen.game));
            return;
        }

        unproject();
        if (screen.isExitDialogActive) { handleExitDialog(); return; }
        if (isTouchingExitButton())   screen.isExitDialogActive = true;
    }

    private boolean isTouchingExitButton() {
        float btnSize = screen.VIEW_W * 0.05f;
        return contains(screen.VIEW_W - btnSize - 0.5f, screen.VIEW_H - btnSize - 0.5f, btnSize, btnSize);
    }

    private void handleExitDialog() {
        float btnW = screen.VIEW_W * 0.4f * 0.4f;
        float cx = screen.VIEW_W / 2;
        float cy = screen.VIEW_H / 2;

        if (contains(cx - btnW - 0.5f, cy - btnW, btnW, btnW))
            screen.game.setScreen(new MainMenuScreen(screen.game));
        else if (contains(cx + 0.5f, cy - btnW, btnW, btnW))
            screen.isExitDialogActive = false;
    }

    public void handleGameInput() {
        if (screen.isWaitingToAdvance) return;
        unproject();

        if (screen.gameManager.isChoosingColor()) {
            if (Gdx.input.justTouched()) handleColorSelection();
            return;
        }

        if (Gdx.input.justTouched()) {
            if (isTouchingDeck()) { handleDeckTouch(); return; }
            trySelectCard();
        }

        if (Gdx.input.isTouched() && screen.selectedCard != null) {
            screen.selectedCard.targetPosition.set(touch.x, touch.y);
        } else if (!Gdx.input.isTouched() && screen.selectedCard != null) {
            handleCardRelease();
        }

        if (screen.selectedCard == null) updateHoverEffect();
    }

    private void handleDeckTouch() {
        if (screen.gameManager.getAttackStack() > 0) {
            screen.applyPenaltyDraw(GameScreen.HUMAN_INDEX);
        } else if (screen.gameManager.isHumanHasDrawn()) {
            screen.gameManager.advanceTurn();
        } else if (screen.playerHasValidCards()) {
            screen.showMessage("¡Aún tienes cartas para jugar!");
        } else {
            screen.drawForPlayer(GameScreen.HUMAN_INDEX, false);
        }
    }

    private void handleCardRelease() {
        if (screen.selectedCard.position.y > screen.VIEW_H * 0.45f)
            screen.tryPlayCard(screen.selectedCard);
        else
            screen.reorganizeHand(GameScreen.HUMAN_INDEX);
        screen.selectedCard = null;
    }

    private void handleColorSelection() {
        float cx = screen.VIEW_W / 2;
        float yPos = screen.VIEW_H / 2 - screen.BTN_SIZE / 2;
        Card.Color[] colors = { Card.Color.BLUE, Card.Color.GREEN, Card.Color.RED };
        float[] xs = { cx - screen.BTN_SIZE * 2f, cx - screen.BTN_SIZE / 2, cx + screen.BTN_SIZE };

        for (int i = 0; i < 3; i++) {
            if (contains(xs[i], yPos, screen.BTN_SIZE, screen.BTN_SIZE)) {
                screen.applyColorSelection(colors[i]);
                return;
            }
        }
        screen.showMessage("Selecciona uno de los elementos.");
    }

    private void trySelectCard() {
        for (int i = screen.playerHand.size - 1; i >= 0; i--) {
            Card card = screen.playerHand.get(i);
            if (card == null) continue;
            if (isInHorizontalRange(card) && touch.y <= screen.ZONA_SENSIBLE_ALTURA) {
                screen.selectedCard = card;
                return;
            }
        }
    }

    private void updateHoverEffect() {
        for (Card card : screen.playerHand)
            if (card != null) card.targetPosition.y = screen.Y_HIDDEN;

        for (int i = screen.playerHand.size - 1; i >= 0; i--) {
            Card card = screen.playerHand.get(i);
            if (card == null) continue;
            if (isInHorizontalRange(card) && touch.y <= screen.ZONA_SENSIBLE_ALTURA) {
                card.targetPosition.y = screen.Y_RAISED;
                return;
            }
        }
    }

    private void unproject() {
        touch.set(Gdx.input.getX(), Gdx.input.getY(), 0);
        screen.camera.unproject(touch);
    }

    private boolean isTouchingDeck() {
        return touch.x >= screen.DECK_X
            && touch.x <= screen.DECK_X + screen.DECK_W
            && touch.y >= screen.DECK_Y
            && touch.y <= screen.DECK_Y + screen.DECK_H;
    }

    private boolean isInHorizontalRange(Card card) {
        return touch.x >= card.position.x - screen.CARD_WIDTH / 2
            && touch.x <= card.position.x + screen.CARD_WIDTH / 2;
    }

    private boolean contains(float x, float y, float w, float h) {
        return touch.x >= x && touch.x <= x + w && touch.y >= y && touch.y <= y + h;
    }
}
