package com.roo.rogueyard.shared.game.sound;

import com.roo.rogueyard.shared.engine.ecs.Component;

import java.util.EnumMap;
import java.util.Map;

/**
 * the assetmanager already knows the sound directory so paths need only
 * be in the form
 *  effects/placeholder/hurt.mp3
 *  or
 *  music/tunnels/song.wav
 */
public class SoundComponent implements Component {

    public final AudioSource audioSource;

    public SoundComponent(AudioSource audioSource) {
        this.audioSource = audioSource;
    }
}
