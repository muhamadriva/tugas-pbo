import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

/**
 * Program Kasir Retail - Warung Makmur Jaya (Versi 3a20)
 * PBO: Multi-Class Collaboration (Barang, Item, Transaksi)
 * Mahasiswa : Muhamad Riva | NPM: 25316011 | Kelas: TK25A
 */
public class Program_Kasir_3a20_25316011 {

    static final String DEVELOPER = "Rakhmat Dedi G";
    static final String NAMA = "Muhamad Riva";
    static final String NPM = "25316011";
    static final String KELAS = "TK25A";
    static final String VERSI = "Versi 3a20";

    static final Scanner input = new Scanner(System.in);

    // ---------- Utilitas ----------
    static String garis(char c, int n) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < n; i++) sb.append(c);
        return sb.toString();
    }

    /** Format ribuan dengan titik: 104000 -> 104.000 */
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
        System.out.println("             WARUNG MAKMUR JAYA - SISTEM KASIR RETAIL (VERSI 3a20)");
        System.out.println("       PBO ENGINE: MULTI-CLASS COLLABORATION (BARANG, ITEM, TRANSAKSI)");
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
        System.out.println(String.format("| %-2s | %-6s | %-32s | %-18s | %-4s | %-7s | %-12s |",
                "No", "Kode", "Nama Produk", "Kategori", "Stok", "Satuan", "Harga Satuan"));
        System.out.println(sep);
        for (int i = 0; i < etalase.length; i++) {
            Barang b = etalase[i];
            System.out.println(String.format("| %2d | %-6s | %-32s | %-18s | %4d | %-7s | Rp %9s |",
                    i + 1, b.getKode(), b.getNama(), b.getKategori(),
                    b.getStok(), b.getSatuan(), rp(b.getHarga())));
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
        System.out.println("\n" + sep);
        System.out.println("         TERIMA KASIH TELAH MENGGUNAKAN SISTEM KASIR PBO WARUNG MAKMUR JAYA");
        System.out.println("         Program Kasir 3a20 Selesai Dieksekusi dengan Bersih & Tertib.");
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
        Barang[] etalase = {
            new Barang("BRG06", "Kopi Bubuk Robusta Lampung 250 g", "Minuman",            30,  "Bungkus", 18000),
            new Barang("BRG01", "Beras Ramos Pandan Wangi 5 kg",    "Sembako",            25,  "Karung",  68000),
            new Barang("BRG14", "Saus Sambal Ekstra Pedas 335 ml",  "Bumbu Dapur",        35,  "Botol",   15000),
            new Barang("BRG19", "Cairan Pencuci Piring 750 ml",     "Perlengkapan Rumah", 45,  "Pouch",   14000),
            new Barang("BRG02", "Minyak Goreng Sawit 2 L",          "Sembako",            30,  "Pouch",   34000),
            new Barang("BRG03", "Gula Pasir Kristal Putih 1 kg",    "Sembako",            40,  "Bungkus", 16500),
            new Barang("BRG07", "Teh Celup Melati Kotak 25s",       "Minuman",            50,  "Kotak",   7500),
            new Barang("BRG08", "Susu Kental Manis Putih 370 g",    "Minuman",            45,  "Kaleng",  12500),
            new Barang("BRG12", "Mie Instan Goreng Spesial 85 g",   "Makanan Cepat Saji", 100, "Bungkus", 3500),
            new Barang("BRG18", "Deterjen Bubuk Konsentrat 800 g",  "Perlengkapan Rumah", 35,  "Bungkus", 19500)
        };

        int totalPelanggan = 0;
        long totalOmset = 0;
        int nomorKonsumen = 1;

        cetakHeader();

        boolean lanjut = true;
        while (lanjut) {
            System.out.println("\n>>> MEMULAI TRANSAKSI KONSUMEN #" + nomorKonsumen + " <<<");
            cetakEtalase(etalase);

            LocalDateTime sekarang = LocalDateTime.now();
            String noTrx = String.format("TRX%s-%03d",
                    sekarang.format(DateTimeFormatter.ofPattern("yyMMdd")), nomorKonsumen);
            String waktu = sekarang.format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm")) + " WIB";
            Transaksi trx = new Transaksi(noTrx, waktu);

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
                trx.tambahItem(new Item(b, qty));
                System.out.println("[OK] " + qty + " unit [" + b.getNama() + "] berhasil dimasukkan ke keranjang belanja.\n");
            }

            if (trx.isKosong()) {
                System.out.println("[INFO] Keranjang kosong, transaksi dibatalkan.");
            } else {
                trx.cetakRingkasan();

                long bayar;
                while (true) {
                    bayar = bacaLong("\nMasukkan Uang Tunai Pembayaran (Rp): ");
                    if (bayar >= trx.getTotalAkhir()) break;
                    System.out.println("[PERINGATAN] Uang kurang sebesar Rp "
                            + rp(trx.getTotalAkhir() - bayar) + "! Silakan bayar pas atau lebih.");
                }
                trx.setUangDibayar(bayar);

                String struk = trx.buatStruk();
                System.out.println("\n" + struk.trim());
                eksporStruk(noTrx, struk);

                totalPelanggan++;
                totalOmset += trx.getTotalAkhir();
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

// ======================== CLASS BARANG ========================
class Barang {
    private final String kode;
    private final String nama;
    private final String kategori;
    private int stok;
    private final String satuan;
    private final long harga;

    public Barang(String kode, String nama, String kategori, int stok, String satuan, long harga) {
        this.kode = kode;
        this.nama = nama;
        this.kategori = kategori;
        this.stok = stok;
        this.satuan = satuan;
        this.harga = harga;
    }

    public String getKode()     { return kode; }
    public String getNama()     { return nama; }
    public String getKategori() { return kategori; }
    public int getStok()        { return stok; }
    public String getSatuan()   { return satuan; }
    public long getHarga()      { return harga; }

    public boolean cukupStok(int qty) {
        return qty <= stok;
    }

    public void kurangiStok(int qty) {
        if (qty > 0 && qty <= stok) {
            stok -= qty;
        }
    }
}

// ======================== CLASS ITEM ========================
class Item {
    private final Barang barang;
    private final int qty;

    public Item(Barang barang, int qty) {
        this.barang = barang;
        this.qty = qty;
    }

    public Barang getBarang() { return barang; }
    public int getQty()       { return qty; }

    public long getSubtotal() {
        return barang.getHarga() * qty;
    }
}

// ======================== CLASS TRANSAKSI ========================
class Transaksi {
    private static final int PERSEN_VOUCHER = 5;

    private final String noTransaksi;
    private final String waktu;
    private final List<Item> daftarItem = new ArrayList<>();
    private long uangDibayar;

    public Transaksi(String noTransaksi, String waktu) {
        this.noTransaksi = noTransaksi;
        this.waktu = waktu;
    }

    public boolean isKosong() { return daftarItem.isEmpty(); }

    public void tambahItem(Item item) {
        // Gabungkan jika barang yang sama sudah ada di keranjang
        for (int i = 0; i < daftarItem.size(); i++) {
            Item lama = daftarItem.get(i);
            if (lama.getBarang() == item.getBarang()) {
                daftarItem.set(i, new Item(lama.getBarang(), lama.getQty() + item.getQty()));
                return;
            }
        }
        daftarItem.add(item);
    }

    public void setUangDibayar(long uangDibayar) { this.uangDibayar = uangDibayar; }

    public int getTotalKuantitas() {
        int total = 0;
        for (Item it : daftarItem) total += it.getQty();
        return total;
    }

    public long getSubtotal() {
        long total = 0;
        for (Item it : daftarItem) total += it.getSubtotal();
        return total;
    }

    public long getDiskon() {
        return getSubtotal() * PERSEN_VOUCHER / 100;
    }

    public long getTotalAkhir() {
        return getSubtotal() - getDiskon();
    }

    public long getKembalian() {
        return uangDibayar - getTotalAkhir();
    }

    private String barisItem(int no, Item it) {
        Barang b = it.getBarang();
        return String.format("%d. %-32s x %3d %-7s @ Rp %7s = Rp %s",
                no, b.getNama(), it.getQty(), b.getSatuan(),
                Program_Kasir_3a20_25316011.rp(b.getHarga()),
                Program_Kasir_3a20_25316011.rp(it.getSubtotal()));
    }

    public void cetakRingkasan() {
        System.out.println("\nRINGKASAN KERANJANG BELANJA (OBJEK TRANSAKSI):");
        System.out.println(Program_Kasir_3a20_25316011.garis('-', 70));
        int no = 1;
        for (Item it : daftarItem) {
            System.out.println(barisItem(no++, it));
        }
        System.out.println(Program_Kasir_3a20_25316011.garis('-', 70));
        System.out.println("TOTAL KUANTITAS UNIT  : " + getTotalKuantitas() + " Unit Barang");
        System.out.println("SUBTOTAL TAGIHAN      : Rp " + Program_Kasir_3a20_25316011.rp(getSubtotal()));
        System.out.println("DISKON VOUCHER (" + PERSEN_VOUCHER + "%)   : Rp " + Program_Kasir_3a20_25316011.rp(getDiskon()));
        System.out.println("TOTAL TAGIHAN AKHIR   : Rp " + Program_Kasir_3a20_25316011.rp(getTotalAkhir()));
    }

    public String buatStruk() {
        String sep = Program_Kasir_3a20_25316011.garis('=', 60);
        StringBuilder sb = new StringBuilder();
        sb.append(sep).append("\n");
        sb.append("          STRUK PEMBELIAN WARUNG MAKMUR JAYA\n");
        sb.append(sep).append("\n");
        sb.append(String.format("%-22s: %s%n", "No. Transaksi", noTransaksi));
        sb.append(String.format("%-22s: %s%n", "Waktu Transaksi", waktu));
        sb.append(String.format("%-22s: %d Unit Barang%n", "Total Kuantitas", getTotalKuantitas()));
        sb.append(String.format("%-22s: Rp %s%n", "Subtotal Tagihan", Program_Kasir_3a20_25316011.rp(getSubtotal())));
        sb.append(String.format("%-22s: Rp %s%n", "Diskon Voucher", Program_Kasir_3a20_25316011.rp(getDiskon())));
        sb.append(String.format("%-22s: Rp %s%n", "Total Tagihan Akhir", Program_Kasir_3a20_25316011.rp(getTotalAkhir())));
        sb.append(String.format("%-22s: Rp %s%n", "Uang Dibayar", Program_Kasir_3a20_25316011.rp(uangDibayar)));
        sb.append(String.format("%-22s: Rp %s%n", "Uang Kembalian", Program_Kasir_3a20_25316011.rp(getKembalian())));
        sb.append(sep).append("\n");
        return sb.toString();
    }
}
