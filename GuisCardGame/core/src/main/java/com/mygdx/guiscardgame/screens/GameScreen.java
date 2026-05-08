package com.mygdx.guiscardgame.screens;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.ScreenAdapter;
import com.badlogic.gdx.audio.Sound;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.utils.Array;
import com.badlogic.gdx.utils.Timer;
import com.mygdx.guiscardgame.GuisCardGame;
import com.mygdx.guiscardgame.objects.Card;
import com.mygdx.guiscardgame.objects.Player;
import com.mygdx.guiscardgame.utils.CardEffects;
import com.mygdx.guiscardgame.utils.CpuPlayerController;
import com.mygdx.guiscardgame.utils.DarkMagicEffect;
import com.mygdx.guiscardgame.utils.FireSparkEffect;
import com.mygdx.guiscardgame.utils.GameAssets;
import com.mygdx.guiscardgame.utils.GameInputHandler;
import com.mygdx.guiscardgame.utils.GameManager;
import com.mygdx.guiscardgame.utils.GameRenderer;
import com.mygdx.guiscardgame.utils.GameRules;
import com.mygdx.guiscardgame.utils.HolyLightEffect;
import com.mygdx.guiscardgame.utils.WaterRippleEffect;
import com.mygdx.guiscardgame.utils.WindGustEffect;

public class GameScreen extends ScreenAdapter {

    public static final int HUMAN_INDEX = 0;
    public static final float BOUNCE_DURATION = 0.5f;
    public static final float CPU_THINK_TIME = 1.2f;
    public static final float SHAKE_DURATION = 0.35f;
    public static final float SHAKE_MAGNITUDE = 0.18f;

    private static final float DEAL_DELAY = 0.15f;
    private static final float DEAL_PLAYER_DELAY = 0.3f;
    private static final float WIN_DELAY = 0.6f;
    private static final float DRAW_PASS_DELAY = 0.8f;
    private static final float DISCARD_CLEANUP_DELAY = 0.35f;
    private static final float MESSAGE_DURATION = 2.0f;

    public final float SHADOW_OFFSET = 0.08f;
    public final Color SHADOW_COLOR  = new Color(0, 0, 0, 0.4f);
    public final float BTN_SIZE      = 1.5f;
    public final float COIN_SIZE     = 1.0f;

    public final GuisCardGame game;
    public OrthographicCamera camera;
    public final float VIEW_W, VIEW_H;
    public final float CARD_WIDTH, CARD_HEIGHT;
    public final float DECK_X, DECK_Y, DECK_W, DECK_H;
    public final float Y_HIDDEN, Y_RAISED;
    public final float ZONA_SENSIBLE_ALTURA;
    final float SPACING;

    public GameManager gameManager;
    public GameAssets assets;
    private GameRenderer renderer;
    private GameInputHandler inputHandler;

    public final Array<Card> playerHand = new Array<>();
    public final Array<Card> cardsInPlay = new Array<>();
    public final Array<Array<Card>> opponentVisualHands = new Array<>();
    public Card selectedCard = null;

    public String mensajeAlJugador = null;
    public String mensajeError = "";
    public float  mensajeTimer = 0;
    public boolean isExitDialogActive = false;
    public boolean isWaitingToAdvance = false;
    public Texture selectedColorIcon = null;

    public boolean monedaVisible = false;
    public float   monedaBounceTimer = 0;
    public float   monedaRotation = 0;

    public float bounceTimer = 0;
    public float drawIconBlinkTimer = 0;
    public float shakeTimer = 0f;

    public final FireSparkEffect   fireSparks   = new FireSparkEffect();
    public final WaterRippleEffect waterRipples = new WaterRippleEffect();
    public final WindGustEffect    windGusts    = new WindGustEffect();
    public final HolyLightEffect   holyLight    = new HolyLightEffect();
    public final DarkMagicEffect   darkMagic    = new DarkMagicEffect();

