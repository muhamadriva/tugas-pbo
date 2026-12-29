import java.io.IOException;
import java.io.PrintWriter;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Locale;
import java.util.Scanner;

// ===================== PROGRAM UTAMA =====================
public class Program_Kasir_3b10_25316011 {
    private static final Scanner input = new Scanner(System.in);
    private static final String GARIS = "=".repeat(80);
    private static final String GARIS_TIPIS = "-".repeat(110);

    public static void main(String[] args) {
        Barang[] etalase = {
            new BarangRumahTangga("BRG19", "Cairan Pencuci Piring Jeruk Nipis 750 ml", "Perlengkapan Rumah", 14000, 45, "Pouch", "BAIK"),
            new BarangKonsumsi("BRG07", "Teh Celup Melati Kotak 25s", "Minuman", 7500, 50, "Kotak", "15-06-2027"),
            new BarangRumahTangga("BRG15", "Sabun Mandi Batang 85 g", "Perlengkapan Mandi", 4500, 70, "Batang", "RUSAK_RINGAN"),
            new BarangKonsumsi("BRG12", "Mie Instan Goreng Spesial 85 g", "Makanan Cepat Saji", 3500, 100, "Bungkus", "05-12-2026"),
            new BarangKonsumsi("BRG01", "Beras Premium 5 kg", "Sembako", 75000, 20, "Karung", "20-10-2027"),
            new BarangKonsumsi("BRG02", "Gula Pasir 1 kg", "Sembako", 18000, 30, "Bungkus", "01-03-2028"),
            new BarangKonsumsi("BRG03", "Minyak Goreng 1 L", "Sembako", 19000, 25, "Pouch", "12-08-2027"),
            new BarangKonsumsi("BRG04", "Kopi Bubuk 165 g", "Minuman", 15000, 40, "Bungkus", "09-09-2027"),
            new BarangRumahTangga("BRG05", "Deterjen Bubuk 800 g", "Perlengkapan Rumah", 22000, 5, "Bungkus", "BAIK"),
            new BarangRumahTangga("BRG06", "Pasta Gigi 190 g", "Perlengkapan Mandi", 16000, 35, "Tube", "BAIK")
        };

        cetakHeader();
        int nomorKonsumen = 1;
        do {
            layaniKonsumen(etalase, nomorKonsumen++);
        } while (bacaAngka("\nApakah ingin melayani pelanggan berikutnya? (1: Ya / 0: Tutup Kasir): ", 0, 1) == 1);
        cetakFooter();
    }

    private static void layaniKonsumen(Barang[] etalase, int urutan) {
        String nomor = "TRX" + LocalDate.now().format(DateTimeFormatter.ofPattern("yyMMdd"))
                + "-" + String.format("%03d", urutan);
        Transaksi transaksi = new Transaksi(nomor);

        System.out.println("\n>>> MEMULAI TRANSAKSI KONSUMEN #" + urutan + " <<<\n");
        tampilkanEtalase(etalase);
        for (int i = 1; i <= 3; i++) {
            System.out.println("[INFO DETAIL PRODUK #" + (i + 1) + " - " + etalase[i].getKode() + "]");
            etalase[i].tampilkanDetail();
            System.out.println();
        }
        System.out.println(GARIS_TIPIS);

        while (true) {
            int pilih = bacaAngka("Pilih Nomor Barang (1-" + etalase.length + ") atau 0 untuk Selesai: ",
                    0, etalase.length);
            if (pilih == 0) break;
            Barang barang = etalase[pilih - 1];
            if (barang.getStok() == 0) {
                System.out.println("[GAGAL] Stok " + barang.getNama() + " habis.");
                continue;
            }
            if (barang instanceof BarangKonsumsi && ((BarangKonsumsi) barang).isMendekatiKadaluarsa(30)) {
                System.out.println("[PERINGATAN] Tanggal kadaluarsa "
                        + ((BarangKonsumsi) barang).getTanggalKadaluarsa() + " sudah dekat atau terlewat.");
            }
            int jumlah = bacaAngka("Masukkan Kuantitas Beli untuk [" + barang.getNama() + "]: ",
                    1, Integer.MAX_VALUE);
            if (transaksi.tambahItem(barang, jumlah)) {
                System.out.println("[OK] " + jumlah + " " + barang.getSatuan() + " [" + barang.getNama()
                        + "] berhasil dimasukkan ke keranjang belanja.\n");
            } else {
                System.out.println("[GAGAL] Stok tidak mencukupi. Sisa stok: " + barang.getStok() + "\n");
            }
        }

        if (transaksi.isKosong()) {
            System.out.println("[INFO] Tidak ada barang yang dibeli.");
            return;
        }

        long total = transaksi.hitungTotal();
        System.out.println("\nTOTAL TAGIHAN BELANJA : " + Rupiah.format(total));
        long bayar;
        while (true) {
            bayar = bacaAngka("Masukkan Uang Tunai Pembayaran (Rp): ", 0, Integer.MAX_VALUE);
            if (bayar >= total) break;
            System.out.println("[GAGAL] Uang kurang " + Rupiah.format(total - bayar));
        }
        System.out.println("Uang Kembalian        : " + Rupiah.format(bayar - total));
        try {
            System.out.println("[INFO] Nota resmi berhasil diekspor ke '" + transaksi.eksporStruk(bayar) + "'");
        } catch (IOException e) {
            System.out.println("[GAGAL] Nota tidak dapat disimpan: " + e.getMessage());
        }
    }

