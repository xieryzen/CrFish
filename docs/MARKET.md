# CrFish 2.0.1 · Market
**Xiero · Paper 1.21.11 · Java 21**

## Update

**Dari v2.0.0** cukup perbarui JAR. Pack tetap sama. Jika pembaruan otomatis aktif, tunggu log konfirmasi unduhan lalu restart Paper. Untuk pemasangan manual, matikan server, cadangkan data dan ganti JAR lama. Pastikan hanya ada satu JAR CrFish aktif dan tidak ada pembaruan duplikat di folder update.

### Dari versi alpha
1. Stop server. Cadangkan data pemain, JAR dan plugins/CrFish. Pindahkan JAR CrFish lama ke luar plugins.
2. Upload ZIP Pterodactyl ke /home/container dan pilih Unarchive. Pastikan hanya satu JAR CrFish. Timpa pack lama dan biarkan plugins/CrFish/pack/CrFish-Pack.zip berupa ZIP.
3. Jika memakai CDN, unggah pack baru, ganti external-url di pack/delivery.yml lalu restart. Jika memakai host bawaan, buka port TCP sesuai pengaturan (bawaan 8127).
4. Masuk ulang, terima pack Java. Coba /fish dan klik tulisan Buy, Sell, Rods. Tampilan sederhana tetap tersedia untuk Bedrock atau tanpa pack.
5. Coba di server uji. Jika perlu rollback, pulihkan JAR dan pack lama bersama.

## Pembaruan otomatis

**Dari v2.0.0** cukup perbarui JAR. Pack tetap sama. Jika pembaruan otomatis aktif, tunggu log konfirmasi unduhan lalu restart Paper. Untuk pemasangan manual, matikan server, cadangkan data dan ganti JAR lama. Pastikan hanya ada satu JAR CrFish aktif dan tidak ada pembaruan duplikat di folder update.

**Dari alpha ke 2.0.1** pasang sekali secara manual saat server mati. Cadangkan folder dan pack lama. Ganti JAR dan pack sekaligus. Jangan hapus folder `plugins/CrFish`.

**Mulai 2.0.0** CrFish memeriksa GitHub Latest satu menit setelah startup lalu setiap 6 jam. Hanya tag stabil `vX.Y.Z` yang lebih tinggi dengan JAR dan `SHA256SUMS.txt` yang sesuai akan diproses. Mode ini mempercayai penerbit repositori GitHub. SHA-256 memeriksa integritas unduhan.

- CrFish mencadangkan JAR ke `plugins/CrFish/backups/` lalu menaruh penggantinya di `plugins/update/` dengan nama file saat ini. Paper mengganti JAR saat restart berikutnya. Nama file dapat tetap sama. Cek versi di log startup.
- Nilai YAML dan daftar lama dipertahankan. CrFish menambah file dan kunci yang belum ada serta menyimpan salinan sebelum menulis ulang YAML. Format atau komentar bisa berubah. Data pemain tetap di lokasi semula.
- Pack Java bawaan diperbarui dari JAR jika cocok dengan salinan yang dikelola. Pack kustom dan URL CDN perlu disesuaikan sendiri. Simpan cadangan dunia dan data pemain secara terpisah.
- Edit `plugins/CrFish/updates.yml` dan restart. Gunakan `enabled: false` untuk menghentikan pemeriksaan, `interval-hours: 6` untuk jadwal (1–168 jam), atau `manage-pack: false` untuk mengelola pack sendiri. Jika pembaruan sudah menunggu, pindahkan JAR CrFish dari folder update sebelum restart untuk membatalkannya.
- Untuk kembali ke versi sebelumnya, matikan server, pindahkan JAR aktif, pulihkan salinan `.jar.bak` sebagai `.jar` beserta pack dan konfigurasi yang sesuai, nonaktifkan update, lalu nyalakan server. Pastikan hanya satu JAR CrFish aktif.

## Empat tarikan
Tekan klik kanan atau Space ketika jarum masuk busur hijau. Satu titik ditampilkan setiap kali. Setiap fase memiliki empat posisi berbeda dan kecepatan berubah setiap berhasil menarik. Jika terlewat, tunggu putaran berikutnya. Progres tetap tersimpan selama fase aktif.
Di plugins/CrFish/fishing/reel.yml, min-period-ticks dan max-period-ticks bernilai 64 dan 80. Lebih besar berarti lebih lambat. Nilai rotations dikalikan waktu putaran paling lambat untuk batas dasar satu fase. Bawaan 5 × 80 tick, sekitar 20 detik pada 20 TPS. Sesudah mengubah pengaturan jalankan /fish reload dan mulai ronde baru.

## Saldo
Konfigurasi dibuat setelah startup pertama. Pilih satu mode di plugins/CrFish/shop/currency.yml.
- mode: COINS memakai koin lama. Admin bisa menjalankan /fish coin give NamaPemain 1000 saat pemain online dengan izin crfish.coin.admin.
- mode: VAULT langsung memakai uang server untuk umpan, joran, penjualan dan hadiah. Pasang Vault dan Economy seperti EssentialsX. Restart setelah pemasangan. Uji dengan /fish balance dan /balance. Harga 100 berarti 100 unit saldo. Tampilan CrFish membulatkan ke bawah, pecahan saldo tetap di penyedia. Perintah coin dan convert dinonaktifkan. Dengan EssentialsX gunakan /eco give NamaPemain 1000 sesuai izin admin.
- Saldo internal tidak dipindahkan. Cek harga sebelum beralih. Tanpa penyedia aktif, transaksi Vault diblokir. Bila ada file data/vault/<UUID>.pending periksa log, saldo dan inventori sebelum mengarsipkan file saat server mati. Jangan bayar dua kali.

## Harga
Di plugins/CrFish, edit shop/buy.yml untuk umpan, shop/sell.yml untuk harga dasar per kg, dan fishing/rods.yml bagian price untuk joran. Jalankan /fish reload.

Uji lokal menggunakan definisi API pengganti. Belum divalidasi di Paper, Modrinth atau EssentialsX asli. Tema berasal dari CustomFishing Market GUI yang dikirim pengguna.
