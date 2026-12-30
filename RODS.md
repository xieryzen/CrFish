# CrFish · 30 joran & aura

Buka `/fish rods` dengan izin `crfish.use`. Pilih joran lalu klik zamrud untuk konfirmasi. Siapkan satu slot kosong. Tanda **• S** menunjukkan koleksi Soundings. OP dapat memberikan satu joran dengan `/fish give Xiero jade_sovereign`.

Pegang di tangan utama. Aura muncul di sekitar pemain, saat melempar, di kail selama minigame, dan saat berhasil. Pertahankan joran yang sama sampai selesai.

- **Speed** mengurangi waktu tunggu dasar hingga ikan mendekat.
- **Luck** memberi peluang mengundi tier dua kali dan mengambil hasil tertinggi.
- **Rare** menaikkan bobot relatif Diamond, Platinum, dan Mythical yang tersedia untuk umpan itu. Bonus 45% mengubah bobot 100 menjadi 145 sebelum pengundian.
- **Size** memberi peluang mengundi panjang dua kali dan memilih yang lebih besar. Rentang tetap 15–100 cm.
- **Tanpa umpan** hanya Bronze. Speed dan Size tetap berlaku.

Atur harga, bonus, warna RGB, dan pola 0–29 di `plugins/CrFish/fishing/rods.yml`. Pertahankan semua 30 ID dan model. Set `aura-enabled: false` untuk mematikan partikel tanpa mengubah bonus. Jalankan `/fish reload` dan lempar ulang setelah perubahan. Beli ulang atau gunakan give untuk menyegarkan teks pada item lama.

| ID | Tier | Coins | Speed | Luck | Rare | Size | Aura |
|---|---|---:|---:|---:|---:|---:|---|
| `tidewood_explorer` | Normal | 350 | 4% | 2% | 3% | 1% | Drift |
| `tidewood_explorer_soundings` | Normal | 450 | 3% | 4% | 2% | 2% | Ripple |
| `coral_reef` | Normal | 700 | 5% | 3% | 6% | 2% | Bloom |
| `coral_reef_soundings` | Normal | 900 | 4% | 5% | 4% | 4% | Lotus |
| `mossbrook` | Normal | 1200 | 5% | 4% | 4% | 6% | Leaf |
| `mossbrook_soundings` | Normal | 1600 | 7% | 4% | 5% | 3% | Fern |
| `froststream` | Normal | 2100 | 9% | 4% | 8% | 2% | Glacier |
| `froststream_soundings` | Normal | 2600 | 6% | 6% | 7% | 5% | Snowfall |
| `duneskipper` | Normal | 3200 | 11% | 3% | 6% | 4% | Mirage |
| `duneskipper_soundings` | Normal | 3800 | 10% | 6% | 5% | 4% | Sandstorm |
| `moonlit_current` | Normal | 4600 | 7% | 8% | 13% | 3% | Crescent |
| `moonlit_current_soundings` | Normal | 5500 | 6% | 9% | 15% | 3% | Eclipse |
| `lavastone_angler` | Normal | 6500 | 9% | 5% | 9% | 11% | Magma |
| `lavastone_angler_soundings` | Normal | 7700 | 10% | 5% | 10% | 10% | Cinder |
| `pearl_tide` | Normal | 9000 | 8% | 10% | 16% | 5% | Halo |
| `pearl_tide_soundings` | Normal | 10500 | 8% | 11% | 13% | 7% | Opal |
| `clockwork_harbor` | Normal | 12500 | 14% | 6% | 12% | 6% | Gear |
| `clockwork_harbor_soundings` | Normal | 14500 | 13% | 7% | 14% | 6% | Pendulum |
| `sunset_mariner` | Normal | 17000 | 11% | 9% | 14% | 9% | Horizon |
| `sunset_mariner_soundings` | Normal | 19500 | 10% | 8% | 17% | 10% | Afterglow |
| `nexus_tempest` | Legendary | 28000 | 22% | 9% | 20% | 7% | Vortex |
| `nexus_tempest_soundings` | Legendary | 32000 | 25% | 8% | 18% | 6% | Cyclone |
| `abyssal_leviathan` | Legendary | 38000 | 13% | 9% | 24% | 22% | Abyss |
| `abyssal_leviathan_soundings` | Legendary | 44000 | 12% | 10% | 26% | 25% | Maelstrom |
| `solar_phoenix` | Legendary | 52000 | 20% | 14% | 26% | 12% | Sunrise |
| `solar_seraph` | Legendary | 60000 | 18% | 16% | 30% | 10% | Flare |
| `celestial_lunar` | Legendary | 70000 | 15% | 18% | 37% | 9% | Stardust |
| `void_orchid` | Legendary | 81000 | 14% | 17% | 45% | 8% | Nebula |
| `verdant_tidebloom` | Legendary | 93000 | 16% | 22% | 32% | 15% | Eden |
| `jade_sovereign` | Legendary | 108000 | 18% | 20% | 35% | 18% | Crown |