    private static int bacaAngka(String pesan, int min, int max) {
        while (true) {
            System.out.print(pesan);
            if (!input.hasNextLine()) {
                System.out.println("\n[INFO] Input berakhir, program dihentikan.");
                System.exit(0);
            }
            try {
                int nilai = Integer.parseInt(input.nextLine().trim());
                if (nilai >= min && nilai <= max) return nilai;
            } catch (NumberFormatException e) {
                // ditangani oleh pesan di bawah
            }
            System.out.println("[GAGAL] Input tidak valid.");
        }
    }

    private static void tampilkanEtalase(Barang[] etalase) {
        System.out.println("DAFTAR ETALASE PRODUK TOKO (UPCASTING SUBCLASS -> BARANG):");
        System.out.println(GARIS_TIPIS);
        String format = "| %2s | %-6s | %-40s | %-18s | %-17s | %-9s | %-7s | %4s |%n";
        System.out.printf(format, "No", "Kode", "Nama Produk", "Kategori", "Subclass", "Harga", "Satuan", "Stok");
        System.out.println(GARIS_TIPIS);
        for (int i = 0; i < etalase.length; i++) {
            Barang b = etalase[i];
            System.out.printf(format, i + 1, b.getKode(), b.getNama(), b.getKategori(),
                    b.getClass().getSimpleName(), Rupiah.format(b.getHarga()), b.getSatuan(), b.getStok());
        }
        System.out.println(GARIS_TIPIS);
    }

    private static void cetakBiodata() {
        System.out.println("Identitas Pengembang : Rakhmat Dedi G");
        System.out.println("-".repeat(80));
        System.out.println("Identitas Mahasiswa  :");
        System.out.println("Nama          : Muhamad Riva");
        System.out.println("NPM           : 25316011");
        System.out.println("Kelas         : TK 25 PBO");
        System.out.println("Versi Program : Versi 3b10");
    }

    private static void cetakHeader() {
        System.out.println(GARIS);
        System.out.println("             WARUNG MAKMUR JAYA - SISTEM KASIR RETAIL (VERSI 3b10)");
        System.out.println("        PBO ENGINE: PEWARISAN (BARANG -> KONSUMSI & RUMAH TANGGA)");
        System.out.println("        Jl. ZA. Pagar Alam No. 9-11, Labuhan Ratu, Kedaton, Bandar Lampung");
        System.out.println(GARIS);
        cetakBiodata();
        System.out.println("-".repeat(80));
    }

    private static void cetakFooter() {
        System.out.println("\n" + GARIS);
        System.out.println("         TERIMA KASIH TELAH MENGGUNAKAN SISTEM KASIR PBO WARUNG MAKMUR JAYA");
        System.out.println("         Program Kasir 3b10 Selesai Dieksekusi dengan Bersih & Tertib.");
        cetakBiodata();
        System.out.println(GARIS);
    }
}

// ===================== SUPERCLASS =====================
class Barang {
    private final String kode, nama, kategori, satuan;
    private final int harga;
    private int stok;

    public Barang(String kode, String nama, String kategori, int harga, int stok, String satuan) {
        this.kode = kode;
        this.nama = nama;
        this.kategori = kategori;
        this.harga = harga;
        this.stok = stok;
        this.satuan = satuan;
    }

    public String getKode() { return kode; }
    public String getNama() { return nama; }
    public String getKategori() { return kategori; }
    public int getHarga() { return harga; }
    public int getStok() { return stok; }
    public String getSatuan() { return satuan; }

    public boolean kurangiStok(int jumlah) {
        if (jumlah <= 0 || jumlah > stok) return false;
        stok -= jumlah;
        return true;
    }

    public void tampilkanDetail() {
        System.out.println("Kode            : " + kode);
        System.out.println("Nama            : " + nama);
        System.out.println("Kategori        : " + kategori);
        System.out.println("Harga           : " + Rupiah.format(harga) + " / " + satuan + " (Stok: " + stok + ")");
    }
}