    private float cpuThinkTimer = 0f;
    private boolean cpuIsDrawing = false;
    private int playersPendingDeal;

    public GameScreen(GuisCardGame game) {
        this.game = game;
        float w = Gdx.graphics.getWidth();
        float h = Gdx.graphics.getHeight();
        camera = new OrthographicCamera(10, 10 * (h / w));
        VIEW_W = camera.viewportWidth;
        VIEW_H = camera.viewportHeight;
        camera.position.set(VIEW_W / 2, VIEW_H / 2, 0);
        camera.update();

        CARD_WIDTH  = VIEW_W * 0.13f;
        CARD_HEIGHT = CARD_WIDTH * 1.46f;
        DECK_W      = VIEW_W * 0.145f;
        DECK_H      = DECK_W * 1.58f;
        DECK_X      = VIEW_W * 0.70f;
        DECK_Y      = VIEW_H * 0.3f;
        SPACING     = CARD_WIDTH * 0.85f;
        Y_HIDDEN    = CARD_HEIGHT * 0.15f;
        Y_RAISED    = CARD_HEIGHT * 0.65f;
        ZONA_SENSIBLE_ALTURA = VIEW_H * 0.35f;

        for (int i = 0; i < GameRules.DEFAULT_PLAYERS - 1; i++)
            opponentVisualHands.add(new Array<Card>());

        assets       = new GameAssets();
        renderer     = new GameRenderer(this, assets, camera);
        inputHandler = new GameInputHandler(this);

        Player[] players = new Player[GameRules.DEFAULT_PLAYERS];
        for (int i = 0; i < players.length; i++) players[i] = new Player();
        gameManager = new GameManager(players);
        playersPendingDeal = players.length;
    }

    @Override public void show() { dealCardsToPlayer(gameManager.getCurrentPlayerIndex(), 0); }

    @Override
    public void render(float delta) {
        inputHandler.handleGlobalInput();
        if (game.getScreen() != this) return;
        if (mensajeAlJugador == null) {
            if (!isExitDialogActive && playersPendingDeal == 0) processTurn(delta);
            updateTimers(delta);
        }
        renderer.render(delta);
    }

    private void processTurn(float delta) {
        if (gameManager.isChoosingColor()) { inputHandler.handleGameInput(); return; }
        if (gameManager.isHumanTurn()) {
            if (gameManager.getAttackStack() > 0 && !gameManager.hasDefenseCard(playerHand))
                applyPenaltyDraw(HUMAN_INDEX);
            else
                inputHandler.handleGameInput();
            return;
        }
        processCpuTurn(delta);
    }

    private void updateTimers(float delta) {
        if (bounceTimer > 0)  bounceTimer  -= delta;
        if (mensajeTimer > 0) mensajeTimer -= delta;
        if (shakeTimer > 0)   shakeTimer   -= delta;
        drawIconBlinkTimer += delta;
        if (monedaBounceTimer > 0) {
            monedaBounceTimer -= delta;
            monedaRotation += delta * 720f;
        }
        fireSparks.update(delta);
        waterRipples.update(delta);
        windGusts.update(delta);
        holyLight.update(delta);
        darkMagic.update(delta);
    }

    private void processCpuTurn(float delta) {
        if (cpuIsDrawing) return;
        cpuThinkTimer += delta;
        if (cpuThinkTimer < CPU_THINK_TIME) return;
        cpuThinkTimer = 0f;

        int idx = gameManager.getCurrentPlayerIndex();
        Player cpu   = gameManager.getCurrentPlayer();
        Card topCard = peekTopCard();

        if (gameManager.getAttackStack() > 0) {
            Card defense = CpuPlayerController.decidePlay(cpu, topCard, gameManager);
            if (defense != null) playCard(defense, idx);
            else                 applyPenaltyDraw(idx);
            return;
        }

        Card chosen = CpuPlayerController.decidePlay(cpu, topCard, gameManager);
        if (chosen != null) {
            playCard(chosen, idx);
        } else {
            cpuIsDrawing = true;
            cpuDrawAndContinue(idx);
        }
    }

