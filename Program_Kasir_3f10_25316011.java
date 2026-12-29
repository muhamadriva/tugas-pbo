import java.io.*;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.*;

public class Program_Kasir_3f10_25316011 {
    static final String namaMahasiswa = "Muhamad Riva";
    static final String npmMahasiswa = "25316011";
    static final String kelasMahasiswa = "TK25A";

    public static void main(String[] args) {
        Util.biodata("PROGRAM KASIR 3f10");
        BarangRepository barangRepo = new CsvBarangRepository("katalog_3f10.csv");
        CsvPelangganRepository pelangganRepo = new CsvPelangganRepository("pelanggan_3f10.csv");
        Kasir kasir = new Kasir(barangRepo, pelangganRepo, new CsvTransaksiRepository("detail_3f10.csv"));
        kasir.jalankan();
        Util.biodata("PROGRAM SELESAI");
    }
}

class Util {
    static final Scanner IN = new Scanner(System.in);
    static final DateTimeFormatter TGL = DateTimeFormatter.ofPattern("dd-MM-yyyy");

    static void biodata(String judul) {
        System.out.println("==================================================");
        System.out.println(judul);
        System.out.println(identitas());
        System.out.println("==================================================");
    }

    static String identitas() {
        return "Nama: " + Program_Kasir_3f10_25316011.namaMahasiswa
                + " | NPM: " + Program_Kasir_3f10_25316011.npmMahasiswa
                + " | Kelas: " + Program_Kasir_3f10_25316011.kelasMahasiswa;
    }

    static String baca(String pesan) {
        System.out.print(pesan);
        if (!IN.hasNextLine()) {
            System.out.println("\n[INFO] Input berakhir, program ditutup.");
            System.exit(0);
        }
        return IN.nextLine().trim();
    }

    static int bacaBilanganBulat(String pesan) {
        while (true) {
            try {
                int nilai = Integer.parseInt(baca(pesan));
                if (nilai >= 0) return nilai;
                System.out.println("[GALAT] Angka tidak boleh negatif!");
            } catch (NumberFormatException e) {
                System.out.println("[GALAT] Input harus berupa bilangan bulat yang valid (tertangkap NumberFormatException)!");
            }
        }
    }

    static String rp(int n) {
        return "Rp " + String.format(Locale.US, "%,d", n).replace(',', '.');
    }

    static void tulis(String file, List<String> baris, boolean tambah) {
        try (PrintWriter pw = new PrintWriter(new OutputStreamWriter(
                new FileOutputStream(file, tambah), StandardCharsets.UTF_8))) {
            for (String b : baris) pw.println(b);
            if (pw.checkError()) System.out.println("[CSV-WARN] Gagal menulis " + file);
        } catch (IOException e) {
            System.out.println("[CSV-WARN] Tidak bisa menyimpan " + file + ": " + e.getMessage());
        }
    }

    /** Membaca semua baris; null jika file tidak ada. */
    static List<String> bacaFile(String file) {
        BufferedReader br = null;
        List<String> hasil = new ArrayList<>();
        try {
            br = new BufferedReader(new InputStreamReader(new FileInputStream(file), StandardCharsets.UTF_8));
            String s;
            while ((s = br.readLine()) != null) {
                if (!s.trim().isEmpty()) hasil.add(s);
            }
            return hasil;
        } catch (FileNotFoundException e) {
            System.out.println("[RECOVERY] " + file + " tidak ditemukan, dibuat data awal.");
            return null;
        } catch (IOException e) {
            System.out.println("[RECOVERY] Gagal membaca " + file + ": " + e.getMessage());
            return hasil;
        } finally {
            try {
                if (br != null) br.close();
            } catch (IOException e) {
                System.out.println("[CSV-WARN] Gagal menutup " + file);
            }
            System.out.println("[FINALLY] Pembaca " + file + " selesai ditutup rapi.");
        }
    }
}

abstract class Barang {
    protected String kode, nama, kategori;
    protected int harga, stok;
    protected LocalDate expired;
    protected String satuan_25316011;

    Barang(String kode, String nama, int harga, int stok, String kategori, LocalDate expired) {
        this(kode, nama, harga, stok, kategori, expired, "unit");
    }

    Barang(String kode, String nama, int harga, int stok, String kategori, LocalDate expired, String satuan) {
        this.kode = kode;
        this.nama = nama;
        this.harga = harga;
        this.stok = stok;
        this.kategori = kategori;
        this.expired = expired;
        this.satuan_25316011 = satuan;
    }

    String getSatuan_25316011() { return satuan_25316011; }
    boolean kedaluwarsa() { return expired.isBefore(LocalDate.now()); }

    String keCsv() {
        return String.join(";", kode, nama, String.valueOf(harga), String.valueOf(stok),
                satuan_25316011, kategori, expired.format(Util.TGL));
    }
}

