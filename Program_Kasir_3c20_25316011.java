import java.io.IOException;
import java.io.PrintWriter;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public class Program_Kasir_3c20_25316011 {
    public static void main(String[] args) {
        new Kasir().jalankan();
    }
}

class Barang {
    protected String kode, nama, kategori;
    protected double harga;
    protected int stok;
    protected String satuan_25316011; // TGS-3C10-01

    public Barang(String kode, String nama, String kategori, double harga, int stok,
                  String satuan_25316011) {
        this.kode = kode;
        this.nama = nama;
        this.kategori = kategori;
        this.harga = harga;
        this.stok = stok;
        this.satuan_25316011 = satuan_25316011;
    }

    public String getKode() { return kode; }
    public String getNama() { return nama; }
    public String getKategori() { return kategori; }
    public double getHarga() { return harga; }
    public int getStok() { return stok; }
    public String getSatuan_25316011() { return satuan_25316011; }
    public void kurangiStok(int jumlah) { stok -= jumlah; }
    public String getInfoTambahan() { return "-"; }

    // Kontrak polimorfik
    public boolean isLayakJual() { return stok > 0; }
    public double hitungHargaJual() { return harga; }
    public String getAlasanDiskon_25316011() { return ""; } // TGS-3C20-02
}

class BarangKonsumsi extends Barang {
    // Tanggal simulasi toko (sesuai nomor transaksi TRX261201)
    private static final LocalDate HARI_INI = LocalDate.of(2026, 12, 1);
    private String tanggalKadaluarsa;

    public BarangKonsumsi(String kode, String nama, String kategori, double harga, int stok,
                          String satuan_25316011, String tanggalKadaluarsa) {
        super(kode, nama, kategori, harga, stok, satuan_25316011);
        this.tanggalKadaluarsa = tanggalKadaluarsa;
    }

    // TGS-3C10-02: constructor overloading
    public BarangKonsumsi(String kode, String nama, String kategori, double harga, int stok,
                          String satuan_25316011) {
        this(kode, nama, kategori, harga, stok, satuan_25316011, "31-12-2027");
    }

    @Override
    public String getInfoTambahan() { return "Exp " + tanggalKadaluarsa; }

    private long sisaHari() {
        LocalDate exp = LocalDate.parse(tanggalKadaluarsa, DateTimeFormatter.ofPattern("dd-MM-yyyy"));
        return ChronoUnit.DAYS.between(HARI_INI, exp);
    }

    private boolean isDiskonAktif() { return sisaHari() >= 0 && sisaHari() <= 14; }

    @Override
    public boolean isLayakJual() { return super.isLayakJual() && sisaHari() >= 0; }

    @Override
    public double hitungHargaJual() { return isDiskonAktif() ? harga * 80 / 100 : harga; }

    @Override
    public String getAlasanDiskon_25316011() {
        return isDiskonAktif() ? "Diskon Dekat Kadaluarsa 20%" : "";
    }
}

class BarangRumahTangga extends Barang {
    private String kondisiKemasan;

    public BarangRumahTangga(String kode, String nama, String kategori, double harga, int stok,
                             String satuan_25316011, String kondisiKemasan) {
        super(kode, nama, kategori, harga, stok, satuan_25316011);
        this.kondisiKemasan = kondisiKemasan;
    }

    public BarangRumahTangga(String kode, String nama, String kategori, double harga, int stok,
                             String satuan_25316011) {
        this(kode, nama, kategori, harga, stok, satuan_25316011, "BAIK");
    }

    @Override
    public String getInfoTambahan() { return "Kemasan " + kondisiKemasan; }

    @Override
    public boolean isLayakJual() {
        return super.isLayakJual() && !kondisiKemasan.equalsIgnoreCase("RUSAK_BERAT");
    }

    @Override
    public double hitungHargaJual() {
        return kondisiKemasan.equalsIgnoreCase("RUSAK_RINGAN") ? harga * 85 / 100 : harga;
    }

    @Override
    public String getAlasanDiskon_25316011() {
        return kondisiKemasan.equalsIgnoreCase("RUSAK_RINGAN") ? "Diskon Kemasan 15%" : "";
    }
}

class Pelanggan {
    protected String id, nama;

    public Pelanggan(String id, String nama) {
        this.id = id;
        this.nama = nama;
    }

    public String getNama() { return nama; }
    public String getInfo() { return nama + " [Reguler]"; }
    public int tambahPoin(double total) { return 0; }
    public String getInfoPoin() { return "-"; }
}

class PelangganMember extends Pelanggan {
    private String idMember;
    private int poin;

    public PelangganMember(String id, String nama, String idMember, int poinAwal) {
        super(id, nama);
        this.idMember = idMember;
        this.poin = poinAwal;
    }

