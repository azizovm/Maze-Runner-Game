package de.tum.cit.ase.maze;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.audio.Music;

import javax.swing.plaf.multi.MultiInternalFrameUI;

/**
 * Class for all sounds
 */
public class Musics {
    private Music backgroundMusic;
    private Music winningMusic;
    private Music losingMusic;
    private Music lostHealth;
    private Music keyCollected;
    public Musics() {

    }

    /**
     * Stores all sound files in variables
     */
    public void loadMusic(){
        backgroundMusic = Gdx.audio.newMusic(Gdx.files.internal("Musics/background.mp3"));
        winningMusic = Gdx.audio.newMusic(Gdx.files.internal("Musics/win.mp3"));
        losingMusic = Gdx.audio.newMusic(Gdx.files.internal("Musics/GameOver.mp3"));
        lostHealth = Gdx.audio.newMusic(Gdx.files.internal("Musics/enemyattacked.mp3"));
        keyCollected = Gdx.audio.newMusic(Gdx.files.internal("Musics/keycollected.mp3"));
        backgroundMusic.setLooping(true);
        winningMusic.setLooping(false);
        losingMusic.setLooping(false);
        lostHealth.setLooping(false);
        keyCollected.setLooping(false);
        backgroundMusic.setVolume(0.04f);
    }

    public Music getBackgroundMusic() {
        return backgroundMusic;
    }

    public Music getWinningMusic() {
        return winningMusic;
    }

    public Music getLosingMusic() {
        return losingMusic;
    }

    public Music getLostHealth() {
        return lostHealth;
    }

    public Music getKeyCollected() {
        return keyCollected;
    }
}
