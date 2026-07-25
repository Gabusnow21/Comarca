package com.gabus.dev.comarca.game;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.ScreenAdapter;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.GlyphLayout;
import com.badlogic.gdx.graphics.g2d.TextureAtlas;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.Skin;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;
import com.badlogic.gdx.scenes.scene2d.utils.ChangeListener;
import com.badlogic.gdx.utils.viewport.FitViewport;
import com.gabus.dev.comarca.ComarcaGame;
import com.gabus.dev.comarca.domain.model.Card;
import com.gabus.dev.comarca.domain.model.CombatAction;
import com.gabus.dev.comarca.domain.model.CombatEffect;
import com.gabus.dev.comarca.domain.model.CombatState;
import com.gabus.dev.comarca.domain.model.Enemy;
import com.gabus.dev.comarca.domain.model.Player;
import com.gabus.dev.comarca.domain.usecase.CombatUseCase;
import com.gabus.dev.comarca.domain.usecase.EnemyAI;

import java.util.ArrayList;
import java.util.List;

public class CombatScreen extends ScreenAdapter {

    private static final float WORLD_WIDTH = 1280;
    private static final float WORLD_HEIGHT = 720;

    private final ComarcaGame game;
    private Stage stage;
    private Skin skin;

    private CombatUseCase combatUseCase;
    private EnemyAI enemyAI;
    private CombatState combatState;

    private Label enemyNameLabel;
    private Label enemyHpLabel;
    private Label playerHpLabel;
    private Label playerManaLabel;
    private Label messageLabel;
    private Label turnLabel;
    private TextButton endTurnButton;
    private Table handTable;

    public CombatScreen(ComarcaGame game) {
        this.game = game;
    }

    @Override
    public void show() {
        stage = new Stage(new FitViewport(WORLD_WIDTH, WORLD_HEIGHT));
        Gdx.input.setInputProcessor(stage);

        skin = new Skin();

        // Create UI font
        BitmapFont font = new BitmapFont();
        font.getData().setScale(1.2f);
        skin.add("default-font", font);

        // Create label style
        Label.LabelStyle labelStyle = new Label.LabelStyle();
        labelStyle.font = font;
        labelStyle.fontColor = Color.WHITE;
        skin.add("default", labelStyle);

        // Create text button style
        TextButton.TextButtonStyle buttonStyle = new TextButton.TextButtonStyle();
        buttonStyle.font = font;
        buttonStyle.up = createColoredDrawable(Color.SCARLET);
        buttonStyle.down = createColoredDrawable(new Color(0.5f, 0.0f, 0.0f, 1f));
        skin.add("default", buttonStyle);

        // Initialize game logic
        combatUseCase = new CombatUseCase();
        enemyAI = new EnemyAI();
        initCombat();

        // Build UI
        buildUI();
    }

    private void initCombat() {
        Player player = new Player(80, 3);
        List<Card> deck = new ArrayList<>();
        deck.add(new Card(1, "Vanguardia", 1, 1, 4, 3, "Soldado humano", null, 0));
        deck.add(new Card(2, "Cazador", 1, 1, 5, 1, " cazador", null, 0));
        deck.add(new Card(3, "Herrero", 2, 1, 3, 5, "Forjador enano", null, 0));
        deck.add(new Card(4, "Mago", 3, 2, 6, 1, "Mago elfo", null, 0));
        player.setDeck(deck);

        // Draw initial hand
        for (int i = 0; i < 3 && i < player.getDeck().size(); i++) {
            player.getHand().add(player.getDeck().get(i));
        }

        Enemy enemy = new Enemy("Goblin", 30, 6, 1, Enemy.EnemyPattern.AGGRESSIVE);
        combatState = new CombatState(player, enemy);
    }

