import java.io.BufferedReader;
import java.io.IOException;
import java.io.PrintWriter;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardOpenOption;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Scanner;

// Warung Makmur Jaya - Versi 3e20 (Repository + DAO Transaksi Header-Detail)
public class Program_Kasir_3e20_25316011 {
    public static void main(String[] args) {
        BarangRepository barangRepo = new CsvBarangRepository("katalog_3e20.csv");
        PelangganRepository pelangganRepo = new CsvPelangganRepository("pelanggan_3e20.csv");
        TransaksiDao transaksiDao = new CsvTransaksiDao("riwayat_transaksi_3e20.csv", "detail_item_3e20.csv");
        new Kasir(barangRepo, pelangganRepo, transaksiDao, new Scanner(System.in)).jalankan();
    }
}

// ===================== BIODATA & FORMAT =====================
class Biodata {
    static final String namaMahasiswa = "Muhamad Riva";
    static final String npmMahasiswa = "25316011";
    static final String kelasMahasiswa = "TK25A";
    static final String namaPengembang = "Rakhmat Dedi G";

    static String teks() {
        return "Nama: " + namaMahasiswa + " | NPM: " + npmMahasiswa + " | Kelas: " + kelasMahasiswa;
    }
}

class Format {
    static String rp(long nilai) {
        return "Rp " + String.format(Locale.forLanguageTag("id-ID"), "%,d", nilai);
    }
}

// ===================== INTERFACE (3d30) =====================
interface Diskonable {
    long hitungDiskonSatuan();
}

interface Cetakable {
    String cetakBaris();
}

// ===================== DOMAIN BARANG (3d10) =====================
abstract class Barang implements Diskonable, Cetakable {
    private final String kode;
    private final String nama;
    private final long harga;
    private int stok;
    private final int persenDiskon;
    private final String statusJual;          // NORMAL, EXPIRED, atau RUSAK_BERAT
    private String kategori = "Lainnya";
    protected String satuan_25316011;

    Barang(String kode, String nama, long harga, int stok, int persenDiskon, String statusJual) {
        this(kode, nama, harga, stok, persenDiskon, statusJual, "pcs");
    }

    // Constructor overload dengan "unit"
    Barang(String kode, String nama, long harga, int stok, int persenDiskon, String statusJual, String unit) {
        this.kode = kode;
        this.nama = nama;
        this.harga = harga;
        this.stok = stok;
        this.persenDiskon = persenDiskon;
        this.statusJual = statusJual;
        this.satuan_25316011 = unit;
    }

    abstract String getTipe();

    String getKode() { return kode; }
    String getNama() { return nama; }
    long getHarga() { return harga; }
    int getStok() { return stok; }
    int getPersenDiskon() { return persenDiskon; }
    String getStatusJual() { return statusJual; }
    String getSatuan_25316011() { return satuan_25316011; }

    String getKategori() { return kategori; }
    void setKategori(String kategori) { this.kategori = kategori; }
    boolean layakJual() { return statusJual.equals("NORMAL"); }

    void kurangiStok(int jumlah) {
        if (jumlah > 0 && jumlah <= stok) stok -= jumlah;
    }

    @Override
    public long hitungDiskonSatuan() { return harga * persenDiskon / 100; }

    long getHargaJual() { return harga - hitungDiskonSatuan(); }

    @Override
    public String cetakBaris() {
        return String.format("%-6s %-20s %-13s %11s %4d %-7s %s",
                kode, nama, getTipe(), Format.rp(getHargaJual()), stok, satuan_25316011, statusJual);
    }
}

class BarangKonsumsi extends Barang {
    BarangKonsumsi(String kode, String nama, long harga, int stok, int diskon, String status, String unit) {
        super(kode, nama, harga, stok, diskon, status, unit);
    }

    @Override
    String getTipe() { return "KONSUMSI"; }
}

class BarangRumahTangga extends Barang {
    BarangRumahTangga(String kode, String nama, long harga, int stok, int diskon, String status, String unit) {
        super(kode, nama, harga, stok, diskon, status, unit);
    }

