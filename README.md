<p align="center">
  <img src="docs/media/legends.svg" width="100%" alt="CrFish 2.0.1 · Living Oceans · Xiero">
</p>
<p align="center">
  <a href="https://github.com/xieryzen/CrFish/releases/download/v2.0.1/CrFish-2.0.1-Java.zip"><img src="docs/media/java.svg" width="23%" alt="Unduh ZIP Java"></a>
  <a href="https://github.com/xieryzen/CrFish/releases/download/v2.0.1/CrFish-2.0.1-Crossplay.zip"><img src="docs/media/crossplay.svg" width="23%" alt="Unduh ZIP Crossplay"></a>
  &nbsp;
  <a href="docs/PANDUAN.md"><img src="docs/media/guide.svg" width="23%" alt="Panduan lengkap"></a>
  &nbsp;
  <a href="https://github.com/xieryzen/CrFish/releases/tag/v2.0.1"><img src="docs/media/notes.svg" width="23%" alt="Catatan rilis"></a>
</p>

<p align="center"><strong>40 spesies &nbsp; · &nbsp; 30 joran &nbsp; · &nbsp; 6 mutasi &nbsp; · &nbsp; 12 tema waktu dan cuaca</strong></p>
<p align="center"><a href="#instalasi">Instalasi</a> &nbsp; / &nbsp; <a href="#bermain">Bermain</a> &nbsp; / &nbsp; <a href="#perintah">Perintah</a> &nbsp; / &nbsp; <a href="#konfigurasi">Konfigurasi</a> &nbsp; / &nbsp; <a href="RODS.md">Katalog joran</a></p>

> [!IMPORTANT]
> **v2.0.1** untuk Paper 1.21.11 dengan Java 21. JAR dikompilasi memakai definisi API lokal. Pengujian langsung di Paper, klien Java, dan Geyser masih diperlukan.

## Perbaikan GUI · 2.0.1

| Area | Perubahan |
| --- | --- |
| Joran | Klik **Back** atau **BUY** di sepanjang tombol baris kelima. Jika saldo kurang atau tas penuh, pilihan joran tetap terbuka. |
| Menu dan toko | Klik kiri dan kanan didukung. Klik berulang saat aksi masih diproses diabaikan. |
| Perks dan Autosell | Klik ikon atau label di bawahnya untuk memilih opsi. |
| Pengaturan | Tombol statistik membuka profil. Klik di area kosong panel admin tidak lagi menutup menu. |

## Pembaruan otomatis

**Dari v2.0.0** cukup perbarui JAR. Pack tetap sama. Jika pembaruan otomatis aktif, tunggu log konfirmasi unduhan lalu restart Paper. Untuk pemasangan manual, matikan server, cadangkan data dan ganti JAR lama. Pastikan hanya ada satu JAR CrFish aktif dan tidak ada pembaruan duplikat di folder update.

**Dari alpha ke 2.0.1** pasang sekali secara manual saat server mati. Cadangkan folder dan pack lama. Ganti JAR dan pack sekaligus. Jangan hapus folder `plugins/CrFish`.

**Mulai 2.0.0** CrFish memeriksa GitHub Latest satu menit setelah startup lalu setiap 6 jam. Hanya tag stabil `vX.Y.Z` yang lebih tinggi dengan JAR dan `SHA256SUMS.txt` yang sesuai akan diproses. Mode ini mempercayai penerbit repositori GitHub. SHA-256 memeriksa integritas unduhan.

- CrFish mencadangkan JAR ke `plugins/CrFish/backups/` lalu menaruh penggantinya di `plugins/update/` dengan nama file saat ini. Paper mengganti JAR saat restart berikutnya. Nama file dapat tetap sama. Cek versi di log startup.
- Nilai YAML dan daftar lama dipertahankan. CrFish menambah file dan kunci yang belum ada serta menyimpan salinan sebelum menulis ulang YAML. Format atau komentar bisa berubah. Data pemain tetap di lokasi semula.
- Pack Java bawaan diperbarui dari JAR jika cocok dengan salinan yang dikelola. Pack kustom dan URL CDN perlu disesuaikan sendiri. Simpan cadangan dunia dan data pemain secara terpisah.
- Edit `plugins/CrFish/updates.yml` dan restart. Gunakan `enabled: false` untuk menghentikan pemeriksaan, `interval-hours: 6` untuk jadwal (1–168 jam), atau `manage-pack: false` untuk mengelola pack sendiri. Jika pembaruan sudah menunggu, pindahkan JAR CrFish dari folder update sebelum restart untuk membatalkannya.
- Untuk kembali ke versi sebelumnya, matikan server, pindahkan JAR aktif, pulihkan salinan `.jar.bak` sebagai `.jar` beserta pack dan konfigurasi yang sesuai, nonaktifkan update, lalu nyalakan server. Pastikan hanya satu JAR CrFish aktif.

