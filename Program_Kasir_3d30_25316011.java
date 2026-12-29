import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.*;

/*
 * Program Kasir Warung Makmur Jaya - Versi 3d30 (Multi-Interface)
 * Pengembang : Rakhmat Dedi G
 * Mahasiswa  : Muhamad Riva | NPM 25316011 | Kelas TK 25 PBO
 */

public class Program_Kasir_3d30_25316011 {
    static final Scanner in = new Scanner(System.in);
    static final Map<String, Barang> katalog = new LinkedHashMap<>();
    static final Member[] members = { new Member("Pak Andi", "MBR-2026-01", 1200), new Member("Mba Rina", "MBR-2026-02", 0),
        new Member("Ibu Sari", null, 0) };
    static final StrategiPromo[] promos = {
        new TanpaPromo(), new PromoJumatBerkah(), new PromoHariRaya(),
        new PromoBundling(), new PromoAkhirBulan_25316011()
    };
    static int nomorNota = 0;
    static long omzet = 0;
    static final List<Auditable_25316011> audit = new ArrayList<>();
    static final String BIODATA = "Muhamad Riva | NPM 25316011 | TK 25 PBO";
    static final String[] MENU = { "BRG05", "BRG07", "BRG13", "BRG16", "BRG17", "BRG18", "BRG06" };

    static void tambah(Barang b) { katalog.put(b.kode, b); }

    static String rp(long n) { return "Rp " + String.format(Locale.US, "%,d", n).replace(',', '.'); }

    static String baca(String pesan) {
        System.out.print(pesan);
        if (!in.hasNextLine()) System.exit(0);
        return in.nextLine().trim();
    }

    static long bacaAngka(String pesan, long min, long max) {
        while (true) {
            try {
                long n = Long.parseLong(baca(pesan));
                if (n >= min && n <= max) return n;
            } catch (NumberFormatException e) {
                // jatuh ke pesan kesalahan di bawah
            }
            System.out.println("Input tidak valid, coba lagi.");
        }
    }

    public static void main(String[] args) {
        tambah(new Sembako("BRG05", "Beras 2 Kg", 28000, 30, "BAIK"));
        tambah(new Minuman("BRG06", "Sirup Botol", 16000, 30, "PENYOK"));
        tambah(new Umum("BRG07", "Sabun Cuci", 7500, 30, "KHUSUS"));
        tambah(new Sembako("BRG13", "Minyak Goreng", 21000, 30, "BAIK"));
        tambah(new Umum("BRG16", "Telur Retak", 25000, 5, "RUSAK_BERAT"));
        tambah(new Umum("BRG17", "Biskuit Kaleng", 13500, 30, "HAMPIR ED"));
        tambah(new Umum("BRG18", "Deterjen", 19500, 30, "BAIK"));
        audit.addAll(katalog.values());
        System.out.println("=== WARUNG MAKMUR JAYA - KASIR 3d30 ===");
        System.out.println(BIODATA);
        while (true) {
            System.out.println("\n1. Transaksi Baru\n0. Tutup Kasir");
            if (bacaAngka("Pilih: ", 0, 1) == 0) break;
            transaksi();
        }
        System.out.println("\n=== LAPORAN AUDIT MULTI-INTERFACE ===");
        for (Auditable_25316011 x : audit) System.out.println(x.cetakLaporanInterface_25316011());
        System.out.println("Kasir ditutup. Nota: " + nomorNota + ", total omzet shift: " + rp(omzet));
        System.out.println("--- " + BIODATA + " ---");
    }