    @Override
    String getTipe() { return "RUMAH_TANGGA"; }
}

// ===================== DOMAIN PELANGGAN =====================
abstract class Pelanggan {
    private final String id;
    private final String nama;

    Pelanggan(String id, String nama) {
        this.id = id;
        this.nama = nama;
    }

    String getId() { return id; }
    String getNama() { return nama; }

    abstract String getTipe();
    String getKodeMember() { return "-"; }
    abstract int getPoin();
    abstract int tambahPoin(long totalBayar);
    abstract boolean redeemPoin(int jumlah);
    abstract String info();
}

class PelangganReguler extends Pelanggan {
    PelangganReguler(String id, String nama) { super(id, nama); }

    @Override String getTipe() { return "REGULER"; }
    @Override int getPoin() { return 0; }
    @Override int tambahPoin(long totalBayar) { return 0; }
    @Override boolean redeemPoin(int jumlah) { return false; }
    @Override String info() { return getNama() + " [Reguler]"; }
}

class PelangganMember extends Pelanggan {
    private int poin;

    private final String kodeMember;

    PelangganMember(String id, String nama, String kodeMember, int poin) {
        super(id, nama);
        this.kodeMember = kodeMember;
        this.poin = poin;
    }

    @Override String getTipe() { return "MEMBER"; }
    @Override int getPoin() { return poin; }
    @Override String getKodeMember() { return kodeMember; }

    @Override
    int tambahPoin(long totalBayar) {
        int baru = (int) (totalBayar / 100);   // 1 poin tiap Rp 100
        poin += baru;
        return baru;
    }

    @Override
    boolean redeemPoin(int jumlah) {
        if (jumlah < 0 || jumlah > poin) return false;
        poin -= jumlah;
        return true;
    }

    @Override
    String info() {
        return getNama() + " [Member: " + kodeMember + " | Saldo Poin: " + poin + " poin]";
    }
}

// ===================== KERANJANG =====================
class ItemBelanja implements Cetakable {
    final Barang barang;
    int jumlah;

    ItemBelanja(Barang barang, int jumlah) {
        this.barang = barang;
        this.jumlah = jumlah;
    }

    long subtotal() { return barang.getHargaJual() * jumlah; }

    @Override
    public String cetakBaris() {
        return String.format("%-20s %3d %-7s x %10s = %11s", barang.getNama(), jumlah,
                barang.getSatuan_25316011(), Format.rp(barang.getHargaJual()), Format.rp(subtotal()));
    }
}

// ===================== STRATEGI PROMO (3d20) =====================
interface StrategiPromo {
    String namaPromo();
    long hitungPotongan(long total, List<ItemBelanja> keranjang);
}

class PromoTanpa implements StrategiPromo {
    public String namaPromo() { return "Tanpa Promo"; }
    public long hitungPotongan(long total, List<ItemBelanja> keranjang) { return 0; }
}

class PromoJumatBerkah implements StrategiPromo {
    public String namaPromo() { return "Promo Jumat Berkah"; }
    public long hitungPotongan(long total, List<ItemBelanja> keranjang) {
        long dasar = 0;     // hanya kategori Sembako & Minuman
        for (ItemBelanja item : keranjang) {
            String k = item.barang.getKategori();
            if (k.equals("Sembako") || k.equals("Minuman")) dasar += item.subtotal();
        }
        return dasar * 10 / 100;
    }
}

class PromoHariRaya implements StrategiPromo {
    public String namaPromo() { return "Promo Hari Raya"; }
    public long hitungPotongan(long total, List<ItemBelanja> keranjang) {
        return total >= 50000 ? 10000 : 0;
    }
}

class PromoBundling implements StrategiPromo {
    public String namaPromo() { return "Promo Bundling"; }
    public long hitungPotongan(long total, List<ItemBelanja> keranjang) {
        int unit = 0;
        for (ItemBelanja item : keranjang) unit += item.jumlah;
        return unit >= 3 ? 2500 : 0;     // minimal 3 unit barang
    }
}

