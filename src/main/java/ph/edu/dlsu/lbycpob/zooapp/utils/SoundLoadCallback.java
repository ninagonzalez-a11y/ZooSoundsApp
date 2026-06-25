package ph.edu.dlsu.lbycpob.zooapp.utils;

// Interface for sound loading callback
public interface SoundLoadCallback {
    void onSoundLoaded(AudioPlayable player);
    void onSoundLoadFailed(String error);
}
