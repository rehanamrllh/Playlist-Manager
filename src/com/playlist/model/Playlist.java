package com.playlist.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Kelas Playlist adalah implementasi Doubly Linked List (DLL).
 *
 * Struktur:
 *   head ← [Song1] ⇄ [Song2] ⇄ ... ⇄ [SongN] → tail
 *
 * Operasi utama:
 *   - addSong      : Insert at tail  (O(1) dengan pointer tail)
 *   - deleteSong   : Search + unlink  (O(n))
 *   - nextTrack    : currentTrack = currentTrack.next
 *   - prevTrack    : currentTrack = currentTrack.prev
 *   - shuffle      : collect → shuffle → rebuild DLL
 *   - getAllSongs   : traversal head → tail
 */
public class Playlist {

    // ── State DLL ────────────────────────────────────────────────────────────
    private Song head;         // Node pertama
    private Song tail;         // Node terakhir
    private Song currentTrack; // Track yang sedang aktif/diputar
    private boolean isLooping; // Status loop playlist
    private int size;          // Ukuran playlist
    private boolean isPlaying; // Status main/jeda
    private int currentTime;   // Waktu berjalan (dalam detik)

    // ── Constructor ─────────────────────────────────────────────────────────
    public Playlist() {
        this.head = null;
        this.tail = null;
        this.currentTrack = null;
        this.isLooping = false;
        this.size = 0;
        this.isPlaying = false;
        this.currentTime = 0;
    }

    // ════════════════════════════════════════════════════════════════════════
    //  OPERASI UTAMA DLL
    // ════════════════════════════════════════════════════════════════════════

    /**
     * Tambah lagu baru ke akhir playlist (Insert at Tail).
     *
     * Kasus 1 — Playlist kosong   : head = tail = newSong
     * Kasus 2 — Sudah ada elemen  : tail.next = newSong, newSong.prev = tail, tail = newSong
     */
    public void addSong(String title, String artist) {
        int duration = 120 + (int)(Math.random() * 180); // Durasi acak 120-300 detik
        addSong(title, artist, duration);
    }

    public void addSong(String title, String artist, int duration) {
        Song newSong = new Song(title, artist, duration);

        if (isEmpty()) {
            // Playlist kosong: node pertama sekaligus jadi head & tail
            head = newSong;
            tail = newSong;
            currentTrack = newSong; // Auto-play lagu pertama
            currentTime = 0;
            isPlaying = true;
        } else {
            // Sambungkan ke ujung ekor
            tail.next = newSong;      // tail lama → node baru
            newSong.prev = tail;      // node baru ← tail lama
            tail = newSong;           // Geser pointer tail
        }
        size++;
    }

    /**
     * Hapus lagu berdasarkan judul (case-insensitive).
     *
     * Kasus 1 — Node kepala (head)   : head = head.next, head.prev = null
     * Kasus 2 — Node ekor (tail)     : tail = tail.prev, tail.next = null
     * Kasus 3 — Node tengah          : prev.next = next, next.prev = prev
     *
     * @return true jika berhasil dihapus, false jika lagu tidak ditemukan
     */
    public boolean deleteSong(String title) {
        Song target = findSong(title);
        if (target == null) return false;

        // Jika lagu yang dihapus adalah currentTrack, pindahkan dulu
        if (target == currentTrack) {
            if (target.next != null) {
                currentTrack = target.next;
            } else if (target.prev != null) {
                currentTrack = target.prev;
            } else {
                currentTrack = null; // Playlist jadi kosong
            }
        }

        Song prevNode = target.prev;
        Song nextNode = target.next;

        if (prevNode != null) {
            prevNode.next = nextNode; // Potong link kanan
        } else {
            head = nextNode;          // Node yang dihapus adalah head baru
        }

        if (nextNode != null) {
            nextNode.prev = prevNode; // Potong link kiri
        } else {
            tail = prevNode;          // Node yang dihapus adalah tail lama
        }

        // Bersihkan pointer node yang dihapus (good practice / GC)
        target.next = null;
        target.prev = null;

        size--;
        return true;
    }

