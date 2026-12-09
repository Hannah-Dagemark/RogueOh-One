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

/**
 * Needed to play sound from the assets
 */
public class SoundManager {
  private GameEventBus eventBus;
  private Music currentMusic;
  private Map<String, LoopingSound> loopingSounds = new HashMap<>();

  /**
   * Initializes a soundManager that listens to gamemodel for soundevents
   * @param gameModel
   */
  public SoundManager(GameModel gameModel) {
    eventBus = gameModel.getExternalEventBus();
    eventBus.subscribe(PlaySoundEvent.class, this::playSound);
    eventBus.subscribe(PlayMusicEvent.class, this::playMusic);
    eventBus.subscribe(KillSoundEvent.class, this::killSound);
  }

  /**
   * plays a sound once or loops it depending on the params of the PlaySoundEvent
   * @param event contains all information needed to play the sound such as source of the sound,
   *              kind of sound, volume...
   */
  private void playSound(PlaySoundEvent event) {
    System.out.println("playing sound: " + event.assetSource() + " " + event.soundCue());

    Sound sound = Assets.getSound(event);
    if (event.loop()) {
      killLoop(event.loopID());
      Long soundId = sound.loop(event.volume()); // plays the sound too

      loopingSounds.put(event.loopID(), new LoopingSound(sound, soundId));
    } else {
      sound.play(event.volume());
    }
  }

  /**
   * Kills a sound that is currently looping.
   * @param event finds the looping sound by what entity started looping it and
   *              the type of SoundCue. To kill a sound it is necessary that
   *              killSound() is called by the same entity that started the loop.
   */
  private void killSound(KillSoundEvent event) {
    killLoop(event.loopID());
  }

  /**
   * kills a looping sound
   * @param key is just the entityID and the soundCue.
   *            All loops are stored with that key.
   */
  private void killLoop(String key) {
    LoopingSound loopingSound = loopingSounds.get(key);
    if (loopingSound != null) {
      loopingSound.kill();
    }
  }

  /**
   * plays music
   * @param event holds the musicTrack and volume.
   */
  private void playMusic(PlayMusicEvent event) {
    stopMusic();
    currentMusic = Assets.getMusic(event);
    currentMusic.play();
    currentMusic.setVolume(event.volume());
    if (event.loop()) {
      currentMusic.setLooping(true);
    }
  }

  private void stopMusic() {
    if (currentMusic != null) {
      currentMusic.stop();
    }
  }

  /**
   * stops all music and looping sound.
   */
  private void dispose() {
    // TODO: to be implemented
    /**
     * for (LoopingSound loopingSound : loopingSounds.values()) {
     *     loopingSound.kill();
     *   }
     *   loopingSounds.clear();
     *
     *   stopMusic();
     *   currentMusic = null;
     */
  }
}
