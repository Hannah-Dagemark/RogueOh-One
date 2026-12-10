/* (C)2026 Rogue Oh-One: Arvid Mellegård, Hampus Blix, Hannah Dagemark, Love Lysell Berglund */
package com.roo.rogueyard.audio;

import com.badlogic.gdx.audio.Sound;

public class LoopingSound {
  Sound sound;
  Long soundID;

  public LoopingSound(Sound sound, Long soundID) {
    this.sound = sound;
    this.soundID = soundID;
  }

  public void kill() {
    sound.stop(soundID);
  }
}
