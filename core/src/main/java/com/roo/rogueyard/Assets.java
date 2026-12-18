/* (C)2026 Rogue Oh-One: Arvid Mellegård, Hampus Blix, Hannah Dagemark, Love Lysell Berglund */
package com.roo.rogueyard;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.assets.AssetManager;
import com.badlogic.gdx.assets.loaders.FileHandleResolver;
import com.badlogic.gdx.assets.loaders.resolvers.InternalFileHandleResolver;
import com.badlogic.gdx.audio.Music;
import com.badlogic.gdx.audio.Sound;
import com.badlogic.gdx.files.FileHandle;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.freetype.FreeTypeFontGenerator;
import com.badlogic.gdx.graphics.g2d.freetype.FreeTypeFontGeneratorLoader;
import com.badlogic.gdx.graphics.g2d.freetype.FreetypeFontLoader;
import com.badlogic.gdx.graphics.g2d.freetype.FreetypeFontLoader.FreeTypeFontLoaderParameter;
import com.roo.rogueyard.shared.game.event.events.PlayMusicEvent;
import com.roo.rogueyard.shared.game.event.events.PlaySoundEvent;
import java.nio.file.Path;

/** Handles loading and retriving textures, fonts and audio. */
public final class Assets {
  private static Assets instance;
  private final AssetManager gdxAssets = new AssetManager();

  private FileHandleResolver fontFileResolver = new InternalFileHandleResolver();

  private static final String[] TEXTURE_EXT = {".png", ".jpg"};
  private static final String[] AUDIO_EXT = {".wav", ".mp3", ".ogg"};
  private static final String[] FONT_EXT = {".ttf"};

  private static String TEXTURE_DIR = "textures/";
  private static String SOUND_DIR = "sound/";
  private static String MUSIC_DIR = "music/";
  private static String FONT_DIR = "fonts/";
  private static String PLACEHOLDER_DIR = "placeholder/";

  private static String DEFAULT_FONT = "OSPixelSans.ttf";

  /** Which sizes a font should generate. */
  public enum FontSize { // NOTE: sizes subject to change
    SMALL(10),
    MEDIUM(20),
    BIG(40),
    HUGE(60),
    MASSIVE(120);

    private int pxSize;

    private FontSize(int size) {
      this.pxSize = size;
    }
  }

  private Assets() {
    // setup font loading
    gdxAssets.setLoader(
        FreeTypeFontGenerator.class, new FreeTypeFontGeneratorLoader(fontFileResolver));
    gdxAssets.setLoader(BitmapFont.class, ".ttf", new FreetypeFontLoader(fontFileResolver));

    loadAssets();
  }

  public static void init() {
    if (instance == null) {
      instance = new Assets();
    }
  }

  /** helper function to match against all file extensions */
  private static boolean endsWithAny(String value, String[] suffixes) {
    for (String suffix : suffixes) {
      if (value.endsWith(suffix)) {
        return true;
      }
    }
    return false;
  }

  public static String baseNameNoExtension(String rawPath) {
    String fileName = Path.of(rawPath).getFileName().toString();
    String baseName = fileName.substring(0, fileName.indexOf("."));
    return baseName;
  }

  /** loads all assets located in [root]/assets/*" */
  private void loadAssets() {

    // read the asset.txt generated from the gradle build
    FileHandle listFile = Gdx.files.internal("assets.txt");
    // [loop queues all assets]
    for (String rawLine : listFile.readString("UTF-8").split("\\r?\\n")) {
      String path = rawLine.trim();

      if (path.startsWith(TEXTURE_DIR) && endsWithAny(path, TEXTURE_EXT)) {
        gdxAssets.load(path, Texture.class);
      } else if (path.startsWith(SOUND_DIR) && endsWithAny(path, AUDIO_EXT)) {
        gdxAssets.load(path, Sound.class);
      } else if (path.startsWith(MUSIC_DIR) && endsWithAny(path, AUDIO_EXT)) {
        gdxAssets.load(path, Music.class);
      } else if (path.startsWith(FONT_DIR) && endsWithAny(path, FONT_EXT)) {
        for (FontSize font : FontSize.values()) {
          FreeTypeFontLoaderParameter fontParams = new FreeTypeFontLoaderParameter();
          fontParams.fontFileName = path; // the file that exists in assets/fonts/
          fontParams.fontParameters.size = font.pxSize;
          gdxAssets.load(
              baseNameNoExtension(path) + "_" + font.pxSize + ".ttf", BitmapFont.class, fontParams);
        }
      } else {
        System.out.println("[ASSETS : warning] : unsupported asset : \"" + path + "\"");
      }
      // TODO: support more asset types (?)
    }
    // [load all assets in queue]
    gdxAssets.finishLoading();
  }

