package ph.edu.dlsu.lbycpob.zooapp.utils;

public interface AudioPlayable {
    void play();
    void stop();
    void loop();
    void setVolume(double volume);
    boolean isPlaying();
    void dispose();
}