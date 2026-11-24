package com.roo.rogueyard.shared.game.sound;

import com.roo.rogueyard.shared.engine.ecs.Component;

import java.util.EnumMap;
import java.util.Map;

public class SoundComponent implements Component {
    public final Map<SoundCue, String> files = new EnumMap<>(SoundCue.class);
}