class BarangToko extends Barang {
    BarangToko(String kode, String nama, int harga, int stok, String kategori, LocalDate expired, String satuan) {
        super(kode, nama, harga, stok, kategori, expired, satuan);
    }
}

class Pelanggan implements Redeemable {
    final String id, nama;
    private int poin;

    Pelanggan(String id, String nama, int poin) {
        this.id = id;
        this.nama = nama;
        this.poin = poin;
    }

    public int getPoin() { return poin; }
    public void redeem(int jumlah) { poin -= jumlah; }
    void tambahPoin(int jumlah) { poin += jumlah; }
    String keCsv() { return id + ";" + nama + ";" + poin; }
}

interface Redeemable {
    int getPoin();
    void redeem(int jumlah);
}

interface Promo {
    String nama();
    int diskon(Map<Barang, Integer> keranjang, int total);
}

interface BarangRepository {
    List<Barang> muatSemua();
    void simpanSemua(List<Barang> daftar);
}

interface TransaksiRepository {
    void simpan(Map<Barang, Integer> keranjang);
}

class CsvBarangRepository implements BarangRepository {
    private final String file;

    CsvBarangRepository(String file) { this.file = file; }

    public List<Barang> muatSemua() {
        List<String> baris = Util.bacaFile(file);
        if (baris == null) {
            baris = seed();
            Util.tulis(file, baris, false);
        }
        List<Barang> daftar = new ArrayList<>();
        for (String s : baris) {
            try {
                String[] k = s.split(";");
                daftar.add(new BarangToko(k[0], k[1], Integer.parseInt(k[2]), Integer.parseInt(k[3]),
                        k[5], LocalDate.parse(k[6], Util.TGL), k[4]));
            } catch (NumberFormatException | ArrayIndexOutOfBoundsException | DateTimeParseException e) {
                System.out.println("[CSV-WARN] Baris barang rusak dilewati: " + s);
            }
        }
        return daftar;
    }

    public void simpanSemua(List<Barang> daftar) {
        List<String> baris = new ArrayList<>();
        for (Barang b : daftar) baris.add(b.keCsv());
        Util.tulis(file, baris, false);
    }

    private List<String> seed() {
        return new ArrayList<>(Arrays.asList(
                "BRG01;Beras Premium;15000;20;kg;SEMBAKO;31-12-2027",
                "BRG02;Gula Pasir;16000;30;kg;SEMBAKO;31-12-2027",
                "BRG10;Minyak Goreng;17600;25;liter;SEMBAKO;31-12-2027",
                "BRG13;Susu Segar;9000;30;botol;MINUMAN;01-01-2025",
                "BRG04;Teh Botol;12000;35;pak;MINUMAN;31-12-2027",
                "BRG05;Kopi Bubuk;14000;15;pak;MINUMAN;31-12-2027",
                "BRG07;Mie Instan;3500;100;bungkus;MAKANAN;31-12-2027",
                "BRG08;Sabun Mandi;5000;50;pcs;KEBUTUHAN;31-12-2028",
                "BRG17;Biskuit Kaleng;13500;40;kaleng;MAKANAN;31-12-2027",
                "BRG20;Pasta Gigi;11000;25;pcs;KEBUTUHAN;31-12-2028"));
    }
}

class CsvPelangganRepository {
    private final String file;

    CsvPelangganRepository(String file) { this.file = file; }

    List<Pelanggan> muatPelangganAman_25316011() {
        List<Pelanggan> daftar = new ArrayList<>();
        BufferedReader br = null;
        try {
            br = new BufferedReader(new InputStreamReader(new FileInputStream(file), StandardCharsets.UTF_8));
            String s;
            while ((s = br.readLine()) != null) {
                if (s.trim().isEmpty()) continue;
                try {
                    String[] k = s.split(";");
                    if (k.length < 3) {
                        System.out.println("[CSV-WARN] Kolom pelanggan kurang: " + s);
                        continue;
                    }
                    daftar.add(new Pelanggan(k[0], k[1], Integer.parseInt(k[2].trim())));
                } catch (NumberFormatException e) {
                    System.out.println("[CSV-WARN] Poin tidak valid, baris dilewati: " + s);
                }
            }
        } catch (FileNotFoundException e) {
            System.out.println("[RECOVERY] " + file + " tidak ditemukan, dibuat data awal.");
            daftar.add(new Pelanggan("MBR-2026-01", "Pak Andi", 1200));
            daftar.add(new Pelanggan("MBR-2026-02", "Ibu Sari", 0));
            daftar.add(new Pelanggan("MBR-2026-03", "Mba Rina", 0));
            simpanSemua(daftar);
        } catch (IOException e) {
            System.out.println("[RECOVERY] Gagal membaca " + file + ": " + e.getMessage());
        } finally {
            try {
                if (br != null) br.close();
            } catch (IOException e) {
                System.out.println("[CSV-WARN] Gagal menutup " + file);
            }
            System.out.println("[FINALLY] Pembaca " + file + " selesai ditutup rapi.");
        }
        return daftar;
    }