// ===================== REPOSITORY =====================
interface BarangRepository {
    List<Barang> muatSemua();
    void simpanSemua(List<Barang> daftar);
    Barang cariByKode_25316011(String kode);
    void eksporSnapshotCsv_25316011(String namaFile);
}

interface PelangganRepository {
    List<Pelanggan> muatSemua();
    void simpanSemua(List<Pelanggan> daftar);
}

class CsvBarangRepository implements BarangRepository {
    private final Path file;

    CsvBarangRepository(String namaFile) {
        file = Paths.get(namaFile);
        if (!Files.exists(file)) {
            simpanSemua(dataAwal());
            System.out.println("[REPOSITORY] Seed awal ditulis ke " + namaFile + " (10 produk).");
        }
    }

    private List<Barang> dataAwal() {
        List<Barang> d = new ArrayList<>();
        tambah(d, new BarangKonsumsi("BRG01", "Beras 5kg", 68000, 25, 0, "NORMAL", "sak"), "Sembako");
        tambah(d, new BarangKonsumsi("BRG02", "Minyak Goreng 2L", 32000, 30, 0, "NORMAL", "pouch"), "Sembako");
        tambah(d, new BarangRumahTangga("BRG05", "Sabun Cuci Piring", 14000, 40, 0, "NORMAL", "botol"), "Kebersihan");
        tambah(d, new BarangKonsumsi("BRG14", "Susu UHT 1L", 19000, 12, 0, "EXPIRED", "kotak"), "Minuman");
        tambah(d, new BarangKonsumsi("BRG03", "Gula Pasir 1kg", 18000, 50, 0, "NORMAL", "bungkus"), "Sembako");
        tambah(d, new BarangKonsumsi("BRG04", "Tepung Terigu 1kg", 13000, 35, 0, "NORMAL", "bungkus"), "Sembako");
        tambah(d, new BarangKonsumsi("BRG19", "Biskuit Kaleng", 14000, 45, 15, "NORMAL", "kaleng"), "Makanan");
        tambah(d, new BarangKonsumsi("BRG09", "Kopi Bubuk 200g", 20000, 20, 0, "NORMAL", "bungkus"), "Minuman");
        tambah(d, new BarangKonsumsi("BRG08", "Teh Celup", 10000, 45, 0, "NORMAL", "kotak"), "Minuman");
        tambah(d, new BarangRumahTangga("BRG15", "Sabun Mandi", 4500, 70, 0, "NORMAL", "batang"), "Kebersihan");
        return d;
    }

    private void tambah(List<Barang> d, Barang b, String kategori) {
        b.setKategori(kategori);
        d.add(b);
    }

    // Kolom: tipe;kode;nama;harga;stok;persen_diskon;status;satuan;kategori
    @Override
    public List<Barang> muatSemua() {
        List<Barang> daftar = new ArrayList<>();
        try (BufferedReader r = Files.newBufferedReader(file, StandardCharsets.UTF_8)) {
            String baris;
            while ((baris = r.readLine()) != null) {
                if (baris.isBlank() || baris.startsWith("tipe;")) continue;
                String[] k = baris.split(";");
                if (k.length < 9) {
                    System.out.println("[REPOSITORY] Baris tidak valid dilewati: " + baris);
                    continue;
                }
                try {
                    long harga = Long.parseLong(k[3]);
                    int stok = Integer.parseInt(k[4]);
                    int diskon = Integer.parseInt(k[5]);
                    Barang b = k[0].equals("KONSUMSI")
                            ? new BarangKonsumsi(k[1], k[2], harga, stok, diskon, k[6], k[7])
                            : new BarangRumahTangga(k[1], k[2], harga, stok, diskon, k[6], k[7]);
                    tambah(daftar, b, k[8]);
                } catch (NumberFormatException e) {
                    System.out.println("[REPOSITORY] Angka rusak, baris dilewati: " + baris);
                }
            }
        } catch (IOException e) {
            System.out.println("[REPOSITORY] Gagal membaca " + file + ": " + e.getMessage());
        }
        return daftar;
    }

