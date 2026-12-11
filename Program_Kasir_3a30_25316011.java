import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

// ======================== MAIN ========================
public class Program_Kasir_3a30_25316011 {
    public static void main(String[] args) {
        Kasir kasir = new Kasir(
                "Rakhmat Dedi G",
                "Muhamad Riva",
                "25316011",
                "TK25A",
                "Versi 3a30"
        );
        kasir.jalankan();
    }
}

/**
 * Program Kasir Retail - Warung Makmur Jaya (Versi 3a30)
 * Mahasiswa : Muhamad Riva | NPM: 25316011 | Kelas: TK25A
 */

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
        this.stok -= qty;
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
    private static final int PERSEN_DISKON_MEMBER = 5;

    private final String noTransaksi;
    private final String waktu;
    private final List<Item> daftarItem = new ArrayList<>();
    private boolean member;
    private long uangDibayar;

    public Transaksi(String noTransaksi, String waktu) {
        this.noTransaksi = noTransaksi;
        this.waktu = waktu;
    }

    public String getNoTransaksi() { return noTransaksi; }
    public String getWaktu()       { return waktu; }
    public boolean isMember()      { return member; }
    public boolean isKosong()      { return daftarItem.isEmpty(); }

    public void setMember(boolean member)       { this.member = member; }
    public void setUangDibayar(long uangDibayar) { this.uangDibayar = uangDibayar; }

    public void tambahItem(Item item) {
        daftarItem.add(item);
    }

    public long getSubtotal() {
        long total = 0;
        for (Item it : daftarItem) {
            total += it.getSubtotal();
        }
        return total;
    }

    public long getDiskon() {
        return member ? getSubtotal() * PERSEN_DISKON_MEMBER / 100 : 0;
    }

    public long getTotalAkhir() {
        return getSubtotal() - getDiskon();
    }

    public long getKembalian() {
        return uangDibayar - getTotalAkhir();
    }

    public long getUangDibayar() {
        return uangDibayar;
    }

    public String barisItem(int no, Item it) {
        Barang b = it.getBarang();
        return String.format("%d. %-30s x %3d %-7s @ Rp %7s = Rp %s",
                no, b.getNama(), it.getQty(), b.getSatuan(),
                Kasir.rp(b.getHarga()), Kasir.rp(it.getSubtotal()));
    }

    public void cetakRingkasanKeranjang() {
        System.out.println("\nRINGKASAN KERANJANG BELANJA (OBJEK TRANSAKSI):");
        System.out.println(Kasir.garis('-', 70));
        int no = 1;
        for (Item it : daftarItem) {
            System.out.println(barisItem(no++, it));
        }
        System.out.println(Kasir.garis('-', 70));
        System.out.println("TOTAL TAGIHAN BELANJA : Rp " + Kasir.rp(getSubtotal()));
    }

    public String buatStruk() {
        StringBuilder sb = new StringBuilder();
        String sep = Kasir.garis('=', 60);
        String sep2 = Kasir.garis('-', 60);
        sb.append(sep).append("\n");
        sb.append("          STRUK PEMBELIAN WARUNG MAKMUR JAYA\n");
        sb.append(sep).append("\n");
        sb.append(String.format("%-22s: %s%n", "No. Transaksi", noTransaksi));
        sb.append(String.format("%-22s: %s%n", "Waktu Transaksi", waktu));
        sb.append(String.format("%-22s: %s%n", "Status Pelanggan",
                member ? "Member (Diskon " + PERSEN_DISKON_MEMBER + "%)" : "Non-Member"));
        sb.append(sep2).append("\n");
        int no = 1;
        for (Item it : daftarItem) {
            sb.append(barisItem(no++, it)).append("\n");
        }
        sb.append(sep2).append("\n");
        sb.append(String.format("%-22s: Rp %s%n", "Subtotal Tagihan", Kasir.rp(getSubtotal())));
        if (member) {
            sb.append(String.format("%-22s: Rp %s%n", "Diskon Member (" + PERSEN_DISKON_MEMBER + "%)",
                    Kasir.rp(getDiskon())));
        }
        sb.append(String.format("%-22s: Rp %s%n", "Total Tagihan Akhir", Kasir.rp(getTotalAkhir())));
        sb.append(String.format("%-22s: Rp %s%n", "Uang Dibayar", Kasir.rp(uangDibayar)));
        sb.append(String.format("%-22s: Rp %s%n", "Uang Kembalian", Kasir.rp(getKembalian())));
        sb.append(sep).append("\n");
        return sb.toString();
    }
}