    /**
     * Pindah ke lagu berikutnya.
     * Jika sudah di akhir dan loop aktif → kembali ke head.
     */
    public Song nextTrack() {
        if (currentTrack == null) return null;

        if (currentTrack.next != null) {
            currentTrack = currentTrack.next;
        } else if (isLooping) {
            currentTrack = head; // Loop: kembali ke awal
        } else {
            isPlaying = false;
        }
        currentTime = 0;
        return currentTrack;
    }

    /**
     * Pindah ke lagu sebelumnya.
     * Jika sudah di awal dan loop aktif → loncat ke tail.
     */
    public Song prevTrack() {
        if (currentTrack == null) return null;

        if (currentTrack.prev != null) {
            currentTrack = currentTrack.prev;
        } else if (isLooping) {
            currentTrack = tail; // Loop: loncat ke akhir
        }
        currentTime = 0;
        return currentTrack;
    }

    /**
     * Toggle isFavorite pada currentTrack.
     */
    public void toggleFavorite() {
        if (currentTrack != null) {
            currentTrack.isFavorite = !currentTrack.isFavorite;
        }
    }

    /**
     * Toggle status looping playlist.
     */
    public void toggleLoop() {
        isLooping = !isLooping;
    }

    /**
     * Acak urutan lagu dalam playlist.
     *
     * Algoritma:
     *   1. Kumpulkan semua node ke ArrayList
     *   2. Acak dengan Collections.shuffle()
     *   3. Rebuild rantai DLL dari awal
     *   4. Set currentTrack ke elemen pertama setelah shuffle
     */
    public void shuffle() {
        if (size <= 1) return;

        // 1. Kumpulkan semua Song ke list sementara
        List<Song> songList = new ArrayList<>();
        Song current = head;
        while (current != null) {
            songList.add(current);
            current = current.next;
        }

        // 2. Acak
        Collections.shuffle(songList);

        // 3. Rebuild DLL dari urutan baru
        head = null;
        tail = null;
        for (Song song : songList) {
            song.next = null;
            song.prev = null;
            if (head == null) {
                head = song;
                tail = song;
            } else {
                tail.next = song;
                song.prev = tail;
                tail = song;
            }
        }

        // 4. Set currentTrack ke head baru
        currentTrack = head;
    }

    /**
     * Traversal dari head ke tail, kembalikan list semua lagu.
     */
    public List<Song> getAllSongs() {
        List<Song> result = new ArrayList<>();
        Song current = head;
        while (current != null) {
            result.add(current);
            current = current.next;
        }
        return result;
    }

    // ════════════════════════════════════════════════════════════════════════
    //  HELPER PRIVATE
    // ════════════════════════════════════════════════════════════════════════

    /** Cari node berdasarkan judul (case-insensitive). */
    private Song findSong(String title) {
        Song current = head;
        while (current != null) {
            if (current.title.equalsIgnoreCase(title)) {
                return current;
            }
            current = current.next;
        }
        return null;
    }

    // ════════════════════════════════════════════════════════════════════════
    //  GETTER / SETTER
    // ════════════════════════════════════════════════════════════════════════

    public Song getCurrentTrack() { return currentTrack; }
    public boolean isLooping()    { return isLooping; }
    public boolean isEmpty()      { return head == null; }
    public int getSize()          { return size; }
    public Song getHead()         { return head; }
    public Song getTail()         { return tail; }

    /** Set current track secara manual (dipakai GUI untuk klik item list). */
    public void setCurrentTrack(Song song) {
        this.currentTrack = song;
        this.currentTime = 0;
        this.isPlaying = true;
    }

    public boolean isPlaying() { return isPlaying; }
    public void setPlaying(boolean playing) { this.isPlaying = playing; }
    public void togglePlay() { 
        if (currentTrack != null) isPlaying = !isPlaying; 
    }
    public int getCurrentTime() { return currentTime; }
    public void setCurrentTime(int time) { this.currentTime = time; }
}
