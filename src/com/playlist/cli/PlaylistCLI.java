package com.playlist.cli;

import com.playlist.model.Playlist;
import com.playlist.model.Song;

import java.util.List;
import java.util.Scanner;

/**
 * PlaylistCLI — Antarmuka Command Line Interface untuk Playlist Music Manager.
 *
 * Menggunakan Scanner untuk input pengguna dan System.out untuk output.
 * Tampilan menggunakan ASCII art dan emoji untuk estetika.
 */
public class PlaylistCLI {

    private final Playlist playlist;
    private final Scanner scanner;

    // ── Warna ANSI untuk terminal yang mendukungnya ──────────────────────────
    private static final String RESET  = "\u001B[0m";
    private static final String BOLD   = "\u001B[1m";
    private static final String CYAN   = "\u001B[36m";
    private static final String GREEN  = "\u001B[32m";
    private static final String YELLOW = "\u001B[33m";
    private static final String RED    = "\u001B[31m";
    private static final String PURPLE = "\u001B[35m";
    private static final String DIM    = "\u001B[2m";

    public PlaylistCLI() {
        this.playlist = new Playlist();
        this.scanner  = new Scanner(System.in);
        loadSampleData();
    }

    // ── Sample Data ──────────────────────────────────────────────────────────
    private void loadSampleData() {
        // Lagu Indonesia
        playlist.addSong("Evaluasi",           "Hindia");
        playlist.addSong("Senja di Ambang Pilu","Danilla");
        playlist.addSong("To the Bone",         "Pamungkas");
        playlist.addSong("Ruang Sendiri",        "Tulus");
        playlist.addSong("Rehat",                "Kunto Aji");
        // Lagu Internasional
        playlist.addSong("Blinding Lights",      "The Weeknd");
        playlist.addSong("Levitating",           "Dua Lipa");
        playlist.addSong("Stay With Me",         "Sam Smith");
    }

    // ════════════════════════════════════════════════════════════════════════
    //  ENTRY POINT
    // ════════════════════════════════════════════════════════════════════════

    public void run() {
        boolean running = true;
        while (running) {
            clearScreen();
            printHeader();
            printNowPlaying();
            printPlaylist();
            printMenu();
            running = handleInput();
        }
        System.out.println(CYAN + "\n  Sampai jumpa! Selamat belajar Struktur Data! 👋" + RESET);
    }

    // ════════════════════════════════════════════════════════════════════════
    //  TAMPILAN
    // ════════════════════════════════════════════════════════════════════════

    private void clearScreen() {
        // Cetak banyak baris kosong untuk efek "clear screen"
        for (int i = 0; i < 50; i++) System.out.println();
    }

    private void printHeader() {
        System.out.println(CYAN + BOLD);
        System.out.println("  ╔══════════════════════════════════════════╗");
        System.out.println("  ║   🎵  UMM PLAYLIST MUSIC MANAGER  🎵    ║");
        System.out.println("  ║        Implementasi Doubly Linked List   ║");
        System.out.println("  ╚══════════════════════════════════════════╝" + RESET);
    }

    private void printNowPlaying() {
        System.out.println();
        Song current = playlist.getCurrentTrack();
        String loopBadge = playlist.isLooping() ? GREEN + " [LOOP: ON]" + RESET : DIM + " [LOOP: OFF]" + RESET;

        if (current == null) {
            System.out.println(DIM + "  ♪  Belum ada lagu yang diputar" + RESET);
        } else {
            String favBadge = current.isFavorite ? " ❤" : "";
            System.out.println(YELLOW + BOLD + "  ▶  Sedang Diputar : " + RESET
                    + BOLD + current.toDisplayString() + favBadge + RESET + loopBadge);
        }
        System.out.println();
    }

    private void printPlaylist() {
        List<Song> songs = playlist.getAllSongs();
        System.out.println(CYAN + "  ──────────── Daftar Playlist ─────────────" + RESET);

        if (songs.isEmpty()) {
            System.out.println(DIM + "  (Playlist kosong — tambahkan lagu baru!)" + RESET);
        } else {
            for (int i = 0; i < songs.size(); i++) {
                Song song = songs.get(i);
                boolean isPlaying = (song == playlist.getCurrentTrack());
                String prefix = isPlaying
                        ? GREEN + BOLD + "  ▶ " + (i + 1) + ". " + RESET + GREEN + BOLD
                        : "     " + (i + 1) + ". ";
                String favMark = song.isFavorite ? " ❤" : "";
                String suffix = isPlaying ? "  ← NOW PLAYING" + RESET : RESET;
                System.out.println(prefix + song.toDisplayString() + favMark + suffix);
            }
        }
        System.out.println(CYAN + "  ──────────────────────────────────────────" + RESET);
        System.out.println(DIM + "  Total: " + playlist.getSize() + " lagu" + RESET);
    }

