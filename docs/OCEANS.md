# Living Oceans · Panduan admin

## Marin

Instalasi baru tidak membuat NPC. Berdiri di tempat yang aman, hadap ke arah yang diinginkan lalu ketik `/fish npc spawn`. Gunakan `/fish npc move` untuk memindahkan, `/fish npc tp` untuk berkunjung, dan `/fish npc status` untuk melihat koordinat. `/fish npc here` tetap tersedia sebagai pintasan lama. Semua memerlukan `crfish.npc` atau `crfish.admin`.

Server lama tetap membaca `data/marin-paper.yml`. Versi sebelumnya tidak membedakan lokasi otomatis dan manual. Untuk menonaktifkannya, gunakan `/fish npc remove` sekali. Lokasi ikut dihapus. Opsi lama `auto-place` diabaikan. NPC dari Citizens tetap dikelola terpisah.

## Event per dunia

Buka `/fish admin` dengan `crfish.admin`. Pilih **Events** lalu satu ikon untuk mengubah mode atau pengali dan memulai atau menghentikan event di dunia saat ini. Perubahan konfigurasi berlaku global. Pilihan Gameplay mencakup kontrol, harga Fish Meat, bobot kelangkaan, pasar, turnamen, partikel, dan bantuan tarik. Pengaturan bahasa, kontrol dan bobot memuat ulang konfigurasi dan menutup menu.

Pemain dengan `crfish.use` dapat melihat `/fish events` atau membuka Profil → Living Oceans. Buka ulang untuk memperbarui prakiraan dan riwayat. Boss bar menampilkan waktu tersisa.

| Mode | Pemicu |
| --- | --- |
| AUTO | Perubahan cuaca, waktu Minecraft, undian berkala, atau admin |
| MANUAL | Admin melalui GUI |
| DISABLED | Dimatikan |

Mode paling ketat antara global dan event individu berlaku. `journey/modules.yml` harus mengaktifkan events. Dunia kosong menjeda waktu. Data disimpan setiap 30 detik dan saat plugin berhenti. Satu dunia hanya punya satu event atau hitung mundur. Perubahan cuaca selama event berlangsung tidak mengantre. Cuaca dunia tidak diubah. Admin dapat melewati cooldown dan hitung mundur.

| Pemicu | Event | Efek bawaan |
| --- | --- | --- |
| Hujan | Rain Blessing | Bobot Gold ke atas ×1,5 |
| Petir | Thunder Hunt | Bobot Diamond ke atas ×2 |
| Hujan reda | Rainbow Tide | Peluang mutasi ×2 |
| Senja | Golden Hour | Jual ×1,5 |
| Malam bergantian | Blood Moon / Aurora Night | Bobot Mythical ×2 / peluang Divine ×2 dan mutasi ×1,5 |
| Undian | Lucky Tide | Bobot Gold ke atas ×2 |
| Undian | Market Rush | Jual ×2 |
| Undian | Fishing Frenzy | XP joran ×2 |
| Undian | Treasure Surge | Peluang harta ×3 |
| Undian | Abyss Awakening | Peluang boss ×5 |
| Undian | Celestial Blessing | Semua bonus event ×2, tanpa pengalian ulang untuk tier yang sama |

Bonus jual memakai waktu transaksi. Bonus tangkapan memakai event saat ikan menggigit. Bobot mengubah peluang relatif dalam kumpulan umpan. Tanpa umpan tetap Bronze. Setiap lima tangkapan berumpan di bawah Diamond menambah 10 poin persentase peluang undian ulang, maksimal 60. Diamond ke atas mereset hitungan saat memakai umpan. Bantuan Auto-Fish berhenti setiap tangkapan kelima sampai pemain menarik manual.

## File di plugins/CrFish/events/

- `settings.yml` mengatur mode, pity, anti-afk dan performa. AUTO mengurangi partikel cincin di bawah 18 TPS.
- `scheduler.yml` mengatur minimal satu pemain, undian setiap 30–90 menit, durasi 5–15 menit, jeda 60 menit per jenis, dan hitung mundur 60 detik.
- `weather.yml` dan `special.yml` mengatur mode serta pengali. Gunakan titik untuk desimal. Weight 0 mengeluarkan event dari undian.
- `multipliers.yml` membatasi bonus event ×3 dan boss ×5.
- `announcements.yml` mengatur judul, suara, partikel, boss bar dan hitung mundur.

Setelah mengedit YAML gunakan `/fish reload`. Timer yang berjalan memakai durasi awal. Jangan mengedit `data/oceans.yml` saat server aktif.
