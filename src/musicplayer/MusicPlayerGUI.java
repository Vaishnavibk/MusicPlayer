package musicplayer;

import javax.swing.*;
import java.awt.*;
import java.io.*;
import java.util.HashMap;
import java.util.Objects;

import javax.imageio.ImageIO;

import org.jaudiotagger.audio.AudioFile;
import org.jaudiotagger.audio.AudioFileIO;
import org.jaudiotagger.tag.Tag;
import org.jaudiotagger.tag.images.Artwork;

public class MusicPlayerGUI extends JFrame {

    private static final long serialVersionUID = 1L;
    private DefaultListModel<String> songListModel = new DefaultListModel<>();
    private JList<String> songList = new JList<>(songListModel);
    private JScrollPane scrollPane = new JScrollPane(songList);

    private JButton btnAddSong = new JButton("Add Songs");
    private JButton btnPlay = new JButton("Play");
    private JButton btnPause = new JButton("Pause");
    private JButton btnResume = new JButton("Resume");
    private JButton btnStop = new JButton("Stop");

    private JSlider progressBar = new JSlider();
    private JLabel lblElapsed = new JLabel("00:00");
    private JLabel lblTotal = new JLabel("00:00");
    private JLabel lblCurrentSong = new JLabel("No song playing", SwingConstants.CENTER);

    private JLabel albumArt = new JLabel(); // Album art placeholder

    private PlayerHandler playerHandler;
    private HashMap<String, File> songMap = new HashMap<>();
    private String currentSongTitle = null;

    private final String SONGS_FILE = "songs.txt"; // persistent storage