    public void tryPlayCard(Card card) {
        if (gameManager.isValidPlay(card, peekTopCard())) {
            playCard(card, HUMAN_INDEX);
        } else {
            showMessage("¡No puedes jugar esa carta!");
            reorganizeHand(HUMAN_INDEX);
        }
    }

    private void playCard(Card card, int playerIndex) {
        Array<Card> hand = handFor(playerIndex);
        if (!hand.contains(card, true)) return;
        scheduleDiscardCleanup();

        gameManager.clearFirstCardWildcard();
        card.position.set(VIEW_W / 2f, DECK_Y + (CARD_HEIGHT / 2f));
        card.targetPosition.set(card.position);

        hand.removeValue(card, true);
        gameManager.getPlayer(playerIndex).removeCard(card);
        cardsInPlay.add(card);
        selectedColorIcon = null;

        CardEffects.EffectResult effect = gameManager.applyCardEffect(card);
        if (effect.directionChanged)      triggerCoinAnimation();
        if (effect.overrideColor != null) updateColorIcon(effect.overrideColor);

        Card.Color visualColor = (card.getType() == Card.Type.ITEM && effect.overrideColor != null)
            ? effect.overrideColor : card.getColor();
        triggerVisualEffect(visualColor, card.position.x, card.position.y);
        if (card.getType() == Card.Type.ATTACK) shakeTimer = SHAKE_DURATION;

        if (hand.size == 0) { scheduleWinMessage(playerIndex); return; }

        bounceTimer = BOUNCE_DURATION;
        reorganizeHand(playerIndex);

        if (playerIndex != HUMAN_INDEX && gameManager.isChoosingColor()) {
            Card.Color best = CpuPlayerController.chooseBestColor(gameManager.getPlayer(playerIndex));
            gameManager.chooseColor(best);
            updateColorIcon(best);
        }
        if (!gameManager.isChoosingColor()) gameManager.advanceTurn();
    }

    private void triggerVisualEffect(Card.Color color, float x, float y) {
        float fireRadius  = (CARD_WIDTH + CARD_HEIGHT) * 0.25f;
        float waterRadius = (CARD_WIDTH + CARD_HEIGHT) * 0.45f;
        float windRadius  = (CARD_WIDTH + CARD_HEIGHT) * 0.18f;
        float magicRadius = (CARD_WIDTH + CARD_HEIGHT) * 0.6f;
        switch (color) {
            case RED:   fireSparks  .emit(x, y, fireRadius, 45);                       playSound(assets.fireSound);     break;
            case BLUE:  waterRipples.emit(x, y, waterRadius, 4, 0.1f, 1.4f);           playSound(assets.waterSound);    break;
            case GREEN: windGusts   .emit(x, y, windRadius, 5, 7, gameManager.isClockwise()); playSound(assets.windSound); break;
            case WHITE: holyLight   .emit(x, y, magicRadius);                          playSound(assets.lightSound);    break;
            case BLACK: darkMagic   .emit(x, y, magicRadius);                          playSound(assets.darknessSound); break;
        }
    }

    public boolean drawForPlayer(int idx, boolean isPenalty) {
        Card card = gameManager.drawCard();
        if (card == null) return false;
        Array<Card> hand = handFor(idx);
        card.position.set(DECK_X + DECK_W / 2, DECK_Y + DECK_H / 2);
        hand.add(card);
        gameManager.getPlayer(idx).addCard(card);

        if (hand.size > GameRules.MAX_HAND_SIZE) { eliminatePlayer(idx, hand); return false; }
        reorganizeHand(idx);

        if (idx == HUMAN_INDEX && !isPenalty) {
            if (gameManager.isValidPlay(card, peekTopCard())) gameManager.setHumanHasDrawn(true);
            else                                              scheduleAutoAdvance();
        }
        return true;
    }