**[Panduan upgrade, saldo dan tempo](docs/MARKET.md)** · Tiga halaman pasar menampilkan 13, 14 dan 13 ikan. Setiap tombol menu utama bisa diklik dari ikon sampai ujung tulisan.

<p align="center"><img src="docs/media/journey.png" width="36%" alt="Menu kios CrFish"> &nbsp; <img src="docs/media/reel.gif" width="55%" alt="Simulasi dua ronde memancing"></p>

Empat target diacak setiap fase. Kecepatan berubah setelah tarikan berhasil. Jika zona hijau terlewat, tunggu putaran berikutnya. Sesuaikan waktunya di `fishing/reel.yml`.

## Marin & Economy

Di `shop/currency.yml`, pilih `mode: VAULT` untuk memakai uang server langsung dengan Vault dan penyedia Economy. Mode bawaan `COINS` menyimpan koin terpisah dan mendukung perintah di bawah.


Klik Marin untuk membuka menu 54 slot yang sama dengan `/fish` setelah sapaan. Klik lagi untuk melewati waktu tunggu. Di Java, perbarui **JAR dan pack** bersamaan. Saat kail dilempar, tampilan orang ketiga memakai joran bawaan untuk menyelaraskan tali. Model 3D tetap tampil dalam sudut pandang orang pertama.

**Beri koin** dengan `/fish coin give LikaLiku 1000`. Ganti nama contoh dengan nama pemain yang sedang online. Dari konsol, hilangkan garis miring.

