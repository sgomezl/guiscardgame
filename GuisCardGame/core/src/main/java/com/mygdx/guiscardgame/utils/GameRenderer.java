package com.mygdx.guiscardgame.utils;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.GlyphLayout;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.Interpolation;
import com.badlogic.gdx.utils.Array;
import com.badlogic.gdx.utils.ScreenUtils;
import com.mygdx.guiscardgame.objects.Card;
import com.mygdx.guiscardgame.screens.GameScreen;

import java.util.Comparator;

public class GameRenderer {

    private static final float MOVEMENT_THRESHOLD = 0.05f;
    private static final float LERP_SPEED = 0.15f;
    private static final float TURN_FOCUS_BLINK_SPEED = 5.0f;
    private static final float TURN_FOCUS_MIN_ALPHA = 0.25f;
    private static final float TURN_FOCUS_MAX_ALPHA = 1f;

    private final GameScreen screen;
    private final GameAssets assets;
    private final OrthographicCamera camera;
    private final GlyphLayout layout = new GlyphLayout();
    private final TextureRegion region = new TextureRegion();
    private final Array<Card> renderHand = new Array<>();
    private float blinkTimer = 0;

    private final Comparator<Card> handComparator = new Comparator<Card>() {
        @Override public int compare(Card c1, Card c2) {
            if (Math.abs(c1.position.y - c2.position.y) > 0.1f)
                return Float.compare(c1.position.y, c2.position.y);
            return Float.compare(c1.targetPosition.x, c2.targetPosition.x);
        }
    };

    public GameRenderer(GameScreen screen, GameAssets assets, OrthographicCamera camera) {
        this.screen = screen;
        this.assets = assets;
        this.camera = camera;
    }

    public void render(float delta) {
        blinkTimer += delta;
        if (screen.mensajeAlJugador != null) renderEndScreen();
        else                                  renderGameScreen();
    }

    private void renderEndScreen() {
        ScreenUtils.clear(0, 0, 0, 1);
        SpriteBatch batch = screen.game.batch;
        batch.setProjectionMatrix(camera.combined);
        batch.begin();

        batch.setColor(0.1f, 0.1f, 0.1f, 1f);
        batch.draw(assets.backgroundTexture, 0, 0, screen.VIEW_W, screen.VIEW_H);
        batch.setColor(Color.WHITE);

        drawCenteredText(screen.mensajeAlJugador, Color.YELLOW, 0.05f, screen.VIEW_H / 2f + 1.0f);

        float alpha = 0.5f + 0.5f * (float) Math.sin(blinkTimer * 4.0f);
        assets.font.setColor(1, 1, 1, alpha);
        assets.font.getData().setScale(0.025f);

        String continueText = "Pulsa en cualquier sitio para continuar...";
        layout.setText(assets.font, continueText);
        assets.font.draw(batch, continueText,
            (screen.VIEW_W - layout.width) / 2f, screen.VIEW_H / 2f - 2.0f);

        batch.end();
    }

    private void renderGameScreen() {
        ScreenUtils.clear(0, 0, 0, 1);
        SpriteBatch batch = screen.game.batch;

        float origCamX = camera.position.x;
        float origCamY = camera.position.y;
        if (screen.shakeTimer > 0f) {
            float t = Math.max(0f, screen.shakeTimer / GameScreen.SHAKE_DURATION);
            float magnitude = GameScreen.SHAKE_MAGNITUDE * t;
            float dx = ((float) Math.random() * 2f - 1f) * magnitude;
            float dy = ((float) Math.random() * 2f - 1f) * magnitude;
            camera.position.set(origCamX + dx, origCamY + dy, 0f);
        }
        camera.update();

        batch.setProjectionMatrix(camera.combined);
        batch.begin();

        batch.draw(assets.backgroundTexture, 0, 0, screen.VIEW_W, screen.VIEW_H);
        drawDeck();
        if (mustShowDrawIcon()) renderDrawIcon();
        if (screen.monedaVisible) renderCoin();
        renderTurnFocus();
        renderAllCards();

        screen.fireSparks  .render(batch, assets.sparkTexture);
        screen.waterRipples.render(batch, assets.ringTexture);
        screen.windGusts   .render(batch, assets.sparkTexture);
        screen.holyLight   .render(batch, assets.sparkTexture);
        screen.darkMagic   .render(batch, assets.sparkTexture);

        if (screen.gameManager.isChoosingColor()) renderColorPicker();
        renderTemporaryMessages();
        renderAttackStackLabel();
        renderExitButton();
        if (screen.isExitDialogActive) renderExitDialog();

        batch.end();

        camera.position.set(origCamX, origCamY, 0f);
        camera.update();
    }

    private void drawDeck() {
        SpriteBatch batch = screen.game.batch;
        batch.setColor(0, 0, 0, screen.SHADOW_COLOR.a);
        batch.draw(assets.deckTexture,
            screen.DECK_X + screen.SHADOW_OFFSET, screen.DECK_Y - screen.SHADOW_OFFSET,
            screen.DECK_W, screen.DECK_H);
        batch.setColor(Color.WHITE);
        batch.draw(assets.deckTexture, screen.DECK_X, screen.DECK_Y, screen.DECK_W, screen.DECK_H);
    }

