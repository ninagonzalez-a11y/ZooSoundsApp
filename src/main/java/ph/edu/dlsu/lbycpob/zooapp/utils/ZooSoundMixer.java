package ph.edu.dlsu.lbycpob.zooapp.utils;

import java.util.concurrent.CopyOnWriteArrayList;

public class ZooSoundMixer implements SoundMixer {
    private CopyOnWriteArrayList<AudioPlayable> activeSounds;
    private double masterVolume = 1.0;

    public ZooSoundMixer() {
        this.activeSounds = new CopyOnWriteArrayList<>();
    }

    @Override
    public void addSound(AudioPlayable sound) {
        if (sound != null) {
            activeSounds.add(sound);
            sound.setVolume(masterVolume);
            System.out.println("Added sound to mixer. Total sounds: " + activeSounds.size());
        }
    }

    @Override
    public void removeSound(AudioPlayable sound) {
        if (sound != null) {
            sound.stop();
            activeSounds.remove(sound);
            System.out.println("Removed sound from mixer. Total sounds: " + activeSounds.size());
        }
    }

    @Override
    public void playAll() {
        System.out.println("Playing all " + activeSounds.size() + " sounds");
        for (AudioPlayable sound : activeSounds) {
            if (sound != null && !sound.isPlaying()) {
                sound.play();
            }
        }
    }

    @Override
    public void stopAll() {
        System.out.println("Stopping all " + activeSounds.size() + " sounds");
        for (AudioPlayable sound : activeSounds) {
            if (sound != null) {
                sound.stop();
                sound.dispose();
            }
        }
        activeSounds.clear();
    }

    @Override
    public void setMasterVolume(double volume) {
        this.masterVolume = Math.max(0.0, Math.min(1.0, volume));
        System.out.printf("Setting master volume to: %.2f %%\n", masterVolume * 100);
        for (AudioPlayable sound : activeSounds) {
            if (sound != null) {
                sound.setVolume(masterVolume);
            }
        }
    }

    @Override
    public void cleanup() {
        stopAll();
    }

    public int getActiveSoundCount() {
        return activeSounds.size();
    }

    public int getPlayingSoundCount() {
        int count = 0;
        for (AudioPlayable sound : activeSounds) {
            if (sound != null && sound.isPlaying()) {
                count++;
            }
        }
        return count;
    }
}