    @Override
    public void simpanSemua(List<Barang> daftar) {
        try (PrintWriter w = new PrintWriter(Files.newBufferedWriter(file, StandardCharsets.UTF_8))) {
            w.println("tipe;kode;nama;harga;stok;persen_diskon;status;satuan_25316011;kategori");
            for (Barang b : daftar) {
                w.println(String.join(";", b.getTipe(), b.getKode(), b.getNama(),
                        String.valueOf(b.getHarga()), String.valueOf(b.getStok()),
                        String.valueOf(b.getPersenDiskon()), b.getStatusJual(), b.getSatuan_25316011(), b.getKategori()));
            }
        } catch (IOException e) {
            System.out.println("[REPOSITORY] Gagal menyimpan " + file + ": " + e.getMessage());
        }
    }

    @Override
    public Barang cariByKode_25316011(String kode) {
        if (kode == null) return null;
        for (Barang b : muatSemua()) {
            if (b.getKode().equalsIgnoreCase(kode.trim())) return b;
        }
        return null;
    }

    @Override
    public void eksporSnapshotCsv_25316011(String namaFile) {
        try (PrintWriter w = new PrintWriter(
                Files.newBufferedWriter(Paths.get(namaFile), StandardCharsets.UTF_8))) {
            w.println("kode;nama;stok;satuan_25316011;status_jual");
            for (Barang b : muatSemua()) {
                String status = !b.layakJual() ? "TIDAK_DIJUAL" : b.getStok() == 0 ? "HABIS" : "TERSEDIA";
                w.println(b.getKode() + ";" + b.getNama() + ";" + b.getStok() + ";"
                        + b.getSatuan_25316011() + ";" + status);
            }
            System.out.println("[SNAPSHOT] Ringkasan stok diekspor ke " + namaFile);
        } catch (IOException e) {
            System.out.println("[SNAPSHOT] Gagal mengekspor: " + e.getMessage());
        }
    }
}

class CsvPelangganRepository implements PelangganRepository {
    private final Path file;

    CsvPelangganRepository(String namaFile) {
        file = Paths.get(namaFile);
        if (!Files.exists(file)) {
            List<Pelanggan> awal = new ArrayList<>();
            awal.add(new PelangganReguler("PLG-01", "Ibu Sari"));
            awal.add(new PelangganMember("PLG-02", "Pak Andi", "MBR-2026-01", 1200));
            awal.add(new PelangganMember("PLG-03", "Mba Rina", "MBR-2026-02", 0));
            simpanSemua(awal);
            System.out.println("[REPOSITORY] Seed awal ditulis ke " + namaFile + " (3 pelanggan).");
        }
    }

    // Kolom: tipe;id;nama;poin;kode_member
    @Override
    public List<Pelanggan> muatSemua() {
        List<Pelanggan> daftar = new ArrayList<>();
        try (BufferedReader r = Files.newBufferedReader(file, StandardCharsets.UTF_8)) {
            String baris;
            while ((baris = r.readLine()) != null) {
                if (baris.isBlank() || baris.startsWith("tipe;")) continue;
                String[] k = baris.split(";");
                if (k.length < 5) continue;
                try {
                    if (k[0].equals("MEMBER")) {
                        daftar.add(new PelangganMember(k[1], k[2], k[4], Integer.parseInt(k[3])));
                    } else {
                        daftar.add(new PelangganReguler(k[1], k[2]));
                    }
                } catch (NumberFormatException e) {
                    System.out.println("[REPOSITORY] Poin rusak, baris dilewati: " + baris);
                }
            }
        } catch (IOException e) {
            System.out.println("[REPOSITORY] Gagal membaca " + file + ": " + e.getMessage());
        }
        return daftar;
    }

