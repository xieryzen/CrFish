# CrFish 2.0.1 · Living Oceans

**Xiero** · Paper 1.21.11 · Java 21 · NPC Marin bawaan

Uji di staging sebelum pemasangan produksi. Build lokal memakai definisi pengganti API. Kompatibilitas biner, tampilan klien, dan performa server asli belum terverifikasi.

## Pasang di Pterodactyl

[Pilih paket Java atau Crossplay dan cek port](INSTALASI.md)

1. Matikan server uji. Cadangkan JAR, folder CrFish, serta data pemain di world. Pindahkan JAR CrFish lama keluar dari plugins.
2. Upload satu ZIP Java atau Crossplay ke `/home/container` dan pilih **Unarchive**. Pastikan hanya ada satu JAR CrFish aktif. Pack lama akan terganti. Config baru dibuat saat start.
3. Alokasikan TCP 8127 ke server untuk pack bawaan atau atur HTTPS di `plugins/CrFish/pack/delivery.yml`. Bila menggunakan CDN, unggah ulang pack Java dari ZIP. Restart dan terima pack. Tanpa pack, menu menggunakan ikon standar.
4. Jalankan `/fish`, lalu `/fish npc spawn` jika Marin belum ditempatkan. Citizens tidak diperlukan. Matikan hanya NPC Marin duplikat bila masih ada.
5. Coba `/fish fx legendary`, `/fish fx mythic`, dan `/fish fx divine` di area terbuka. Jeda 6 detik. Demo terlihat di dunia, tanpa hadiah atau pengumuman global.

Untuk kembali ke RC.7, kosongkan tas terlebih dahulu. Matikan server dan pulihkan JAR, pack, folder serta data pemain dari cadangan yang sama. RC.7 tidak menghitung mutasi.

## Perintah

Gunakan `/fish help` untuk membuka kategori perintah sesuai izin. Klik nomor halaman, `[Izin]` atau `[Perms]`. Klik perintah untuk mengisi kolom chat tanpa menjalankannya. OP melihat semua kategori. Pemain tanpa izin hanya mendapat bantuan. Daftar izin tersedia lewat `/fish help perms`. Saran Tab mengikuti izin yang sama.

| Perintah | Fungsi | Izin |
|---|---|---|
| `/fish balance` | Lihat koin sendiri | `crfish.use` |
| `/fish convert <jumlah>` | Cek kurs sebelum menukar | `crfish.use` + `crfish.convert` |
| `/fish convert <jumlah> confirm` | Konfirmasi dalam 30 detik | `crfish.use` + `crfish.convert` |
| `/fish coin check <pemain>` | Cek koin pemain online | `crfish.coin.admin` |
| `/fish coin give <pemain> <jumlah>` | Tambah koin | `crfish.coin.admin` |
| `/fish coin take <pemain> <jumlah>` | Kurangi koin | `crfish.coin.admin` |
| `/fish coin set <pemain> <jumlah>` | Tetapkan saldo koin | `crfish.coin.admin` |
| `/fish` | Menu utama | crfish.use |
| `/fish shop` · `/fish rods` · `/fish codex` | Toko, joran, katalog lama | crfish.use |
| `/fish sell hand` | Jual satu stack di tangan utama | crfish.sell |
| `/fish sell all` | Jual seluruh ikan CrFish di inventory termasuk tangan kedua | crfish.sell |
| `/fish sell inv` | Buka menu jual | crfish.sell |
| `/fish pack` · `/fish hud large` | Kirim pack, atur HUD | crfish.use |
| `/fish cast` | Memancing saat Spectator menghadap air | crfish.use |
| `/fish npc spawn` | Buat Marin | crfish.npc |
| `/fish give Xiero shark 1` | Beri item contoh | crfish.give |
| `/fish fx divine` | Demo tangkapan | crfish.admin |
| `/fish reload` | Muat ulang aturan | crfish.reload |

Pemain memerlukan crfish.use. Hak jual dan penggunaan aktif secara default. Izin admin untuk OP. Autosell 5 menit untuk pemain, 2 dan 1 menit membutuhkan crfish.auto.2 atau crfish.auto.1. Penjualan otomatis memakai saldo Fish Meat virtual yang bertambah satu tiap tangkapan, tanpa mengambil koleksi ikan.

## Ekonomi

Pilih mode di `plugins/CrFish/shop/currency.yml`. Gunakan `VAULT` untuk transaksi langsung melalui penyedia seperti EssentialsX Economy. Pembelian, penjualan dan hadiah memakai saldo server. Saldo lama tetap tersimpan. Perintah koin dan konversi hanya berlaku dalam mode `COINS`. [Detail dan pengaturan](MARKET.md).

### Penukaran opsional dalam mode COINS

Koin CrFish dan saldo server terpisah. Untuk memberi 1.000 koin, gunakan `/fish coin give LikaLiku 1000` saat pemain online. Ganti nama sesuai IGN. Di konsol, hilangkan `/`. Izin pengelolaan koin diberikan kepada OP secara bawaan.

1. Pasang Vault dan satu penyedia Economy yang terdaftar di Vault, misalnya EssentialsX Economy. Tanpa keduanya, toko tetap memakai koin.
2. Jalankan CrFish sekali. Di `plugins/CrFish/shop/exchange.yml`, atur kurs lalu ubah `enabled` menjadi `true`. Restart server.
3. Cek `/fish balance` dan saldo server. Ketik `/fish convert 100` untuk melihat penawaran. Ketik `/fish convert 100 confirm` dalam 30 detik. Periksa kedua saldo setelah transaksi.