    public void applyPenaltyDraw(int playerIndex) {
        int cards = gameManager.getAttackStack();
        gameManager.clearAttackStack();
        showMessage(playerIndex == HUMAN_INDEX
            ? "¡Recibes +" + cards + " cartas!"
            : "CPU recibe " + cards + " cartas.");

        for (int i = 0; i < cards; i++) {
            if (gameManager.isEliminated(playerIndex)) break;
            drawForPlayer(playerIndex, true);
        }
        if (!gameManager.isEliminated(playerIndex)) gameManager.advanceTurn();
    }

    private void cpuDrawAndContinue(final int cpuIndex) {
        boolean drew = drawForPlayer(cpuIndex, false);
        if (!drew || gameManager.isEliminated(cpuIndex)) {
            cpuIsDrawing = false;
            if (!gameManager.isEliminated(cpuIndex)) gameManager.advanceTurn();
            return;
        }
        final Card next = CpuPlayerController.decidePlay(
            gameManager.getCurrentPlayer(), peekTopCard(), gameManager);
        Timer.schedule(new Timer.Task() {
            @Override public void run() {
                cpuIsDrawing = false;
                if (next != null) playCard(next, cpuIndex);
                else              gameManager.advanceTurn();
            }
        }, DRAW_PASS_DELAY);
    }

    public void eliminatePlayer(int index, Array<Card> visualHand) {
        for (Card c : visualHand) gameManager.returnCardToDeck(c);
        visualHand.clear();
        gameManager.getPlayer(index).clearHand();
        gameManager.eliminatePlayer(index);

        showMessage(index == HUMAN_INDEX
            ? "¡Has sido eliminado por exceso de cartas!"
            : "Jugador " + (index + 1) + " eliminado.");

        int winner = gameManager.checkForLastSurvivor();
        if (winner >= 0) scheduleWinMessage(winner);
        else if (gameManager.getCurrentPlayerIndex() == index) gameManager.advanceTurn();
    }

    private void dealCardsToPlayer(final int playerIdx, final int cardNum) {
        if (cardNum < GameRules.INITIAL_HAND_SIZE) {
            drawForPlayer(playerIdx, true);
            Timer.schedule(new Timer.Task() {
                @Override public void run() { dealCardsToPlayer(playerIdx, cardNum + 1); }
            }, DEAL_DELAY);
            return;
        }

        playersPendingDeal--;
        if (playersPendingDeal > 0) {
            final int next = (playerIdx + 1) % gameManager.getAllPlayers().length;
            Timer.schedule(new Timer.Task() {
                @Override public void run() { dealCardsToPlayer(next, 0); }
            }, DEAL_PLAYER_DELAY);
        } else {
            placeFirstCard();
            triggerCoinAnimation();
        }
    }

    private void placeFirstCard() {
        Card card = gameManager.drawCard();
        if (card == null) return;
        card.position.set(DECK_X + DECK_W / 2, DECK_Y + DECK_H / 2);
        card.targetPosition.set(VIEW_W / 2f, DECK_Y + (CARD_HEIGHT / 2f));
        cardsInPlay.add(card);

        CardEffects.EffectResult effect = gameManager.applyFirstCardRules(card);
        if (effect == null) return;
        if (effect.directionChanged)      triggerCoinAnimation();
        if (effect.overrideColor != null) updateColorIcon(effect.overrideColor);
    }

    public Array<Card> handFor(int idx) {
        return idx == HUMAN_INDEX ? playerHand : opponentVisualHands.get(idx - 1);
    }

    public void reorganizeHand(int idx) {
        Array<Card> hand = handFor(idx);
        if (hand.isEmpty()) return;
        if (idx == HUMAN_INDEX)         arrangeBottom(hand);
        else if (idx == 1)              arrangeVertical(hand, 0);
        else if (idx == 2)              arrangeHorizontal(hand, VIEW_H);
        else                            arrangeVertical(hand, VIEW_W);
    }