    @Override
    public void simpanSemua(List<Pelanggan> daftar) {
        try (PrintWriter w = new PrintWriter(Files.newBufferedWriter(file, StandardCharsets.UTF_8))) {
            w.println("tipe;id;nama;poin;kode_member");
            for (Pelanggan p : daftar) {
                w.println(p.getTipe() + ";" + p.getId() + ";" + p.getNama() + ";" + p.getPoin() + ";" + p.getKodeMember());
            }
        } catch (IOException e) {
            System.out.println("[REPOSITORY] Gagal menyimpan " + file + ": " + e.getMessage());
        }
    }
}

// ===================== DAO TRANSAKSI (Header-Detail) =====================
interface TransaksiDao {
    String nomorBerikutnya();
    void simpan(String header, List<String> detail);
    List<String> muatRingkasanRiwayat();
    List<String> cariTransaksiByPelanggan_25316011(String idPelanggan);
}

class CsvTransaksiDao implements TransaksiDao {
    // Tanggal nota mengikuti contoh output dosen (1 Desember 2026)
    private static final String PREFIX = "TRX261201-";
    private static final String HEADER_RIWAYAT =
            "no_transaksi;waktu;id_pelanggan;nama_pelanggan;total_belanja;promo;potongan;redeem;total_akhir;bayar;kembalian;poin";
    private static final String HEADER_DETAIL =
            "no_transaksi;kode;nama;jumlah;satuan_25316011;harga_satuan;subtotal";
    private final Path riwayat;
    private final Path detailItem;

    CsvTransaksiDao(String fileRiwayat, String fileDetail) {
        riwayat = Paths.get(fileRiwayat);
        detailItem = Paths.get(fileDetail);
    }

    @Override
    public String nomorBerikutnya() {
        int terakhir = 0;
        for (String[] k : bacaRiwayat()) {
            try {
                int no = Integer.parseInt(k[0].substring(k[0].lastIndexOf('-') + 1));
                terakhir = Math.max(terakhir, no);
            } catch (NumberFormatException e) {
                System.out.println("[DAO] Nomor nota tidak valid: " + k[0]);
            }
        }
        return PREFIX + String.format("%03d", terakhir + 1);
    }

    @Override
    public void simpan(String header, List<String> detail) {
        tambahBaris(detailItem, HEADER_DETAIL, detail);
        tambahBaris(riwayat, HEADER_RIWAYAT, List.of(header));
    }

    // Append mode: catatan lama tidak pernah ditimpa
    private void tambahBaris(Path file, String judul, List<String> baris) {
        boolean baru = !Files.exists(file);
        try (PrintWriter w = new PrintWriter(Files.newBufferedWriter(file, StandardCharsets.UTF_8,
                StandardOpenOption.CREATE, StandardOpenOption.APPEND))) {
            if (baru) w.println(judul);
            for (String b : baris) w.println(b);
        } catch (IOException e) {
            System.out.println("[DAO] Gagal menulis " + file + ": " + e.getMessage());
        }
    }

    private List<String[]> bacaRiwayat() {
        List<String[]> hasil = new ArrayList<>();
        if (!Files.exists(riwayat)) return hasil;
        try {
            for (String baris : Files.readAllLines(riwayat, StandardCharsets.UTF_8)) {
                String[] k = baris.split(";");
                if (k.length >= 12 && !k[0].equals("no_transaksi")) hasil.add(k);
            }
        } catch (IOException e) {
            System.out.println("[DAO] Gagal membaca " + riwayat + ": " + e.getMessage());
        }
        return hasil;
    }

    private String ringkas(String[] k) {
        return k[0] + " | " + k[2] + " " + k[3] + " | " + k[5]
                + " | Total Akhir " + Format.rp(Long.parseLong(k[8]));
    }

    @Override
    public List<String> muatRingkasanRiwayat() {
        List<String> hasil = new ArrayList<>();
        for (String[] k : bacaRiwayat()) hasil.add(ringkas(k));
        return hasil;
    }

