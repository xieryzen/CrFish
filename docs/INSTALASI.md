# CrFish · Panduan instalasi Java dan Crossplay

**Paper 1.21.11 · Java 21 · Rilis 2.0.1**  |  [Rilis resmi](https://github.com/xieryzen/CrFish/releases/tag/v2.0.1)

> **CrFish memakai 1 port tambahan secara bawaan.** Port `8127/TCP` melayani unduhan resource pack Java. Pemain tetap masuk lewat port game. Nomor dari hosting boleh berbeda.

## 01　Pilih instalasi

[Unduh Java](https://github.com/xieryzen/CrFish/releases/download/v2.0.1/CrFish-2.0.1-Java.zip) · [Unduh Crossplay](https://github.com/xieryzen/CrFish/releases/download/v2.0.1/CrFish-2.0.1-Crossplay.zip)

Kedua ZIP berisi JAR dan pack yang sama. Perbedaannya ada pada panduan pemasangan. Gunakan satu paket saja.

| Kondisi awal | Tambahan dengan pack bawaan | Tambahan dengan pack HTTPS |
| --- | --- | --- |
| Java saja | 1 port CrFish | 0 |
| Java + Bedrock sudah bisa masuk | 1 port CrFish | 0 |
| Java mau ditambah Bedrock di mesin yang sama | 2 port, untuk CrFish dan Geyser | 1 port Geyser |

Hitungan di atas mengasumsikan port game Java sudah aktif dan CrFish baru dipasang. Saat memperbarui CrFish, gunakan kembali port pack yang sudah dialokasikan. Satu nomor port Geyser bisa memakai dua protokol.

| Layanan | Contoh | Pemakai |
| --- | --- | --- |
| Paper | `25565/TCP` | Pemain Java |
| HTTP CrFish | `8127/TCP` | Unduhan pack Java |
| Geyser NetherNet | `19132/TCP + UDP` | Pemain Bedrock |

Gunakan nomor berbeda untuk ketiga layanan. Jika Geyser menggunakan transport RakNet lama, ikuti kebutuhan UDP versi tersebut. Jika Geyser berjalan di proxy, buka port Bedrock di proxy saja.

## 02　Pasang CrFish

1. Matikan server dan cadangkan folder `plugins/CrFish/`, JAR lama serta data pemain. Pindahkan JAR CrFish lama ke luar `plugins/`.
2. Pilih **satu** arsip. Di Pterodactyl unggah ke `/home/container/` lalu pilih **Unarchive**. Di VPS ekstrak di folder yang berisi `server.properties`. Biarkan `plugins/CrFish/pack/CrFish-Pack.zip` tetap berupa ZIP.
3. Jalankan sekali agar konfigurasi dibuat, lalu matikan server. Untuk pembaruan, konfigurasi lama tetap digunakan. Dua paket memakai JAR yang sama dengan deteksi otomatis. Pilihan paket tidak mengubah siapa yang boleh masuk ke server.
4. Siapkan port atau URL HTTPS di bawah, lalu restart penuh. Perubahan port perlu restart.

> **Upgrade dari v2.0.0** — Cukup ganti JAR. Pack dan URL eksternal tetap sama. Masuk ulang dan cek apakah klik Marin membuka menu yang sama dengan `/fish`. Penukaran koin opsional. Lihat bagian Ekonomi di PANDUAN.md.

## 03　Atur pengiriman pack Java

### Hosting atau Pterodactyl

Buka **Server → Network → Allocations**. Jika belum ada port kosong, buat allocation tambahan atau minta penyedia hosting menambahkannya. Jangan mengganti port utama. Misalnya panel memberi `19082`, gunakan angka itu sebagai `port` di `plugins/CrFish/pack/delivery.yml`.

```yaml
enabled: true
port: 19082
public-host: auto
public-port: 0
external-url: ''
required: false
```

`public-port: 0` mengikuti nilai `port`. Jika memakai SRV, proxy, atau domain yang mengarah ke mesin berbeda, isi `public-host` dengan IP publik atau DNS node pack tanpa skema dan tanpa nomor port. Jika port publik 19082 diteruskan ke port internal 8127, isi `port: 8127` dan `public-port: 19082`.

**Contoh pesan ke hosting**

> Tolong tambahkan 1 allocation TCP kosong untuk HTTP resource pack CrFish. Port utama Minecraft tetap. Mohon infokan nomor port dan alamat node yang dapat diakses pemain.

### VPS, Docker, atau server di rumah

- **VPS langsung** — izinkan koneksi masuk ke port TCP pack di firewall OS dan firewall provider. Jika tersedia UFW aktif dan port yang dipilih 8127, contoh perintahnya `sudo ufw allow 8127/tcp`.
- **Docker mandiri** — publikasikan port yang sama, misalnya `8127:8127/tcp`. Untuk Wings, gunakan allocation panel.
- **Router/NAT** — teruskan port publik ke IP LAN server dan port internal yang sesuai. Jika CGNAT menghalangi akses, gunakan HTTPS untuk pack.

### Tanpa port tambahan CrFish

Unggah ZIP pack Java yang identik ke layanan HTTPS yang memberi tautan unduh langsung. Isi `external-url` dengan URL ZIP tersebut dan pertahankan `enabled: true`. CrFish tidak menjalankan HTTP lokal dalam mode ini. Simpan ZIP lokal karena dipakai untuk pemeriksaan hash. Setiap pembaruan pack harus disalin juga ke host HTTPS.

## 04　Crossplay di Paper

**Jika pemain Bedrock sudah bisa masuk**, gunakan Geyser yang ada. Jangan memasang salinan kedua atau meminta allocation Geyser lagi.

Untuk server Java yang baru menambah Bedrock, paket ini memerlukan plugin pihak ketiga terpisah. Pilih build yang mendukung server dan klien kamu.

1. Pasang [Geyser-Spigot dan Floodgate-Spigot](https://geysermc.org/download/) serta [ViaVersion](https://viaversion.com/) untuk kompatibilitas protokol Paper 1.21.11 dengan Geyser terkini. Jalankan sekali lalu matikan server.
2. Untuk NetherNet, minta **satu nomor port lain yang tersedia di TCP dan UDP**. Misalnya 19132. Di VPS buka kedua protokol di firewall dan NAT jika ada. Docker mandiri perlu `19132:19132/tcp` dan `19132:19132/udp`.
3. Edit bagian yang sudah ada di `plugins/Geyser-Spigot/config.yml`. Contoh untuk versi Geyser yang mendukung NetherNet dan klien yang kompatibel. Gunakan port dari panel.
   
   ```yaml
   bedrock:
     port: 19132
     transport: nethernet
   ```
4. Jika menggunakan Floodgate, ubah nilai `auth-type` yang sudah ada di konfigurasi Geyser menjadi `floodgate`. Pertahankan pengaturan lain. Untuk Velocity atau BungeeCord, ikuti [panduan proxy](https://geysermc.org/wiki/geyser/setup/) dan pastikan API Floodgate tersedia di Paper agar deteksi pemain dapat bekerja.
5. Restart. Uji akun Bedrock melalui port Geyser dari jaringan luar. CrFish memakai antarmuka sederhana untuk Bedrock yang terdeteksi. Pack Java hanya dikirim ke pemain Java.

[Panduan Geyser](https://geysermc.org/wiki/geyser/setup/) · [Port dan allocation](https://geysermc.org/wiki/geyser/port-forwarding/) · [Floodgate](https://geysermc.org/wiki/floodgate/setup/)

## Pembaruan otomatis

**Dari v2.0.0** cukup perbarui JAR. Pack tetap sama. Jika pembaruan otomatis aktif, tunggu log konfirmasi unduhan lalu restart Paper. Untuk pemasangan manual, matikan server, cadangkan data dan ganti JAR lama. Pastikan hanya ada satu JAR CrFish aktif dan tidak ada pembaruan duplikat di folder update.

**Dari alpha ke 2.0.1** pasang sekali secara manual saat server mati. Cadangkan folder dan pack lama. Ganti JAR dan pack sekaligus. Jangan hapus folder `plugins/CrFish`.

**Mulai 2.0.0** CrFish memeriksa GitHub Latest satu menit setelah startup lalu setiap 6 jam. Hanya tag stabil `vX.Y.Z` yang lebih tinggi dengan JAR dan `SHA256SUMS.txt` yang sesuai akan diproses. Mode ini mempercayai penerbit repositori GitHub. SHA-256 memeriksa integritas unduhan.

- CrFish mencadangkan JAR ke `plugins/CrFish/backups/` lalu menaruh penggantinya di `plugins/update/` dengan nama file saat ini. Paper mengganti JAR saat restart berikutnya. Nama file dapat tetap sama. Cek versi di log startup.
- Nilai YAML dan daftar lama dipertahankan. CrFish menambah file dan kunci yang belum ada serta menyimpan salinan sebelum menulis ulang YAML. Format atau komentar bisa berubah. Data pemain tetap di lokasi semula.
- Pack Java bawaan diperbarui dari JAR jika cocok dengan salinan yang dikelola. Pack kustom dan URL CDN perlu disesuaikan sendiri. Simpan cadangan dunia dan data pemain secara terpisah.
- Edit `plugins/CrFish/updates.yml` dan restart. Gunakan `enabled: false` untuk menghentikan pemeriksaan, `interval-hours: 6` untuk jadwal (1–168 jam), atau `manage-pack: false` untuk mengelola pack sendiri. Jika pembaruan sudah menunggu, pindahkan JAR CrFish dari folder update sebelum restart untuk membatalkannya.
- Untuk kembali ke versi sebelumnya, matikan server, pindahkan JAR aktif, pulihkan salinan `.jar.bak` sebagai `.jar` beserta pack dan konfigurasi yang sesuai, nonaktifkan update, lalu nyalakan server. Pastikan hanya satu JAR CrFish aktif.

## Cek setelah restart

- **Console** — cari `CrFish pack HTTP listening on TCP` dan nomor yang dialokasikan, atau `CrFish HTTPS pack enabled`.
- **Java** — masuk dari jaringan luar, terima pack dan buka `/fish`. Jika tampilan sederhana, periksa alamat publik, izin unduh pack, firewall, dan URL. Coba `/fish pack`.
- **Port bentrok** — jika muncul `Java pack disabled (basic UI)`, cek detail log. Pastikan port bebas, ZIP pack ada dan valid.
- **Marin** — jalankan `/fish npc spawn` di lokasi pilihan. Lokasi lama tetap dipakai sampai `/fish npc remove`.

[Perintah dan gameplay](https://github.com/xieryzen/CrFish/blob/v2.0.1/docs/PANDUAN.md) · [Event dan panel admin](https://github.com/xieryzen/CrFish/blob/v2.0.1/docs/OCEANS.md)