    static void transaksi() {
        System.out.println("\n0. Non-Member");
        for (int i = 0; i < members.length; i++)
            System.out.println((i + 1) + ". " + members[i].status());
        int m = (int) bacaAngka("Pilih pelanggan: ", 0, members.length);
        Member member = m == 0 ? null : members[m - 1];

        System.out.println();
        for (int i = 0; i < MENU.length; i++) {
            Barang b = katalog.get(MENU[i]);
            System.out.printf("%d. %s  %-16s %-10s stok %-3d %s%n",
                i + 1, b.kode, b.nama, rp(b.hargaJual()), b.stok, b.kondisi);
        }
        System.out.println("8. Input kode barang + jumlah\n9. Input cepat 1 unit lewat kode\n0. Selesai");

        Map<Barang, Integer> keranjang = new LinkedHashMap<>();
        while (true) {
            int pilih = (int) bacaAngka("Pilih menu (0-9): ", 0, 9);
            if (pilih == 0) break;
            String kode = pilih <= 7 ? MENU[pilih - 1] : baca("Kode barang: ").toUpperCase();
            Barang b = katalog.get(kode);
            if (b == null) { System.out.println("Kode tidak ditemukan."); continue; }
            if (!b.layakJual()) { System.out.println("DITOLAK: " + kode + " " + b.kondisi + ", tidak layak dijual."); continue; }
            int sisa = b.stok - keranjang.getOrDefault(b, 0);
            if (sisa == 0) { System.out.println("Stok habis."); continue; }
            int qty = pilih == 9 ? 1 : (int) bacaAngka("Jumlah (1-" + sisa + "): ", 1, sisa);
            keranjang.merge(b, qty, Integer::sum);
        }
        if (keranjang.isEmpty()) { System.out.println("Transaksi dibatalkan."); return; }

        long total = 0;
        for (Map.Entry<Barang, Integer> e : keranjang.entrySet())
            total += e.getKey().hargaJual() * e.getValue();
        System.out.println("Total belanja: " + rp(total));

        System.out.println("\nPILIH STRATEGI PROMO TRANSAKSI:");
        System.out.println("  1. Tanpa Promo        - Harga normal setelah diskon kondisi produk");
        System.out.println("  2. Promo Jumat Berkah - Diskon ekstra 10% kategori Sembako/Minuman (min Rp 30.000)");
        System.out.println("  3. Promo Hari Raya    - Potongan langsung Rp 10.000 (min belanja Rp 75.000)");
        System.out.println("  4. Promo Bundling     - Potongan Rp 2.500 per kelipatan 3 unit produk yang sama");
        System.out.println("  5. Promo Akhir Bulan  - Potongan Rp 5.000 (min 2 jenis barang & Rp 40.000)");
        StrategiPromo promo = promos[(int) bacaAngka("Pilih Strategi Promo (1-5): ", 1, 5) - 1];
        long potongan = promo.potongan(keranjang, total);
        long akhir = total - potongan;
        System.out.println("[PROMO] " + promo.nama() + " diterapkan: -" + rp(potongan)
            + ". Total setelah promo: " + rp(akhir));

        long redeem = 0;
        if (member != null && member.poin > 0)
            redeem = bacaAngka("Redeem poin (0-" + Math.min(member.poin, akhir) + "): ",
                0, Math.min(member.poin, akhir));
        akhir -= redeem;
        System.out.println("Total akhir: " + rp(akhir));
        long bayar = bacaAngka("Bayar: ", akhir, 1_000_000_000L);

        boolean punyaPoin = member != null && member.id != null;
        long poinBaru = punyaPoin ? akhir / 100 : 0;
        if (punyaPoin) member.poin += poinBaru - redeem;
        for (Map.Entry<Barang, Integer> e : keranjang.entrySet()) e.getKey().stok -= e.getValue();
        omzet += akhir;
        nomorNota++;
        String id = "TRX261201-" + String.format("%03d", nomorNota);
        Transaksi trx = new Transaksi(id, total, potongan, redeem);
        audit.add(trx);

        StringBuilder s = new StringBuilder("===== WARUNG MAKMUR JAYA =====\n");
        s.append(BIODATA).append("\nNo. Transaksi : ").append(id).append('\n');
        for (Map.Entry<Barang, Integer> e : keranjang.entrySet())
            s.append(e.getKey().nama).append(" x").append(e.getValue()).append(" = ")
             .append(rp(e.getKey().hargaJual() * e.getValue())).append('\n');
        s.append("Total Belanja         : ").append(rp(total)).append('\n');
        s.append("Promo (").append(promo.nama()).append("): -").append(rp(potongan)).append('\n');
        s.append("Redeem Poin (").append(redeem).append(" pt) : -").append(rp(redeem)).append('\n');
        s.append("Total Tagihan Akhir   : ").append(rp(akhir)).append('\n');
        s.append("Uang Dibayar          : ").append(rp(bayar)).append('\n');
        s.append("Uang Kembalian        : ").append(rp(bayar - akhir)).append('\n');
        s.append("Poin Transaksi Ini    : +").append(poinBaru).append(" poin\n");
        s.append("Status Pelanggan      : ").append(member == null ? "Non-Member" : member.status()).append('\n');
        s.append("--- Terima kasih | ").append(BIODATA).append(" ---\n");
        System.out.println("\n" + s);

        String file = "struk_" + id + ".txt";
        try (PrintWriter out = new PrintWriter(new FileWriter(file))) {
            out.print(s);
            System.out.println("Nota disimpan: " + file);
        } catch (IOException e) {
            System.out.println("Gagal menyimpan nota: " + e.getMessage());
        }
    }
}