    public PelangganMember(String id, String nama, String idMember) {
        this(id, nama, idMember, 0);
    }

    @Override
    public String getInfo() {
        return nama + " [Member: " + idMember + " | Saldo Poin: " + poin + " poin]";
    }

    @Override
    public int tambahPoin(double total) {
        int poinBaru = (int) (total / 100); // 1 poin tiap Rp 100
        poin += poinBaru;
        return poinBaru;
    }

    @Override
    public String getInfoPoin() { return poin + " poin"; }
}

class ItemBelanja {
    private Barang barang;
    private int jumlah;

    public ItemBelanja(Barang barang, int jumlah) {
        this.barang = barang;
        this.jumlah = jumlah;
    }

    public Barang getBarang() { return barang; }
    public int getJumlah() { return jumlah; }
    public void tambahJumlah(int n) { jumlah += n; }
    public double hitungSubtotal() { return barang.hitungHargaJual() * jumlah; }
}

class Transaksi {
    private String noTransaksi;
    private Pelanggan pelanggan;
    private List<ItemBelanja> daftarItem = new ArrayList<>();

    public Transaksi(String noTransaksi, Pelanggan pelanggan) {
        this.noTransaksi = noTransaksi;
        this.pelanggan = pelanggan;
    }

    public boolean cekKelayakan(Barang barang) {
        if (barang.isLayakJual()) return true;
        if (barang.getStok() <= 0) {
            System.out.println("[GALAT] Stok " + barang.getNama() + " habis!");
        } else {
            System.out.println("[GALAT] Produk " + barang.getNama()
                    + " tidak layak jual (kedaluwarsa / rusak berat)!");
        }
        return false;
    }

    // Overload 1: objek barang + jumlah
    public boolean tambahItem(Barang barang, int jumlah) {
        if (!cekKelayakan(barang)) return false;
        if (jumlah <= 0 || jumlah > barang.getStok()) {
            System.out.println("[GALAT] Jumlah tidak valid. Stok " + barang.getNama()
                    + " tersisa " + barang.getStok() + ".");
            return false;
        }
        barang.kurangiStok(jumlah);
        System.out.println("[OK] " + barang.getNama() + " x" + jumlah + " ditambahkan.");
        for (ItemBelanja item : daftarItem) {
            if (item.getBarang() == barang) {
                item.tambahJumlah(jumlah);
                return true;
            }
        }
        daftarItem.add(new ItemBelanja(barang, jumlah));
        return true;
    }

    // Overload 2: objek barang, otomatis 1 unit
    public boolean tambahItem(Barang barang) {
        return tambahItem(barang, 1);
    }

    // Overload 3: kode SKU + jumlah
    public boolean tambahItem(String kodeBarang, int jumlah, List<Barang> etalase) {
        for (Barang b : etalase) {
            if (b.getKode().equalsIgnoreCase(kodeBarang.trim())) {
                return tambahItem(b, jumlah);
            }
        }
        System.out.println("[GALAT] Kode barang '" + kodeBarang + "' tidak ditemukan di etalase!");
        return false;
    }

    // TGS-3C10-03: kode SKU saja, tepat 1 unit
    public boolean tambahItem_25316011(String kodeBarang, List<Barang> etalase) {
        return tambahItem(kodeBarang, 1, etalase);
    }

    public boolean isKosong() { return daftarItem.isEmpty(); }

    public double getTotal() {
        double total = 0;
        for (ItemBelanja item : daftarItem) total += item.hitungSubtotal();
        return total;
    }

    public String buatStruk(double bayar, int poinBaru, String biodata) {
        StringBuilder s = new StringBuilder();
        s.append("================================================\n");
        s.append("       WARUNG MAKMUR JAYA - STRUK BELANJA\n");
        s.append("================================================\n");
        s.append("No. Transaksi : ").append(noTransaksi).append('\n');
        s.append("Pelanggan     : ").append(pelanggan.getNama()).append('\n');
        s.append("------------------------------------------------\n");
        for (ItemBelanja i : daftarItem) {
            s.append(String.format("%-24s %3d %-7s Rp %,.0f%n", i.getBarang().getNama(),
                    i.getJumlah(), i.getBarang().getSatuan_25316011(), i.hitungSubtotal()));
            Barang b = i.getBarang();
            if (b.hitungHargaJual() < b.getHarga()) {
                s.append(String.format("  * %s (hemat Rp %,.0f)%n", b.getAlasanDiskon_25316011(),
                        (b.getHarga() - b.hitungHargaJual()) * i.getJumlah()));
            }
        }
        s.append("------------------------------------------------\n");
        s.append(String.format("Total         : Rp %,.0f%n", getTotal()));
        s.append(String.format("Bayar         : Rp %,.0f%n", bayar));
        s.append(String.format("Kembalian     : Rp %,.0f%n", bayar - getTotal()));
        s.append("Poin Didapat  : +").append(poinBaru).append(" poin\n");
        s.append("Saldo Poin    : ").append(pelanggan.getInfoPoin()).append('\n');
        s.append("------------------------------------------------\n");
        s.append(biodata);
        s.append("================================================\n");
        return s.toString();
    }

