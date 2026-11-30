package com.roo.rogueyard.audio;
import com.badlogic.gdx.audio.Sound;
import com.roo.rogueyard.Assets;
import com.roo.rogueyard.shared.game.GameModel;

import com.roo.rogueyard.shared.game.event.*;


public class AudioSystem {
    private Assets assets;
    private GameEventBus eventBus;

    public AudioSystem(GameModel gameModel) {
        eventBus = gameModel.getExternalEventBus();
        //we need to add a loading phase for assets like sound to load in.
        subscribeToAudibleEvents(eventBus);
    }

    private void subscribeToAudibleEvents(GameEventBus eventBus){
        eventBus.subscribe(PlaySoundEvent.class, this::playSound);
    }

    private void playSound(PlaySoundEvent event) {
        Sound sound = assets.getSound(event);
        sound.play();
    }


    private void dispose(){
        //to be implemented
    }
}