    void simpanSemua(List<Pelanggan> daftar) {
        List<String> baris = new ArrayList<>();
        for (Pelanggan p : daftar) baris.add(p.keCsv());
        Util.tulis(file, baris, false);
    }
}

class CsvTransaksiRepository implements TransaksiRepository {
    private final String file;

    CsvTransaksiRepository(String file) { this.file = file; }

    public void simpan(Map<Barang, Integer> keranjang) {
        List<String> baris = new ArrayList<>();
        for (Map.Entry<Barang, Integer> e : keranjang.entrySet()) {
            Barang b = e.getKey();
            baris.add(b.kode + ";" + b.nama + ";" + e.getValue() + ";" + b.getSatuan_25316011()
                    + ";" + (b.harga * e.getValue()));
        }
        Util.tulis(file, baris, true);
    }
}

class PromoKategori implements Promo {
    private final String nama;
    private final int persen;
    private final List<String> kategori;

    PromoKategori(String nama, int persen, String... kategori) {
        this.nama = nama;
        this.persen = persen;
        this.kategori = Arrays.asList(kategori);
    }

    public String nama() { return nama; }

    public int diskon(Map<Barang, Integer> keranjang, int total) {
        int dasar = 0;
        for (Map.Entry<Barang, Integer> e : keranjang.entrySet()) {
            if (kategori.contains(e.getKey().kategori)) dasar += e.getKey().harga * e.getValue();
        }
        return dasar * persen / 100;
    }
}

class PromoPotongan implements Promo {
    private final String nama;
    private final int minimal, potongan;

    PromoPotongan(String nama, int minimal, int potongan) {
        this.nama = nama;
        this.minimal = minimal;
        this.potongan = potongan;
    }

    public String nama() { return nama; }

    public int diskon(Map<Barang, Integer> keranjang, int total) {
        return total >= minimal ? potongan : 0;
    }
}

class Kasir {
    private final BarangRepository barangRepo;
    private final CsvPelangganRepository pelangganRepo;
    private final TransaksiRepository transaksiRepo;
    private int percobaanBayar_25316011 = 0;
    private int omset = 0;
    private final Promo[] promos = {
        new PromoPotongan("Tanpa Promo", 0, 0),
        new PromoKategori("Promo Jumat Berkah", 10, "MINUMAN", "SEMBAKO"),
        new PromoKategori("Promo Makanan 5%", 5, "MAKANAN"),
        new PromoPotongan("Potongan Belanja Besar", 100000, 5000)
    };

    Kasir(BarangRepository b, CsvPelangganRepository p, TransaksiRepository t) {
        barangRepo = b;
        pelangganRepo = p;
        transaksiRepo = t;
    }

    int validasiUangBayar_25316011(String input) {
        try {
            return Integer.parseInt(input.trim());
        } catch (NumberFormatException e) {
            System.out.println("[GALAT] Uang bayar harus berupa angka: " + input);
            return -1;
        } finally {
            percobaanBayar_25316011++;
            System.out.println("[FINALLY] Percobaan bayar ke-" + percobaanBayar_25316011);
        }
    }

    void jalankan() {
        List<Barang> barang = barangRepo.muatSemua();
        List<Pelanggan> pelanggan = pelangganRepo.muatPelangganAman_25316011();
        if (barang.isEmpty() || pelanggan.isEmpty()) {
            System.out.println("[GALAT] Data kosong. Hapus file CSV lalu jalankan ulang.");
            return;
        }
        do {
            transaksi(barang, pelanggan);
        } while (Util.bacaBilanganBulat("Transaksi lagi? (1=Ya, 0=Tutup): ") == 1);
        System.out.println("Omset sesi ini: " + Util.rp(omset));
        for (Barang b : barang) {
            System.out.println("Stok " + b.kode + " = " + b.stok + " " + b.getSatuan_25316011());
        }
    }

    private Pelanggan pilihPelanggan(List<Pelanggan> daftar) {
        for (int i = 0; i < daftar.size(); i++) {
            Pelanggan p = daftar.get(i);
            System.out.println("[" + (i + 1) + "] " + p.nama + " (" + p.getPoin() + " poin)");
        }
        while (true) {
            int n = Util.bacaBilanganBulat("Pilih pelanggan: ");
            if (n >= 1 && n <= daftar.size()) return daftar.get(n - 1);
            System.out.println("[GALAT] Pilihan tidak ada.");
        }
    }