    @Override
    public List<String> cariTransaksiByPelanggan_25316011(String idPelanggan) {
        List<String> hasil = new ArrayList<>();
        if (idPelanggan == null) return hasil;
        for (String[] k : bacaRiwayat()) {
            if (k[2].equalsIgnoreCase(idPelanggan.trim())) hasil.add(ringkas(k));
        }
        return hasil;
    }
}

// ===================== KASIR (Dependency Injection) =====================
class Kasir {
    private static final String GARIS = "=".repeat(82);
    private final BarangRepository barangRepo;
    private final PelangganRepository pelangganRepo;
    private final TransaksiDao transaksiDao;
    private final Scanner input;
    private final List<Barang> katalog;
    private final List<Pelanggan> pelanggan;
    private final StrategiPromo[] promo = {
        new PromoTanpa(), new PromoJumatBerkah(), new PromoHariRaya(), new PromoBundling()
    };
    private long omset = 0;
    private int jumlahTransaksi = 0;

    Kasir(BarangRepository barangRepo, PelangganRepository pelangganRepo,
            TransaksiDao transaksiDao, Scanner input) {
        this.transaksiDao = transaksiDao;
        this.barangRepo = barangRepo;
        this.pelangganRepo = pelangganRepo;
        this.input = input;
        this.katalog = barangRepo.muatSemua();
        this.pelanggan = pelangganRepo.muatSemua();
    }

    void jalankan() {
        System.out.println(GARIS);
        System.out.println("                    WARUNG MAKMUR JAYA - KASIR VERSI 3e20");
        System.out.println(Biodata.teks());
        System.out.println("Pengembang: " + Biodata.namaPengembang);
        System.out.println(GARIS);

        while (true) {
            tampilkanPelanggan();
            String pilih = baca("Pilih pelanggan (nomor, 0 = tutup kasir): ");
            if (pilih == null || pilih.equals("0")) break;
            int no = keAngka(pilih);
            if (no < 1 || no > pelanggan.size()) {
                System.out.println("[DITOLAK] Pelanggan tidak valid.");
                continue;
            }
            layani(pelanggan.get(no - 1));
        }
        tampilkanRekapitulasiShift();
    }

    private void tampilkanPelanggan() {
        System.out.println("\nDAFTAR PELANGGAN");
        for (int i = 0; i < pelanggan.size(); i++) {
            System.out.println("[" + (i + 1) + "] " + pelanggan.get(i).info());
        }
    }

    private void tampilkanEtalase() {
        System.out.println("\nETALASE");
        for (int i = 0; i < katalog.size(); i++) {
            System.out.printf("[%2d] %s%n", i + 1, katalog.get(i).cetakBaris());
        }
    }

    private void layani(Pelanggan p) {
        List<ItemBelanja> keranjang = isiKeranjang();
        if (keranjang.isEmpty()) {
            System.out.println("[BATAL] Keranjang kosong, transaksi dibatalkan.");
            return;
        }

        long total = 0;
        for (ItemBelanja item : keranjang) total += item.subtotal();
        System.out.println("\nTotal Belanja : " + Format.rp(total));

        StrategiPromo dipilih = pilihPromo();
        if (dipilih == null) return;
        long potongan = Math.min(total, dipilih.hitungPotongan(total, keranjang));
        if (potongan == 0 && !(dipilih instanceof PromoTanpa)) {
            System.out.println("[INFO] Syarat " + dipilih.namaPromo() + " belum terpenuhi.");
        }

        int redeem = 0;
        if (p instanceof PelangganMember && p.getPoin() > 0) {
            long batas = Math.min(p.getPoin(), total - potongan);
            while (true) {
                String s = baca("Redeem poin (0 = tidak, maks " + batas + "): ");
                if (s == null) return;
                redeem = keAngka(s);
                if (redeem >= 0 && redeem <= batas) break;
                System.out.println("[DITOLAK] Jumlah poin tidak valid.");
            }
        }

        long akhir = total - potongan - redeem;
        System.out.println("Total Tagihan Akhir : " + Format.rp(akhir));
        long bayar;
        while (true) {
            String s = baca("Uang dibayar: ");
            if (s == null) return;
            bayar = keAngka(s);
            if (bayar >= akhir) break;
            System.out.println("[DITOLAK] Uang tidak valid atau kurang.");
        }

        // Transaksi lunas: baru stok dan poin diubah, lalu disimpan
        for (ItemBelanja item : keranjang) item.barang.kurangiStok(item.jumlah);
        p.redeemPoin(redeem);
        int poinBaru = p.tambahPoin(akhir);
        omset += akhir;
        jumlahTransaksi++;
        String nomor = transaksiDao.nomorBerikutnya();

        String struk = buatStruk(nomor, p, keranjang, total, dipilih, potongan, redeem, akhir, bayar, poinBaru);
        System.out.println(struk);
        simpanStruk(struk);
        barangRepo.simpanSemua(katalog);
        pelangganRepo.simpanSemua(pelanggan);
        simpanRiwayat(nomor, p, keranjang, total, dipilih, potongan, redeem, akhir, bayar, poinBaru);
        System.out.println("[PERSISTENCE] Katalog & saldo pelanggan berhasil disinkronkan ke disk (CSV).");
    }