    public MusicPlayerGUI() {
        setTitle("Hindi Music Player");
        setSize(650, 450);
        setLayout(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

      
        albumArt.setBounds(480, 20, 120, 120);
        albumArt.setBorder(BorderFactory.createLineBorder(Color.BLACK));
        albumArt.setHorizontalAlignment(SwingConstants.CENTER);
        albumArt.setText("🎵");
        add(albumArt);

     
        scrollPane.setBounds(20, 20, 440, 200);
        add(scrollPane);

   
        btnAddSong.setBounds(480, 160, 120, 30);
        btnPlay.setBounds(480, 200, 120, 30);
        btnPause.setBounds(480, 240, 120, 30);
        btnResume.setBounds(480, 280, 120, 30);
        btnStop.setBounds(480, 320, 120, 30);

        add(btnAddSong);
        add(btnPlay);
        add(btnPause);
        add(btnResume);
        add(btnStop);

        // Progress bar and labels
        progressBar.setBounds(20, 240, 440, 30);
        lblElapsed.setBounds(20, 280, 50, 30);
        lblTotal.setBounds(410, 280, 50, 30);
        lblCurrentSong.setBounds(20, 320, 440, 30);
        lblCurrentSong.setFont(new Font("Arial", Font.BOLD, 14));

        add(progressBar);
        add(lblElapsed);
        add(lblTotal);
        add(lblCurrentSong);

      
        playerHandler = new PlayerHandler(progressBar, lblElapsed, lblTotal);

       
        loadSongsFromFile();

     
        btnAddSong.addActionListener(e -> addSongs());
        btnPlay.addActionListener(e -> playSelectedSong());
        btnPause.addActionListener(e -> playerHandler.pause());
        btnResume.addActionListener(e -> playerHandler.resume());
        btnStop.addActionListener(e -> stopSong());

      
        songList.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                if (evt.getClickCount() == 2) {
                    playSelectedSong();
                }
            }
        });
    }

  
    private void addSongs() {
        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setMultiSelectionEnabled(true);
        fileChooser.setFileFilter(new javax.swing.filechooser.FileNameExtensionFilter("MP3 Files", "mp3"));

        int option = fileChooser.showOpenDialog(this);
        if (option == JFileChooser.APPROVE_OPTION) {
            File[] files = fileChooser.getSelectedFiles();
            for (File file : files) {
                String title = file.getName();
                if (!songMap.containsKey(title)) {
                    songMap.put(title, file);
                    songListModel.addElement(title);
                    saveSongToFile(file);
                }
            }
        }
    }

   
    private void saveSongToFile(File songFile) {
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(SONGS_FILE, true))) {
            bw.write(songFile.getAbsolutePath());
            bw.newLine();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

   
    private void loadSongsFromFile() {
        File file = new File(SONGS_FILE);
        if (!file.exists()) return;

        try (BufferedReader br = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = br.readLine()) != null) {
                File songFile = new File(line);
                if (songFile.exists()) {
                    String title = songFile.getName();
                    if (!songMap.containsKey(title)) {
                        songMap.put(title, songFile);
                        songListModel.addElement(title);
                    }
                }
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

   
    private void playSelectedSong() {
        String selectedTitle = songList.getSelectedValue();
        if (selectedTitle != null) {
            File selectedFile = songMap.get(selectedTitle);
            if (selectedFile != null) {
                currentSongTitle = selectedTitle;
                playerHandler.play(selectedFile);

            
                songList.setSelectedValue(selectedTitle, true);

                setTitle("Playing: " + selectedTitle);
                lblCurrentSong.setText("Now Playing: " + selectedTitle);

              
                loadAlbumArt(selectedFile);
            }
        } else {
            JOptionPane.showMessageDialog(this, "Please select a song to play");
        }
    }

 
    private void loadAlbumArt(File file) {
        try {
            AudioFile audioFile = AudioFileIO.read(file);
            Tag tag = audioFile.getTag();
            if (tag != null) {
                Artwork artwork = tag.getFirstArtwork();
                if (artwork != null) {
                    byte[] imageData = artwork.getBinaryData();
                    ImageIcon icon = new ImageIcon(ImageIO.read(new ByteArrayInputStream(imageData)));
                    Image img = icon.getImage().getScaledInstance(120, 120, Image.SCALE_SMOOTH);
                    albumArt.setIcon(new ImageIcon(img));
                    albumArt.setText("");
                } else {
                    albumArt.setIcon(null);
                    albumArt.setText("🎵"); 
                }
            }
        } catch (Exception ex) {
            albumArt.setIcon(null);
            albumArt.setText("🎵"); 
        }
    }

    
    private void stopSong() {
        playerHandler.stop();
        setTitle("Hindi Music Player");
        songList.clearSelection();
        progressBar.setValue(0);
        lblElapsed.setText("00:00");
        lblCurrentSong.setText("No song playing");
        currentSongTitle = null;
        albumArt.setIcon(null);
        albumArt.setText("🎵");
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new MusicPlayerGUI().setVisible(true));
    }

    @Override
    public int hashCode() {
        return Objects.hash(albumArt, btnAddSong, btnPause, btnPlay, btnResume, btnStop, currentSongTitle,
                lblCurrentSong, lblElapsed, lblTotal, playerHandler, progressBar, scrollPane, songList, songListModel,
                songMap);
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null) return false;
        if (getClass() != obj.getClass()) return false;
        MusicPlayerGUI other = (MusicPlayerGUI) obj;
        return Objects.equals(albumArt, other.albumArt) && Objects.equals(btnAddSong, other.btnAddSong)
                && Objects.equals(btnPause, other.btnPause) && Objects.equals(btnPlay, other.btnPlay)
                && Objects.equals(btnResume, other.btnResume) && Objects.equals(btnStop, other.btnStop)
                && Objects.equals(currentSongTitle, other.currentSongTitle)
                && Objects.equals(lblCurrentSong, other.lblCurrentSong) && Objects.equals(lblElapsed, other.lblElapsed)
                && Objects.equals(lblTotal, other.lblTotal) && Objects.equals(playerHandler, other.playerHandler)
                && Objects.equals(progressBar, other.progressBar) && Objects.equals(scrollPane, other.scrollPane)
                && Objects.equals(songList, other.songList) && Objects.equals(songListModel, other.songListModel)
                && Objects.equals(songMap, other.songMap);
    }
}
