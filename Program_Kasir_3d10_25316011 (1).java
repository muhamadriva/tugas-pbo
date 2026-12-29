import java.io.IOException;
import java.io.PrintWriter;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Scanner;

public class Program_Kasir_3d10_25316011 {
    static final String BIODATA = "Muhamad Riva | NPM 25316011 | Kelas TK25A";
    static final Scanner in = new Scanner(System.in);
    static final List<Barang> katalog = new ArrayList<>();
    static long omset = 0;
    static int nomorTrx = 0;

    public static void main(String[] args) {
        katalog.add(new BarangKonsumsi("BRG03", "Minyak Goreng 1 L", "Sembako", 16500, 25, "30-06-2027"));
        katalog.add(new BarangKonsumsi("BRG11", "Biskuit Kelapa Kaleng 450 g", "Makanan Ringan", 25000, 20, "09-12-2026"));
        katalog.add(new BarangRumahTangga("BRG16", "Ember Plastik", "Perlengkapan Rumah", 18000, 10, "RUSAK_BERAT"));
        katalog.add(new BarangRumahTangga("BRG20", "Karbol Wangi", "Perlengkapan Rumah", 13000, 30, "RUSAK_RINGAN"));
        Pelanggan andi = new Pelanggan("Pak Andi", "MBR-2026-01", 1200);
        Pelanggan sari = new Pelanggan("Ibu Sari", null, 0);

        System.out.println("=== WARUNG MAKMUR JAYA - KASIR 3D10 ===");
        System.out.println(BIODATA);
        while (true) {
            System.out.println("\nPelanggan: [1] Pak Andi  [2] Ibu Sari  [0] Tutup Kasir");
            String pilih = baca("Pilih: ");
            if (pilih.equals("0")) break;
            if (pilih.equals("1")) transaksi(andi);
            else if (pilih.equals("2")) transaksi(sari);
            else System.out.println("Pilihan tidak valid.");
        }
        System.out.println("\nTotal Omset Shift : " + Barang.rp(omset));
        System.out.println(BIODATA);
    }

    static String baca(String label) {
        System.out.print(label);
        return in.hasNextLine() ? in.nextLine().trim() : "0";
    }

    static int bacaAngka(String label) {
        try {
            return Integer.parseInt(baca(label));
        } catch (NumberFormatException e) {
            return -1;
        }
    }

    static Barang cari(String kunci, boolean bolehNama) {
        for (Barang b : katalog) {
            if (b.kode.equalsIgnoreCase(kunci)) return b;
        }
        if (bolehNama && !kunci.isEmpty()) {
            for (Barang b : katalog) {
                if (b.nama.toLowerCase().contains(kunci.toLowerCase())) return b;
            }
        }
        return null;
    }

    static void transaksi(Pelanggan p) {
        StringBuilder rincian = new StringBuilder();
        int total = 0;
        while (true) {
            System.out.println("\n[7] Detail Katalog  [8] Input Kode  [9] Cari Kode/Nama  [0] Bayar");
            String menu = baca("Menu: ");
            if (menu.equals("0")) break;
            if (menu.equals("7")) {
                System.out.println("INSPEKSI DETAIL SUBCLASS (KONTRAK ABSTRAK BARANG):");
                for (Barang b : katalog) b.tampilkanDetail();
                continue;
            }
            if (!menu.equals("8") && !menu.equals("9")) {
                System.out.println("Menu tidak valid.");
                continue;
            }
            Barang b = cari(baca("Barang: "), menu.equals("9"));
            if (b == null) {
                System.out.println("Barang tidak ditemukan.");
                continue;
            }
            if (!b.isLayakJual()) {
                System.out.println("DITOLAK: " + b.nama + " tidak layak jual (" + b.getStatusJual() + ").");
                continue;
            }
            int jumlah = bacaAngka("Jumlah: ");
            if (jumlah <= 0 || jumlah > b.getStok()) {
                System.out.println("Jumlah tidak valid. Stok: " + b.getStok());
                continue;
            }
            b.kurangiStok(jumlah);
            int sub = (int) Math.round(b.hitungHargaJual()) * jumlah;
            total += sub;
            rincian.append(b.kode).append(' ').append(b.nama).append(" x").append(jumlah)
                   .append(" = ").append(Barang.rp(sub)).append('\n')
                   .append("  ").append(b.getInfoKhusus()).append('\n');
            System.out.println("Ditambahkan: " + b.nama + " " + Barang.rp(sub));
        }
        if (total == 0) {
            System.out.println("Transaksi kosong, dibatalkan.");
            return;
        }

        int redeem = 0;
        int maks = p.hitungMaksimalRedeem_25316011(total);
        System.out.println("Total Belanja: " + Barang.rp(total));
        if (maks >= 1000) {
            int minta = bacaAngka("Tukar poin (min 1000, maks " + maks + ", 0 = tidak): ");
            if (minta >= 1000 && minta <= maks) redeem = minta;
            else if (minta != 0) System.out.println("Redeem ditolak.");
        }
        int akhir = total - redeem;
        System.out.println("Total Tagihan: " + Barang.rp(akhir));
        int bayar = bacaAngka("Uang Dibayar: ");
        while (bayar < akhir) {
            if (!in.hasNextLine()) return;
            bayar = bacaAngka("Uang kurang/tidak valid. Uang Dibayar: ");
        }

        int poinBaru = p.isMember() ? akhir / 100 : 0;
        p.poin = p.poin - redeem + poinBaru;
        omset += akhir;
        String id = String.format("TRX261201-%03d", ++nomorTrx);
        String struk = "=== WARUNG MAKMUR JAYA ===\n" + BIODATA + "\nNota: " + id + "\n\n" + rincian
                + "\nTotal Belanja         : " + Barang.rp(total)
                + "\nRedeem Poin           : -" + Barang.rp(redeem)
                + "\nTotal Tagihan Akhir   : " + Barang.rp(akhir)
                + "\nUang Dibayar          : " + Barang.rp(bayar)
                + "\nUang Kembalian        : " + Barang.rp(bayar - akhir)
                + "\nPoin Transaksi Ini    : +" + poinBaru + " poin"
                + "\nStatus Pelanggan      : " + p.status()
                + "\n\n" + BIODATA + "\n";
        System.out.println("\n" + struk);
        try (PrintWriter out = new PrintWriter("struk_" + id + ".txt", "UTF-8")) {
            out.print(struk);
            System.out.println("Nota tersimpan: struk_" + id + ".txt");
        } catch (IOException e) {
            System.out.println("Gagal menyimpan nota: " + e.getMessage());
        }
    }
}