    private void renderCoin() {
        float placeholderX = (screen.VIEW_W / 2f) - (screen.CARD_WIDTH / 2f);
        float coinX = placeholderX - screen.COIN_SIZE - 0.8f;
        float coinY = screen.DECK_Y + (screen.CARD_HEIGHT / 2f);

        float scale = 1.0f;
        if (screen.monedaBounceTimer > 0) {
            float progress = 1f - (screen.monedaBounceTimer / GameScreen.BOUNCE_DURATION);
            scale = Interpolation.bounceOut.apply(3.0f, 1.0f, progress);
        }

        Texture tex = screen.gameManager.isClockwise() ? assets.clockwiseTex : assets.counterClockwiseTex;
        region.setRegion(tex);
        float half = screen.COIN_SIZE / 2;
        SpriteBatch batch = screen.game.batch;

        batch.setColor(0, 0, 0, screen.SHADOW_COLOR.a);
        batch.draw(region,
            coinX - half + screen.SHADOW_OFFSET, coinY - half - screen.SHADOW_OFFSET,
            half, half, screen.COIN_SIZE, screen.COIN_SIZE,
            scale, scale, screen.monedaRotation);

        batch.setColor(Color.WHITE);
        batch.draw(region,
            coinX - half, coinY - half,
            half, half, screen.COIN_SIZE, screen.COIN_SIZE,
            scale, scale, screen.monedaRotation);
    }

    private void renderTurnFocus() {
        if (screen.mensajeAlJugador != null) return;
        int idx = screen.gameManager.getCurrentPlayerIndex();
        if (screen.gameManager.isEliminated(idx)) return;

        float s = (float) Math.sin(blinkTimer * TURN_FOCUS_BLINK_SPEED);
        float alpha = TURN_FOCUS_MIN_ALPHA
            + (TURN_FOCUS_MAX_ALPHA - TURN_FOCUS_MIN_ALPHA) * (s + 1f) * 0.5f;

        Texture tex;
        switch (idx) {
            case 0: tex = assets.focusDownTex;  break;
            case 1: tex = assets.focusLeftTex;  break;
            case 2: tex = assets.focusUpTex;    break;
            case 3: tex = assets.focusRightTex; break;
            default: return;
        }
        if (tex == null) return;

        screen.game.batch.setColor(1f, 1f, 1f, alpha);
        screen.game.batch.draw(tex, 0f, 0f, screen.VIEW_W, screen.VIEW_H);
        screen.game.batch.setColor(Color.WHITE);
    }

    private void renderDrawIcon() {
        float alpha = 0.6f + 0.4f * (float) Math.sin(screen.drawIconBlinkTimer * 8f);
        screen.game.batch.setColor(1, 1, 1, alpha);
        screen.game.batch.draw(assets.drawCardTexture,
            screen.DECK_X, screen.DECK_Y,
            screen.DECK_W * 1.01f, screen.DECK_H * 1.01f);
        screen.game.batch.setColor(Color.WHITE);
    }

    private void renderColorPicker() {
        drawDarkOverlay();
        float cx = screen.VIEW_W / 2;
        float yPos = screen.VIEW_H / 2 - screen.BTN_SIZE / 2;
        SpriteBatch batch = screen.game.batch;
        batch.draw(assets.elementBlueTex,  cx - screen.BTN_SIZE * 2f, yPos, screen.BTN_SIZE, screen.BTN_SIZE);
        batch.draw(assets.elementGreenTex, cx - screen.BTN_SIZE / 2,  yPos, screen.BTN_SIZE, screen.BTN_SIZE);
        batch.draw(assets.elementRedTex,   cx + screen.BTN_SIZE,      yPos, screen.BTN_SIZE, screen.BTN_SIZE);
    }

    private void renderTemporaryMessages() {
        if (screen.mensajeTimer <= 0) return;
        if ((int) (screen.mensajeTimer * 10) % 2 != 0) return;
        float y = screen.gameManager.isChoosingColor()
            ? (screen.VIEW_H / 2f) + screen.BTN_SIZE
            : screen.VIEW_H / 2f;
        drawCenteredText(screen.mensajeError, Color.WHITE, 0.02f, y);
    }

    private void renderAttackStackLabel() {
        int stack = screen.gameManager.getAttackStack();
        if (stack <= 2 || screen.cardsInPlay.isEmpty()) return;

        Card top = screen.cardsInPlay.peek();
        String text = "(+" + stack + ")";
        assets.font.setColor(Color.WHITE);
        assets.font.getData().setScale(0.02f);
        layout.setText(assets.font, text);
        assets.font.draw(screen.game.batch, text,
            top.position.x - (layout.width / 2f),
            top.position.y + (screen.CARD_HEIGHT / 2f) + 0.5f);
    }

    private void renderExitButton() {
        float btnSize = screen.VIEW_W * 0.05f;
        screen.game.batch.draw(assets.exitButtonTex,
            screen.VIEW_W - btnSize - 0.5f, screen.VIEW_H - btnSize - 0.5f,
            btnSize, btnSize);
    }

