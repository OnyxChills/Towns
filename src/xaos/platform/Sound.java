package xaos.platform;

import java.io.IOException;

import org.lwjgl.openal.AL;
import org.newdawn.slick.openal.Audio;
import org.newdawn.slick.openal.AudioLoader;
import org.newdawn.slick.openal.SoundStore;
import org.newdawn.slick.util.Log;
import org.newdawn.slick.util.ResourceLoader;

/**
 * A piece of music or a sound effect
 */
public final class Sound {

    private final Audio audio;

    private Sound(Audio audio) {
        this.audio = audio;
    }

    /**
     * @param path an OGG file
     */
    public static Sound load(String path) throws IOException {
        Log.setVerbose(false);
        return new Sound(AudioLoader.getAudio("OGG", ResourceLoader.getResourceAsStream(path))); //$NON-NLS-1$
    }

    /**
     * Plays over and over, in place of any other music
     */
    public void playMusic() {
        audio.playAsMusic(1, 1, true);
    }

    public void playEffect() {
        audio.playAsSoundEffect(1, 1, false);
    }

    public boolean isPlaying() {
        return audio.isPlaying();
    }

    public void stop() {
        audio.stop();
    }

    /**
     * @param volume from 0 to 1
     */
    public static void setMusicVolume(float volume) {
        SoundStore.get().setMusicVolume(volume);
        SoundStore.get().setCurrentMusicVolume(volume);
    }

    /**
     * @param volume from 0 to 1
     */
    public static void setEffectVolume(float volume) {
        SoundStore.get().setSoundVolume(volume);
    }

    /**
     * Stops everything and frees the sound card
     */
    public static void close() {
        AL.destroy();
    }
}