  public static Texture getTexture(String file) {
    String fullPath = TEXTURE_DIR + file;
    return get(fullPath, Texture.class);
  }

  /**
   * Takes a PlaySoundEvent, finds the appropriate sound and sends it back. If I dont find a sound I
   * just send back a placeholder sound I dont send back null values. If I do, something is terribly
   * wrong.
   *
   * @param event info about the sound, soundcue, source of the sound, distance of the sound... at
   *     the moment, distance and angle are not implemented as something that changes how the sound
   *     is played .
   * @return a Sound object that is ready to be played
   */
  public static Sound getSound(PlaySoundEvent event) {

    String audioSource = event.assetSource().name().toLowerCase();
    String soundCue = event.soundCue().name().toLowerCase();

    String pathWithoutExtension = SOUND_DIR + audioSource + "/" + audioSource + soundCue;
    String fullPath;

    for (String extension : AUDIO_EXT) {
      fullPath = pathWithoutExtension + extension;
      Sound sound = get(fullPath, Sound.class);
      if (sound != null) {
        return sound;
      }
    }

    pathWithoutExtension = SOUND_DIR + PLACEHOLDER_DIR + "placeholder" + soundCue;

    for (String extension : AUDIO_EXT) {
      fullPath = pathWithoutExtension + extension;
      Sound sound = get(fullPath, Sound.class);
      if (sound != null) {
        return sound;
      }
    }

    throw new IllegalStateException(
        "found no placeholder sound for " + audioSource + "/" + soundCue);
  }

  /**
   * gets a music track based on the trackName found in the PlayMusicEvent.
   *
   * @param event holds the trackname
   * @return a Music object (gdx library) can be played with musicTrack.play()
   */
  public static Music getMusic(PlayMusicEvent event) {
    String trackName = event.track().name().toLowerCase();

    String pathWithoutExtension = MUSIC_DIR + trackName;
    String fullPath;

    // test all file extensions (.mp3, .wav, .ogg) 3 loops O(1)
    for (String extension : AUDIO_EXT) {
      fullPath = pathWithoutExtension + extension;
      Music music = get(fullPath, Music.class);
      if (music != null) {
        return music;
      }
    }

    String placeholderFullPath = MUSIC_DIR + "placeholder.wav";
    Music placeholderMusic = get(placeholderFullPath, Music.class);
    if (placeholderMusic != null) {
      return placeholderMusic;
    }
    throw new IllegalStateException("found no placeholder sound for " + trackName);
  }

  public static BitmapFont getFont(String file, FontSize size) {
    String internalFile = baseNameNoExtension(file) + "_" + size.pxSize + ".ttf";
    return get(internalFile, BitmapFont.class);
  }

  /**
   * Get the default font.
   *
   * @param size The font size.
   */
  public static BitmapFont getDefaultFont(FontSize size) {
    return getFont(DEFAULT_FONT, size);
  }

  private static <T> T get(String fullPath, Class<T> type) {
    if (instance == null) {
      throw new IllegalStateException("[ASSETS] Asset manager not initialized");
    }
    if (!instance.gdxAssets.isLoaded(fullPath, type)) {
      return null;
    }
    return instance.gdxAssets.get(fullPath, type);
  }

  public static void dispose() {
    if (instance != null) {
      instance.gdxAssets.dispose();
    }
  }
}
