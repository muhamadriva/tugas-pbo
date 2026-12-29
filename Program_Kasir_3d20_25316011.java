import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

/*
 * Program Kasir Warung Makmur Jaya - Versi 3d20 (Strategy Pattern Promo)
 * Pengembang : Rakhmat Dedi G
 * Mahasiswa  : Muhamad Riva | NPM 25316011 | Kelas TK 25 PBO
 */

public class Program_Kasir_3d20_25316011 {
    static final Scanner in = new Scanner(System.in);
    static final Map<String, Barang> katalog = new LinkedHashMap<>();
    static final Member[] members = { new Member("Pak Andi", 1200), new Member("Mba Rina", 0) };
    static final StrategiPromo[] promos = {
        new TanpaPromo(), new PromoJumatBerkah(), new PromoHariRaya(),
        new PromoBundling(), new PromoAkhirBulan_25316011()
    };
    static int nomorNota = 0;
    static long omzet = 0;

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
        tambah(new Minuman("BRG06", "Sirup Botol", 16000, 30, "PENYOK"));
        tambah(new Umum("BRG12", "Roti Tawar", 12000, 5, "TIDAK LAYAK"));
        tambah(new Sembako("BRG13", "Minyak Goreng", 21000, 30, "BAIK"));
        tambah(new Umum("BRG17", "Biskuit Kaleng", 13500, 30, "HAMPIR ED"));

        System.out.println("=== WARUNG MAKMUR JAYA - KASIR 3d20 ===");
        System.out.println("Muhamad Riva | 25316011 | TK 25 PBO");
        while (true) {
            System.out.println("\n1. Transaksi Baru\n0. Tutup Kasir");
            if (bacaAngka("Pilih: ", 0, 1) == 0) break;
            transaksi();
        }
        System.out.println("Kasir ditutup. Nota: " + nomorNota + ", omzet: " + rp(omzet));
    }

    static void transaksi() {
        System.out.println("\n0. Non-Member");
        for (int i = 0; i < members.length; i++)
            System.out.println((i + 1) + ". " + members[i].nama + " (" + members[i].poin + " poin)");
        int m = (int) bacaAngka("Pilih pelanggan: ", 0, members.length);
        Member member = m == 0 ? null : members[m - 1];

        System.out.println();
        for (Barang b : katalog.values())
            System.out.printf("%s  %-16s %-8s %-10s stok %-3d %s%n",
                b.kode, b.nama, b.kategori(), rp(b.hargaJual()), b.stok, b.kondisi);

        Map<Barang, Integer> keranjang = new LinkedHashMap<>();
        while (true) {
            String kode = baca("Kode barang (selesai = 0): ").toUpperCase();
            if (kode.equals("0")) break;
            Barang b = katalog.get(kode);
            if (b == null) { System.out.println("Kode tidak ditemukan."); continue; }
            if (!b.layakJual()) { System.out.println("DITOLAK: " + kode + " TIDAK LAYAK dijual."); continue; }
            int sisa = b.stok - keranjang.getOrDefault(b, 0);
            if (sisa == 0) { System.out.println("Stok habis."); continue; }
            int qty = (int) bacaAngka("Jumlah (1-" + sisa + "): ", 1, sisa);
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

        long poinBaru = member == null ? 0 : akhir / 100;
        if (member != null) member.poin += poinBaru - redeem;
        for (Map.Entry<Barang, Integer> e : keranjang.entrySet()) e.getKey().stok -= e.getValue();
        omzet += akhir;
        nomorNota++;

        StringBuilder s = new StringBuilder("===== WARUNG MAKMUR JAYA =====\n");
        s.append("Kasir: Muhamad Riva (25316011) - TK 25 PBO\n");
        s.append("Pelanggan: ").append(member == null ? "Non-Member" : member.nama).append('\n');
        for (Map.Entry<Barang, Integer> e : keranjang.entrySet())
            s.append(e.getKey().nama).append(" x").append(e.getValue()).append(" = ")
             .append(rp(e.getKey().hargaJual() * e.getValue())).append('\n');
        s.append("Total belanja : ").append(rp(total)).append('\n');
        s.append(promo.nama()).append(" : -").append(rp(potongan)).append('\n');
        s.append("Redeem poin   : -").append(rp(redeem)).append('\n');
        s.append("Total akhir   : ").append(rp(akhir)).append('\n');
        s.append("Bayar         : ").append(rp(bayar)).append('\n');
        s.append("Kembalian     : ").append(rp(bayar - akhir)).append('\n');
        if (member != null)
            s.append("Poin +").append(poinBaru).append(" (saldo ").append(member.poin).append(" poin)\n");
        System.out.println("\n" + s);

        String file = "struk_" + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss"))
            + "_" + nomorNota + ".txt";
        try (PrintWriter out = new PrintWriter(new FileWriter(file))) {
            out.print(s);
            System.out.println("Nota disimpan: " + file);
        } catch (IOException e) {
            System.out.println("Gagal menyimpan nota: " + e.getMessage());
        }
    }
}

abstract class Barang {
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

    boolean layakJual() { return !kondisi.equals("TIDAK LAYAK"); }

    long hargaJual() {
        int diskon = kondisi.equals("PENYOK") ? 10 : kondisi.equals("HAMPIR ED") ? 15 : 0;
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
    Member(String nama, long poin) { this.nama = nama; this.poin = poin; }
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
