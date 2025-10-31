package musicplayer;

import javazoom.jl.player.Player;
import javax.swing.*;
import java.io.*;
import java.util.concurrent.TimeUnit;

public class PlayerHandler {

    private Player player;
    private Thread playerThread;
    private File currentFile;
    private boolean isPaused = false;
    private boolean isPlaying = false;

    private JSlider progressBar;
    private JLabel lblElapsed, lblTotal;

    private long totalDurationMs = 0;

    public PlayerHandler(JSlider progressBar, JLabel lblElapsed, JLabel lblTotal) {
        this.progressBar = progressBar;
        this.lblElapsed = lblElapsed;
        this.lblTotal = lblTotal;
    }

    
    public void play(File file) {
        stop();
        currentFile = file;
        isPaused = false;
        isPlaying = true;

    
        totalDurationMs = file.length() / 16; 
        lblTotal.setText(formatTime(totalDurationMs / 1000));

        startPlayer(file);
    }

   
    private void startPlayer(File file) {
        playerThread = new Thread(() -> {
            try (FileInputStream fis = new FileInputStream(file);
                 BufferedInputStream bis = new BufferedInputStream(fis)) {

                player = new Player(bis);

                progressBar.setMaximum((int) totalDurationMs);
                long startTime = System.currentTimeMillis();

                
                new Thread(() -> {
                    while (isPlaying) {
                        try {
                            long elapsed = System.currentTimeMillis() - startTime;
                            progressBar.setValue((int) elapsed);
                            lblElapsed.setText(formatTime(elapsed / 1000));

                            if (elapsed >= totalDurationMs) break;
                            Thread.sleep(500);
                        } catch (Exception ignored) {}
                    }
                }).start();

                player.play(); 

            } catch (Exception e) {
                e.printStackTrace();
            } finally {
                isPlaying = false;
            }
        });
        playerThread.start();
    }

    public void pause() {
        if (player != null && isPlaying) {
            player.close();
            isPaused = true;
            isPlaying = false;
        }
    }


    public void resume() {
        if (isPaused && currentFile != null) {
            play(currentFile);
            isPaused = false;
        }
    }

    public void stop() {
        if (player != null) {
            player.close();
            isPlaying = false;
        }
    }

 
    public boolean isPlaying() {
        return isPlaying;
    }

  
    private String formatTime(long seconds) {
        long min = TimeUnit.SECONDS.toMinutes(seconds);
        long sec = seconds % 60;
        return String.format("%02d:%02d", min, sec);
    }
}
