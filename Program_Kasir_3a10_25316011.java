import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Scanner;

/**
 * Program Kasir Retail - Warung Makmur Jaya (Versi 3a10)
 * PBO: Enkapsulasi Class Barang & Array of Objects
 * Mahasiswa : Muhamad Riva | NPM: 25316011 | Kelas: TK25A
 */
public class Program_Kasir_3a10_25316011 {

    static final String DEVELOPER = "Rakhmat Dedi G";
    static final String NAMA = "Muhamad Riva";
    static final String NPM = "25316011";
    static final String KELAS = "TK25A";
    static final String VERSI = "Versi 3a10";

    static final Scanner input = new Scanner(System.in);

    // ---------- Utilitas ----------
    static String garis(char c, int n) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < n; i++) sb.append(c);
        return sb.toString();
    }

    /** Format ribuan dengan titik: 34000 -> 34.000 */
    static String rp(long angka) {
        String s = Long.toString(Math.abs(angka));
        StringBuilder sb = new StringBuilder();
        int hitung = 0;
        for (int i = s.length() - 1; i >= 0; i--) {
            sb.append(s.charAt(i));
            hitung++;
            if (hitung % 3 == 0 && i != 0) sb.append('.');
        }
        String hasil = sb.reverse().toString();
        return angka < 0 ? "-" + hasil : hasil;
    }

    static int bacaInt(String prompt) {
        while (true) {
            System.out.print(prompt);
            String baris = input.nextLine().trim();
            try {
                return Integer.parseInt(baris);
            } catch (NumberFormatException e) {
                System.out.println("[PERINGATAN] Input harus berupa angka bulat!");
            }
        }
    }

    static long bacaLong(String prompt) {
        while (true) {
            System.out.print(prompt);
            String baris = input.nextLine().trim();
            try {
                return Long.parseLong(baris);
            } catch (NumberFormatException e) {
                System.out.println("[PERINGATAN] Input harus berupa angka bulat!");
            }
        }
    }

    // ---------- Tampilan ----------
    static void cetakHeader() {
        String sep = garis('=', 80);
        System.out.println(sep);
        System.out.println("             WARUNG MAKMUR JAYA - SISTEM KASIR RETAIL (VERSI 3a10)");
        System.out.println("          PBO ENGINE: ENKAPSULASI CLASS BARANG & ARRAY OF OBJECTS");
        System.out.println("       Jl. ZA. Pagar Alam No. 9-11, Labuhan Ratu, Kedaton, Bandar Lampung");
        System.out.println(sep);
        System.out.println("Identitas Pengembang : " + DEVELOPER);
        System.out.println(garis('-', 80));
        System.out.println("Identitas Mahasiswa  :");
        System.out.println("Nama          : " + NAMA);
        System.out.println("NPM           : " + NPM);
        System.out.println("Kelas         : " + KELAS);
        System.out.println("Versi Program : " + VERSI);
        System.out.println(garis('-', 80));
    }

    static void cetakEtalase(Barang[] etalase) {
        String sep = garis('-', 80);
        System.out.println("\nDAFTAR ETALASE PRODUK TOKO (KOLEKSI OBJEK CLASS BARANG):");
        System.out.println(sep);
        System.out.println(String.format("| %-2s | %-6s | %-32s | %-18s | %-12s | %-4s |",
                "No", "Kode", "Nama Produk", "Kategori", "Harga Satuan", "Stok"));
        System.out.println(sep);
        for (int i = 0; i < etalase.length; i++) {
            Barang b = etalase[i];
            System.out.println(String.format("| %2d | %-6s | %-32s | %-18s | Rp %7s | %4d |",
                    i + 1, b.getKode(), b.getNama(), b.getKategori(),
                    rp(b.getHarga()), b.getStok()));
        }
        System.out.println(sep);
    }

    static void cetakLaporan(Barang[] etalase, int totalPelanggan, long totalOmset) {
        String sep = garis('=', 80);
        System.out.println("\n" + sep);
        System.out.println("           LAPORAN REKAPITULASI SHIFT KASIR & AUDIT STOK OBJEK");
        System.out.println(sep);
        System.out.println("Total Pelanggan Terlayani : " + totalPelanggan + " Orang");
        System.out.println("Total Omset Penjualan     : Rp " + rp(totalOmset));

        String sep2 = garis('-', 80);
        System.out.println("\nSTATUS SISA STOK PADA OBJEK ETALASE:");
        System.out.println(sep2);
        System.out.println(String.format("| %-2s | %-6s | %-32s | %-18s | %-9s |",
                "No", "Kode", "Nama Produk", "Kategori", "Sisa Stok"));
        System.out.println(sep2);
        for (int i = 0; i < etalase.length; i++) {
            Barang b = etalase[i];
            System.out.println(String.format("| %2d | %-6s | %-32s | %-18s | %9d |",
                    i + 1, b.getKode(), b.getNama(), b.getKategori(), b.getStok()));
        }
        System.out.println(sep2);
    }

    static void cetakPenutup() {
        String sep = garis('=', 80);
        System.out.println(sep);
        System.out.println("         TERIMA KASIH TELAH MENGGUNAKAN SISTEM KASIR PBO WARUNG MAKMUR JAYA");
        System.out.println("         Program Kasir 3a10 Selesai Dieksekusi dengan Bersih & Tertib.");
        System.out.println("Pengembang : " + DEVELOPER);
        System.out.println("Mahasiswa  : " + NAMA + " | NPM: " + NPM + " | Kelas: " + KELAS);
        System.out.println("Versi Program : " + VERSI);
        System.out.println(sep);
    }

    static void eksporStruk(String noTrx, String struk) {
        String namaFile = "struk_" + noTrx + ".txt";
        try (PrintWriter pw = new PrintWriter(new FileWriter(namaFile))) {
            pw.print(struk);
            System.out.println("[INFO] Nota resmi berhasil diekspor ke '" + namaFile + "'");
        } catch (IOException e) {
            System.out.println("[ERROR] Gagal mengekspor nota: " + e.getMessage());
        }
    }

    // ---------- MAIN ----------
    public static void main(String[] args) {
        // Array of objects: koleksi objek Barang
        Barang[] etalase = {
            new Barang("BRG07", "Teh Celup Melati Kotak 25s",     "Minuman",            7500,  50),
            new Barang("BRG02", "Minyak Goreng Sawit 2 L",        "Sembako",            34000, 30),
            new Barang("BRG15", "Sabun Mandi Batang 85 g",        "Perlengkapan",       4500,  70),
            new Barang("BRG12", "Mie Instan Goreng Spesial 85 g", "Makanan Cepat Saji", 3500,  100)
        };

        int totalPelanggan = 0;
        long totalOmset = 0;
        int nomorKonsumen = 1;
        String tanggal = LocalDate.now().format(DateTimeFormatter.ofPattern("yyMMdd"));

        cetakHeader();

        boolean lanjut = true;
        while (lanjut) {
            System.out.println("\n>>> MEMULAI TRANSAKSI KONSUMEN #" + nomorKonsumen + " <<<");
            cetakEtalase(etalase);

            // Keranjang: array of objects (satu slot per jenis barang)
            Barang[] keranjangBarang = new Barang[etalase.length];
            int[] keranjangQty = new int[etalase.length];
            int jumlahItem = 0;

            while (true) {
                int pilih = bacaInt("Pilih Nomor Barang (1-" + etalase.length + ") atau 0 untuk Selesai: ");
                if (pilih == 0) break;
                if (pilih < 1 || pilih > etalase.length) {
                    System.out.println("[PERINGATAN] Nomor barang tidak valid!\n");
                    continue;
                }
                Barang b = etalase[pilih - 1];
                int qty = bacaInt("Masukkan Kuantitas Beli untuk [" + b.getNama() + "]: ");
                if (qty <= 0) {
                    System.out.println("[PERINGATAN] Kuantitas harus lebih dari 0!\n");
                    continue;
                }
                if (!b.cukupStok(qty)) {
                    System.out.println("[GALAT] Stok tidak mencukupi! Sisa stok [" + b.getNama()
                            + "] adalah " + b.getStok() + ".\n");
                    continue;
                }
                b.kurangiStok(qty);

                // Jika barang sudah ada di keranjang, tambahkan qty-nya
                int idx = -1;
                for (int i = 0; i < jumlahItem; i++) {
                    if (keranjangBarang[i] == b) { idx = i; break; }
                }
                if (idx == -1) {
                    keranjangBarang[jumlahItem] = b;
                    keranjangQty[jumlahItem] = qty;
                    jumlahItem++;
                } else {
                    keranjangQty[idx] += qty;
                }
                System.out.println("[OK] " + qty + " unit [" + b.getNama() + "] berhasil dimasukkan ke keranjang belanja.\n");
            }

            if (jumlahItem == 0) {
                System.out.println("[INFO] Keranjang kosong, transaksi dibatalkan.");
            } else {
                // Ringkasan keranjang
                System.out.println("\nRINGKASAN KERANJANG BELANJA:");
                System.out.println(garis('-', 70));
                long total = 0;
                for (int i = 0; i < jumlahItem; i++) {
                    Barang b = keranjangBarang[i];
                    long sub = b.getHarga() * keranjangQty[i];
                    total += sub;
                    System.out.println(String.format("%d. %-32s x %3d @ Rp %7s = Rp %s",
                            i + 1, b.getNama(), keranjangQty[i], rp(b.getHarga()), rp(sub)));
                }
                System.out.println(garis('-', 70));
                System.out.println("TOTAL TAGIHAN BELANJA : Rp " + rp(total));

                // Pembayaran
                long bayar;
                while (true) {
                    bayar = bacaLong("Masukkan Uang Tunai Pembayaran (Rp): ");
                    if (bayar >= total) break;
                    System.out.println("[PERINGATAN] Uang kurang sebesar Rp " + rp(total - bayar)
                            + "! Silakan bayar pas atau lebih.");
                }

                // Struk
                String noTrx = String.format("TRX%s-%03d", tanggal, nomorKonsumen);
                String sep = garis('=', 60);
                StringBuilder sb = new StringBuilder();
                sb.append(sep).append("\n");
                sb.append("          STRUK PEMBELIAN WARUNG MAKMUR JAYA\n");
                sb.append(sep).append("\n");
                sb.append("No. Transaksi : ").append(noTrx).append("\n");
                sb.append("Total Tagihan : Rp ").append(rp(total)).append("\n");
                sb.append("Uang Dibayar  : Rp ").append(rp(bayar)).append("\n");
                sb.append("Uang Kembalian: Rp ").append(rp(bayar - total)).append("\n");
                sb.append(sep).append("\n");
                String struk = sb.toString();

                System.out.println("\n" + struk.trim());
                eksporStruk(noTrx, struk);

                totalPelanggan++;
                totalOmset += total;
                nomorKonsumen++;
            }

            int pilihLanjut;
            while (true) {
                pilihLanjut = bacaInt("\nApakah ingin melayani pelanggan berikutnya? (1: Ya / 0: Tutup Kasir): ");
                if (pilihLanjut == 0 || pilihLanjut == 1) break;
                System.out.println("[PERINGATAN] Masukkan 1 (Ya) atau 0 (Tutup Kasir)!");
            }
            lanjut = (pilihLanjut == 1);
        }

        cetakLaporan(etalase, totalPelanggan, totalOmset);
        cetakPenutup();
    }
}

// ======================== CLASS BARANG (ENKAPSULASI) ========================
class Barang {
    private final String kode;
    private final String nama;
    private final String kategori;
    private final long harga;
    private int stok;

    public Barang(String kode, String nama, String kategori, long harga, int stok) {
        this.kode = kode;
        this.nama = nama;
        this.kategori = kategori;
        this.harga = harga;
        this.stok = stok;
    }

    public String getKode()     { return kode; }
    public String getNama()     { return nama; }
    public String getKategori() { return kategori; }
    public long getHarga()      { return harga; }
    public int getStok()        { return stok; }

    public boolean cukupStok(int qty) {
        return qty <= stok;
    }

    public void kurangiStok(int qty) {
        if (qty > 0 && qty <= stok) {
            stok -= qty;
        }
    }
}
