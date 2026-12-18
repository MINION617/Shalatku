# SalatKu — Tugas 20 (Retrofit, Room, DataStore, Jadwal Asli, Kiblat)

Ahmad Riza Hafiz - 24523045
PAB kelas C

Aplikasi Android Jetpack Compose untuk jadwal salat, tracker salat harian, dan tasbih.
Branch ini melanjutkan tugas coroutines dengan lima tahap berikut.

## Yang dikerjakan

| Tahap | Isi |
| --- | --- |
| 1 | Retrofit + Gson: `getReminder()` mengambil data dari jsonplaceholder.typicode.com |
| 2 | Room: `donePrayers` disimpan di tabel `prayer_log`, bertahan setelah app ditutup |
| 3 | DataStore: `roundSize` tasbih bertahan setelah app ditutup |
| 4 | AlAdhan API: jadwal salat asli menggantikan `samplePrayers` |
| 5 | AlAdhan Qibla API: arah kiblat dalam derajat dari utara sejati |

## Catatan

- Lokasi di-hardcode ke Yogyakarta (-7.7956, 110.3695) di `data/AppLocation.kt`, bukan dari lokasi perangkat. Lampiran tutorial membolehkan ini asalkan dicatat.
- Metode penghitungan jadwal: 2 (ISNA).
- Entity `PrayerLogEntry` memakai primary key gabungan `prayerName` + `date`, bukan id auto-generate, supaya centang yang dibatalkan menimpa baris lama.
- Tanggal dibuat dengan `SimpleDateFormat`, bukan `LocalDate.now()`, karena minSdk 24.
- `android.disallowKotlinSourceSets=false` ditambahkan di `gradle.properties` karena KSP mendaftarkan folder hasil generate lewat `kotlin.sourceSets`, yang ditolak Kotlin bawaan AGP 9.

## Hasil pengujian

### Tahap 1 — Retrofit

| # | Aksi | Hasil |
| --- | --- | --- |
| 1 | Tap Load dengan internet nyala | Reminder berganti jadi teks dari server |
| 2 | Mode pesawat, tap Load | Pesan error muncul |
| 3 | Mode pesawat dimatikan, tap Load | Reminder termuat normal kembali |

### Tahap 2 — Room

| # | Aksi | Hasil |
| --- | --- | --- |
| 1 | Centang satu salat di Tracker | Centang muncul |
| 2 | Force stop, buka lagi | Centang masih ada |
| 3 | Centang salat lain, putar layar | Keduanya bertahan |

### Tahap 3 — DataStore

| # | Aksi | Hasil |
| --- | --- | --- |
| 1 | Tap chip 99 di Tasbih | Target berganti jadi 99 |
| 2 | Force stop, buka lagi | Masih 99 |
| 3 | Set balik ke 33, force stop, buka lagi | Masih 33 |

### Tahap 4 — Jadwal asli

| # | Aksi | Hasil |
| --- | --- | --- |
| 1 | Tap Load dengan internet nyala | Jadwal berganti jadi waktu asli Yogyakarta hari ini |
| 2 | Ganti method 2 ke 4, Run ulang, tap Load | Subuh 04:35 menjadi 03:59, 36 menit lebih awal. Isya: (isi) |
| 3 | Mode pesawat, tap Load | Jatuh ke pesan error, sama seperti Tahap 1 |

### Tahap 5 — Arah kiblat

| # | Aksi | Hasil |
| --- | --- | --- |
| 1 | Tap tombol Arah kiblat | Muncul 295° dari utara sejati |
| 2 | Mode pesawat, tap lagi | Pesan error muncul, angka lama tidak berubah |
