<p align="center">
  <img src="docs/media/cover.png" width="100%" alt="CrFish — Tidal Market">
</p>
<p align="center"><strong>Paper 1.21.11 &nbsp; · &nbsp; Java 21 &nbsp; · &nbsp; v1.0.0-rc.7 &nbsp; · &nbsp; Xiero</strong></p>
<p align="center">
  <a href="#instalasi"><img width="29%" src="docs/media/install.svg" alt="Panduan instalasi"></a>
  <a href="#menu-marin"><img width="29%" src="docs/media/update.svg" alt="Perubahan RC.7"></a>
  <a href="https://github.com/xieryzen/CrFish/releases"><img width="29%" src="docs/media/release.svg" alt="GitHub Releases"></a>
</p>
<p align="center">
  <a href="#instalasi">Instalasi</a> &nbsp; · &nbsp; <a href="#cara-bermain">Cara bermain</a> &nbsp; · &nbsp; <a href="#admin">Admin</a> &nbsp; · &nbsp; <a href="#konfigurasi">Konfigurasi</a>
</p>

## Fish Shop

Buka `/fish` atau temui **Marin** untuk membeli umpan, menjual ikan, dan melihat koleksi. Tampilan toko mengikuti waktu dan cuaca di dunia Minecraft. Ketiga tab selalu tersedia.

<p align="center">
  <img src="docs/media/dawn.png" width="32%" alt="Buy saat pagi dengan lima umpan dari harga terendah">
  <img src="docs/media/dusk.png" width="32%" alt="Sell saat senja dengan kelompok Bronze hingga Gold">
  <img src="docs/media/night.png" width="32%" alt="Codex saat malam dengan kelompok Diamond hingga Mythical">
</p>
<p align="center"><sub>Simulasi dari resource pack yang sama untuk RC.1 dan RC.2 dengan saldo contoh. Klik gambar untuk memperbesar.</sub></p>

| Buy | Sell | Codex |
|:---|:---|:---|
| 5 jenis umpan mulai 25 koin | Harga jual sesuai berat ikan | 40 tangkapan dalam 6 tingkat kelangkaan |

> [!IMPORTANT]
> Source RC.7 memerlukan resource pack RC.7. Arsip source otomatis dari GitHub tidak berisi JAR atau pack. Gunakan hanya paket Update yang cocok.

Paper 1.21.11 · Java 21 · Versi uji dengan NPC bawaan. Dikompilasi memakai definisi API pengganti. Belum diuji di server langsung.

## Menu Marin

RC.7 menyelaraskan nama, pertanyaan, dan empat tombol dialog. Pasang JAR dan pack baru bersamaan.

Klik kanan Marin dua kali untuk melihat pilihan. Setelah pack dimuat di Java, klik baris Beli umpan, Jual ikan, Cara tarik, atau Pamit. Tanpa pack tersedia empat ikon dalam satu baris. RC.6 juga memperbaiki detail 40 ikan di Codex. Tekan Jual sekali untuk meninjau transaksi di Sell, lalu konfirmasi di sana.

## Joran baru

Buka `/fish rods` dengan izin `crfish.use`. Pilih joran lalu klik zamrud untuk konfirmasi. Siapkan satu slot kosong. Tanda **• S** menunjukkan koleksi Soundings. OP dapat memberikan satu joran dengan `/fish give Xiero jade_sovereign`.

Pegang di tangan utama. Aura muncul di sekitar pemain, saat melempar, di kail selama minigame, dan saat berhasil. Pertahankan joran yang sama sampai selesai.

- **Speed** mengurangi waktu tunggu dasar hingga ikan mendekat.
- **Luck** memberi peluang mengundi tier dua kali dan mengambil hasil tertinggi.
- **Rare** menaikkan bobot relatif Diamond, Platinum, dan Mythical yang tersedia untuk umpan itu. Bonus 45% mengubah bobot 100 menjadi 145 sebelum pengundian.
- **Size** memberi peluang mengundi panjang dua kali dan memilih yang lebih besar. Rentang tetap 15–100 cm.
- **Tanpa umpan** hanya Bronze. Speed dan Size tetap berlaku.

Atur harga, bonus, warna RGB, dan pola 0–29 di `plugins/CrFish/fishing/rods.yml`. Pertahankan semua 30 ID dan model. Set `aura-enabled: false` untuk mematikan partikel tanpa mengubah bonus. Jalankan `/fish reload` dan lempar ulang setelah perubahan. Beli ulang atau gunakan give untuk menyegarkan teks pada item lama.

