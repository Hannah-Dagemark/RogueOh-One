package com.roo.rogueyard;

import java.nio.file.Path;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.assets.AssetManager;
import com.badlogic.gdx.audio.Sound;
import com.badlogic.gdx.audio.Music;
import com.badlogic.gdx.files.FileHandle;
import com.badlogic.gdx.graphics.Texture;
import com.roo.rogueyard.shared.game.event.PlayMusicEvent;
import com.roo.rogueyard.shared.game.event.PlaySoundEvent;
import com.badlogic.gdx.assets.loaders.FileHandleResolver;
import com.badlogic.gdx.assets.loaders.resolvers.InternalFileHandleResolver;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.freetype.FreeTypeFontGenerator;
import com.badlogic.gdx.graphics.g2d.freetype.FreeTypeFontGeneratorLoader;
import com.badlogic.gdx.graphics.g2d.freetype.FreetypeFontLoader;
import com.badlogic.gdx.graphics.g2d.freetype.FreetypeFontLoader.FreeTypeFontLoaderParameter;

public final class Assets {
    private static Assets instance;
    private final AssetManager gdxAssets = new AssetManager();

    // for fonts
    private FileHandleResolver resolver = new InternalFileHandleResolver();

    // valid extensions for assets
    private static final String[] TEXTURE_EXT = { ".png", ".jpg" };
    private static final String[] AUDIO_EXT = { ".wav", ".mp3", ".ogg" };
    private static final String[] FONT_EXT = { ".ttf" };

    private static String TEXTURE_DIR = "textures/";
    private static String SOUND_DIR = "sound/";
    private static String MUSIC_DIR = "music/";
    private static String FONT_DIR = "fonts/";
    private static String PLACEHOLDER_DIR = "placeholder/";

    // which sizes a font should generate
    public enum FontSize { // NOTE: sizes subject to change
        SMALL(12),
        MEDIUM(18),
        BIG(36);

        private int pxSize;
        private FontSize(int size) {
            this.pxSize =  size;
        }
    }

    private Assets() {
        // setup font loading
        gdxAssets.setLoader(FreeTypeFontGenerator.class, new FreeTypeFontGeneratorLoader(resolver));
        gdxAssets.setLoader(BitmapFont.class, ".ttf", new FreetypeFontLoader(resolver));

        loadAssets();
    }

    public static void init() {
        if (instance == null) {
            instance = new Assets();
        }
    }

    /**
     * helper function to match against all file extensions
     */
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

    /**
     * loads all assets located in [root]/assets/*"
     */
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
                    gdxAssets.load(baseNameNoExtension(path) + "_" + font.pxSize + ".ttf", BitmapFont.class, fontParams);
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

    //this is probably the prefered method
    public static Sound getSound(PlaySoundEvent event) {
        String audioSource = event.assetSource().name().toLowerCase();
        String soundCue = event.soundCue().name().toLowerCase();

        String pathWithoutExtension = SOUND_DIR + audioSource + "/" + audioSource + soundCue;

        for (String extension : AUDIO_EXT) {
            String fullPath = pathWithoutExtension + extension;
            Sound sound = get(fullPath, Sound.class);
            if (sound != null) {
                return sound;
            }
        }

        pathWithoutExtension = PLACEHOLDER_DIR + audioSource + soundCue;
        for (String extension : AUDIO_EXT) {
            String fullPath = pathWithoutExtension + extension;
            Sound sound = get(fullPath, Sound.class);
            if (sound != null) {
                return sound;
            }
        }


        //#TODO
        //We dont want to have to write .mp3. We dont know the format of the sound file
        //but it should be mapped right anyway.
        String placeholderPath =  SOUND_DIR + PLACEHOLDER_DIR + "placeholder" +  soundCue + ".mp3";
        System.out.println(placeholderPath);
        Sound placeholderSound = get(placeholderPath, Sound.class);
        if (placeholderSound != null) {
            return placeholderSound;
        }

        throw new IllegalStateException("found no placeholder sound for " + audioSource + "/" + soundCue);
    }

    public static Music getMusic(PlayMusicEvent event) {
        String trackName = event.track().name().toLowerCase();

        String pathWithoutExtension = MUSIC_DIR + trackName;
        String fullPath;

        //test all file extensions (.mp3, .wav, .ogg) 3 loops O(1)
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