// ======================== CLASS KASIR ========================
class Kasir {
    private final List<Barang> etalase = new ArrayList<>();
    private final Scanner input = new Scanner(System.in);

    // Statistik shift
    private int totalPelanggan = 0;
    private int transaksiMember = 0;
    private long totalDiskon = 0;
    private long totalOmset = 0;

    private final String namaDeveloper;
    private final String namaMahasiswa;
    private final String npm;
    private final String kelas;
    private final String versi;

    public Kasir(String namaDeveloper, String namaMahasiswa, String npm, String kelas, String versi) {
        this.namaDeveloper = namaDeveloper;
        this.namaMahasiswa = namaMahasiswa;
        this.npm = npm;
        this.kelas = kelas;
        this.versi = versi;
        isiEtalase();
    }

    // ---------- Utilitas ----------
    public static String garis(char c, int n) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < n; i++) sb.append(c);
        return sb.toString();
    }

    /** Format angka ke ribuan dengan titik, contoh 25000 -> 25.000 */
    public static String rp(long angka) {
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

    private void isiEtalase() {
        etalase.add(new Barang("BRG11", "Biskuit Kelapa Kaleng 450 g",    "Makanan Ringan",     20,  "Kaleng",  25000));
        etalase.add(new Barang("BRG04", "Tepung Terigu Serbaguna 1 kg",   "Sembako",            35,  "Bungkus", 12000));
        etalase.add(new Barang("BRG13", "Kecap Manis Botol 600 ml",       "Bumbu Dapur",        30,  "Botol",   21000));
        etalase.add(new Barang("BRG16", "Sampo Rambut Anti Ketombe Botol 160 ml", "Perlengkapan Mandi", 25, "Botol", 24000));
        etalase.add(new Barang("BRG01", "Beras Ramos Pandan Wangi 5 kg",  "Sembako",            25,  "Karung",  68000));
        etalase.add(new Barang("BRG02", "Minyak Goreng Sawit 2 L",        "Sembako",            30,  "Pouch",   34000));
        etalase.add(new Barang("BRG06", "Kopi Bubuk Robusta Lampung 250 g", "Minuman",          30,  "Bungkus", 18000));
        etalase.add(new Barang("BRG07", "Teh Celup Melati Kotak 25s",     "Minuman",            50,  "Kotak",   7500));
        etalase.add(new Barang("BRG12", "Mie Instan Goreng Spesial 85 g", "Makanan Cepat Saji", 100, "Bungkus", 3500));
        etalase.add(new Barang("BRG19", "Cairan Pencuci Piring Jeruk Nipis 750 ml", "Perlengkapan Rumah", 45, "Pouch", 14000));
    }

    private int bacaInt(String prompt) {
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

    private long bacaLong(String prompt) {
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
    private void cetakHeader() {
        String sep = garis('=', 80);
        System.out.println(sep);
        System.out.println("             WARUNG MAKMUR JAYA - SISTEM KASIR RETAIL (VERSI 3a30)");
        System.out.println("       PBO ENGINE: PURE OOP CONTROLLER (KASIR, TRANSAKSI, ITEM, BARANG)");
        System.out.println("       Jl. ZA. Pagar Alam No. 9-11, Labuhan Ratu, Kedaton, Bandar Lampung");
        System.out.println(sep);
        System.out.println("Identitas Pengembang : " + namaDeveloper);
        System.out.println(garis('-', 80));
        System.out.println("Identitas Mahasiswa  :");
        System.out.println("Nama          : " + namaMahasiswa);
        System.out.println("NPM           : " + npm);
        System.out.println("Kelas         : " + kelas);
        System.out.println("Versi Program : " + versi);
        System.out.println(garis('-', 80));
    }

    private void cetakEtalase() {
        String sep = garis('-', 89);
        System.out.println("\nDAFTAR ETALASE PRODUK TOKO (KOLEKSI OBJEK CLASS BARANG):");
        System.out.println(sep);
        System.out.println(String.format("| %-2s | %-6s | %-40s | %-18s | %-4s | %-7s | %-12s |",
                "No", "Kode", "Nama Produk", "Kategori", "Stok", "Satuan", "Harga Satuan"));
        System.out.println(sep);
        int no = 1;
        for (Barang b : etalase) {
            System.out.println(String.format("| %2d | %-6s | %-40s | %-18s | %4d | %-7s | Rp %9s |",
                    no++, b.getKode(), b.getNama(), b.getKategori(),
                    b.getStok(), b.getSatuan(), rp(b.getHarga())));
        }
        System.out.println(sep);
    }

    private void cetakLaporanShift() {
        String sep = garis('=', 80);
        System.out.println("\n" + sep);
        System.out.println("           LAPORAN REKAPITULASI SHIFT KASIR & AUDIT STOK OBJEK");
        System.out.println(sep);
        System.out.println("Total Pelanggan Terlayani : " + totalPelanggan + " Orang");
        System.out.println("Jumlah Transaksi Member   : " + transaksiMember + " Transaksi");
        System.out.println("Total Diskon Diberikan    : Rp " + rp(totalDiskon));
        System.out.println("Total Omset Penjualan     : Rp " + rp(totalOmset));

        String sep2 = garis('-', 89);
        System.out.println("\nSTATUS SISA STOK PADA OBJEK ETALASE:");
        System.out.println(sep2);
        System.out.println(String.format("| %-2s | %-6s | %-40s | %-18s | %-9s |",
                "No", "Kode", "Nama Produk", "Kategori", "Sisa Stok"));
        System.out.println(sep2);
        int no = 1;
        for (Barang b : etalase) {
            System.out.println(String.format("| %2d | %-6s | %-40s | %-18s | %9d |",
                    no++, b.getKode(), b.getNama(), b.getKategori(), b.getStok()));
        }
        System.out.println(sep2);
    }

    private void cetakPenutup() {
        String sep = garis('=', 80);
        System.out.println("\n" + sep);
        System.out.println("         TERIMA KASIH TELAH MENGGUNAKAN SISTEM KASIR PBO WARUNG MAKMUR JAYA");
        System.out.println("         Program Kasir 3a30 Selesai Dieksekusi dengan Bersih & Tertib.");
        System.out.println("Pengembang : " + namaDeveloper);
        System.out.println("Mahasiswa  : " + namaMahasiswa + " | NPM: " + npm + " | Kelas: " + kelas);
        System.out.println("Versi Program : " + versi);
        System.out.println(sep);
    }

    // ---------- Proses Transaksi ----------
    private void layaniTransaksi(int nomorKonsumen) {
        System.out.println("\n>>> MEMULAI TRANSAKSI KONSUMEN #" + nomorKonsumen + " <<<");

        LocalDateTime sekarang = LocalDateTime.now();
        String noTrx = String.format("TRX%s-%03d",
                sekarang.format(DateTimeFormatter.ofPattern("yyMMdd")), nomorKonsumen);
        String waktu = sekarang.format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm")) + " WIB";
        Transaksi trx = new Transaksi(noTrx, waktu);

        cetakEtalase();

        // Input barang
        while (true) {
            int pilih = bacaInt("Pilih Nomor Barang (1-" + etalase.size() + ") atau 0 untuk Selesai: ");
            if (pilih == 0) break;
            if (pilih < 1 || pilih > etalase.size()) {
                System.out.println("[PERINGATAN] Nomor barang tidak valid!");
                continue;
            }
            Barang b = etalase.get(pilih - 1);
            int qty = bacaInt("Masukkan Kuantitas Beli untuk [" + b.getNama() + "]: ");
            if (qty <= 0) {
                System.out.println("[PERINGATAN] Kuantitas harus lebih dari 0!");
                continue;
            }
            if (!b.cukupStok(qty)) {
                System.out.println("[PERINGATAN] Stok tidak cukup! Sisa stok [" + b.getNama() + "]: " + b.getStok());
                continue;
            }
            b.kurangiStok(qty);
            trx.tambahItem(new Item(b, qty));
            System.out.println("[OK] " + qty + " unit [" + b.getNama() + "] berhasil dimasukkan ke keranjang belanja.\n");
        }

        if (trx.isKosong()) {
            System.out.println("[INFO] Keranjang kosong, transaksi dibatalkan.");
            return;
        }

        trx.cetakRingkasanKeranjang();

        // Status member
        int member;
        while (true) {
            member = bacaInt("\nApakah pelanggan adalah Member? (1: Ya / 0: Bukan): ");
            if (member == 0 || member == 1) break;
            System.out.println("[PERINGATAN] Masukkan 1 (Ya) atau 0 (Bukan)!");
        }
        trx.setMember(member == 1);
        if (trx.isMember()) {
            System.out.println("[INFO] Status Member aktif -> Diskon Member (5%): Rp " + rp(trx.getDiskon()));
        }
        System.out.println("TOTAL TAGIHAN AKHIR   : Rp " + rp(trx.getTotalAkhir()));

        // Pembayaran
        long bayar;
        while (true) {
            bayar = bacaLong("\nMasukkan Uang Tunai Pembayaran (Rp): ");
            if (bayar >= trx.getTotalAkhir()) break;
            System.out.println("[PERINGATAN] Uang kurang sebesar Rp " + rp(trx.getTotalAkhir() - bayar)
                    + "! Silakan bayar pas atau lebih.");
        }
        trx.setUangDibayar(bayar);

        // Struk
        String struk = trx.buatStruk();
        System.out.println("\n" + struk.trim());
        eksporStruk(trx, struk);

        // Statistik shift
        totalPelanggan++;
        if (trx.isMember()) transaksiMember++;
        totalDiskon += trx.getDiskon();
        totalOmset += trx.getTotalAkhir();
    }

    private void eksporStruk(Transaksi trx, String struk) {
        String namaFile = "struk_" + trx.getNoTransaksi() + ".txt";
        try (PrintWriter pw = new PrintWriter(new FileWriter(namaFile))) {
            pw.print(struk);
            System.out.println("[INFO] Nota resmi berhasil diekspor ke '" + namaFile + "'");
        } catch (IOException e) {
            System.out.println("[ERROR] Gagal mengekspor nota: " + e.getMessage());
        }
    }

    // ---------- Jalankan Program ----------
    public void jalankan() {
        cetakHeader();

        int nomor = 1;
        while (true) {
            layaniTransaksi(nomor);
            nomor++;

            int lanjut;
            while (true) {
                lanjut = bacaInt("\nApakah ingin melayani pelanggan berikutnya? (1: Ya / 0: Tutup Kasir): ");
                if (lanjut == 0 || lanjut == 1) break;
                System.out.println("[PERINGATAN] Masukkan 1 (Ya) atau 0 (Tutup Kasir)!");
            }
            if (lanjut == 0) break;
        }

        cetakLaporanShift();
        cetakPenutup();
    }
}
