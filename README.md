# Sistem Manajemen Pengelolaan Stok Barang & Catatan Pendapatan Toko
Sistem Manajemen Pengelolaan Stok Barang & Catatan Pendapatan Toko adalah aplikasi desktop yang dikembangkan menggunakan JavaFX dan MySQL untuk mempermudah pengelolaan tagihan, laporan penjualan, dan pembelian. Aplikasi ini menyediakan antarmuka yang mudah digunakan serta fitur untuk mengelola persediaan dan membuat laporan.

## Persyaratan
**Persyaratan Sistem:**
- Java JDK 11.0.12
- MySQL
- JavaFX
  
**Fitur Sistem:**
- Menampilkan penjualan per bulan agar pengguna dapat melihat tren penjualan bulanan.
- Melacak dan menampilkan sisa stok secara langsung untuk membantu pengendalian persediaan.
- Menghitung dan menampilkan jumlah barang yang terjual pada bulan berjalan.
- Membuat faktur untuk setiap penjualan guna mendukung pencatatan tagihan yang akurat.
- Mengelola informasi pelanggan, termasuk melihat, mencetak, mengubah, dan menghapus data pelanggan.
- Menampilkan laporan penjualan terperinci dan menyediakan opsi untuk mencetaknya.
- Menampilkan laporan pembelian untuk membantu pengguna melihat dan menganalisis data pembelian.
- Menggunakan Java, JavaFX, dan SQL untuk mendukung pengalaman pengguna dan pengelolaan data.

Catatan: Deskripsi di atas dapat diperluas atau disesuaikan dengan fitur, teknologi, dan pencapaian aplikasi.

## Instalasi dan menjalankan aplikasi


- Untuk memasang semua dependensi:

            mvn clean install
            
- Untuk menjalankan aplikasi menggunakan perintah Maven:

            mvn compile exec:java
           
- Untuk membuat berkas JAR yang dapat dijalankan di direktori shade:

            mvn compile package

## Alur stok dan pendapatan

Menu **ALUR TOKO** menyediakan empat kegiatan: tambah stok, catat pesanan, konfirmasi pembayaran, dan laporan pendapatan.
Untuk instalasi baru, siapkan database kosong `sistem_manajemen_toko_db`, lalu impor `database/sistem_manajemen_toko_db.sql`
sebelum menjalankan aplikasi. Skrip tersebut membuat tabel alur baru (`store_orders`, `store_order_items`, dan `stock_movements`)
serta tabel yang digunakan fitur lama; jangan impor ulang ke database yang sudah berisi data.

Pesanan yang menunggu pembayaran tidak mengurangi stok dan tidak masuk pendapatan. Pembayaran yang berhasil memeriksa stok
lagi, lalu dalam satu transaksi menandai pesanan lunas, mengurangi stok, mencatat pergerakan barang, dan menulis baris penjualan.
Pesanan yang dibatalkan tidak mengubah stok maupun pendapatan. Nomor telepon pelanggan pada pesanan bersifat opsional, tetapi
jika diisi harus cocok dengan data pelanggan yang sudah tersimpan.
           
## Demonstrasi

https://github.com/rashidmakki/inventory-management-system/assets/52795057/12cb1dbd-8858-4b94-9c96-24231a3977bd



