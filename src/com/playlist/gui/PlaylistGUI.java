package com.playlist.gui;

import com.playlist.model.Playlist;
import com.playlist.model.Song;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.*;
import java.awt.geom.Path2D;
import java.awt.geom.RoundRectangle2D;
import java.util.List;

/**
 * PlaylistGUI — Antarmuka Graphical User Interface (Java Swing)
 * untuk Playlist Music Manager.
 *
 * Desain: Dark theme modern dengan aksen warna ungu/pink.
 * Komponen utama:
 *   - Header      : Judul aplikasi
 *   - Now Playing : JLabel besar untuk currentTrack
 *   - Playlist    : JList dengan custom renderer (highlight currentTrack)
 *   - Controls    : JPanel berisi tombol-tombol kontrol
 */
public class PlaylistGUI extends JFrame {

    // ── Palette Warna ────────────────────────────────────────────────────────
    private static final Color BG_DARK       = new Color(15, 15, 30);
    private static final Color BG_CARD       = new Color(25, 25, 50);
    private static final Color BG_ITEM       = new Color(30, 30, 60);
    private static final Color BG_ITEM_HOVER = new Color(40, 40, 80);
    private static final Color ACCENT_PURPLE = new Color(138, 43, 226);
    private static final Color ACCENT_PINK   = new Color(219, 39, 119);
    private static final Color ACCENT_CYAN   = new Color(0, 210, 211);
    private static final Color TEXT_PRIMARY  = new Color(240, 240, 255);
    private static final Color TEXT_SECONDARY= new Color(160, 160, 200);
    private static final Color TEXT_DIM      = new Color(100, 100, 140);
    private static final Color NOW_PLAYING_BG= new Color(60, 20, 90);
    private static final Color PLAYING_TEXT  = new Color(180, 130, 255);
    private static final Color FAV_COLOR     = new Color(255, 80, 130);
    private static final Color SUCCESS_COLOR = new Color(50, 205, 100);

    // ── Model ────────────────────────────────────────────────────────────────
    private final Playlist playlist;

    // ── Komponen UI ──────────────────────────────────────────────────────────
    private JLabel lblNowPlaying;
    private JLabel lblArtist;
    private JLabel lblLoopStatus;
    private JLabel lblFavStatus;
    private JLabel lblCount;
    private DefaultListModel<Song> listModel;
    private JList<Song> songList;
    private JButton btnPrev, btnPlay, btnNext, btnFav, btnLoop;
    private JLabel lblCurrentTime, lblTotalTime;
    private JProgressBar progressBar;
    private Timer playbackTimer;

    // ── State UI ─────────────────────────────────────────────────────────────
    private int hoveredButtonIndex = -1;

    // ════════════════════════════════════════════════════════════════════════
    //  CONSTRUCTOR
    // ════════════════════════════════════════════════════════════════════════

    public PlaylistGUI() {
        this.playlist = new Playlist();
        loadSampleData();
        initUI();
        initTimer();
        refreshUI();
    }

    private void initTimer() {
        playbackTimer = new Timer(1000, e -> {
            if (playlist.isPlaying() && playlist.getCurrentTrack() != null) {
                int t = playlist.getCurrentTime();
                int d = playlist.getCurrentTrack().duration;
                if (t < d) {
                    playlist.setCurrentTime(t + 1);
                    refreshTimeUI();
                } else {
                    playlist.nextTrack();
                    refreshUI();
                }
            }
        });
        playbackTimer.start();
    }

    private String formatTime(int seconds) {
        int m = seconds / 60;
        int s = seconds % 60;
        return String.format("%d:%02d", m, s);
    }

    private void loadSampleData() {
        // Campuran lagu Indonesia & Internasional
        playlist.addSong("Evaluasi",            "Hindia");
        playlist.addSong("Senja di Ambang Pilu", "Danilla");
        playlist.addSong("To the Bone",          "Pamungkas");
        playlist.addSong("Ruang Sendiri",         "Tulus");
        playlist.addSong("Rehat",                 "Kunto Aji");
        playlist.addSong("Blinding Lights",       "The Weeknd");
        playlist.addSong("Levitating",            "Dua Lipa");
        playlist.addSong("Stay With Me",          "Sam Smith");
    }

    // ════════════════════════════════════════════════════════════════════════
    //  UI INITIALIZATION
    // ════════════════════════════════════════════════════════════════════════