    private void arrangeBottom(Array<Card> hand) {
        float spacing = computeSpacing(hand.size, VIEW_W * 0.66f, SPACING);
        float startX  = (VIEW_W / 2f) - ((hand.size - 1) * spacing / 2f);
        for (int i = 0; i < hand.size; i++) hand.get(i).targetPosition.set(startX + i * spacing, Y_HIDDEN);
    }

    private void arrangeVertical(Array<Card> hand, float x) {
        float spacing = computeSpacing(hand.size, VIEW_H * 0.80f, SPACING * 0.3f);
        float startY  = (VIEW_H / 2f) - ((hand.size - 1) * spacing / 2f);
        for (int i = 0; i < hand.size; i++) hand.get(i).targetPosition.set(x, startY + i * spacing);
    }

    private void arrangeHorizontal(Array<Card> hand, float y) {
        float spacing = computeSpacing(hand.size, VIEW_W * 0.66f, SPACING * 0.4f);
        float startX  = (VIEW_W / 2f) - ((hand.size - 1) * spacing / 2f);
        for (int i = 0; i < hand.size; i++) hand.get(i).targetPosition.set(startX + i * spacing, y);
    }

    private float computeSpacing(int count, float maxSpace, float baseSpacing) {
        if (count <= 1) return baseSpacing;
        float needed = (count - 1) * baseSpacing;
        return needed > maxSpace ? maxSpace / (count - 1) : baseSpacing;
    }

    public void scheduleDiscardCleanup() {
        if (cardsInPlay.size == 0) return;
        final Array<Card> toRemove = new Array<>(cardsInPlay);
        Timer.schedule(new Timer.Task() {
            @Override public void run() {
                for (Card c : toRemove) {
                    if (cardsInPlay.contains(c, true)) {
                        gameManager.returnCardToDeck(c);
                        cardsInPlay.removeValue(c, true);
                    }
                }
            }
        }, DISCARD_CLEANUP_DELAY);
    }

    private void triggerCoinAnimation() {
        monedaVisible = true;
        monedaBounceTimer = BOUNCE_DURATION;
    }

    private void updateColorIcon(Card.Color color) { selectedColorIcon = iconFor(color); }

    private Texture iconFor(Card.Color color) {
        if (color == null) return null;
        switch (color) {
            case RED:   return assets.elementRedTex;
            case GREEN: return assets.elementGreenTex;
            case BLUE:  return assets.elementBlueTex;
            default:    return null;
        }
    }

    private void scheduleWinMessage(final int winnerIndex) {
        Timer.schedule(new Timer.Task() {
            @Override public void run() {
                mensajeAlJugador = (winnerIndex == HUMAN_INDEX)
                    ? "¡Has ganado!"
                    : "¡Ha ganado el Jugador " + (winnerIndex + 1) + "!";
            }
        }, WIN_DELAY);
    }

    private void scheduleAutoAdvance() {
        isWaitingToAdvance = true;
        Timer.schedule(new Timer.Task() {
            @Override public void run() {
                isWaitingToAdvance = false;
                gameManager.advanceTurn();
            }
        }, DRAW_PASS_DELAY);
    }

    public void applyColorSelection(Card.Color color) {
        gameManager.chooseColor(color);
        selectedColorIcon = iconFor(color);
        gameManager.advanceTurn();
    }

    public void showMessage(String text) {
        mensajeError = text;
        mensajeTimer = MESSAGE_DURATION;
    }

    public boolean playerHasValidCards() {
        return gameManager.hasValidCards(playerHand, peekTopCard());
    }

    private Card peekTopCard() {
        return cardsInPlay.isEmpty() ? null : cardsInPlay.peek();
    }

    private void playSound(Sound sound) {
        if (sound != null) sound.play();
    }

    @Override public void hide() { dispose(); }

    @Override
    public void dispose() {
        if (assets != null) {
            assets.dispose();
            assets = null;
        }
    }
}