abstract class Barang {
    protected final String kode, nama, kategori;
    protected final int hargaNormal;
    private int stok;

    Barang(String kode, String nama, String kategori, int hargaNormal, int stok) {
        this.kode = kode;
        this.nama = nama;
        this.kategori = kategori;
        this.hargaNormal = hargaNormal;
        this.stok = stok;
    }

    public abstract double hitungHargaJual();
    public abstract String getInfoKhusus();
    public abstract String getStatusJual();
    public abstract boolean isLayakJual();
    public abstract String getRekomendasiPenanganan_25316011();

    public int getStok() { return stok; }
    public void kurangiStok(int jumlah) { stok -= jumlah; }

    static String rp(double n) {
        return "Rp " + String.format(Locale.US, "%,d", Math.round(n)).replace(',', '.');
    }

    public void tampilkanDetail() {
        System.out.println(getInfoKhusus() + " " + kode + " - " + nama + " (" + kategori + ")");
        System.out.println("Harga Normal : " + rp(hargaNormal) + " | Harga Jual: " + rp(hitungHargaJual()) + " | Stok: " + stok);
        System.out.println("Status Jual  : " + getStatusJual());
        System.out.println("Penanganan   : " + getRekomendasiPenanganan_25316011());
    }
}

class BarangKonsumsi extends Barang {
    static final LocalDate TANGGAL_SIMULASI = LocalDate.of(2026, 12, 1);
    private final String tglExp;

    BarangKonsumsi(String kode, String nama, String kategori, int harga, int stok, String tglExp) {
        super(kode, nama, kategori, harga, stok);
        this.tglExp = tglExp;
    }

    private long sisaHari() {
        LocalDate exp = LocalDate.parse(tglExp, DateTimeFormatter.ofPattern("dd-MM-yyyy"));
        return ChronoUnit.DAYS.between(TANGGAL_SIMULASI, exp);
    }

    @Override public boolean isLayakJual() { return sisaHari() > 0; }
    @Override public double hitungHargaJual() { return sisaHari() <= 30 ? hargaNormal * 80 / 100.0 : hargaNormal; }
    @Override public String getInfoKhusus() { return "[Info Konsumsi | Exp: " + tglExp + "]"; }
    @Override public String getStatusJual() {
        if (!isLayakJual()) return "KADALUARSA";
        return sisaHari() <= 30 ? "DISKON 20%" : "NORMAL";
    }
    @Override public String getRekomendasiPenanganan_25316011() {
        if (!isLayakJual()) return "Tarik dari rak dan musnahkan";
        return sisaHari() <= 30 ? "Pajang di depan, jual lebih dulu" : "Simpan di tempat kering";
    }
}

class BarangRumahTangga extends Barang {
    private final String kondisi;

    BarangRumahTangga(String kode, String nama, String kategori, int harga, int stok, String kondisi) {
        super(kode, nama, kategori, harga, stok);
        this.kondisi = kondisi;
    }

    @Override public boolean isLayakJual() { return !kondisi.equals("RUSAK_BERAT"); }
    @Override public double hitungHargaJual() {
        return kondisi.equals("RUSAK_RINGAN") ? hargaNormal * 85 / 100.0 : hargaNormal;
    }
    @Override public String getInfoKhusus() { return "[Info Rumah Tangga | Kemasan: " + kondisi + "]"; }
    @Override public String getStatusJual() {
        if (!isLayakJual()) return "TIDAK LAYAK JUAL";
        return kondisi.equals("RUSAK_RINGAN") ? "DISKON 15%" : "NORMAL";
    }
    @Override public String getRekomendasiPenanganan_25316011() {
        if (!isLayakJual()) return "Pisahkan dan retur ke pemasok";
        return kondisi.equals("RUSAK_RINGAN") ? "Kemas ulang dan jual dengan diskon" : "Pajang seperti biasa";
    }
}

class Pelanggan {
    final String nama, idMember;
    int poin;

    Pelanggan(String nama, String idMember, int poin) {
        this.nama = nama;
        this.idMember = idMember;
        this.poin = poin;
    }

    boolean isMember() { return idMember != null; }

    int hitungMaksimalRedeem_25316011(int total) {
        return isMember() ? Math.min(poin, total) : 0;
    }

    String status() {
        return nama + (isMember() ? " [Member: " + idMember + " | Saldo Poin: " + poin + " poin]" : " [Reguler]");
    }
}
