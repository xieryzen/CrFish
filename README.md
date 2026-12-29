<p align="center">
  <img src="docs/media/cover.png" width="100%" alt="CrFish — Tidal Market">
</p>
<p align="center"><strong>Paper 1.21.11 &nbsp; · &nbsp; Java 21 &nbsp; · &nbsp; v1.0.0-rc.2 &nbsp; · &nbsp; Xiero</strong></p>
<p align="center">
  <a href="https://github.com/xieryzen/CrFish/releases/download/v1.0.0-rc.2/CrFish-1.0.0-rc.2-Pterodactyl.zip"><img width="29%" src="docs/media/install.svg" alt="Instalasi baru — ZIP Pterodactyl"></a>
  <a href="https://github.com/xieryzen/CrFish/releases/download/v1.0.0-rc.2/CrFish-1.0.0-rc.2-Update.zip"><img width="29%" src="docs/media/update.svg" alt="Update dari 0.9.7 — ZIP"></a>
  <a href="https://github.com/xieryzen/CrFish/releases/tag/v1.0.0-rc.2"><img width="29%" src="docs/media/release.svg" alt="Semua aset rilis dan checksum"></a>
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
> **Gunakan RC.2 di server uji.** JAR ini dibuat dengan definisi API pengganti. Tampilan dalam game dan integrasi dengan Paper, Citizens, serta Geyser masih perlu diuji.

## Instalasi

**Sudah memakai RC.1?** Matikan server, cadangkan data, lalu ganti JAR CrFish lama dengan [CrFish-1.0.0-rc.2.jar](https://github.com/xieryzen/CrFish/releases/download/v1.0.0-rc.2/CrFish-1.0.0-rc.2.jar). Pertahankan Citizens, konfigurasi, dan pack. Nyalakan server dan cek `/fish npc` serta interaksi Marin. RC.2 memperbaiki pemanggilan `setHideDescription` saat Marin muncul di Paper 1.21.11.

**Untuk instalasi baru atau migrasi dari 0.9.7**, pilih satu paket di atas.

| Kondisi server | Paket | Sebelum ekstraksi |
|---|---|---|
| Belum memakai CrFish | **Instalasi baru** | Cek apakah Citizens sudah terpasang. |
| Memakai CrFish 0.9.7 | **Update 0.9.7** | Pindahkan JAR CrFish lama keluar dari `plugins/`. Biarkan folder datanya tetap di tempat. |

1. **Matikan server** dan cadangkan JAR, konfigurasi plugin, serta data pemain.
2. **Unggah ZIP** ke `/home/container/` di Pterodactyl, lalu pilih **Unarchive**. Biarkan `CrFish-Pack.zip` tetap terkompresi.
3. **Atur resource pack.** Gunakan alokasi TCP `8127` atau masukkan URL HTTPS pack terbaru di `plugins/CrFish/pack/delivery.yml`.
4. **Nyalakan server**, terima resource pack di Java, lalu buka `/fish` untuk memeriksa toko.

<details>
<summary><strong>Marin, Citizens, dan dukungan Bedrock</strong></summary>

- **Citizens** diperlukan untuk Marin. Paket instalasi baru menyertakan versi `2.0.43-b4221`. Pastikan hanya satu JAR Citizens yang aktif.
- **Marin** dapat diperiksa dengan `/fish npc`. Berdirilah di lokasi yang diinginkan, lalu jalankan `/fish npc here` untuk membuat atau memindahkannya.
- **Java dengan pack** menampilkan GUI khusus, skin, dan potret Marin. Dialog muncul di chat dan Action Bar tanpa suara manusia.
- **Bedrock dan Java tanpa pack** memakai menu sederhana. Tampilan dan interaksi Marin di Bedrock bergantung pada Geyser. Pemain tetap bisa membuka toko lewat `/fish`.
- **Geyser dan Floodgate** bersifat opsional dan perlu dipasang terpisah. Folder `Geyser-Spigot/` hanya berisi aset kompatibilitas.

</details>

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
- Folder `data/` menyimpan ID Marin setelah NPC ditempatkan.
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
<summary><strong>Build Maven dan 11 tes lokal</strong></summary>

Gunakan JDK 21 dan Maven 3.9. Ambil resource pack dari ZIP distribusi, lalu ganti jalur contoh dengan lokasi absolut file tersebut.

```bash
mvn clean package
bash test.sh /lokasi/CrFish-Pack.zip
```

Build Maven dengan API asli masih perlu diverifikasi.

</details>