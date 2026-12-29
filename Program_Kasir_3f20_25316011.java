import java.io.*;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.*;

public class Program_Kasir_3f20_25316011 {
    static final String namaMahasiswa = "Muhamad Riva";
    static final String npmMahasiswa = "25316011";
    static final String kelasMahasiswa = "TK25A";

    public static void main(String[] args) {
        Util.biodata("PROGRAM KASIR 3f20");
        BarangRepository barangRepo = new CsvBarangRepository("katalog_3f20.csv");
        CsvPelangganRepository pelangganRepo = new CsvPelangganRepository("pelanggan_3f20.csv");
        Kasir kasir = new Kasir(barangRepo, pelangganRepo, new CsvTransaksiRepository("riwayat_transaksi_3f20.csv"));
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
        return "Nama: " + Program_Kasir_3f20_25316011.namaMahasiswa
                + " | NPM: " + Program_Kasir_3f20_25316011.npmMahasiswa
                + " | Kelas: " + Program_Kasir_3f20_25316011.kelasMahasiswa;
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

    static String angka(int n) {
        return String.format(Locale.US, "%,d", n).replace(',', '.');
    }

    static String rp(int n) {
        return "Rp " + angka(n);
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

abstract class KasirException extends Exception {
    KasirException(String pesan) { super(pesan); }
}

class StokTidakCukupException extends KasirException {
    private final int stokTersedia;
    StokTidakCukupException(String nama, int diminta, int stokTersedia) {
        super("Stok " + nama + " tidak cukup (diminta: " + diminta + ", stokTersedia: " + stokTersedia + ").");
        this.stokTersedia = stokTersedia;
    }
    int getStokTersedia() { return stokTersedia; }
}

class BarangTidakLayakJualException extends KasirException {
    private final String kode;
    BarangTidakLayakJualException(String kode, String nama) {
        super(nama + " (" + kode + ") sudah kedaluwarsa dan tidak boleh dijual.");
        this.kode = kode;
    }
    String getKode() { return kode; }
}

class PoinTidakCukupException extends KasirException {
    private final int diminta, saldo;
    PoinTidakCukupException(String pesan, int diminta, int saldo) {
        super(pesan + " (diminta: " + Util.angka(diminta) + " poin, saldo Anda: " + Util.angka(saldo) + " poin).");
        this.diminta = diminta;
        this.saldo = saldo;
    }
    int getDiminta() { return diminta; }
    int getSaldo() { return saldo; }
}

class PembayaranKurangException extends KasirException {
    private final int kekurangan;
    PembayaranKurangException(int bayar, int tagihan) {
        super("Uang dibayar " + Util.rp(bayar) + " kurang " + Util.rp(tagihan - bayar)
                + " dari tagihan " + Util.rp(tagihan) + "!");
        this.kekurangan = tagihan - bayar;
    }
    int getKekurangan() { return kekurangan; }
}

class KodeSkuTidakValidException_25316011 extends KasirException {
    private final String kodeInput;
    KodeSkuTidakValidException_25316011(String kodeInput, String pesan) {
        super(pesan);
        this.kodeInput = kodeInput;
    }
    String getKodeInput() { return kodeInput; }
}

class PelangganMember {
    final String id, nama;
    private int poin;

    PelangganMember(String id, String nama, int poin) {
        this.id = id;
        this.nama = nama;
        this.poin = poin;
    }

    int getPoin() { return poin; }
    void tambahPoin(int jumlah) { poin += jumlah; }
    void kurangiPoin(int jumlah) { poin -= jumlah; }
    String keCsv() { return id + ";" + nama + ";" + poin; }

    /** Memvalidasi penukaran; saldo dipotong saat pembayaran lunas. */
    int redeemPoin(int jumlah, int tagihan) throws PoinTidakCukupException {
        if (jumlah == 0) return 0;
        if (jumlah < 1000) throw new PoinTidakCukupException("Penukaran minimal 1.000 poin", jumlah, poin);
        if (jumlah > poin) throw new PoinTidakCukupException("Saldo poin tidak cukup", jumlah, poin);
        if (jumlah > tagihan) throw new PoinTidakCukupException("Poin melebihi tagihan", jumlah, poin);
        return jumlah;
    }
}

class Transaksi {
    final Map<Barang, Integer> keranjang = new LinkedHashMap<>();

    void tambahItem(Barang b, int qty) throws StokTidakCukupException, BarangTidakLayakJualException {
        if (b.kedaluwarsa()) throw new BarangTidakLayakJualException(b.kode, b.nama);
        int tersedia = b.stok - keranjang.getOrDefault(b, 0);
        if (qty > tersedia) throw new StokTidakCukupException(b.nama, qty, tersedia);
        keranjang.merge(b, qty, Integer::sum);
    }

    int total() {
        int total = 0;
        for (Map.Entry<Barang, Integer> e : keranjang.entrySet()) total += e.getKey().harga * e.getValue();
        return total;
    }

    int prosesPelunasan(int bayar, int tagihan) throws PembayaranKurangException {
        if (bayar < tagihan) throw new PembayaranKurangException(bayar, tagihan);
        return bayar - tagihan;
    }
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
                "BRG06;Kopi Bubuk;14400;30;pak;MINUMAN;31-12-2027",
                "BRG03;Gula Pasir;16500;40;kg;SEMBAKO;31-12-2027",
                "BRG15;Mie Instan;3825;100;bungkus;MAKANAN;31-12-2027",
                "BRG12;Susu Segar;9000;20;botol;MINUMAN;01-01-2025",
                "BRG01;Beras Premium;15000;20;kg;SEMBAKO;31-12-2027",
                "BRG05;Teh Celup;8000;25;kotak;MINUMAN;31-12-2027",
                "BRG08;Sabun Mandi;5000;50;pcs;KEBUTUHAN;31-12-2027",
                "BRG10;Minyak Goreng;17600;25;liter;SEMBAKO;31-12-2027",
                "BRG17;Biskuit Kaleng;13500;40;kaleng;MAKANAN;31-12-2027",
                "BRG20;Pasta Gigi;11000;25;pcs;KEBUTUHAN;31-12-2027"));
    }
}