    public void simpanStruk(String isi) {
        String namaFile = "struk_" + noTransaksi + ".txt";
        try (PrintWriter out = new PrintWriter(namaFile, "UTF-8")) {
            out.print(isi);
            System.out.println("[INFO] Struk tersimpan: " + namaFile);
        } catch (IOException e) {
            System.out.println("[GALAT] Struk gagal disimpan: " + e.getMessage());
        }
    }
}

class Kasir {
    private final String namaMahasiswa = "Muhamad Riva";
    private final String npmMahasiswa = "25316011";
    private final String kelasMahasiswa = "TK 25 PBO";

    private final Scanner input = new Scanner(System.in);
    private final List<Barang> etalase = new ArrayList<>();
    private final List<Pelanggan> daftarPelanggan = new ArrayList<>();

    public Kasir() {
        isiEtalase();
        isiPelanggan();
    }

    private void isiEtalase() {
        // 4 barang baseline
        etalase.add(new BarangKonsumsi("BRG01", "Beras Ramos Pandan Wangi 5 kg", "Sembako", 68000, 25, "Karung"));
        etalase.add(new BarangKonsumsi("BRG05", "Telur Ayam Broiler Negeri 1 kg", "Sembako", 28000, 50, "Kg", "10-12-2026"));
        etalase.add(new BarangRumahTangga("BRG16", "Sampo Anti Ketombe 160 ml", "Kebersihan", 24000, 25, "Botol", "RUSAK_RINGAN"));
        etalase.add(new BarangKonsumsi("BRG09", "Air Mineral Galon 19 L", "Minuman", 20000, 20, "Galon", "01-11-2026"));
        // 6 barang tambahan
        etalase.add(new BarangKonsumsi("BRG02", "Minyak Goreng 2L", "Sembako", 34000, 30, "Pouch"));
        etalase.add(new BarangKonsumsi("BRG03", "Gula Pasir 1 kg", "Sembako", 17500, 35, "Kg"));
        etalase.add(new BarangKonsumsi("BRG08", "Kecap Manis", "Bumbu", 12500, 45, "Botol"));
        etalase.add(new BarangRumahTangga("BRG14", "Sabun Cuci Piring", "Kebersihan", 15000, 40, "Pouch"));
        etalase.add(new BarangRumahTangga("BRG15", "Pembersih Lantai 800 ml", "Kebersihan", 16000, 15, "Botol", "RUSAK_BERAT"));
        etalase.add(new BarangRumahTangga("BRG17", "Pasta Gigi", "Kebersihan", 13500, 25, "Tube"));
    }

    private void isiPelanggan() {
        daftarPelanggan.add(new Pelanggan("PLG-01", "Ibu Sari"));
        daftarPelanggan.add(new PelangganMember("PLG-02", "Pak Andi", "MBR-2026-01", 1200));
        daftarPelanggan.add(new PelangganMember("PLG-03", "Mba Rina", "MBR-2026-02"));
    }

    private String biodata() {
        return "Identitas Mahasiswa  :\nNama          : " + namaMahasiswa
                + "\nNPM           : " + npmMahasiswa
                + "\nKelas         : " + kelasMahasiswa
                + "\nVersi Program : Versi 3c20\n";
    }

    public void jalankan() {
        tampilHeader();
        int nomor = 1;
        while (true) {
            int pilih = pilihPelanggan();
            if (pilih == 0) break;
            if (layani(daftarPelanggan.get(pilih - 1), nomor)) nomor++;
        }
        tampilFooter(nomor - 1);
    }

    private void tampilHeader() {
        System.out.println("==================================================================================");
        System.out.println("             WARUNG MAKMUR JAYA - SISTEM KASIR RETAIL (VERSI 3c20)");
        System.out.println("        PBO ENGINE: POLIMORFISME DINAMIS (@OVERRIDE & DYNAMIC METHOD DISPATCH)");
        System.out.println("       Jl. ZA. Pagar Alam No. 9-11, Labuhan Ratu, Kedaton, Bandar Lampung");
        System.out.println("==================================================================================");
        System.out.println("Identitas Pengembang : Rakhmat Dedi G");
        System.out.println("----------------------------------------------------------------------------------");
        System.out.print(biodata());
        System.out.println("----------------------------------------------------------------------------------");
    }

