package ph.edu.dlsu.lbycpob.zooapp.utils;

// Interface for sound mixing capabilities
public interface SoundMixer {
    void addSound(AudioPlayable sound);
    void removeSound(AudioPlayable sound);
    void playAll();
    void stopAll();
    void setMasterVolume(double volume);
    void cleanup();
}