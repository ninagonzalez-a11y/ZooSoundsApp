package ph.edu.dlsu.lbycpob.zooapp.utils;

// Abstract audio player base class
public abstract class AudioPlayer implements AudioPlayable {
    protected String audioFilePath;
    protected double volume = 1.0;
    protected boolean isLooping = false;
    protected boolean isLoaded = false;
    protected String loadError = null;

    public AudioPlayer(String audioFilePath) {
        this.audioFilePath = audioFilePath;
    }

    @Override
    public void setVolume(double volume) {
        this.volume = Math.max(0.0, Math.min(1.0, volume));
        if (isLoaded) {
            applyVolume();
        }
    }

    public void setLooping(boolean looping) {
        this.isLooping = looping;
        if (isLoaded) {
            applyLooping();
        }
    }

    public boolean isLoaded() {
        return isLoaded;
    }

    public String getLoadError() {
        return loadError;
    }

    // Abstract methods to be implemented by concrete players
    protected abstract void initializePlayer();
    protected abstract void applyVolume();
    protected abstract void applyLooping();
    protected abstract void disposePlayer();
}