    private void tampilEtalase() {
        String garis = "-".repeat(126);
        System.out.println("\nDAFTAR ETALASE PRODUK TOKO (HARGA & KELAYAKAN JUAL DINAMIS):");
        System.out.println(garis);
        System.out.printf("%-3s %-6s %-31s %-17s %-7s %10s %5s %-12s %s%n",
                "No", "Kode", "Nama Produk", "Subclass", "Satuan", "Harga Jual", "Stok", "Status", "Info");
        System.out.println(garis);
        for (int i = 0; i < etalase.size(); i++) {
            Barang b = etalase.get(i);
            System.out.printf("%-3d %-6s %-31s %-17s %-7s %,10.0f %5d %-12s %s%n", i + 1, b.getKode(),
                    b.getNama(), b.getClass().getSimpleName(), b.getSatuan_25316011(),
                    b.hitungHargaJual(), b.getStok(), status(b), b.getInfoTambahan());
        }
    }

    private String status(Barang b) {
        if (!b.isLayakJual()) return "TIDAK LAYAK";
        if (b.hitungHargaJual() < b.getHarga()) {
            return String.format("DISKON %.0f%%", (1 - b.hitungHargaJual() / b.getHarga()) * 100);
        }
        return "LAYAK";
    }

    private String bacaTeks(String pesan) {
        System.out.print(pesan);
        if (!input.hasNextLine()) {
            System.out.println("\n[INFO] Input berakhir, program dihentikan.");
            System.exit(0);
        }
        return input.nextLine().trim();
    }

    private int bacaAngka(String pesan) {
        while (true) {
            try {
                return Integer.parseInt(bacaTeks(pesan));
            } catch (NumberFormatException e) {
                System.out.println("[GALAT] Masukkan angka yang valid!");
            }
        }
    }

    private int pilihPelanggan() {
        System.out.println("\nDaftar Pelanggan:");
        for (int i = 0; i < daftarPelanggan.size(); i++) {
            System.out.println("  " + (i + 1) + ". " + daftarPelanggan.get(i).getInfo());
        }
        while (true) {
            int p = bacaAngka("Pilih pelanggan (1-3) atau [0] Tutup Kasir: ");
            if (p >= 0 && p <= daftarPelanggan.size()) return p;
            System.out.println("[GALAT] Pilihan pelanggan tidak ada!");
        }
    }

    private boolean layani(Pelanggan pelanggan, int nomor) {
        System.out.println("\n>>> MEMULAI TRANSAKSI KONSUMEN #" + nomor + " <<<");
        System.out.println("[INFO] Melayani: " + pelanggan.getInfo());
        Transaksi trx = new Transaksi(String.format("TRX261201-%03d", nomor), pelanggan);
        belanja(trx);
        if (trx.isKosong()) {
            System.out.println("[INFO] Transaksi dibatalkan, tidak ada barang.");
            return false;
        }
        bayar(trx, pelanggan);
        return true;
    }

    private void belanja(Transaksi trx) {
        while (true) {
            tampilEtalase();
            int p = bacaAngka("Pilih Nomor Barang (1-10), [99] Cepat 1 Unit, [88] Scan SKU, atau [0] Selesai: ");
            if (p == 0) return;
            if (p == 99) {
                trx.tambahItem_25316011(bacaTeks("Kode barang (1 unit): "), etalase);
            } else if (p == 88) {
                String kode = bacaTeks("Scan kode SKU: ");
                trx.tambahItem(kode, bacaAngka("Jumlah: "), etalase);
            } else if (p >= 1 && p <= etalase.size()) {
                if (!trx.cekKelayakan(etalase.get(p - 1))) continue;
                int jumlah = bacaAngka("Jumlah: ");
                if (jumlah == 1) trx.tambahItem(etalase.get(p - 1));
                else trx.tambahItem(etalase.get(p - 1), jumlah);
            } else {
                System.out.println("[GALAT] Menu tidak tersedia!");
            }
        }
    }

    private void bayar(Transaksi trx, Pelanggan pelanggan) {
        System.out.printf("%nTotal Belanja: Rp %,.0f%n", trx.getTotal());
        double uang = bacaAngka("Uang Bayar: Rp ");
        while (uang < trx.getTotal()) {
            System.out.println("[GALAT] Uang tidak cukup!");
            uang = bacaAngka("Uang Bayar: Rp ");
        }
        String struk = trx.buatStruk(uang, pelanggan.tambahPoin(trx.getTotal()), biodata());
        System.out.print("\n" + struk);
        trx.simpanStruk(struk);
    }

    private void tampilFooter(int jumlahTransaksi) {
        System.out.println("\n==================================================================================");
        System.out.println("SHIFT DITUTUP - Total transaksi: " + jumlahTransaksi);
        System.out.print(biodata());
        System.out.println("==================================================================================");
    }
}