    private void initUI() {
        setTitle("🎵 Playlist Music Manager"); 
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(520, 720);
        setMinimumSize(new Dimension(460, 600));
        setLocationRelativeTo(null);
        setResizable(true);

        // ── Root Panel ──────────────────────────────────────────────────────
        JPanel root = new JPanel(new BorderLayout(0, 0));
        root.setBackground(BG_DARK);
        setContentPane(root);

        root.add(buildHeaderPanel(),   BorderLayout.NORTH);
        root.add(buildCenterPanel(),   BorderLayout.CENTER);
        root.add(buildControlPanel(),  BorderLayout.SOUTH);
    }

    // ── Header ───────────────────────────────────────────────────────────────
    private JPanel buildHeaderPanel() {
        JPanel header = new JPanel();
        header.setLayout(new BoxLayout(header, BoxLayout.Y_AXIS));
        header.setBackground(BG_DARK);
        header.setBorder(new EmptyBorder(24, 24, 12, 24));

        // App title
        JLabel title = new JLabel("PLAYLIST MUSIC MANAGER");
        title.setIcon(new VectorIcon(IconType.PLAY, 10, TEXT_DIM));
        title.setIconTextGap(8);
        title.setFont(loadFont(14f, Font.BOLD));
        title.setForeground(TEXT_DIM);
        title.setAlignmentX(Component.CENTER_ALIGNMENT);
        header.add(title);

        header.add(Box.createVerticalStrut(16));

        // Now Playing Card
        JPanel card = new JPanel();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBackground(BG_CARD);
        card.setBorder(new EmptyBorder(18, 20, 18, 20));

        JLabel nowLabel = new JLabel("NOW PLAYING");
        nowLabel.setIcon(new VectorIcon(IconType.PLAY, 10, ACCENT_CYAN));
        nowLabel.setIconTextGap(6);
        nowLabel.setFont(loadFont(10f, Font.BOLD));
        nowLabel.setForeground(ACCENT_CYAN);
        nowLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        card.add(nowLabel);

        card.add(Box.createVerticalStrut(8));

        lblNowPlaying = new JLabel("—");
        lblNowPlaying.setFont(loadFont(22f, Font.BOLD));
        lblNowPlaying.setForeground(TEXT_PRIMARY);
        lblNowPlaying.setAlignmentX(Component.LEFT_ALIGNMENT);
        card.add(lblNowPlaying);

        lblArtist = new JLabel("—");
        lblArtist.setFont(loadFont(13f, Font.PLAIN));
        lblArtist.setForeground(TEXT_SECONDARY);
        lblArtist.setAlignmentX(Component.LEFT_ALIGNMENT);
        card.add(lblArtist);

        card.add(Box.createVerticalStrut(12));

        // Badge row
        JPanel badgeRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        badgeRow.setBackground(BG_CARD);
        badgeRow.setAlignmentX(Component.LEFT_ALIGNMENT);

        lblLoopStatus = makeBadge("LOOP: OFF", TEXT_DIM, BG_ITEM);
        lblLoopStatus.setIcon(new VectorIcon(IconType.LOOP, 10, TEXT_DIM));
        lblLoopStatus.setIconTextGap(6);

        lblFavStatus  = makeBadge("FAVORIT", TEXT_DIM, BG_ITEM);
        lblFavStatus.setIcon(new VectorIcon(IconType.FAV_OFF, 10, TEXT_DIM));
        lblFavStatus.setIconTextGap(6);

        badgeRow.add(lblLoopStatus);
        badgeRow.add(lblFavStatus);
        card.add(badgeRow);

        header.add(card);
        return header;
    }