    private void buildUI() {
        Table root = new Table();
        root.setFillParent(true);
        stage.addActor(root);

        // Enemy area (top)
        Table enemyArea = new Table();
        enemyNameLabel = new Label("Goblin", skin);
        enemyHpLabel = new Label("HP: 30/30", skin);
        enemyArea.add(enemyNameLabel).padRight(20);
        enemyArea.add(enemyHpLabel);
        root.add(enemyArea).top().padTop(20).colspan(2).row();

        // Message area (center)
        messageLabel = new Label("¡Combate iniciado!", skin);
        turnLabel = new Label("Turno 1", skin);
        root.add(turnLabel).padTop(40).colspan(2).row();
        root.add(messageLabel).padTop(10).colspan(2).row();

        // Player info (bottom-left)
        Table playerInfo = new Table();
        playerHpLabel = new Label("HP: 80/80", skin);
        playerManaLabel = new Label("Maná: 3/3", skin);
        playerInfo.add(playerHpLabel).padRight(20);
        playerInfo.add(playerManaLabel);

        // End turn button (bottom-right)
        endTurnButton = new TextButton("Terminar Turno", skin);
        endTurnButton.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                onEndTurn();
            }
        });

        root.add(playerInfo).bottom().left().padBottom(20).padLeft(20).expandX();
        root.add(endTurnButton).bottom().right().padBottom(20).padRight(20).width(200).height(60);

        // Hand area (very bottom)
        handTable = new Table();
        root.add(handTable).bottom().colspan(2).padBottom(100).row();

        updateUI();
    }

    private void updateUI() {
        if (combatState == null) return;

        Enemy enemy = combatState.getEnemy();
        Player player = combatState.getPlayer();

        enemyNameLabel.setText(enemy.getName());
        enemyHpLabel.setText("HP: " + enemy.getCurrentHP() + "/" + enemy.getMaxHP());
        playerHpLabel.setText("HP: " + player.getCurrentHP() + "/" + player.getMaxHP());
        playerManaLabel.setText("Maná: " + player.getCurrentMana() + "/" + player.getMaxMana());
        turnLabel.setText("Turno " + combatState.getTurnCount());
        messageLabel.setText(combatState.getLastActionMessage());

        // Rebuild hand
        handTable.clear();
        for (final Card card : player.getHand()) {
            TextButton cardButton = new TextButton(
                    card.getName() + "\n" + card.getManaCost() + " | " + card.getAttack() + "/" + card.getDefense(),
                    skin
            );
            cardButton.addListener(new ChangeListener() {
                @Override
                public void changed(ChangeEvent event, Actor actor) {
                    onPlayCard(card);
                }
            });
            handTable.add(cardButton).width(150).height(100).pad(5);
        }
    }

    private void onPlayCard(Card card) {
        if (combatState.isGameOver()) return;

        CombatAction.PlayCard action = new CombatAction.PlayCard(card);
        List<CombatEffect> effects = combatUseCase.processAction(combatState, action);
        applyEffects(effects);

        // If enemy turn triggered, execute enemy AI
        if (combatState.getCurrentPhase() == CombatState.Phase.ENEMY_TURN) {
            executeEnemyTurn();
        }

        updateUI();
    }

    private void onEndTurn() {
        if (combatState.isGameOver()) return;

        CombatAction.EndTurn action = new CombatAction.EndTurn();
        combatUseCase.processAction(combatState, action);
        executeEnemyTurn();
        updateUI();
    }

    private void executeEnemyTurn() {
        List<CombatEffect> effects = enemyAI.executeTurn(combatState.getEnemy());
        applyEffects(effects);

        // End enemy turn, start new player turn
        combatState.setPhase(CombatState.Phase.PLAYER_TURN);
        combatState.setTurnCount(combatState.getTurnCount() + 1);
        combatState.getPlayer().restoreMana();
        combatState.setCardPlayed(false);
        combatState.checkGameOver();
    }

    private void applyEffects(List<CombatEffect> effects) {
        for (CombatEffect effect : effects) {
            switch (effect.getType()) {
                case DAMAGE_TO_ENEMY:
                    combatState.getEnemy().takeDamage(((CombatEffect.DamageToEnemy) effect).getAmount());
                    break;
                case DAMAGE_TO_PLAYER:
                    combatState.getPlayer().takeDamage(((CombatEffect.DamageToPlayer) effect).getAmount());
                    break;
                case HEAL_PLAYER:
                    combatState.getPlayer().heal(((CombatEffect.HealPlayer) effect).getAmount());
                    break;
            }
        }
    }

    private com.badlogic.gdx.graphics.g2d.BitmapFont createDefaultFont() {
        return new com.badlogic.gdx.graphics.g2d.BitmapFont();
    }

    private com.badlogic.gdx.scenes.scene2d.utils.Drawable createColoredDrawable(Color color) {
        com.badlogic.gdx.graphics.Pixmap pixmap = new com.badlogic.gdx.graphics.Pixmap(1, 1, com.badlogic.gdx.graphics.Pixmap.Format.RGBA8888);
        pixmap.setColor(color);
        pixmap.fill();
        com.badlogic.gdx.graphics.Texture texture = new com.badlogic.gdx.graphics.Texture(pixmap);
        pixmap.dispose();
        return new com.badlogic.gdx.scenes.scene2d.utils.TextureRegionDrawable(new com.badlogic.gdx.graphics.g2d.TextureRegion(texture));
    }

    @Override
    public void render(float delta) {
        Gdx.gl.glClearColor(0.1f, 0.1f, 0.15f, 1);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);

        stage.act(delta);
        stage.draw();
    }

    @Override
    public void resize(int width, int height) {
        stage.getViewport().update(width, height, true);
    }

    @Override
    public void dispose() {
        stage.dispose();
        skin.dispose();
    }
}