    private List<ItemBelanja> isiKeranjang() {
        // LinkedHashMap: barang yang sama digabung, urutan input tetap
        Map<Barang, ItemBelanja> keranjang = new LinkedHashMap<>();
        tampilkanEtalase();
        while (true) {
            String s = baca("Nomor/kode barang (0 = selesai): ");
            if (s == null || s.equals("0")) break;
            Barang b = pilihBarang(s);
            if (b == null) {
                System.out.println("[DITOLAK] Barang tidak ditemukan.");
                continue;
            }
            if (!b.layakJual()) {
                System.out.println("[DITOLAK] " + b.getNama() + " berstatus " + b.getStatusJual() + ".");
                continue;
            }
            int diKeranjang = keranjang.containsKey(b) ? keranjang.get(b).jumlah : 0;
            int sisa = b.getStok() - diKeranjang;
            String q = baca("Jumlah (sisa " + sisa + " " + b.getSatuan_25316011() + "): ");
            if (q == null) break;
            int jumlah = keAngka(q);
            if (jumlah <= 0 || jumlah > sisa) {
                System.out.println("[DITOLAK] Jumlah tidak valid atau melebihi stok.");
                continue;
            }
            keranjang.computeIfAbsent(b, x -> new ItemBelanja(x, 0)).jumlah += jumlah;
            System.out.println("[OK] " + b.getNama() + " x" + jumlah + " masuk keranjang.");
        }
        return new ArrayList<>(keranjang.values());
    }

    // Menerima nomor etalase atau kode barang (mis. brg09)
    private Barang pilihBarang(String s) {
        int no = keAngka(s);
        if (no >= 1 && no <= katalog.size()) return katalog.get(no - 1);
        Barang hasil = barangRepo.cariByKode_25316011(s);
        if (hasil == null) return null;
        for (Barang b : katalog) {
            if (b.getKode().equals(hasil.getKode())) return b;
        }
        return null;
    }

    private StrategiPromo pilihPromo() {
        for (int i = 0; i < promo.length; i++) {
            System.out.println("[" + (i + 1) + "] " + promo[i].namaPromo());
        }
        while (true) {
            String s = baca("Pilih promo: ");
            if (s == null) return null;
            int no = keAngka(s);
            if (no >= 1 && no <= promo.length) return promo[no - 1];
            System.out.println("[DITOLAK] Promo tidak valid.");
        }
    }

