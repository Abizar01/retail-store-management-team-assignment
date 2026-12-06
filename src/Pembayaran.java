
import java.util.ArrayList;
import java.util.Scanner;

public class Pembayaran {

    public static boolean prosesPembayaran(
            Scanner input,
            Transaksi transaksi,
            ArrayList<Produk> daftarProduk,
            ArrayList<Transaksi> riwayatTransaksi) {

        if (transaksi == null || transaksi.getDaftarItem().isEmpty()) {
            System.out.println("Tidak ada transaksi yang akan dibayar!");
            return false;
        }

        if (transaksi.isStatusBerhasil()) {
            System.out.println("Transaksi ini sudah berhasil dibayar!");
            return false;
        }

        double totalBayar = transaksi.getTotalHarga();
        double jumlahBayar = 0;
        double kembalian = 0;
        String metodePembayaran = "";

        System.out.println("\n================================");
        System.out.println("       MENU PEMBAYARAN");
        System.out.println("================================");
        System.out.printf("Total yang harus dibayar: Rp %.0f\n", totalBayar);
        System.out.println("1. Tunai");
        System.out.println("2. Transfer");
        System.out.print("Pilih metode pembayaran: ");

        int pilihan = input.nextInt();

        if (pilihan == 1) {

            metodePembayaran = "Tunai";

            System.out.print("Masukkan jumlah uang: Rp ");
            jumlahBayar = input.nextDouble();

            if (jumlahBayar < totalBayar) {
                System.out.println("Pembayaran gagal! Uang yang diberikan kurang.");
                return false;
            }

            kembalian = jumlahBayar - totalBayar;

        } else if (pilihan == 2) {

            metodePembayaran = "Transfer";

            System.out.println("\nSilakan lakukan transfer sebesar:");
            System.out.printf("Rp %.0f\n", totalBayar);

            System.out.print("Apakah transfer sudah berhasil? (1: Ya, 0: Tidak): ");
            int konfirmasi = input.nextInt();

            if (konfirmasi != 1) {
                System.out.println("Pembayaran transfer belum dikonfirmasi.");
                return false;
            }

            jumlahBayar = totalBayar;
            kembalian = 0;

        } else {

            System.out.println("Metode pembayaran tidak valid!");
            return false;
        }

        // Memastikan stok masih mencukupi sebelum pembayaran diselesaikan
        for (DetailTransaksi item : transaksi.getDaftarItem()) {

            if (item.getProduk().stokProduk < item.getJumlah()) {
                System.out.println("Pembayaran gagal! Stok produk "
                        + item.getProduk().namaProduk + " tidak mencukupi.");
                return false;
            }
        }

        // Mengurangi stok setelah pembayaran berhasil
        for (DetailTransaksi item : transaksi.getDaftarItem()) {
            item.getProduk().stokProduk -= item.getJumlah();
        }

        // Menyimpan perubahan stok ke produk.csv
        ManajemenProduk.simpanProduk(daftarProduk);

        // Menyimpan transaksi ke riwayat transaksi
        Transaksi.simpanTransaksiBerhasil(transaksi, riwayatTransaksi);

        System.out.println("\nPembayaran berhasil!");

        // Mencetak struk transaksi
        Struk.cetakStruk(
                transaksi,
                metodePembayaran,
                jumlahBayar,
                kembalian
        );

        return true;
    }


    // MAIN METHOD UNTUK TESTING PEMBAYARAN DENGAN DATA ASLI
    public static void main(String[] args) {

        Scanner input = new Scanner(System.in);

        ArrayList<Produk> daftarProduk = new ArrayList<>();
        ArrayList<Transaksi> riwayatTransaksi = new ArrayList<>();

        System.out.println("\n================================");
        System.out.println("    TESTING MODUL PEMBAYARAN");
        System.out.println("================================");

        // Memuat produk asli dari produk.csv
        ManajemenProduk.muatProduk(daftarProduk);

        if (daftarProduk.isEmpty()) {
            System.out.println("Data produk kosong atau produk.csv tidak ditemukan!");
            input.close();
            return;
        }

        // Menampilkan daftar produk asli
        System.out.println("\n--- DAFTAR PRODUK ASLI ---");

        for (Produk p : daftarProduk) {
            System.out.printf(
                    "%s | %s | %s | Rp %.0f | Stok: %d\n",
                    p.id,
                    p.namaProduk,
                    p.kategoriProduk,
                    p.hargaProduk,
                    p.stokProduk
            );
        }

        // Membuat transaksi menggunakan data produk asli
        Transaksi transaksi = Transaksi.buatTransaksiBaru(
                input,
                daftarProduk,
                riwayatTransaksi
        );

        // Melanjutkan ke pembayaran
        if (transaksi != null) {

            System.out.println("\n=== PROSES PEMBAYARAN ===");

            boolean berhasil = prosesPembayaran(
                    input,
                    transaksi,
                    daftarProduk,
                    riwayatTransaksi
            );

            if (berhasil) {

                System.out.println("\n=== STATUS AKHIR ===");
                System.out.println("Pembayaran : BERHASIL");

                System.out.println("\n--- STOK PRODUK TERBARU ---");

                for (Produk p : daftarProduk) {
                    System.out.println(
                            p.id + " | " +
                            p.namaProduk +
                            " | Sisa stok: " +
                            p.stokProduk
                    );
                }

                System.out.println("\nData produk berhasil diperbarui.");
                System.out.println("Riwayat transaksi berhasil disimpan.");

            } else {

                System.out.println("\nPembayaran tidak berhasil.");
                System.out.println("Stok produk tidak dikurangi.");
            }

        } else {

            System.out.println("\nTidak ada transaksi yang diproses.");
        }

        input.close();
    }
}