[Katalog 30 joran](RODS.md) · 20 Normal dan 10 Legendary. Model Java dari pack 26.2 perlu pengujian di 1.21.11. Pack Bedrock belum memuat model joran baru.

## Gelembung Marin

Klik kanan Marin untuk membaca dialog pribadi di atas kepalanya. Klik lagi untuk memilih beli, jual, panduan, atau pamit. Gelembung ditutup saat kamu menjauh atau mulai memancing. RC.4 juga memulihkan kunci hud_size agar minigame bisa membaca pengaturan ukuran HUD.

## Instalasi

1. Matikan server dan cadangkan semua data plugin serta pemain.
2. Pindahkan JAR CrFish lama ke luar folder plugins. Ekstrak ZIP Update untuk RC.4 hingga RC.6, atau ZIP Pterodactyl untuk server baru di `/home/container`. Update mengganti pack Java dan panduan. Konfigurasi lama dipertahankan dan rods.yml dibuat saat startup. Jika memakai HTTPS, unggah kembali pack gabungan ke host dan pastikan pemain menerima versi baru.
3. Citizens tidak diperlukan. Jika masih dipakai NPC lain, biarkan terpasang dan nonaktifkan hanya Marin lama melalui pengelola NPC server. Jangan hapus data Citizens. Jika Citizens aktif dan data merchant-state.yml terdeteksi, penempatan otomatis ditunda sampai admin menempatkan Marin.
4. Untuk pack Java gunakan port TCP 8127 atau URL HTTPS di plugins/CrFish/pack/delivery.yml. Pastikan pack diterima. Geyser dan Floodgate opsional, tidak disertakan.
5. Nyalakan server dan tunggu beberapa detik. Jalankan `/fish npc` untuk status, lalu `/fish npc here` di posisi yang diinginkan. Klik kanan Marin untuk berdialog. Periksa lagi sesudah restart. Posisi disimpan di plugins/CrFish/data/marin-paper.yml. Posisi NPC Citizens lama tidak diimpor.
6. Skin Marin memerlukan pack Java. Tampilan NPC di Bedrock belum diuji. Toko tetap tersedia melalui `/fish`.

## Cara bermain

1. **Beli umpan** di tab **Buy**. Simpan di inventaris atau hotbar.
2. **Lempar kail** dengan joran di tangan utama. Setiap lemparan memakai satu umpan jika tersedia, termasuk saat gagal. Tanpa umpan, kamu hanya bisa mendapat ikan **Bronze**.
3. **Tarik empat kali** saat indikator hijau. Dalam mode `BOTH`, gunakan tombol lompat atau klik kanan.
4. **Jual tangkapan** di tab **Sell**. Pilih ikan dan jumlahnya, periksa total, lalu konfirmasi. Harga dihitung berdasarkan berat dan dibulatkan per ikan.

> [!TIP]
> Klik banner di toko untuk membuka panduan, statistik, dan pengaturan ukuran HUD.

### Perintah pemain

| Perintah | Fungsi |
|---|---|
| `/fish` | Buka toko 54 slot. |
| `/fish rods` | Pilih joran, 15 per halaman. |
| `/fish help` | Tampilkan panduan singkat. |
| `/fish sell hand` | Langsung jual satu tumpukan penuh di tangan utama. |
| `/fish sell all` | Langsung jual semua ikan CrFish di inventaris, hotbar, dan tangan kedua. |

<details>
<summary><strong>Navigasi toko, mode Spectator, dan perintah lama</strong></summary>

- **Sell dan Codex** menampilkan tiga baris per halaman. Tombol jual di Codex membuka tab Sell.
- **Penjualan lewat GUI** hanya membaca ikan di inventaris dan hotbar. Pindahkan dulu ikan dari tangan kedua ke inventaris.
- **Spectator** dapat mengarahkan pandangan ke air dalam jarak 12 blok, menjalankan `/fish cast`, lalu menarik dengan tombol lompat.
- **Perintah lama** tetap tersedia. Gunakan `/fish shop`, `/fish codex`, `/fish sell inv`, `/fish hud`, `/fish pack`, atau `/fish bait` sesuai kebutuhan.
- **Pembelian langsung** melalui `/fish buy` memotong saldo tanpa konfirmasi.

</details>

## Admin