    private void simpanRiwayat(String nomor, Pelanggan p, List<ItemBelanja> keranjang, long total,
            StrategiPromo sp, long potongan, int redeem, long akhir, long bayar, int poinBaru) {
        String waktu = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
        String header = String.join(";", nomor, waktu, p.getId(), p.getNama(), "" + total,
                sp.namaPromo(), "" + potongan, "" + redeem, "" + akhir, "" + bayar,
                "" + (bayar - akhir), "" + poinBaru);
        List<String> detail = new ArrayList<>();
        for (ItemBelanja item : keranjang) {
            detail.add(String.join(";", nomor, item.barang.getKode(), item.barang.getNama(),
                    "" + item.jumlah, item.barang.getSatuan_25316011(),
                    "" + item.barang.getHargaJual(), "" + item.subtotal()));
        }
        transaksiDao.simpan(header, detail);
        System.out.println("[DAO] Transaksi " + nomor + " (" + detail.size()
                + " baris detail) disimpan ke riwayat_transaksi_3e20.csv & detail_item_3e20.csv.");
    }

    private String buatStruk(String nomor, Pelanggan p, List<ItemBelanja> keranjang, long total, StrategiPromo sp,
            long potongan, int redeem, long akhir, long bayar, int poinBaru) {
        StringBuilder s = new StringBuilder();
        s.append("\n").append(GARIS).append("\nWARUNG MAKMUR JAYA\n").append(Biodata.teks()).append("\n");
        s.append("No. Nota: ").append(nomor).append("\n");
        s.append(GARIS).append("\n");
        for (ItemBelanja item : keranjang) s.append(item.cetakBaris()).append("\n");
        s.append("-".repeat(82)).append("\n");
        s.append("Total Belanja         : ").append(Format.rp(total)).append("\n");
        s.append("Promo (").append(sp.namaPromo()).append("): -").append(Format.rp(potongan)).append("\n");
        s.append("Redeem Poin (").append(redeem).append(" pt) : -").append(Format.rp(redeem)).append("\n");
        s.append("Total Diskon Faktur   : -").append(Format.rp(potongan + redeem)).append("\n");
        s.append("Total Tagihan Akhir   : ").append(Format.rp(akhir)).append("\n");
        s.append("Uang Dibayar          : ").append(Format.rp(bayar)).append("\n");
        s.append("Uang Kembalian        : ").append(Format.rp(bayar - akhir)).append("\n");
        s.append("Poin Transaksi Ini    : +").append(poinBaru).append(" poin\n");
        s.append("Status Pelanggan      : ").append(p.info()).append("\n");
        s.append(GARIS);
        return s.toString();
    }

    private void simpanStruk(String isi) {
        String waktu = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss_SSS"));
        String nama = "struk_" + waktu + ".txt";
        try (PrintWriter w = new PrintWriter(
                Files.newBufferedWriter(Paths.get(nama), StandardCharsets.UTF_8))) {
            w.println(isi);
            System.out.println("[STRUK] Disimpan ke " + nama);
        } catch (IOException e) {
            System.out.println("[STRUK] Gagal menyimpan: " + e.getMessage());
        }
    }

    private void tampilkanRekapitulasiShift() {
        System.out.println("\n" + GARIS);
        System.out.println("REKAPITULASI SHIFT");
        System.out.println("Jumlah Transaksi : " + jumlahTransaksi);
        System.out.println("Total Omset      : " + Format.rp(omset));
        barangRepo.eksporSnapshotCsv_25316011("snapshot_3e20.csv");

        System.out.println("\nHISTORI SELURUH SHIFT");
        cetakDaftar(transaksiDao.muatRingkasanRiwayat());
        System.out.println("\nHISTORI PELANGGAN PLG-02");
        cetakDaftar(transaksiDao.cariTransaksiByPelanggan_25316011("PLG-02"));
        System.out.println(Biodata.teks());
        System.out.println(GARIS);
    }

    private void cetakDaftar(List<String> daftar) {
        if (daftar.isEmpty()) System.out.println("  (belum ada transaksi)");
        for (String baris : daftar) System.out.println("  " + baris);
    }

    // null jika input sudah habis (EOF)
    private String baca(String pesan) {
        System.out.print(pesan);
        return input.hasNextLine() ? input.nextLine().trim() : null;
    }

    // -1 jika bukan angka
    private int keAngka(String s) {
        try {
            return Integer.parseInt(s.trim());
        } catch (NumberFormatException e) {
            return -1;
        }
    }
}
