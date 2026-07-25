package com.gabus.dev.comarca;

import com.badlogic.gdx.Game;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.gabus.dev.comarca.game.CombatScreen;

public class ComarcaGame extends Game {

    private SpriteBatch batch;

    @Override
    public void create() {
        batch = new SpriteBatch();
        Gdx.app.log("ComarcaGame", "libGDX initialized");
        setScreen(new CombatScreen(this));
    }

    @Override
    public void dispose() {
        if (batch != null) {
            batch.dispose();
        }
        super.dispose();
    }

    public SpriteBatch getBatch() {
        return batch;
    }
}