Pemain otomatis mendapat `crfish.use` dan `crfish.sell`. Secara bawaan, perintah berikut tersedia untuk OP. Izin `crfish.admin` mencakup seluruh akses.

| Perintah | Izin | Fungsi |
|---|---|---|
| `/fish admin` | `crfish.admin` | Buka panel admin. |
| `/fish npc here` | `crfish.npc` | Tempatkan Marin di posisimu. |
| `/fish reload` | `crfish.reload` | Muat ulang harga, dialog, bahasa, kontrol, dan tema. |
| `/fish give <player> <id> [jumlah]` | `crfish.give` | Berikan 1–64 item. Ikan dari perintah ini berukuran 50 cm. |

Contoh pemberian tiga umpan larva kepada Xiero

```text
/fish give Xiero larvae 3
```

## Konfigurasi

Semua file berada di `plugins/CrFish/`. Mulai ulang server setelah mengubah katalog, resource pack, atau pengaturan fisik NPC.

<details>
<summary><strong>Bahasa, kontrol, dan tangkapan</strong></summary>

| File | Pengaturan |
|---|---|
| `config.yml` | Bahasa server. Pilih `en`, `id`, `ms`, `es`, atau `pt`. Pertahankan nilai `schema` pada `1`. |
| `lang/` | Pesan dan nama item. |
| `fishing/settings.yml` | HUD, waktu tunggu, dan kontrol `BOTH`, `SPACE`, atau `RIGHT_CLICK`. |
| `fishing/bait.yml` | Lima jenis umpan. Pertahankan urutan ID. |
| `fishing/fish.yml` | Maksimal tujuh tangkapan per tingkat. Setiap delapan ID berurutan terhubung ke satu umpan. |
| `fishing/rarity.yml` | Bobot peluang tiap tingkat kelangkaan. |

</details>

<details>
<summary><strong>Harga, tampilan toko, dan NPC</strong></summary>

| File | Pengaturan |
|---|---|
| `shop/buy.yml` | Harga umpan dan saldo awal pemain. |
| `shop/sell.yml` | Harga jual per kilogram. |
| `shop/display.yml` | Waktu pergantian tema dan pengaruh cuaca. |
| `npc/marin.yml` | Nama, aura, lokasi, jarak pandang, dan indikator dialog. |
| `npc/dialogue/` | Dialog Marin dalam lima bahasa. |
| `pack/` | Resource pack Java dan pengaturan distribusi. |

</details>

<details>
<summary><strong>Migrasi dari 0.9.7 dan pemulihan data</strong></summary>

- Saldo dan statistik tersimpan di data pemain. Pencatatan statistik dimulai pada RC.1.
- File `data/marin-paper.yml` menyimpan lokasi Marin setelah NPC ditempatkan.
- Migrasi mengaktifkan `BOTH` dan menyimpan pengaturan lama di `backups/`.
- Perubahan di `lang/` tetap tersimpan. Periksa kembali petunjuk kontrol yang pernah kamu ubah.
- Jika pernah mengubah resource pack, gabungkan perubahan dari cadangan lama secara manual.

**Untuk kembali ke versi lama**, matikan server dan pulihkan JAR, folder CrFish, Citizens, serta data pemain dari cadangan sebelum pembaruan. Jalankan hanya satu versi CrFish.

</details>

## Pengujian

<details>
<summary><strong>Daftar pemeriksaan server</strong></summary>

- [ ] Pastikan hanya satu JAR CrFish yang aktif.
- [ ] Bandingkan saldo, lokasi Marin, dan harga khusus sebelum dan sesudah server dimulai ulang.
- [ ] Periksa latar toko pada waktu `1000`, `6000`, `12000`, dan `18000` saat cerah, hujan, dan badai.
- [ ] Coba semua tab, kedua halaman, tombol kembali, transaksi, dan dialog Marin.
- [ ] Uji HUD dengan tombol lompat dan klik kanan. Pastikan umpan berkurang saat tangkapan gagal.

</details>

<details>
<summary><strong>Build Maven dan 13 tes lokal</strong></summary>

Gunakan JDK 21 dan Maven 3.9. Ambil resource pack dari ZIP distribusi, lalu ganti jalur contoh dengan lokasi absolut file tersebut.

```bash
mvn clean package
bash test.sh /lokasi/CrFish-Pack.zip
```

Build Maven dengan API asli masih perlu diverifikasi.

</details>
