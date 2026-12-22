package xaos.platform;

import java.io.IOException;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.files.FileHandle;
import com.badlogic.gdx.utils.GdxRuntimeException;

/**
 * A piece of music or a sound effect
 */
public final class Sound {

    private static final long NOT_PLAYING = -1;

    private static float musicVolume = 1;
    private static float effectVolume = 1;

    /** The music that is playing, or null */
    private static Sound music;
    private static long musicId = NOT_PLAYING;

    private final com.badlogic.gdx.audio.Sound sound;

    private Sound(com.badlogic.gdx.audio.Sound sound) {
        this.sound = sound;
    }

    /**
     * @param path an OGG file
     */
    public static Sound load(String path) throws IOException {
        try {
            return new Sound(Gdx.audio.newSound(new FileHandle(path)));
        } catch (GdxRuntimeException e) {
            throw new IOException(e);
        }
    }

    /**
     * Plays over and over, in place of any other music
     */
    public void playMusic() {
        if (music != null) {
            music.stop();
        }
        musicId = sound.loop(musicVolume);
        music = musicId != NOT_PLAYING ? this : null;
    }

    public void playEffect() {
        sound.play(effectVolume);
    }

    public boolean isMusicPlaying() {
        return music == this;
    }

    public void stop() {
        sound.stop();
        if (music == this) {
            music = null;
        }
    }

    /**
     * @param volume from 0 to 1
     */
    public static void setMusicVolume(float volume) {
        musicVolume = volume;
        if (music != null) {
            music.sound.setVolume(musicId, volume);
        }
    }

    /**
     * @param volume from 0 to 1
     */
    public static void setEffectVolume(float volume) {
        effectVolume = volume;
    }
}