    private void printMenu() {
        System.out.println();
        System.out.println(PURPLE + BOLD + "  Menu:" + RESET);
        System.out.println("  " + BOLD + "[1]" + RESET + " Tambah Lagu      "
                         + BOLD + "[5]" + RESET + " Hapus Lagu");
        System.out.println("  " + BOLD + "[2]" + RESET + " Next Track  ⏭    "
                         + BOLD + "[6]" + RESET + " Shuffle Playlist 🔀");
        System.out.println("  " + BOLD + "[3]" + RESET + " Prev Track  ⏮    "
                         + BOLD + "[7]" + RESET + " Toggle Loop 🔁");
        System.out.println("  " + BOLD + "[4]" + RESET + " Tandai Favorit ❤ "
                         + BOLD + "[0]" + RESET + " Keluar");
        System.out.println();
        System.out.print(YELLOW + "  Pilih aksi (0-7): " + RESET);
    }

    // ════════════════════════════════════════════════════════════════════════
    //  INPUT HANDLER
    // ════════════════════════════════════════════════════════════════════════

    private boolean handleInput() {
        String input = scanner.nextLine().trim();
        System.out.println();

        switch (input) {
            case "1" -> actionAddSong();
            case "2" -> actionNext();
            case "3" -> actionPrev();
            case "4" -> actionFavorite();
            case "5" -> actionDelete();
            case "6" -> actionShuffle();
            case "7" -> actionToggleLoop();
            case "0" -> { return false; }
            default  -> pauseAndShow("  ⚠  Pilihan tidak valid. Masukkan angka 0-7.");
        }
        return true;
    }

    // ── Aksi-aksi ────────────────────────────────────────────────────────────

    private void actionAddSong() {
        System.out.print(CYAN + "  Judul lagu  : " + RESET);
        String title = scanner.nextLine().trim();
        if (title.isEmpty()) {
            pauseAndShow("  ⚠  Judul tidak boleh kosong.");
            return;
        }
        System.out.print(CYAN + "  Nama artis  : " + RESET);
        String artist = scanner.nextLine().trim();
        if (artist.isEmpty()) {
            pauseAndShow("  ⚠  Nama artis tidak boleh kosong.");
            return;
        }
        playlist.addSong(title, artist);
        pauseAndShow(GREEN + "  ✓  Lagu \"" + title + "\" berhasil ditambahkan ke playlist!" + RESET);
    }

    private void actionNext() {
        Song next = playlist.nextTrack();
        if (next == null) {
            pauseAndShow("  ⚠  Playlist kosong atau tidak ada lagu berikutnya.");
        } else {
            pauseAndShow(GREEN + "  ⏭  Sekarang memutar: " + next.toDisplayString() + RESET);
        }
    }

    private void actionPrev() {
        Song prev = playlist.prevTrack();
        if (prev == null) {
            pauseAndShow("  ⚠  Playlist kosong atau tidak ada lagu sebelumnya.");
        } else {
            pauseAndShow(GREEN + "  ⏮  Kembali ke: " + prev.toDisplayString() + RESET);
        }
    }

    private void actionFavorite() {
        if (playlist.getCurrentTrack() == null) {
            pauseAndShow("  ⚠  Tidak ada lagu yang sedang diputar.");
            return;
        }
        playlist.toggleFavorite();
        Song ct = playlist.getCurrentTrack();
        String status = ct.isFavorite ? "ditambahkan ke favorit ❤" : "dihapus dari favorit";
        pauseAndShow(YELLOW + "  ⭐  \"" + ct.title + "\" " + status + RESET);
    }

    private void actionDelete() {
        if (playlist.isEmpty()) {
            pauseAndShow("  ⚠  Playlist sudah kosong.");
            return;
        }
        // Tampilkan daftar terlebih dahulu
        List<Song> songs = playlist.getAllSongs();
        System.out.println(CYAN + "  Pilih lagu yang akan dihapus:" + RESET);
        for (int i = 0; i < songs.size(); i++) {
            System.out.println("  [" + (i + 1) + "] " + songs.get(i).toDisplayString());
        }
        System.out.print(YELLOW + "\n  Masukkan judul lagu yang dihapus: " + RESET);
        String title = scanner.nextLine().trim();
        boolean deleted = playlist.deleteSong(title);
        if (deleted) {
            pauseAndShow(RED + "  🗑  Lagu \"" + title + "\" berhasil dihapus dari playlist." + RESET);
        } else {
            pauseAndShow("  ⚠  Lagu dengan judul \"" + title + "\" tidak ditemukan.");
        }
    }

    private void actionShuffle() {
        if (playlist.getSize() < 2) {
            pauseAndShow("  ⚠  Minimal 2 lagu untuk melakukan shuffle.");
            return;
        }
        playlist.shuffle();
        pauseAndShow(PURPLE + "  🔀  Playlist telah diacak!" + RESET);
    }

    private void actionToggleLoop() {
        playlist.toggleLoop();
        String status = playlist.isLooping()
                ? GREEN + "  🔁  Loop playlist AKTIF — lagu akan berulang otomatis." + RESET
                : "  🔁  Loop playlist NONAKTIF.";
        pauseAndShow(status);
    }

    // ── Utility ─────────────────────────────────────────────────────────────

    /** Tampilkan pesan dan tunggu Enter. */
    private void pauseAndShow(String message) {
        System.out.println(message);
        System.out.print(DIM + "\n  Tekan Enter untuk melanjutkan..." + RESET);
        scanner.nextLine();
    }
}