    private JLabel makeBadge(String text, Color fg, Color bg) {
        JLabel badge = new JLabel(text) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(getBackground());
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 12, 12);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        badge.setBackground(bg);
        badge.setFont(loadFont(10f, Font.BOLD));
        badge.setForeground(fg);
        badge.setOpaque(false);
        badge.setBorder(new EmptyBorder(3, 9, 3, 9));
        return badge;
    }

    // ── Center (Playlist List) ────────────────────────────────────────────────
    private JPanel buildCenterPanel() {
        JPanel center = new JPanel(new BorderLayout());
        center.setBackground(BG_DARK);
        center.setBorder(new EmptyBorder(12, 24, 8, 24));

        // Section header
        JPanel sectionHeader = new JPanel(new BorderLayout());
        sectionHeader.setBackground(BG_DARK);
        JLabel sectionTitle = new JLabel("PLAYLIST");
        sectionTitle.setFont(loadFont(10f, Font.BOLD));
        sectionTitle.setForeground(TEXT_DIM);
        lblCount = new JLabel("0 lagu");
        lblCount.setFont(loadFont(10f, Font.PLAIN));
        lblCount.setForeground(TEXT_DIM);
        sectionHeader.add(sectionTitle, BorderLayout.WEST);
        sectionHeader.add(lblCount,     BorderLayout.EAST);

        center.add(sectionHeader, BorderLayout.NORTH);
        center.add(Box.createVerticalStrut(8));

        // JList setup
        listModel = new DefaultListModel<>();
        songList  = new JList<>(listModel);
        songList.setBackground(BG_DARK);
        songList.setSelectionBackground(ACCENT_PURPLE.darker());
        songList.setSelectionForeground(TEXT_PRIMARY);
        songList.setFixedCellHeight(56);
        songList.setCellRenderer(new SongCellRenderer());
        songList.setBorder(null);

        // Klik item → set sebagai currentTrack
        songList.addMouseListener(new MouseAdapter() {
            @Override public void mouseClicked(MouseEvent e) {
                int idx = songList.locationToIndex(e.getPoint());
                if (idx >= 0) {
                    playlist.setCurrentTrack(listModel.getElementAt(idx));
                    refreshUI();
                }
            }
        });

        JScrollPane scroll = new JScrollPane(songList);
        scroll.setBorder(null);
        scroll.setBackground(BG_DARK);
        scroll.getViewport().setBackground(BG_DARK);
        scroll.setVerticalScrollBarPolicy(ScrollPaneConstants.VERTICAL_SCROLLBAR_AS_NEEDED);
        styleScrollBar(scroll);

        center.add(scroll, BorderLayout.CENTER);
        return center;
    }

    private void styleScrollBar(JScrollPane scroll) {
        JScrollBar bar = scroll.getVerticalScrollBar();
        bar.setUI(new javax.swing.plaf.basic.BasicScrollBarUI() {
            @Override protected void configureScrollBarColors() {
                thumbColor = ACCENT_PURPLE.darker();
                trackColor = BG_DARK;
            }
            @Override protected JButton createDecreaseButton(int o) { return invisibleButton(); }
            @Override protected JButton createIncreaseButton(int o) { return invisibleButton(); }
            private JButton invisibleButton() {
                JButton b = new JButton(); b.setPreferredSize(new Dimension(0, 0));
                b.setMinimumSize(new Dimension(0, 0)); b.setMaximumSize(new Dimension(0, 0));
                return b;
            }
        });
        bar.setPreferredSize(new Dimension(6, 0));
    }

    // ── Control Panel ─────────────────────────────────────────────────────────
    private JPanel buildControlPanel() {
        JPanel wrapper = new JPanel(new BorderLayout());
        wrapper.setBackground(BG_DARK);
        wrapper.setBorder(new EmptyBorder(8, 20, 24, 20));

        JPanel northWrapper = new JPanel(new BorderLayout());
        northWrapper.setBackground(BG_DARK);

        // Divider
        JSeparator sep = new JSeparator();
        sep.setForeground(BG_ITEM);
        northWrapper.add(sep, BorderLayout.NORTH);

        // Progress area
        JPanel progressPanel = new JPanel(new BorderLayout(8, 0));
        progressPanel.setBackground(BG_DARK);
        progressPanel.setBorder(new EmptyBorder(12, 0, 4, 0));

        lblCurrentTime = new JLabel("0:00");
        lblCurrentTime.setForeground(TEXT_DIM);
        lblCurrentTime.setFont(loadFont(10f, Font.PLAIN));

        lblTotalTime = new JLabel("0:00");
        lblTotalTime.setForeground(TEXT_DIM);
        lblTotalTime.setFont(loadFont(10f, Font.PLAIN));

        progressBar = new JProgressBar(0, 100);
        progressBar.setValue(0);
        progressBar.setBackground(BG_ITEM);
        progressBar.setForeground(ACCENT_PURPLE);
        progressBar.setBorderPainted(false);
        progressBar.setPreferredSize(new Dimension(100, 4));

        progressPanel.add(lblCurrentTime, BorderLayout.WEST);
        progressPanel.add(progressBar, BorderLayout.CENTER);
        progressPanel.add(lblTotalTime, BorderLayout.EAST);

        northWrapper.add(progressPanel, BorderLayout.SOUTH);
        wrapper.add(northWrapper, BorderLayout.NORTH);

        // Main controls row
        JPanel controls = new JPanel(new GridBagLayout());
        controls.setBackground(BG_DARK);
        controls.setBorder(new EmptyBorder(12, 0, 12, 0));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(0, 6, 0, 6);

        btnPrev = makeIconButton(IconType.PREV, "Prev",  new Color(80, 80, 130));
        btnPlay = makeIconButton(IconType.PLAY, "Play/Pause",  ACCENT_PURPLE);
        btnPlay.setPreferredSize(new Dimension(68, 68));
        btnNext = makeIconButton(IconType.NEXT, "Next",  new Color(80, 80, 130));
        btnFav  = makeIconButton(IconType.FAV_OFF, "Fav",   new Color(100, 30, 60));
        btnLoop = makeIconButton(IconType.LOOP, "Loop",  new Color(30, 80, 80));

        gbc.gridx = 0; controls.add(btnPrev, gbc);
        gbc.gridx = 1; controls.add(btnPlay, gbc);
        gbc.gridx = 2; controls.add(btnNext, gbc);
        gbc.gridx = 3; controls.add(btnFav,  gbc);
        gbc.gridx = 4; controls.add(btnLoop, gbc);

        wrapper.add(controls, BorderLayout.CENTER);

        // Secondary buttons row
        JPanel secondary = new JPanel(new GridLayout(1, 3, 10, 0));
        secondary.setBackground(BG_DARK);

        JButton btnAdd    = makeTextButton("Tambah",  IconType.PLUS, ACCENT_PURPLE);
        JButton btnDelete = makeTextButton("Hapus",   IconType.TRASH, new Color(150, 30, 50));
        JButton btnShuf   = makeTextButton("Shuffle", IconType.SHUFFLE, new Color(50, 120, 50));

        secondary.add(btnAdd);
        secondary.add(btnDelete);
        secondary.add(btnShuf);

        wrapper.add(secondary, BorderLayout.SOUTH);

        // ── Action Listeners ─────────────────────────────────────────────────
        btnPrev.addActionListener(e -> { playlist.prevTrack(); refreshUI(); });
        btnPlay.addActionListener(e -> { playlist.togglePlay(); refreshUI(); });
        btnNext.addActionListener(e -> { playlist.nextTrack(); refreshUI(); });
        btnFav.addActionListener(e  -> { playlist.toggleFavorite(); refreshUI(); });
        btnLoop.addActionListener(e -> { playlist.toggleLoop(); refreshUI(); });

        btnAdd.addActionListener(e    -> actionAddSong());
        btnDelete.addActionListener(e -> actionDeleteSong());
        btnShuf.addActionListener(e   -> { playlist.shuffle(); refreshUI(); });

        return wrapper;
    }

    // ── Button Factories ─────────────────────────────────────────────────────

    private JButton makeIconButton(IconType iconType, String tooltip, Color bg) {
        JButton btn = new JButton() {
            private boolean hovered = false;
            { addMouseListener(new MouseAdapter() {
                @Override public void mouseEntered(MouseEvent e) { hovered = true; repaint(); }
                @Override public void mouseExited(MouseEvent e)  { hovered = false; repaint(); }
            }); }
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                Color currentBg = getBackground();
                Color c = hovered ? currentBg.brighter() : currentBg;
                g2.setColor(c);
                g2.fill(new RoundRectangle2D.Float(0, 0, getWidth(), getHeight(), 50, 50));
                
                int iconSize = 20;
                int ix = (getWidth() - iconSize) / 2;
                int iy = (getHeight() - iconSize) / 2;
                
                IconType currentType = iconType;
                Color iconColor = TEXT_PRIMARY;
                
                if (iconType == IconType.FAV_OFF) {
                    Song ct = playlist.getCurrentTrack();
                    if (ct != null && ct.isFavorite) {
                        currentType = IconType.FAV_ON;
                        iconColor = FAV_COLOR;
                    }
                } else if (iconType == IconType.LOOP) {
                    if (playlist.isLooping()) {
                        iconColor = ACCENT_CYAN;
                    }
                } else if (iconType == IconType.PLAY) {
                    if (playlist.isPlaying()) {
                        currentType = IconType.PAUSE;
                    }
                }
                
                drawVectorIcon(g2, currentType, ix, iy, iconSize, iconColor);
                g2.dispose();
            }
        };
        btn.setBackground(bg);
        btn.setPreferredSize(new Dimension(62, 62));
        btn.setContentAreaFilled(false);
        btn.setBorderPainted(false);
        btn.setFocusPainted(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setToolTipText(tooltip);
        return btn;
    }

    private JButton makeTextButton(String text, IconType iconType, Color bg) {
        JButton btn = new JButton(text) {
            private boolean hovered = false;
            { addMouseListener(new MouseAdapter() {
                @Override public void mouseEntered(MouseEvent e) { hovered = true; repaint(); }
                @Override public void mouseExited(MouseEvent e)  { hovered = false; repaint(); }
            }); }
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                Color currentBg = getBackground();
                g2.setColor(hovered ? currentBg.brighter() : currentBg);
                g2.fill(new RoundRectangle2D.Float(0, 0, getWidth(), getHeight(), 14, 14));
                g2.dispose();
                super.paintComponent(g);
            }
        };
        btn.setBackground(bg);
        btn.setIcon(new VectorIcon(iconType, 14, TEXT_PRIMARY));
        btn.setIconTextGap(8);
        btn.setFont(loadFont(12f, Font.BOLD));
        btn.setForeground(TEXT_PRIMARY);
        btn.setPreferredSize(new Dimension(130, 40));
        btn.setContentAreaFilled(false);
        btn.setBorderPainted(false);
        btn.setFocusPainted(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return btn;
    }

    // ════════════════════════════════════════════════════════════════════════
    //  AKSI (Action Handlers)
    // ════════════════════════════════════════════════════════════════════════

    private void actionAddSong() {
        // Panel input kustom
        JPanel panel = new JPanel(new GridLayout(2, 2, 8, 8));
        panel.setBackground(BG_CARD);
        JLabel lTitle  = styledLabel("Judul Lagu:");
        JLabel lArtist = styledLabel("Nama Artis:");
        JTextField fTitle  = styledField();
        JTextField fArtist = styledField();
        panel.add(lTitle); panel.add(fTitle);
        panel.add(lArtist); panel.add(fArtist);

        UIManager.put("OptionPane.background", BG_CARD);
        UIManager.put("Panel.background",      BG_CARD);
        int result = JOptionPane.showConfirmDialog(
                this, panel, "➕  Tambah Lagu Baru",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);

        if (result == JOptionPane.OK_OPTION) {
            String title  = fTitle.getText().trim();
            String artist = fArtist.getText().trim();
            if (title.isEmpty() || artist.isEmpty()) {
                showError("Judul dan artis tidak boleh kosong!");
            } else {
                playlist.addSong(title, artist);
                refreshUI();
            }
        }
    }

    private void actionDeleteSong() {
        if (playlist.isEmpty()) {
            showError("Playlist sudah kosong!");
            return;
        }
        List<Song> songs = playlist.getAllSongs();
        String[] options = songs.stream()
                .map(s -> s.artist + " - " + s.title)
                .toArray(String[]::new);

        String chosen = (String) JOptionPane.showInputDialog(
                this,
                "Pilih lagu yang akan dihapus:",
                "🗑  Hapus Lagu",
                JOptionPane.PLAIN_MESSAGE,
                null, options, options[0]);

        if (chosen != null) {
            // Ekstrak judul (format: "Artist - Title")
            String title = chosen.substring(chosen.indexOf(" - ") + 3);
            boolean deleted = playlist.deleteSong(title);
            if (deleted) refreshUI();
            else showError("Gagal menghapus lagu.");
        }
    }

    private void showError(String msg) {
        JOptionPane.showMessageDialog(this, msg, "⚠  Perhatian",
                JOptionPane.WARNING_MESSAGE);
    }

    // ════════════════════════════════════════════════════════════════════════
    //  UI REFRESH
    // ════════════════════════════════════════════════════════════════════════

    /** Perbarui seluruh tampilan berdasarkan state playlist terkini. */
    private void refreshUI() {
        Song ct = playlist.getCurrentTrack();

        // Now Playing
        if (ct == null) {
            lblNowPlaying.setText("—");
            lblArtist.setText("—");
        } else {
            lblNowPlaying.setText(ct.title);
            lblArtist.setText(ct.artist);
        }

        // Badges
        if (playlist.isLooping()) {
            lblLoopStatus.setText("LOOP: ON");
            lblLoopStatus.setForeground(ACCENT_CYAN);
            lblLoopStatus.setIcon(new VectorIcon(IconType.LOOP, 10, ACCENT_CYAN));
            lblLoopStatus.setBackground(new Color(0, 60, 70));
        } else {
            lblLoopStatus.setText("LOOP: OFF");
            lblLoopStatus.setForeground(TEXT_DIM);
            lblLoopStatus.setIcon(new VectorIcon(IconType.LOOP, 10, TEXT_DIM));
            lblLoopStatus.setBackground(BG_ITEM);
        }

        if (ct != null && ct.isFavorite) {
            lblFavStatus.setText("FAVORIT");
            lblFavStatus.setForeground(FAV_COLOR);
            lblFavStatus.setIcon(new VectorIcon(IconType.FAV_ON, 10, FAV_COLOR));
            lblFavStatus.setBackground(new Color(70, 20, 40));
        } else {
            lblFavStatus.setText("FAVORIT");
            lblFavStatus.setForeground(TEXT_DIM);
            lblFavStatus.setIcon(new VectorIcon(IconType.FAV_OFF, 10, TEXT_DIM));
            lblFavStatus.setBackground(BG_ITEM);
        }

        // Playlist list
        listModel.clear();
        List<Song> songs = playlist.getAllSongs();
        for (Song s : songs) listModel.addElement(s);
        lblCount.setText(songs.size() + " lagu");

        // Highlight current track
        if (ct != null) {
            int idx = songs.indexOf(ct);
            if (idx >= 0) {
                songList.setSelectedIndex(idx);
                songList.ensureIndexIsVisible(idx);
            }
        }

        // Loop button tint
        btnLoop.setBackground(playlist.isLooping()
                ? new Color(0, 100, 100)
                : new Color(30, 80, 80));

        refreshTimeUI();
        repaint();
    }

    private void refreshTimeUI() {
        Song ct = playlist.getCurrentTrack();
        if (ct != null) {
            lblCurrentTime.setText(formatTime(playlist.getCurrentTime()));
            lblTotalTime.setText(formatTime(ct.duration));
            progressBar.setMaximum(ct.duration);
            progressBar.setValue(playlist.getCurrentTime());
        } else {
            lblCurrentTime.setText("0:00");
            lblTotalTime.setText("0:00");
            progressBar.setValue(0);
        }
    }

    // ════════════════════════════════════════════════════════════════════════
    //  CUSTOM CELL RENDERER
    // ════════════════════════════════════════════════════════════════════════

    private class SongCellRenderer extends JPanel implements ListCellRenderer<Song> {

        private final JLabel lblIndex    = new JLabel();
        private final JLabel lblTitle    = new JLabel();
        private final JLabel lblArtistR  = new JLabel();
        private final JLabel lblBadge    = new JLabel();
        private boolean isCurrentTrack  = false;
        private boolean isSelected      = false;

        SongCellRenderer() {
            setLayout(new BorderLayout(12, 0));
            setBorder(new EmptyBorder(8, 12, 8, 12));

            lblIndex.setPreferredSize(new Dimension(28, 28));
            lblIndex.setHorizontalAlignment(SwingConstants.CENTER);
            lblIndex.setFont(loadFont(11f, Font.PLAIN));

            JPanel textPanel = new JPanel();
            textPanel.setLayout(new BoxLayout(textPanel, BoxLayout.Y_AXIS));
            textPanel.setOpaque(false);

            lblTitle.setFont(loadFont(13f, Font.BOLD));
            lblArtistR.setFont(loadFont(11f, Font.PLAIN));
            lblBadge.setFont(loadFont(9f, Font.BOLD));

            textPanel.add(lblTitle);
            textPanel.add(Box.createVerticalStrut(2));
            textPanel.add(lblArtistR);

            add(lblIndex,   BorderLayout.WEST);
            add(textPanel,  BorderLayout.CENTER);
            add(lblBadge,   BorderLayout.EAST);
        }

        @Override
        public Component getListCellRendererComponent(
                JList<? extends Song> list, Song song, int index,
                boolean isSelected, boolean cellHasFocus) {

            this.isCurrentTrack = (song == playlist.getCurrentTrack());
            this.isSelected     = isSelected;

            // Index badge
            if (isCurrentTrack) {
                lblIndex.setIcon(new VectorIcon(IconType.PLAY, 10, ACCENT_CYAN));
                lblIndex.setText("");
            } else {
                lblIndex.setIcon(null);
                lblIndex.setText(String.valueOf(index + 1));
                lblIndex.setForeground(TEXT_DIM);
            }

            // Title & Artist
            if (isCurrentTrack) {
                lblTitle.setForeground(TEXT_PRIMARY);
                lblArtistR.setForeground(PLAYING_TEXT);
            } else {
                lblTitle.setForeground(TEXT_SECONDARY);
                lblArtistR.setForeground(TEXT_DIM);
            }
            lblTitle.setText(song.title);
            lblArtistR.setText(song.artist);

            // Favorite badge
            if (song.isFavorite) {
                lblBadge.setIcon(new VectorIcon(IconType.FAV_ON, 11, FAV_COLOR));
            } else {
                lblBadge.setIcon(null);
            }

            setOpaque(false);
            return this;
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            Color bg;
            if (isCurrentTrack) {
                bg = NOW_PLAYING_BG;
            } else if (isSelected) {
                bg = BG_ITEM_HOVER;
            } else {
                bg = BG_DARK;
            }

            g2.setColor(bg);
            g2.fillRoundRect(2, 2, getWidth() - 4, getHeight() - 4, 10, 10);

            if (isCurrentTrack) {
                // Left accent bar
                g2.setColor(ACCENT_PURPLE);
                g2.fillRoundRect(2, 6, 4, getHeight() - 12, 4, 4);
            }

            g2.dispose();
        }
    }

    // ── Vector Icons ──────────────────────────────────────────────────────────
    private enum IconType {
        PREV, NEXT, PLAY, PAUSE, FAV_ON, FAV_OFF, LOOP, PLUS, TRASH, SHUFFLE
    }

    private static void drawVectorIcon(Graphics2D g2, IconType type, int x, int y, int size, Color color) {
        Graphics2D g = (Graphics2D) g2.create();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setColor(color);
        
        switch (type) {
            case PREV: {
                int margin = size / 6;
                int innerH = size - 2 * margin;
                int innerW = size - 2 * margin;
                int barW = innerW / 5;
                if (barW < 2) barW = 2;
                g.fillRect(x + margin, y + margin, barW, innerH);
                int triL = x + margin + barW + (innerW / 6);
                int triR = x + margin + innerW;
                int[] xPoints = { triR, triL, triR };
                int[] yPoints = { y + margin, y + size / 2, y + size - margin };
                g.fillPolygon(xPoints, yPoints, 3);
                break;
            }
            case NEXT: {
                int margin = size / 6;
                int innerH = size - 2 * margin;
                int innerW = size - 2 * margin;
                int barW = innerW / 5;
                if (barW < 2) barW = 2;
                int barL = x + margin + innerW - barW;
                g.fillRect(barL, y + margin, barW, innerH);
                int triL = x + margin;
                int triR = barL - (innerW / 6);
                int[] xPoints = { triL, triR, triL };
                int[] yPoints = { y + margin, y + size / 2, y + size - margin };
                g.fillPolygon(xPoints, yPoints, 3);
                break;
            }
            case PLAY: {
                int margin = size / 5;
                int[] xPoints = { x + margin, x + size - margin, x + margin };
                int[] yPoints = { y + margin, y + size / 2, y + size - margin };
                g.fillPolygon(xPoints, yPoints, 3);
                break;
            }
            case PAUSE: {
                int margin = size / 4;
                int barWidth = size / 6;
                g.fillRect(x + margin, y + margin, barWidth, size - 2 * margin);
                g.fillRect(x + size - margin - barWidth, y + margin, barWidth, size - 2 * margin);
                break;
            }
            case FAV_ON: {
                g.translate(x, y);
                Path2D.Float path = new Path2D.Float();
                float w = size;
                float h = size;
                path.moveTo(w / 2f, h / 5f);
                path.curveTo(w / 5f, -h / 10f, -w / 10f, h / 3f, w / 2f, h * 0.9f);
                path.curveTo(w * 1.1f, h / 3f, w * 0.8f, -h / 10f, w / 2f, h / 5f);
                path.closePath();
                g.fill(path);
                break;
            }
            case FAV_OFF: {
                g.translate(x, y);
                Path2D.Float path = new Path2D.Float();
                float w = size;
                float h = size;
                path.moveTo(w / 2f, h / 5f);
                path.curveTo(w / 5f, -h / 10f, -w / 10f, h / 3f, w / 2f, h * 0.9f);
                path.curveTo(w * 1.1f, h / 3f, w * 0.8f, -h / 10f, w / 2f, h / 5f);
                path.closePath();
                g.setStroke(new BasicStroke(1.8f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                g.draw(path);
                break;
            }
            case LOOP: {
                int m = size / 5;
                g.translate(x, y);
                g.setStroke(new BasicStroke(1.8f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                g.drawRoundRect(m, m + 2, size - 2 * m, size - 2 * m - 4, 4, 4);
                
                int ax1 = size - m;
                int ay1 = m + 2;
                g.fillPolygon(new int[]{ax1 - 4, ax1 + 2, ax1 - 4}, new int[]{ay1 - 3, ay1, ay1 + 3}, 3);
                
                int ax2 = m;
                int ay2 = size - m - 2;
                g.fillPolygon(new int[]{ax2 + 4, ax2 - 2, ax2 + 4}, new int[]{ay2 - 3, ay2, ay2 + 3}, 3);
                break;
            }
            case PLUS: {
                int margin = size / 4;
                g.setStroke(new BasicStroke(2.0f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                g.drawLine(x + size / 2, y + margin, x + size / 2, y + size - margin);
                g.drawLine(x + margin, y + size / 2, x + size - margin, y + size / 2);
                break;
            }
            case TRASH: {
                int margin = size / 5;
                g.translate(x, y);
                g.setStroke(new BasicStroke(1.8f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                g.drawLine(margin, margin + 2, size - margin, margin + 2);
                g.drawRect(size / 2 - 2, margin - 1, 4, 3);
                g.drawRect(margin + 2, margin + 2, size - 2 * margin - 4, size - 2 * margin);
                g.drawLine(size / 2, margin + 5, size / 2, size - margin - 2);
                g.drawLine(size / 2 - 3, margin + 5, size / 2 - 3, size - margin - 2);
                g.drawLine(size / 2 + 3, margin + 5, size / 2 + 3, size - margin - 2);
                break;
            }
            case SHUFFLE: {
                int m = size / 5;
                g.translate(x, y);
                g.setStroke(new BasicStroke(1.8f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                
                Path2D.Float p1 = new Path2D.Float();
                p1.moveTo(m, m);
                p1.lineTo(m + 3, m);
                p1.lineTo(size - m - 3, size - m);
                p1.lineTo(size - m, size - m);
                g.draw(p1);
                
                Path2D.Float p2 = new Path2D.Float();
                p2.moveTo(m, size - m);
                p2.lineTo(m + 3, size - m);
                p2.lineTo(size - m - 3, m);
                p2.lineTo(size - m, m);
                g.draw(p2);
                
                int trX = size - m;
                int trY = m;
                g.fillPolygon(new int[]{trX - 4, trX, trX - 4}, new int[]{trY - 3, trY, trY + 3}, 3);
                
                int brX = size - m;
                int brY = size - m;
                g.fillPolygon(new int[]{brX - 4, brX, brX - 4}, new int[]{brY - 3, brY, brY + 3}, 3);
                break;
            }
        }
        g.dispose();
    }

    private static class VectorIcon implements Icon {
        private final IconType type;
        private final int size;
        private final Color color;

        public VectorIcon(IconType type, int size, Color color) {
            this.type = type;
            this.size = size;
            this.color = color;
        }

        @Override
        public void paintIcon(Component c, Graphics g, int x, int y) {
            drawVectorIcon((Graphics2D) g, type, x, y, size, color);
        }

        @Override
        public int getIconWidth() {
            return size;
        }

        @Override
        public int getIconHeight() {
            return size;
        }
    }

    // ════════════════════════════════════════════════════════════════════════
    //  UTILITY HELPERS
    // ════════════════════════════════════════════════════════════════════════

    private Font loadFont(float size, int style) {
        try {
            Font base = Font.createFont(Font.TRUETYPE_FONT,
                    getClass().getResourceAsStream("/fonts/Inter-Regular.ttf"));
            return base.deriveFont(style, size);
        } catch (Exception e) {
            return new Font("Segoe UI", style, (int) size);
        }
    }

    private JLabel styledLabel(String text) {
        JLabel l = new JLabel(text);
        l.setForeground(TEXT_SECONDARY);
        l.setFont(new Font("Segoe UI", Font.BOLD, 12));
        return l;
    }

    private JTextField styledField() {
        JTextField f = new JTextField(16);
        f.setBackground(BG_ITEM);
        f.setForeground(TEXT_PRIMARY);
        f.setCaretColor(TEXT_PRIMARY);
        f.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        f.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(ACCENT_PURPLE.darker(), 1),
                new EmptyBorder(4, 8, 4, 8)
        ));
        return f;
    }

    // ════════════════════════════════════════════════════════════════════════
    //  MAIN (untuk testing GUI langsung)
    // ════════════════════════════════════════════════════════════════════════

    public static void launch() {
        try {
            UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName());
        } catch (Exception ignored) {}

        SwingUtilities.invokeLater(() -> {
            PlaylistGUI gui = new PlaylistGUI();
            gui.setVisible(true);
        });
    }
}