**[Aktifkan penukaran lewat Vault](docs/PANDUAN.md#ekonomi)** · Opsional, satu arah, nonaktif secara bawaan. Kurs awal 100 koin untuk 1 unit saldo server. Pembayaran baru diuji lewat simulasi.

## Living Oceans

**[Panduan 12 event dan panel admin](docs/OCEANS.md)** · [JAR](https://github.com/xieryzen/CrFish/releases/download/v2.0.1/CrFish-2.0.1.jar) · [Java Pack](https://github.com/xieryzen/CrFish/releases/download/v2.0.1/CrFish-2.0.1-Java-Pack.zip)

Marin menunggu penempatan admin pada instalasi baru. Lokasi lama tetap tersimpan sampai admin memakai `/fish npc remove`. Event berjalan otomatis per dunia. Atur mode AUTO, MANUAL atau DISABLED melalui panel.

## Bermain

Buka `/fish` untuk memilih joran, membeli umpan, atau melihat koleksi. Klik kanan untuk melempar. Saat indikator masuk zona hijau, tekan **Space** atau **klik kanan**. Empat tarikan berhasil menyelesaikan satu fase.

| Di dermaga | Di perairan | Setelah menangkap ikan |
| --- | --- | --- |
| Temui Marin untuk misi harian dan panduan. | Pilih umpan sesuai petunjuk Dex. Tanpa umpan, hanya Bronze yang muncul. | Catat rekor berat, simpan ikan di tas, atau jual per kilogram. |
| Tingkatkan mastery joran dan pilih rune mulai level 5. | Hadapi boss tiga fase bersama hingga tiga pemain pendamping. | Pajang spesies yang sudah ditemukan selama 30 detik dalam mode Trophy atau Aquarium. |

### Saat pelampung bercahaya

Peringatan muncul sebelum tangkapan langka. Setelah berhasil, model ikan berputar di tengah pilar cahaya. Tier tersimpan dari versi sebelumnya tetap berlaku.

| Tier tangkapan | Efek | Ciri visual |
| --- | --- | --- |
| Platinum | Legendary | Pilar emas dan lingkaran partikel |
| Mythical | Mythic | Kilatan merah di sekitar ikan |
| Mythical dengan undian Divine | Divine | Cahaya putih keemasan dan bintang |

<details>
<summary><strong>Mutasi, harga jual, dan event dunia</strong></summary>

Harga jual mengikuti berat dan harga pasar per jam. Golden memberi pengali ×2, Crystal ×3, Frozen ×4, Shadow ×5, dan Celestial ×10. Shiny memakai harga dasar dengan efek visual khusus.

- **Rainbow Tide** meningkatkan peluang mutasi setelah hujan.
- **Thunder Hunt** dan **Aurora Night** membuka varian Stormborn dan Aurora.
- **Blood Moon** menaikkan bobot Mythical. **Abyss Awakening** meningkatkan peluang boss.
- **Golden Hour** menaikkan harga jual menjadi ×1,5.

</details>

## Instalasi

**Pilih satu ZIP.** Keduanya siap diekstrak di Pterodactyl atau VPS. JAR yang sama mendeteksi pemain Bedrock lewat Geyser atau Floodgate. Setiap ZIP menyertakan panduan sesuai pilihan.

| Server | Paket | Port tambahan dengan pack bawaan |
| --- | --- | --- |
| Java saja | [Java](https://github.com/xieryzen/CrFish/releases/download/v2.0.1/CrFish-2.0.1-Java.zip) | **1** untuk CrFish |
| Java + Bedrock sudah aktif | [Crossplay](https://github.com/xieryzen/CrFish/releases/download/v2.0.1/CrFish-2.0.1-Crossplay.zip) | **1** untuk CrFish |
| Menambahkan Bedrock pada server Java | [Crossplay](https://github.com/xieryzen/CrFish/releases/download/v2.0.1/CrFish-2.0.1-Crossplay.zip) | **2** untuk CrFish dan Geyser di mesin yang sama |

> [!IMPORTANT]
> **CrFish memakai satu port TCP tambahan** untuk pack Java, default `8127`. Jika port ini sudah dialokasikan, gunakan kembali. URL HTTPS eksternal menghilangkan kebutuhan port pack lokal. Geyser NetherNet memakai nomor port terpisah, contoh `19132/TCP + UDP`. Paket Crossplay tidak menyertakan Geyser, Floodgate atau ViaVersion.

1. Matikan server, cadangkan data dan keluarkan JAR CrFish lama dari `plugins/`.
2. Upload **satu** ZIP ke `/home/container` lalu pilih **Unarchive**. Di VPS ekstrak di folder server. Biarkan ZIP pack di dalam folder plugin.
3. Buka [panduan port, firewall dan Geyser](docs/INSTALASI.md). Sesuaikan `plugins/CrFish/pack/delivery.yml` dengan allocation hosting. Restart penuh.
4. Terima pack di Java dan jalankan `/fish`. Gunakan `/fish npc spawn` untuk menempatkan Marin.

[Source + pack](https://github.com/xieryzen/CrFish/releases/download/v2.0.1/CrFish-2.0.1-Source.zip) · [SHA256SUMS](https://github.com/xieryzen/CrFish/releases/download/v2.0.1/SHA256SUMS.txt)

## Perintah

Ketik **`/fish help`** untuk membuka panduan sesuai akses. Klik nomor halaman untuk berpindah kategori atau klik perintah untuk menyalinnya ke kolom chat. Kamu bisa mengeditnya sebelum menekan Enter.

| Akses | Tampilan bantuan |
| --- | --- |
| Tanpa izin CrFish | Bantuan umum dan daftar izin |
| `crfish.use` | Menu, memancing, dan dialog Marin |
| `crfish.use` + `crfish.sell` | Semua pilihan jual, termasuk melalui Marin |
| `crfish.npc`, `crfish.give`, atau `crfish.reload` | Hanya baris pengelolaan yang diizinkan |
| OP atau `crfish.admin` | Seluruh kategori, termasuk panel admin dan demo efek |

**`/fish help perms`** menampilkan izin CrFish. Gunakan **`/fish help 2`** untuk langsung ke halaman kedua jika tersedia. Saran Tab mengikuti filter yang sama.


| Perintah pemain | Fungsi | Izin |
| --- | --- | --- |
| `/fish balance` | Lihat koin sendiri | `crfish.use` |
| `/fish convert <jumlah>` | Cek kurs sebelum menukar | `crfish.use` + `crfish.convert` |
| `/fish convert <jumlah> confirm` | Konfirmasi dalam 30 detik | `crfish.use` + `crfish.convert` |
| `/fish` | Buka menu utama | `crfish.use` |
| `/fish shop` · `/fish rods` | Buka pasar atau katalog joran | `crfish.use` |
| `/fish sell hand` | Jual satu stack di tangan utama | `crfish.sell` |
| `/fish sell inv` | Pilih ikan lewat menu jual | `crfish.sell` |
| `/fish sell all` | Jual ikan CrFish di inventaris dan tangan kedua | `crfish.sell` |
| `/fish events` | Prakiraan dan riwayat | `crfish.use` |
| `/fish pack` | Minta ulang resource pack | `crfish.use` |

<details>
<summary><strong>Perintah admin dan izin Autosell</strong></summary>

| Perintah | Fungsi | Izin |
| --- | --- | --- |
| `/fish coin check <pemain>` | Cek koin pemain online | `crfish.coin.admin` |
| `/fish coin give <pemain> <jumlah>` | Tambah koin | `crfish.coin.admin` |
| `/fish coin take <pemain> <jumlah>` | Kurangi koin | `crfish.coin.admin` |
| `/fish coin set <pemain> <jumlah>` | Tetapkan saldo koin | `crfish.coin.admin` |
| `/fish admin` | Panel konfigurasi dan event | `crfish.admin` |
| `/fish npc spawn` · `move` · `here` | Tempatkan atau pindahkan Marin | `crfish.npc` |
| `/fish npc status` · `tp` · `remove` | Cek, kunjungi atau hapus Marin | `crfish.npc` |
| `/fish give Xiero shark 1` | Berikan item uji | `crfish.give` |
| `/fish fx legendary` · `mythic` · `divine` | Tampilkan efek tangkapan | `crfish.admin` |
| `/fish reload` | Muat ulang pengaturan | `crfish.reload` |

Autosell hanya menjual saldo virtual **Fish Meat**. Interval standar lima menit. Interval dua dan satu menit memerlukan `crfish.auto.2` dan `crfish.auto.1`.

</details>

## Konfigurasi

Semua jalur berikut berada di `plugins/CrFish/`. File baru dibuat saat server menyala.

| Berkas | Pengaturan |
| --- | --- |
| `events/` | Mode, jadwal, cuaca, bonus dan notifikasi |
| `config.yml` | Bahasa utama, termasuk `en` dan `id` |
| `journey/modules.yml` | Fitur aktif. Kosongkan tas sebelum mematikan Backpack. |
| `journey/effects.yml` | Pilar cahaya, partikel, suara dan pengumuman |
| `journey/gameplay.yml` | Peluang, EXP, hadiah, dan interval turnamen |
| `fishing/` · `shop/` · `npc/` | Katalog, harga, tampilan dan dialog Marin |

<details>
<summary><strong>Build dan pengujian lokal</strong></summary>

Unduh [arsip source beserta pack](https://github.com/xieryzen/CrFish/releases/download/v2.0.1/CrFish-2.0.1-Source.zip). Ekstrak, lalu jalankan dengan JDK 21 dan Maven.

```bash
mvn clean package
bash test.sh "$PWD/CrFish-Pack.zip"
```

Build ini melewati 19 tes lokal dan pemeriksaan bytecode 41 class. Pengujian simulasi mencakup demo, klaim hadiah, tahapan boss, dan navigasi menu. Periksa kembali posisi tali, penyimpanan tas setelah restart, tampilan pack, dan performa dengan beberapa pemain sebelum dipakai di server utama.

</details>

<p align="center"><sub>CrFish &nbsp; / &nbsp; Xiero &nbsp; · &nbsp; <a href="docs/PANDUAN.md">Panduan lengkap</a> &nbsp; · &nbsp; <a href="https://github.com/xieryzen/CrFish/releases">Arsip rilis</a></sub></p>
