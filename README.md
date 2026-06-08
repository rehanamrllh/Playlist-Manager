# 🎵 Playlist Music Manager (Doubly Linked List Implementation)

Aplikasi manajemen playlist musik interaktif berbasis **Java** yang mengimplementasikan struktur data **Doubly Linked List (DLL)** secara manual untuk mengelola antrean lagu. Aplikasi ini menyediakan dua antarmuka pengguna: **Command Line Interface (CLI)** yang interaktif dan **Graphical User Interface (GUI)** berbasis Java Swing yang responsif dan modern.

Projek ini dibuat untuk memenuhi tugas mata kuliah **Struktur Data**, dengan fokus pada manipulasi pointer (`next` dan `prev`) dalam struktur Doubly Linked List.

---

## 🚀 Fitur Utama

- **Doubly Linked List Manual**: Implementasi penuh penambahan node (*Insert at Tail*), pencarian, dan penghapusan node (*Search & Delete*) tanpa library bawaan Java (`LinkedList`).
- **Navigasi Playlist**: Kemudahan dalam berpindah lagu dengan fitur `Next Track` (lagu berikutnya) dan `Previous Track` (lagu sebelumnya).
- **Looping Playlist**: Mode pengulangan playlist yang menghubungkan ujung ekor (tail) kembali ke kepala (head) jika diaktifkan.
- **Shuffle Playlist**: Pengacakan urutan lagu menggunakan algoritma pengacakan berbasis pembongkaran dan pembangunan kembali rantai DLL (*rebuild*).
- **Favorit / Penanda Lagu**: Menandai lagu kesukaan dengan badge hati merah (❤).
- **Dual Interface**:
  - 🖥️ **CLI Mode**: Tampilan konsol yang rapi dengan ornamen box-drawing ASCII dan interaksi berbasis menu angka.
  - 🎨 **GUI Mode**: Tampilan grafis modern dengan Java Swing yang menampilkan daftar lagu, kontrol media (Play/Pause, Next, Prev, Shuffle, Loop), tombol tambah/hapus lagu, serta visualisasi lagu yang sedang diputar.

---

## 🛠️ Struktur Data & Kelas

Struktur direktori projek:
```text
src/
└── com/
    └── playlist/
        ├── Main.java              # Entry point aplikasi (pemilih CLI / GUI)
        ├── model/
        │   ├── Song.java          # Representasi Node dalam DLL (title, artist, next, prev)
        │   └── Playlist.java      # Kelas utama DLL (head, tail, currentTrack, & operasi list)
        ├── cli/
        │   └── PlaylistCLI.java   # Antarmuka Command Line (CLI)
        └── gui/
            └── PlaylistGUI.java   # Antarmuka Grafis (GUI) berbasis Swing
```

### Visualisasi Doubly Linked List
```text
  head                                                             tail
   ↓                                                                ↓
[Song 1] <---prev---> [Song 2] <---prev---> ... <---prev---> [Song N]
         ---next--->           ---next--->           ---next--->
```

---

## 🖥️ Cara Menjalankan Projek

Projek ini dikonfigurasi untuk berjalan dengan mudah di sistem operasi **Windows** melalui script batch (`.bat`) yang disediakan.

### Prasyarat
- **Java Development Kit (JDK)** versi 17 atau lebih baru terinstal dan terdaftar di PATH sistem Anda.

### Menjalankan Lewat Batch File (Windows)
1. **Mode Utama (Pilih CLI/GUI)**:
   Double-click file [run.bat](file:///e:/codeThings/App/playlist-music/run.bat) atau jalankan melalui terminal:
   ```cmd
   run.bat
   ```
2. **Mode GUI Langsung**:
   Double-click file [run_gui.bat](file:///e:/codeThings/App/playlist-music/run_gui.bat) atau jalankan:
   ```cmd
   run_gui.bat
   ```
3. **Mode CLI Langsung**:
   Double-click file [run_cli.bat](file:///e:/codeThings/App/playlist-music/run_cli.bat) atau jalankan:
   ```cmd
   run_cli.bat
   ```

### Kompilasi & Jalankan Manual (Semua Platform)
Jika Anda menggunakan macOS/Linux atau ingin menjalankannya secara manual melalui terminal:

1. **Buat folder output**:
   ```bash
   mkdir bin
   ```
2. **Kompilasi kode**:
   ```bash
   javac -encoding UTF-8 -d bin src/com/playlist/model/Song.java src/com/playlist/model/Playlist.java src/com/playlist/cli/PlaylistCLI.java src/com/playlist/gui/PlaylistGUI.java src/com/playlist/Main.java
   ```
3. **Jalankan aplikasi**:
   - Untuk memilih mode saat startup:
     ```bash
     java -cp bin com.playlist.Main
     ```
   - Untuk langsung masuk ke mode CLI:
     ```bash
     java -cp bin com.playlist.Main cli
     ```
   - Untuk langsung masuk ke mode GUI:
     ```bash
     java -cp bin com.playlist.Main gui
     ```

---

## 📝 Lisensi
Projek ini dibuat untuk keperluan akademik dan pembelajaran Struktur Data. Silakan dipelajari dan dikembangkan lebih lanjut!
