# CrFish · Tidal Market
**1.0.0-rc.1** · Xiero · Paper 1.21.11 · Java 21

> Build uji. Gunakan salinan server dahulu. Pengujian lokal memakai definisi API pengganti. Tampilan dan integrasi Paper, Citizens serta Geyser belum diuji langsung.

## Instalasi

1. Stop server. Backup folder CrFish, Citizens, Geyser dan data pemain.
2. Untuk server 0.9.7, pindahkan JAR CrFish lama keluar dari plugins. Biarkan data lama tetap di tempatnya. Ekstrak **Update** di /home/container. Untuk instalasi baru saja, ekstrak **Pterodactyl**. Jangan memasang keduanya.
3. Gunakan satu Citizens saja untuk Marin. Paket lengkap menyertakan Citizens 2.0.43-b4221. Tanpa Citizens, gunakan /fish. Geyser dan Floodgate opsional dan tidak disertakan. Folder Geyser-Spigot berisi aset kompatibilitas.
4. Sisakan pack Java dalam bentuk ZIP. Buka alokasi TCP 8127 untuk server pack bawaan, atau gunakan URL HTTPS di pack/delivery.yml. Jika memakai URL sendiri, unggah ulang pack terbaru.
5. Start server. Terima pack Java, jalankan /fish dan cek /fish npc. Gunakan /fish npc here hanya untuk menempatkan Marin jika diperlukan.

## Pengaturan

Semua jalur di bawah relatif terhadap plugins/CrFish/. Cukup ubah file yang diperlukan.

| File | Isi |
|---|---|
| config.yml | Bahasa server en, id, ms, es, pt. Biarkan schema tetap 1. |
| fishing/settings.yml | Kontrol BOTH, SPACE atau RIGHT_CLICK, HUD dan waktu tunggu |
| fishing/bait.yml | 5 umpan. Pertahankan urutan ID karena terhubung dengan tabel tangkapan. |
| fishing/fish.yml | 40 tangkapan, maksimal 7 per tier. Setiap 8 ID berturut-turut terhubung ke satu umpan. |
| fishing/rarity.yml | Bobot undian per tier |
| shop/buy.yml | Harga umpan dan saldo awal pemain baru |
| shop/sell.yml | Harga jual per kilogram |
| shop/display.yml | Waktu dunia saat tema berubah dan opsi cuaca |
| npc/marin.yml | Nama, aura, penempatan, jarak pandang dan tanda bicara |
| npc/dialogue/ | Dialog Marin dalam 5 bahasa |
| lang/ | Pesan dan nama item |
| pack/ | CrFish-Pack.zip dan delivery.yml |
| data/ | ID NPC. Dibuat saat NPC ditempatkan. |
| backups/ | Salinan file lama saat migrasi 0.9.7 |

Saldo dan statistik tersimpan di data pemain. Statistik dimulai sejak versi ini. Migrasi menggunakan BOTH dan menyimpan kontrol lama di cadangan. Nama item dan pesan yang telah diubah di lang/ dipertahankan. Sesuaikan petunjuk lokal lama jika perlu. Pack kustom lama dicadangkan dan perlu digabungkan manual jika sudah dimodifikasi.

## Pemain

| Command | Fungsi |
|---|---|
| /fish | Toko 54 slot. Klik banner untuk pengaturan, panduan, statistik dan ukuran HUD. |
| /fish sell hand | Langsung menjual seluruh tumpukan ikan CrFish di tangan utama. |
| /fish sell all | Langsung menjual seluruh ikan CrFish di inventory, hotbar dan offhand. |
| /fish help | Panduan singkat |

Beli umpan dari Buy. Lempar kail dengan joran di tangan utama. Satu umpan terpakai tiap lemparan bila tersedia. Tanpa umpan hanya tier Bronze. Saat indikator hijau, tarik empat kali. Dalam mode BOTH, gunakan lompat atau klik kanan. Spectator memakai /fish cast dengan target air maksimal 12 blok dan tombol lompat.

Sell dan Codex berisi tiga baris ikan per halaman. Pilih ikan lalu jumlah. Cek total sebelum konfirmasi. Pindahkan ikan dari offhand ke inventory untuk menjual lewat GUI. Dari Codex, tombol jual membuka Sell dahulu. Harga jual mengikuti berat dan dibulatkan per ikan.

Kompatibilitas lama tetap tersedia melalui /fish shop, /fish codex, /fish sell inv, /fish buy, /fish hud, /fish cast, /fish pack dan /fish bait. Pembelian langsung memotong koin tanpa konfirmasi.

## Admin

| Command | Permission | Fungsi |
|---|---|---|
| /fish admin | crfish.admin | Panel pintasan admin |
| /fish npc here | crfish.npc | Buat atau pindahkan Marin ke posisi admin |
| /fish reload | crfish.reload | Muat ulang harga, dialog, bahasa, kontrol dan tema. Restart untuk katalog, pack dan pengaturan fisik NPC. |
| /fish give <player> <id> [jumlah] | crfish.give | Beri 1–64 item. Ikan pemberian admin berukuran 50 cm. |

Pemain mendapatkan crfish.use dan crfish.sell secara bawaan. Empat permission admin bawaan OP. crfish.admin mencakup seluruh akses. Contoh uji di server staging dengan /fish give Xiero larvae 3.

## Sebelum membuka server

- Pastikan hanya satu JAR CrFish. Cek saldo, lokasi NPC dan harga khusus sebelum serta sesudah restart.
- Coba waktu 1000, 6000, 12000 dan 18000 dengan cuaca cerah, hujan dan badai. Gambar cuaca berupa latar statis yang berubah sesuai dunia.
- Coba semua tab, kedua halaman, tombol kembali, pembelian, penjualan dan percakapan. Uji HUD saat memakai kedua kontrol.
- Java dengan pack mendapat skin Marin, potret dan GUI khusus. Percakapan memakai chat dan Action Bar. Posisi mengikuti pengaturan client. Tidak ada suara dialog manusia.
- Bedrock dan Java tanpa pack memakai menu sederhana. Skin mannequin, efek dan interaksi NPC Bedrock bergantung pada Geyser. Toko juga bisa diakses melalui /fish.
- Jika perlu rollback, stop server dan pulihkan backup sebelum update termasuk JAR, folder CrFish, Citizens dan data pemain. Jangan menjalankan dua versi bersamaan.

## Pengembangan

Gunakan JDK 21 dan Maven 3.9 dengan perintah `mvn clean package`. Konfigurasi Maven untuk API asli belum diverifikasi. JAR uji RC.1 dikompilasi dengan definisi API pengganti. Ambil resource pack dan data integrasi dari ZIP distribusi. Untuk menjalankan 10 tes setelah kompilasi, gunakan `bash test.sh /lokasi/CrFish-Pack.zip` dengan jalur absolut.
