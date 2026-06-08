package com.playlist;

import com.playlist.cli.PlaylistCLI;
import com.playlist.gui.PlaylistGUI;

import java.util.Scanner;

/**
 * Main — Entry Point Aplikasi Playlist Music Manager
 *
 * Menampilkan pilihan mode: CLI atau GUI.
 * Bisa juga dijalankan langsung dengan argumen:
 *   java -cp bin com.playlist.Main cli
 *   java -cp bin com.playlist.Main gui
 */
public class Main {

    public static void main(String[] args) {
        // Jika ada argumen langsung
        if (args.length > 0) {
            switch (args[0].toLowerCase()) {
                case "cli" -> new PlaylistCLI().run();
                case "gui" -> PlaylistGUI.launch();
                default    -> printUsage();
            }
            return;
        }

        // Tidak ada argumen → tampilkan menu pilihan mode
        System.out.println();
        System.out.println("  ╔══════════════════════════════════════════╗");
        System.out.println("  ║   🎵  UMM PLAYLIST MUSIC MANAGER  🎵    ║");
        System.out.println("  ║        Implementasi Doubly Linked List   ║");
        System.out.println("  ╚══════════════════════════════════════════╝");
        System.out.println();
        System.out.println("  Pilih mode antarmuka:");
        System.out.println("  [1] CLI  — Command Line Interface");
        System.out.println("  [2] GUI  — Graphical User Interface (Swing)");
        System.out.println();
        System.out.print("  Masukkan pilihan (1/2): ");

        Scanner sc = new Scanner(System.in);
        String choice = sc.nextLine().trim();

        switch (choice) {
            case "1" -> new PlaylistCLI().run();
            case "2" -> PlaylistGUI.launch();
            default  -> {
                System.out.println("  Pilihan tidak valid. Menjalankan CLI...");
                new PlaylistCLI().run();
            }
        }
    }

    private static void printUsage() {
        System.out.println("Usage: java -cp bin com.playlist.Main [cli|gui]");
    }
}
