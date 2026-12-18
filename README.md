# SalatKu — Tugas 20 (Retrofit, Room, DataStore, Jadwal Asli, Kiblat)

Ahmad Riza Hafiz - 24523045
PAB kelas C

## Catatan

- Lokasi di-hardcode ke Yogyakarta (-7.7956, 110.3695)
- Metode penghitungan jadwal: 2 (ISNA).


## Hasil pengujian

### Tahap 1 - Retrofit

| # | Aksi | Hasil |
| --- | --- | --- |
| 1 | Tap Load dengan internet nyala | Reminder berganti jadi teks dari server |
| 2 | Mode pesawat, tap Load | Pesan error muncul |
| 3 | Mode pesawat dimatikan, tap Load | Reminder termuat normal kembali |

### Tahap 2 - Room

| # | Aksi | Hasil |
| --- | --- | --- |
| 1 | Centang satu salat di Tracker | Centang muncul |
| 2 | Force stop, buka lagi | Centang masih ada |
| 3 | Centang salat lain, putar layar | Keduanya bertahan |

### Tahap 3 - DataStore

| # | Aksi | Hasil |
| --- | --- | --- |
| 1 | Tap chip 99 di Tasbih | Target berganti jadi 99 |
| 2 | Force stop, buka lagi | Masih 99 |
| 3 | Set balik ke 33, force stop, buka lagi | Masih 33 |

### Tahap 4 - Jadwal asli

| # | Aksi | Hasil |
| --- | --- | --- |
| 1 | Tap Load dengan internet nyala | Jadwal berganti jadi waktu asli Yogyakarta hari ini |
| 2 | Ganti method 2 ke 4, Run ulang, tap Load | Subuh 04:35 menjadi 03:59, 36 menit lebih awal. Isya: 19:23 |
| 3 | Mode pesawat, tap Load | Jatuh ke pesan error, sama seperti Tahap 1 |

### Tahap 5 - Arah kiblat

| # | Aksi | Hasil |
| --- | --- | --- |
| 1 | Tap tombol Arah kiblat | Muncul 295° dari utara sejati |
| 2 | Mode pesawat, tap lagi | Pesan error muncul, angka lama tidak berubah |
