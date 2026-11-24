package com.roo.rogueyard.audio;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.audio.Sound;
import com.roo.rogueyard.shared.engine.ecs.Component;
import com.roo.rogueyard.shared.engine.ecs.Entity;
import com.roo.rogueyard.shared.game.GameModel;
import com.roo.rogueyard.shared.game.HealthComponent;
import com.roo.rogueyard.shared.game.event.CreateVisualEvent;
import com.roo.rogueyard.shared.game.event.EntityDamagedEvent;
import com.roo.rogueyard.shared.game.event.GameEventBus;
import com.roo.rogueyard.shared.game.sound.SoundComponent;
import com.roo.rogueyard.shared.game.sound.SoundCue;

import java.util.HashMap;
import java.util.Map;

import static com.roo.rogueyard.shared.game.sound.SoundCue.HURT;
import static com.roo.rogueyard.shared.game.sound.SoundCue.HURT_BADLY;

public class AudioSystem {
    private Map<String, Sound> sounds = new HashMap<>();
    private GameEventBus eventBus;

    public AudioSystem(GameModel gameModel) {
        eventBus = gameModel.getExternalEventBus();
        //we need to add a loading phase for assets like sound to load in.
        subscribeToAudibleEvents(eventBus);
    }

    private Sound getSound(String file){
        return sounds.computeIfAbsent(
            file,
            p -> Gdx.audio.newSound(
                Gdx.files.internal(
                    file
                )
            )
        );
    }

    private void subscribeToAudibleEvents(GameEventBus eventBus){
        eventBus.subscribe(EntityDamagedEvent.class, this::onEntityDamaged);
    }

    private void onEntityDamaged(EntityDamagedEvent event) {
        Entity entity = event.entity();
        HealthComponent health = entity.getComponent(HealthComponent.class);

        if (health == null){
            throw new IllegalStateException(
                "EntityDamagedEvent was published for entity " + entity
                + ". but it lacks a HealthComponent."
            );
        }

        float hp = health.health;
        float damage = event.amount();

        if (damage > (hp/5)){
            play(entity, HURT_BADLY);
        }
        else{
            play(entity, HURT);
        }
    }

    //implement so that one event can trigger different sounds each time
    private void play(Entity entity, SoundCue soundCue){
        SoundComponent soundComponent = entity.getComponent(SoundComponent.class);
        if (soundComponent == null){
            return;
        }

        String file = soundComponent.files.get(soundCue);
        if (file == null){
            return;
        }

        Sound sound = getSound(file);
        if  (sound == null){
            return;
        }
        sound.play();
    }

    private void dispose(){
        //to be implemented
    }
}
