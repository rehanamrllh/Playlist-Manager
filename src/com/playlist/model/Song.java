package com.playlist.model;

/**
 * Kelas Song merepresentasikan sebuah Node dalam Doubly Linked List.
 * Setiap node menyimpan data lagu dan dua pointer: next dan prev.
 */
public class Song {

    // ── Data / Payload ──────────────────────────────────────────────────────
    public String title;
    public String artist;
    public int duration; // Durasi lagu dalam detik
    public boolean isFavorite;

    // ── Pointer DLL ─────────────────────────────────────────────────────────
    public Song next; // Pointer ke lagu berikutnya
    public Song prev; // Pointer ke lagu sebelumnya

    // ── Constructor ─────────────────────────────────────────────────────────
    public Song(String title, String artist, int duration) {
        this.title = title;
        this.artist = artist;
        this.duration = duration;
        this.isFavorite = false;
        this.next = null;
        this.prev = null;
    }

    // ── Helper ──────────────────────────────────────────────────────────────
    @Override
    public String toString() {
        return artist + " - " + title;
    }

    /** Kembalikan representasi lengkap termasuk badge favorit. */
    public String toDisplayString() {
        String base = artist + " - " + title;
        if (isFavorite) base += " ❤";
        return base;
    }
}