    private void renderExitDialog() {
        drawDarkOverlay();
        float btnW = screen.VIEW_W * 0.4f * 0.4f;
        float cx = screen.VIEW_W / 2;
        float cy = screen.VIEW_H / 2;
        drawCenteredText("¿Quieres abandonar la partida?", Color.WHITE, 0.03f, cy + btnW * 1.2f);
        screen.game.batch.draw(assets.buttonYesTex, cx - btnW - 0.5f, cy - btnW, btnW, btnW);
        screen.game.batch.draw(assets.buttonNoTex,  cx + 0.5f,         cy - btnW, btnW, btnW);
    }

    private void renderAllCards() {
        for (int i = 0; i < screen.cardsInPlay.size; i++) {
            Card card = screen.cardsInPlay.get(i);
            if (isStill(card)) drawTableCard(card, i);
        }
        renderOpponentHands(false);
        renderPlayerHand();
        for (Card card : screen.cardsInPlay)
            if (!isStill(card)) drawCard(card, 1.0f, false, 0);
        renderOpponentHands(true);
        if (screen.selectedCard != null) drawCard(screen.selectedCard, 1.15f, false, 0);
    }

    private void drawTableCard(Card card, int index) {
        float scale = 1.0f;
        boolean isTopCard = (index == screen.cardsInPlay.size - 1);
        if (isTopCard && screen.bounceTimer > 0) {
            float progress = 1f - (screen.bounceTimer / GameScreen.BOUNCE_DURATION);
            scale = Interpolation.bounceOut.apply(1.6f, 1.0f, progress);
        }
        drawCard(card, scale, false, 0);
        if (isTopCard) drawTopCardIcon(card);
    }

    private void drawTopCardIcon(Card topCard) {
        float iconSize = screen.CARD_WIDTH * 0.6f;
        float iconX = topCard.position.x - (iconSize * 1.3f);
        float iconY = topCard.position.y - (iconSize / 2f);
        if (screen.gameManager.isFirstCardWildcard())
            screen.game.batch.draw(assets.elementChangeTex, iconX, iconY, iconSize, iconSize);
        else if (screen.selectedColorIcon != null)
            screen.game.batch.draw(screen.selectedColorIcon, iconX, iconY, iconSize, iconSize);
    }

    private void renderOpponentHands(boolean moving) {
        for (int i = 0; i < screen.opponentVisualHands.size; i++) {
            float rot = (i == 0) ? -90 : (i == 1) ? 180 : 90;
            for (Card c : screen.opponentVisualHands.get(i)) {
                if ((!isStill(c)) == moving) drawCard(c, 0.8f, true, rot);
            }
        }
    }

    private void renderPlayerHand() {
        renderHand.clear();
        renderHand.addAll(screen.playerHand);
        renderHand.sort(handComparator);
        for (Card c : renderHand)
            if (c != screen.selectedCard) drawCard(c, 1.0f, false, 0);
    }

    private void drawCard(Card card, float scale, boolean useBack, float rotation) {
        card.position.lerp(card.targetPosition, LERP_SPEED);

        Texture tex = useBack ? assets.cardBackTexture
            : assets.cardTextures.get(new Card.Combination(card.getType(), card.getColor()));
        if (tex == null) return;

        float w = screen.CARD_WIDTH * scale;
        float h = screen.CARD_HEIGHT * scale;

        float offX = screen.SHADOW_OFFSET, offY = -screen.SHADOW_OFFSET;
        if (rotation == 90 || rotation == -90) offY = screen.SHADOW_OFFSET;
        else if (rotation == 180) { offX = -screen.SHADOW_OFFSET; offY = screen.SHADOW_OFFSET; }

        region.setRegion(tex);
        SpriteBatch batch = screen.game.batch;

        batch.setColor(0, 0, 0, screen.SHADOW_COLOR.a);
        batch.draw(region,
            card.position.x - w / 2 + offX, card.position.y - h / 2 + offY,
            w / 2, h / 2, w, h, 1, 1, rotation);

        batch.setColor(Color.WHITE);
        batch.draw(region,
            card.position.x - w / 2, card.position.y - h / 2,
            w / 2, h / 2, w, h, 1, 1, rotation);
    }

    private boolean isStill(Card card) {
        return card.position.dst(card.targetPosition) <= MOVEMENT_THRESHOLD;
    }

    private void drawCenteredText(String text, Color color, float scale, float y) {
        assets.font.setColor(color);
        assets.font.getData().setScale(scale);
        layout.setText(assets.font, text);
        assets.font.draw(screen.game.batch, text, (screen.VIEW_W - layout.width) / 2f, y);
    }

    private void drawDarkOverlay() {
        screen.game.batch.setColor(0, 0, 0, 0.75f);
        screen.game.batch.draw(assets.whitePixel, 0, 0, screen.VIEW_W, screen.VIEW_H);
        screen.game.batch.setColor(Color.WHITE);
    }

    private boolean mustShowDrawIcon() {
        return screen.cardsInPlay.size > 0
            && !screen.playerHasValidCards()
            && screen.gameManager.isHumanTurn();
    }
}
