/* (C)2026 Rogue Oh-One: Arvid Mellegård, Hampus Blix, Hannah Dagemark, Love Lysell Berglund */
package com.roo.rogueyard.audio;

import com.badlogic.gdx.audio.Music;
import com.badlogic.gdx.audio.Sound;
import com.roo.rogueyard.Assets;
import com.roo.rogueyard.shared.game.GameModel;
import com.roo.rogueyard.shared.game.event.GameEventBus;
import com.roo.rogueyard.shared.game.event.KillSoundEvent;
import com.roo.rogueyard.shared.game.event.PlayMusicEvent;
import com.roo.rogueyard.shared.game.event.PlaySoundEvent;
import java.util.HashMap;
import java.util.Map;

public class SoundManager {
  private GameEventBus eventBus;
  private Music currentMusic;
  private Map<String, LoopingSound> loopingSounds = new HashMap<>();

  public SoundManager(GameModel gameModel) {
    eventBus = gameModel.getExternalEventBus();
    eventBus.subscribe(PlaySoundEvent.class, this::playSound);
    eventBus.subscribe(PlayMusicEvent.class, this::playMusic);
    eventBus.subscribe(KillSoundEvent.class, this::killSound);
  }

  private void playSound(PlaySoundEvent event) {
    System.out.println("playing sound" + event.soundCue() + " " + event.volume());

    Sound sound = Assets.getSound(event);
    if (event.loop()) {
      killLoop(event.toKeyString());
      Long soundId = sound.loop(event.volume()); // plays the sound too

      // save the looping sound so we can kill it later.
      loopingSounds.put(event.toKeyString(), new LoopingSound(sound, soundId));
    } else {
      sound.play(event.volume());
    }
  }

  private void killSound(KillSoundEvent event) {
    killLoop(event.toKeyString());
  }

  private void killLoop(String key) {
    LoopingSound loopingSound = loopingSounds.get(key);
    if (loopingSound != null) {
      loopingSound.kill();
    }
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

  private void dispose() {
    // TODO: to be implemented
  }
}