interface Diskonable {
    long hitungNominalDiskon();
    long hitungHargaSetelahDiskon();
}

interface Auditable_25316011 {
    String cetakLaporanInterface_25316011();
}

class Transaksi implements Diskonable, Auditable_25316011 {
    final String id;
    final long total, potonganPromo, potonganPoin;

    Transaksi(String id, long total, long potonganPromo, long potonganPoin) {
        this.id = id;
        this.total = total;
        this.potonganPromo = potonganPromo;
        this.potonganPoin = potonganPoin;
    }

    long hitungTotalTagihan() { return total; }
    public long hitungNominalDiskon() { return potonganPromo + potonganPoin; }
    public long hitungHargaSetelahDiskon() { return hitungTotalTagihan() - hitungNominalDiskon(); }

    public String cetakLaporanInterface_25316011() {
        return "[AUDIT] Transaksi " + id + " | diskon " + hitungNominalDiskon()
            + " | akhir " + hitungHargaSetelahDiskon();
    }
}

abstract class Barang implements Diskonable, Auditable_25316011 {
    final String kode, nama, kondisi;
    final long harga;
    int stok;

    Barang(String kode, String nama, long harga, int stok, String kondisi) {
        this.kode = kode;
        this.nama = nama;
        this.harga = harga;
        this.stok = stok;
        this.kondisi = kondisi;
    }

    abstract String kategori();

    boolean layakJual() { return !kondisi.equals("RUSAK_BERAT"); }

    public long hitungNominalDiskon() { return harga - hargaJual(); }
    public long hitungHargaSetelahDiskon() { return hargaJual(); }

    public String cetakLaporanInterface_25316011() {
        return "[AUDIT] Barang " + kode + " | diskon " + hitungNominalDiskon()
            + " | akhir " + hitungHargaSetelahDiskon();
    }

    long hargaJual() {
        int diskon = kondisi.equals("KHUSUS") ? 20 : kondisi.equals("PENYOK") ? 10 : kondisi.equals("HAMPIR ED") ? 15 : 0;
        return harga * (100 - diskon) / 100;
    }
}

class Sembako extends Barang {
    Sembako(String k, String n, long h, int s, String c) { super(k, n, h, s, c); }
    String kategori() { return "Sembako"; }
}

class Minuman extends Barang {
    Minuman(String k, String n, long h, int s, String c) { super(k, n, h, s, c); }
    String kategori() { return "Minuman"; }
}

class Umum extends Barang {
    Umum(String k, String n, long h, int s, String c) { super(k, n, h, s, c); }
    String kategori() { return "Umum"; }
}

class Member {
    final String nama;
    long poin;
    final String id; // null = pelanggan reguler
    Member(String nama, String id, long poin) { this.nama = nama; this.id = id; this.poin = poin; }

    String status() {
        if (id == null) return nama + " [Reguler]";
        return nama + " [Member: " + id + " | Saldo Poin: " + String.format(Locale.US, "%,d", poin).replace(',', '.') + " poin]";
    }
}

interface StrategiPromo {
    String nama();
    long potongan(Map<Barang, Integer> keranjang, long total);
}

class TanpaPromo implements StrategiPromo {
    public String nama() { return "Tanpa Promo"; }
    public long potongan(Map<Barang, Integer> k, long total) { return 0; }
}

class PromoJumatBerkah implements StrategiPromo {
    public String nama() { return "Promo Jumat Berkah"; }
    public long potongan(Map<Barang, Integer> k, long total) {
        if (total < 30000) return 0;
        long dasar = 0;
        for (Map.Entry<Barang, Integer> e : k.entrySet()) {
            String kat = e.getKey().kategori();
            if (kat.equals("Sembako") || kat.equals("Minuman"))
                dasar += e.getKey().hargaJual() * e.getValue();
        }
        return dasar * 10 / 100;
    }
}

class PromoHariRaya implements StrategiPromo {
    public String nama() { return "Promo Hari Raya"; }
    public long potongan(Map<Barang, Integer> k, long total) {
        return total >= 75000 ? 10000 : 0;
    }
}

class PromoBundling implements StrategiPromo {
    public String nama() { return "Promo Bundling"; }
    public long potongan(Map<Barang, Integer> k, long total) {
        long p = 0;
        for (int qty : k.values()) p += (qty / 3) * 2500L;
        return p;
    }
}

class PromoAkhirBulan_25316011 implements StrategiPromo {
    public String nama() { return "Promo Akhir Bulan"; }
    public long potongan(Map<Barang, Integer> k, long total) {
        return (k.size() >= 2 && total >= 40000) ? 5000 : 0;
    }
}
