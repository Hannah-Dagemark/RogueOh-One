package com.roo.rogueyard.audio;
import com.badlogic.gdx.audio.Music;
import com.badlogic.gdx.audio.Sound;
import com.roo.rogueyard.Assets;
import com.roo.rogueyard.shared.game.GameModel;

import com.roo.rogueyard.shared.game.event.*;


public class SoundManager {
    private Assets assets;
    private GameEventBus eventBus;
    private Music currentMusic;

    public SoundManager(GameModel gameModel) {
        eventBus = gameModel.getExternalEventBus();
        eventBus.subscribe(PlaySoundEvent.class, this::playSound);
        eventBus.subscribe(PlayMusicEvent.class, this::playMusic);
    }

    private void playSound(PlaySoundEvent event) {
            Sound sound = assets.getSound(event);
            sound.play();
    }

    private void playMusic(PlayMusicEvent event) {
        stopMusic();
        currentMusic = assets.getMusic(event);
        currentMusic.play();
        if (event.loop()) {
            currentMusic.setLooping(true);
        }
    }

    private void stopMusic() {
        if (currentMusic != null) {
            currentMusic.stop();
        }
    }


    private void dispose(){
        //to be implemented
    }
}