class CsvPelangganRepository {
    private final String file;

    CsvPelangganRepository(String file) { this.file = file; }

    List<PelangganMember> muatPelangganAman_25316011() {
        List<PelangganMember> daftar = new ArrayList<>();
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
                    daftar.add(new PelangganMember(k[0], k[1], Integer.parseInt(k[2].trim())));
                } catch (NumberFormatException e) {
                    System.out.println("[CSV-WARN] Poin tidak valid, baris dilewati: " + s);
                }
            }
        } catch (FileNotFoundException e) {
            System.out.println("[RECOVERY] " + file + " tidak ditemukan, dibuat data awal.");
            daftar.add(new PelangganMember("MBR-2026-01", "Pak Andi", 1200));
            daftar.add(new PelangganMember("MBR-2026-02", "Ibu Sari", 0));
            daftar.add(new PelangganMember("MBR-2026-03", "Mba Rina", 0));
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

    void simpanSemua(List<PelangganMember> daftar) {
        List<String> baris = new ArrayList<>();
        for (PelangganMember p : daftar) baris.add(p.keCsv());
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

class PromoBundling implements Promo {
    public String nama() { return "Promo Bundling"; }

    public int diskon(Map<Barang, Integer> keranjang, int total) {
        int mie = 0, kopi = 0;
        for (Map.Entry<Barang, Integer> e : keranjang.entrySet()) {
            if (e.getKey().kode.equals("BRG15")) mie = e.getValue();
            if (e.getKey().kode.equals("BRG06")) kopi = e.getValue();
        }
        return mie >= 3 && kopi >= 1 ? 2500 : 0;
    }
}

class Kasir {
    private final BarangRepository barangRepo;
    private final CsvPelangganRepository pelangganRepo;
    private final TransaksiRepository transaksiRepo;
    private int omset = 0;
    private final Promo[] promos = {
        new PromoPotongan("Tanpa Promo", 0, 0),
        new PromoKategori("Promo Jumat Berkah", 10, "MINUMAN", "SEMBAKO"),
        new PromoPotongan("Promo Hari Raya", 50000, 10000),
        new PromoBundling()
    };

    Kasir(BarangRepository b, CsvPelangganRepository p, TransaksiRepository t) {
        barangRepo = b;
        pelangganRepo = p;
        transaksiRepo = t;
    }

    void catatLogGalat_25316011(KasirException e) {
        PrintWriter pw = null;
        try {
            pw = new PrintWriter(new FileWriter("log_galat_25316011.txt", true));
            String waktu = ZonedDateTime.now(ZoneId.of("Asia/Jakarta"))
                    .format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm"));
            pw.println("[" + waktu + " WIB] " + e.getClass().getSimpleName() + ": " + e.getMessage());
        } catch (IOException io) {
            System.out.println("[LOG-WARN] Gagal menulis log: " + io.getMessage());
        } finally {
            if (pw != null) pw.close();
        }
    }

    private void tampilGalat(KasirException e) {
        System.out.println("[GALAT-" + e.getClass().getSimpleName() + "] " + e.getMessage());
    }

    void jalankan() {
        List<Barang> barang = barangRepo.muatSemua();
        List<PelangganMember> pelanggan = pelangganRepo.muatPelangganAman_25316011();
        if (barang.isEmpty() || pelanggan.isEmpty()) {
            System.out.println("[GALAT] Data kosong. Hapus file CSV lalu jalankan ulang.");
            return;
        }
        do {
            transaksi(barang, pelanggan);
        } while (Util.bacaBilanganBulat("Transaksi lagi? (1=Ya, 0=Tutup): ") == 1);
        System.out.println("Omset sesi ini: " + Util.rp(omset));
    }

    private PelangganMember pilihPelanggan(List<PelangganMember> daftar) {
        for (int i = 0; i < daftar.size(); i++) {
            PelangganMember p = daftar.get(i);
            System.out.println("[" + (i + 1) + "] " + p.nama + " (" + p.getPoin() + " poin)");
        }
        while (true) {
            int n = Util.bacaBilanganBulat("Pilih pelanggan: ");
            if (n >= 1 && n <= daftar.size()) return daftar.get(n - 1);
            System.out.println("[GALAT] Pilihan tidak ada.");
        }
    }

    private Barang cariSku(List<Barang> barang, String kode) throws KodeSkuTidakValidException_25316011 {
        for (Barang b : barang) {
            if (b.kode.equalsIgnoreCase(kode)) return b;
        }
        throw new KodeSkuTidakValidException_25316011(kode, "Kode SKU '" + kode + "' tidak ada di etalase.");
    }

    private Transaksi isiKeranjang(List<Barang> barang) {
        Transaksi t = new Transaksi();
        System.out.println("\nETALASE  (8 = scan kode SKU, 0 = selesai)");
        for (int i = 0; i < barang.size(); i++) {
            Barang b = barang.get(i);
            System.out.printf("[%2d] %s %-16s %10s / %-8s stok %d%n", i < 7 ? i + 1 : i + 2, b.kode, b.nama,
                    Util.rp(b.harga), b.getSatuan_25316011(), b.stok);
        }
        while (true) {
            int n = Util.bacaBilanganBulat("Pilihan: ");
            if (n == 0) {
                if (!t.keranjang.isEmpty()) return t;
                System.out.println("[GALAT] Keranjang masih kosong.");
                continue;
            }
            try {
                Barang b;
                if (n == 8) {
                    b = cariSku(barang, Util.baca("Kode SKU: "));
                } else {
                    int i = n < 8 ? n - 1 : n - 2;
                    if (i >= barang.size()) {
                        System.out.println("[GALAT] Pilihan tidak ada.");
                        continue;
                    }
                    b = barang.get(i);
                }
                if (b.kedaluwarsa()) t.tambahItem(b, 1);
                int qty = Util.bacaBilanganBulat("Jumlah: ");
                if (qty == 0) System.out.println("[GALAT] Jumlah minimal 1.");
                else t.tambahItem(b, qty);
            } catch (KodeSkuTidakValidException_25316011 e) {
                tampilGalat(e);
                catatLogGalat_25316011(e);
            } catch (StokTidakCukupException | BarangTidakLayakJualException e) {
                tampilGalat(e);
                catatLogGalat_25316011(e);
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

    private void transaksi(List<Barang> barang, List<PelangganMember> pelanggan) {
        PelangganMember p = pilihPelanggan(pelanggan);
        Transaksi t = isiKeranjang(barang);
        int total = t.total();
        Promo promo = pilihPromo();
        int diskon = promo.diskon(t.keranjang, total);

        int redeem = -1;
        if (p.getPoin() == 0) redeem = 0;
        while (redeem < 0) {
            try {
                redeem = p.redeemPoin(Util.bacaBilanganBulat("Redeem poin (0=tidak): "), total - diskon);
            } catch (PoinTidakCukupException e) {
                tampilGalat(e);
                catatLogGalat_25316011(e);
            }
        }

        int akhir = total - diskon - redeem;
        System.out.println("Total tagihan: " + Util.rp(akhir));
        int bayar = 0, kembali = -1;
        while (kembali < 0) {
            try {
                bayar = Util.bacaBilanganBulat("Uang dibayar: ");
                kembali = t.prosesPelunasan(bayar, akhir);
            } catch (PembayaranKurangException e) {
                tampilGalat(e);
                catatLogGalat_25316011(e);
            }
        }

        for (Map.Entry<Barang, Integer> e : t.keranjang.entrySet()) e.getKey().stok -= e.getValue();
        p.kurangiPoin(redeem);
        int poinBaru = akhir / 100;
        p.tambahPoin(poinBaru);
        omset += akhir;

        List<String> nota = new ArrayList<>();
        nota.add("=================== NOTA ===================");
        nota.add(Util.identitas());
        for (Map.Entry<Barang, Integer> e : t.keranjang.entrySet()) {
            Barang b = e.getKey();
            nota.add(e.getValue() + " " + b.getSatuan_25316011() + " " + b.nama + " = " + Util.rp(b.harga * e.getValue()));
        }
        nota.add("Total Belanja       : " + Util.rp(total));
        nota.add("Promo (" + promo.nama() + "): -" + Util.rp(diskon));
        nota.add("Redeem Poin         : -" + Util.rp(redeem));
        nota.add("Total Diskon Faktur : -" + Util.rp(diskon + redeem));
        nota.add("Total Tagihan Akhir : " + Util.rp(akhir));
        nota.add("Uang Dibayar        : " + Util.rp(bayar));
        nota.add("Uang Kembalian      : " + Util.rp(kembali));
        nota.add("Poin Transaksi Ini  : +" + poinBaru + " poin");
        nota.add("Status Pelanggan    : " + p.nama + " [Member: " + p.id + " | Saldo Poin: " + p.getPoin() + " poin]");
        for (String baris : nota) System.out.println(baris);

        Util.tulis("Struk_" + System.currentTimeMillis() + ".txt", nota, false);
        transaksiRepo.simpan(t.keranjang);
        barangRepo.simpanSemua(barang);
        pelangganRepo.simpanSemua(pelanggan);
    }
}