| Pengaturan | Nilai bawaan | Fungsi |
| --- | --- | --- |
| `coins-per-lot` | 100 | Jumlah harus kelipatan ini |
| `money-per-lot` | 1 | Saldo server per kelipatan |
| `max-coins` | 100000 | Batas per transaksi |
| `cooldown-seconds` | 5 | Jeda antarkonfirmasi |
| `keep-starting-balance` | true | Sisakan saldo awal dari `shop.start` di `shop/buy.yml` |

Penukaran hanya dari koin ke saldo server. Jika penyedia menolak transaksi, koin dikembalikan. Jika hasilnya tidak pasti, penukaran pemain diblokir. Cocokkan `plugins/CrFish/data/exchange/<UUID>.pending` dengan log transaksi Economy dan kedua saldo. Setelah rekonsiliasi, pindahkan file ke arsip saat server mati. Jangan membayar ulang sebelum memeriksa catatan. Uji di server percobaan sebelum mengaktifkan ekonomi.

## Main

- Klik kanan untuk melempar. Saat indikator hijau, klik kanan atau tekan Space empat kali. Tanpa umpan hanya Bronze. Setiap lemparan memakai satu umpan jika tersedia.
- Klik potret untuk profil, jurnal, gelar dan mastery. EXP tersimpan per pemain per jenis joran. Setiap 25 level memperkuat aura joran kustom. Di level 5 pilih satu rune aktif, Lucky atau Giant.
- Menu Dex mencatat spesies yang diperoleh mulai versi ini. Ikon misteri memberi petunjuk umpan dan zona. Klik Trophy atau Aquarium lalu pilih ikan yang sudah ditemukan untuk memajangnya selama 30 detik. Satu pajangan aktif per pemain.
- Tas mempunyai 21 slot. Pegang stack ikan lalu klik tempat kosong untuk menyimpan. Klik isi tas untuk mengambilnya. Kosongkan tas sebelum menonaktifkan modul.
- Upgrade memakai 3, 6, 9 atau 12 ikan pertama di inventory, termasuk yang langka. Simpan ikan penting di tas sebelum konfirmasi. Auto-Fish membantu tarik, Nether Fisher memancing di lava Nether, Tempest Lure mempercepat gigitan saat hujan dan Line Weaver menambah waktu.
- Marin menawarkan misi harian. Reset pukul 00.00 WIB. Fishing Pass berjalan dalam periode 30 hari tetap. Ambil hadiah lewat menu pencapaian. Jurnal menyimpan sembilan hasil terakhir.
- Turnamen Survival berganti setiap 30 menit antara berat, rarity, jumlah dan nilai. Lima besar tampil di menu. Pemenang harus online saat akhir ronde. Skor disimpan setiap 30 detik dan saat server berhenti normal. Ronde yang berakhir saat server mati tidak dibayar.
- Boss memiliki tiga fase. Pemancing lain di Survival dapat berjongkok dan menggunakan joran dalam radius 12 blok untuk membantu. Maksimal tiga orang menambah masing-masing 20 tick dan mendapat 50 koin jika masih dekat saat berhasil.

## Aturan dan efek

| Pengaturan | Lokasi di plugins/CrFish |
|---|---|
| Bahasa en atau id | config.yml |
| Sakelar modul | journey/modules.yml |
| Peluang per 10.000, XP, hadiah | journey/gameplay.yml |
| Pilar, partikel, suara, pengumuman | journey/effects.yml |
| Ikan, joran, umpan, tier | fishing/ |
| Harga dasar dan tema | shop/ |
| Dialog dan posisi | npc/ dan data/ |

Gunakan kembali versi Java pack yang disertakan. Restart setelah perubahan jaringan, pack dan katalog. Sebagian nama fitur tetap berbahasa Inggris.

- Tier lama tetap ada. Diamond memakai efek Epic, Platinum memakai Legendary, Mythical memakai Mythic dan berpeluang Divine. Boss memperoleh efek minimal Legendary. Bonus ini tidak otomatis mengubah harga dasar.
- Golden ×2, Crystal ×3, Frozen ×4, Shadow ×5, Celestial ×10, Shiny ×1. Pasar mengubah harga dasar 90–110% setiap jam. Batas 99.999 koin per kg dan saldo 99.999.999.
- Buka [panduan Living Oceans](OCEANS.md) untuk `/fish admin`, `/fish events`, perintah NPC, bonus dan pengaturan otomatis.

- Tali mengikuti model cast 30 joran dan kail dipertahankan saat minigame. Posisi dikalibrasi dari tangkapan layar FOV 70. Periksa lagi FOV, tangan kiri/kanan, serta skala GUI di klien.
- Pengaturan radius berlaku untuk suara kemenangan dan jarak render model. Sebaran partikel mengikuti klien dan server. Efek kilat memakai partikel tanpa sambaran nyata.

## Validasi

19 tes Java, pemeriksaan bytecode 41 class, uji mock menu, demo, klaim, tahap boss, simpan dan baca klasemen. Pengujian game, Geyser, penyimpanan tas setelah restart dan beban ramai masih diperlukan. Efek Divine menggunakan judul dan model berputar. Kamera pemain tetap bebas. Notifikasi memakai title dan action bar.

Untuk kompilasi terhadap API Paper asli, jalankan `mvn clean package` memakai JDK 21 pada folder source, lalu `bash test.sh "$PWD/CrFish-Pack.zip"`. Pack dikirim terpisah dari isi JAR dan disertakan di arsip source.