// ===================== SUBCLASS 1 =====================
class BarangKonsumsi extends Barang {
    private static final DateTimeFormatter FORMAT =
            DateTimeFormatter.ofPattern("dd-MM-uuuu").withResolverStyle(ResolverStyle.STRICT);
    private final String tanggalKadaluarsa;

    public BarangKonsumsi(String kode, String nama, String kategori, int harga, int stok,
                          String satuan, String tanggalKadaluarsa) {
        super(kode, nama, kategori, harga, stok, satuan);
        this.tanggalKadaluarsa = tanggalKadaluarsa;
    }

    public String getTanggalKadaluarsa() { return tanggalKadaluarsa; }

    // true jika sisa hari <= ambang (termasuk yang sudah lewat)
    public boolean isMendekatiKadaluarsa(int ambangHari) {
        if (tanggalKadaluarsa == null) return false;
        try {
            LocalDate tanggal = LocalDate.parse(tanggalKadaluarsa, FORMAT);
            return ChronoUnit.DAYS.between(LocalDate.now(), tanggal) <= ambangHari;
        } catch (DateTimeParseException e) {
            return false;
        }
    }

    @Override
    public void tampilkanDetail() {
        super.tampilkanDetail();
        System.out.println("Tgl. Kadaluarsa : " + tanggalKadaluarsa);
    }
}

// ===================== SUBCLASS 2 =====================
class BarangRumahTangga extends Barang {
    private String kondisiKemasan = "BAIK";

    public BarangRumahTangga(String kode, String nama, String kategori, int harga, int stok,
                             String satuan, String kondisiKemasan) {
        super(kode, nama, kategori, harga, stok, satuan);
        setKondisiKemasan(kondisiKemasan);
    }

    public String getKondisiKemasan() { return kondisiKemasan; }

    public void setKondisiKemasan(String kondisi) {
        if ("BAIK".equals(kondisi) || "RUSAK_RINGAN".equals(kondisi) || "RUSAK_BERAT".equals(kondisi)) {
            kondisiKemasan = kondisi;
        }
    }

    @Override
    public void tampilkanDetail() {
        super.tampilkanDetail();
        System.out.println("Kondisi Kemasan : " + kondisiKemasan);
    }
}

// ===================== ITEM & TRANSAKSI =====================
class ItemBelanja {
    private final Barang barang;
    private final int jumlah;

    public ItemBelanja(Barang barang, int jumlah) {
        this.barang = barang;
        this.jumlah = jumlah;
    }

    public Barang getBarang() { return barang; }
    public int getJumlah() { return jumlah; }
    public long hitungSubtotal() { return (long) barang.getHarga() * jumlah; }
}

class Transaksi {
    private final String nomor;
    private final ArrayList<ItemBelanja> keranjang = new ArrayList<>();

    public Transaksi(String nomor) { this.nomor = nomor; }

    public String getNomor() { return nomor; }
    public boolean isKosong() { return keranjang.isEmpty(); }

    // Stok langsung dikurangi saat barang masuk keranjang
    public boolean tambahItem(Barang barang, int jumlah) {
        if (!barang.kurangiStok(jumlah)) return false;
        keranjang.add(new ItemBelanja(barang, jumlah));
        return true;
    }

    public long hitungTotal() {
        long total = 0;
        for (ItemBelanja item : keranjang) total += item.hitungSubtotal();
        return total;
    }

    public String eksporStruk(long bayar) throws IOException {
        String namaFile = "struk_" + nomor + ".txt";
        try (PrintWriter out = new PrintWriter(namaFile, "UTF-8")) {
            out.println("WARUNG MAKMUR JAYA - NOTA " + nomor);
            out.println("Jl. ZA. Pagar Alam No. 9-11, Labuhan Ratu, Kedaton, Bandar Lampung");
            out.println("----------------------------------------------------------------");
            for (ItemBelanja item : keranjang) {
                out.println(item.getBarang().getNama());
                out.println("  " + item.getJumlah() + " " + item.getBarang().getSatuan() + " x "
                        + Rupiah.format(item.getBarang().getHarga()) + " = "
                        + Rupiah.format(item.hitungSubtotal()));
            }
            out.println("----------------------------------------------------------------");
            out.println("Total     : " + Rupiah.format(hitungTotal()));
            out.println("Tunai     : " + Rupiah.format(bayar));
            out.println("Kembalian : " + Rupiah.format(bayar - hitungTotal()));
            out.println("----------------------------------------------------------------");
            out.println("Pengembang : Rakhmat Dedi G");
            out.println("Mahasiswa  : Muhamad Riva | NPM: 25316011 | Kelas: TK 25 PBO");
        }
        return namaFile;
    }
}

class Rupiah {
    public static String format(long nilai) {
        return "Rp " + String.format(Locale.US, "%,d", nilai).replace(',', '.');
    }
}
