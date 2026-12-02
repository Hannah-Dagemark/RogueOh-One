package com.roo.rogueyard.audio;
import com.badlogic.gdx.audio.Music;
import com.badlogic.gdx.audio.Sound;
import com.roo.rogueyard.Assets;
import com.roo.rogueyard.shared.game.GameModel;

import com.roo.rogueyard.shared.game.event.*;

import java.util.HashMap;
import java.util.Map;


public class SoundManager {
    private GameEventBus eventBus;
    private Music currentMusic;
    private Map<String, Sound> loopingSounds = new HashMap<>();

    public SoundManager(GameModel gameModel) {
        eventBus = gameModel.getExternalEventBus();
        eventBus.subscribe(PlaySoundEvent.class, this::playSound);
        eventBus.subscribe(PlayMusicEvent.class, this::playMusic);
    }

    private void playSound(PlaySoundEvent event) {
        Sound sound = Assets.getSound(event);
        sound.play();
        if (event.loop()){
            sound.loop();
            loopingSounds.put(event.toKeyString(), sound);
        }
    }


    private void killSound(KillSoundEvent event) {
        loopingSounds.remove(event.toKeyString()).stop();
    }


    private void playMusic(PlayMusicEvent event) {
        stopMusic();
        currentMusic = Assets.getMusic(event);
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