    private Map<Barang, Integer> isiKeranjang(List<Barang> barang) {
        Map<Barang, Integer> keranjang = new LinkedHashMap<>();
        System.out.println("\nETALASE");
        for (int i = 0; i < barang.size(); i++) {
            Barang b = barang.get(i);
            System.out.printf("[%2d] %s %-16s %10s / %-8s stok %d%s%n", i + 1, b.kode, b.nama,
                    Util.rp(b.harga), b.getSatuan_25316011(), b.stok, b.kedaluwarsa() ? " (EXPIRED)" : "");
        }
        while (true) {
            int n = Util.bacaBilanganBulat("Nomor barang (0=Selesai): ");
            if (n == 0) {
                if (!keranjang.isEmpty()) return keranjang;
                System.out.println("[GALAT] Keranjang masih kosong.");
            } else if (n > barang.size()) {
                System.out.println("[GALAT] Barang tidak ada.");
            } else if (barang.get(n - 1).kedaluwarsa()) {
                System.out.println("[DITOLAK] " + barang.get(n - 1).nama + " sudah kedaluwarsa.");
            } else {
                Barang b = barang.get(n - 1);
                int qty = Util.bacaBilanganBulat("Jumlah: ");
                int sudah = keranjang.getOrDefault(b, 0);
                if (qty == 0 || qty > b.stok - sudah) {
                    System.out.println("[GALAT] Jumlah harus 1 sampai " + (b.stok - sudah) + ".");
                } else {
                    keranjang.put(b, sudah + qty);
                }
            }
        }
    }

    private Promo pilihPromo() {
        for (int i = 0; i < promos.length; i++) System.out.println("[" + (i + 1) + "] " + promos[i].nama());
        while (true) {
            int n = Util.bacaBilanganBulat("Pilih promo: ");
            if (n >= 1 && n <= promos.length) return promos[n - 1];
            System.out.println("[GALAT] Promo tidak ada.");
        }
    }

    private void transaksi(List<Barang> barang, List<Pelanggan> pelanggan) {
        Pelanggan p = pilihPelanggan(pelanggan);
        Map<Barang, Integer> keranjang = isiKeranjang(barang);
        int total = 0;
        for (Map.Entry<Barang, Integer> e : keranjang.entrySet()) total += e.getKey().harga * e.getValue();

        Promo promo = pilihPromo();
        int diskon = promo.diskon(keranjang, total);
        int redeem = 0;
        if (p.getPoin() > 0) {
            int batas = Math.min(p.getPoin(), total - diskon);
            redeem = Util.bacaBilanganBulat("Redeem poin (0-" + batas + "): ");
            while (redeem > batas) redeem = Util.bacaBilanganBulat("Maksimal " + batas + ". Redeem poin: ");
        }
        int akhir = total - diskon - redeem;
        System.out.println("Total tagihan: " + Util.rp(akhir));

        int bayar = validasiUangBayar_25316011(Util.baca("Uang dibayar: "));
        while (bayar < akhir) {
            System.out.println("[GALAT] Pembayaran tidak valid atau kurang.");
            bayar = validasiUangBayar_25316011(Util.baca("Uang dibayar: "));
        }

        for (Map.Entry<Barang, Integer> e : keranjang.entrySet()) e.getKey().stok -= e.getValue();
        p.redeem(redeem);
        int poinBaru = akhir / 100;
        p.tambahPoin(poinBaru);
        omset += akhir;

        List<String> nota = new ArrayList<>();
        nota.add("=================== NOTA ===================");
        nota.add(Util.identitas());
        for (Map.Entry<Barang, Integer> e : keranjang.entrySet()) {
            Barang b = e.getKey();
            nota.add(e.getValue() + " " + b.getSatuan_25316011() + " " + b.nama + " = " + Util.rp(b.harga * e.getValue()));
        }
        nota.add("Total Belanja       : " + Util.rp(total));
        nota.add("Promo (" + promo.nama() + "): -" + Util.rp(diskon));
        nota.add("Redeem Poin         : -" + Util.rp(redeem));
        nota.add("Total Tagihan Akhir : " + Util.rp(akhir));
        nota.add("Uang Dibayar        : " + Util.rp(bayar));
        nota.add("Uang Kembalian      : " + Util.rp(bayar - akhir));
        nota.add("Poin Transaksi Ini  : +" + poinBaru + " poin");
        nota.add("Pelanggan           : " + p.nama + " [" + p.id + " | Saldo Poin: " + p.getPoin() + "]");
        for (String s : nota) System.out.println(s);

        Util.tulis("Struk_" + System.currentTimeMillis() + ".txt", nota, false);
        transaksiRepo.simpan(keranjang);
        barangRepo.simpanSemua(barang);
        pelangganRepo.simpanSemua(pelanggan);
    }
}
