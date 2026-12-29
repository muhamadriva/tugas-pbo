import java.io.IOException;
import java.io.PrintWriter;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Scanner;

public class Program_Kasir_3c30_25316011 {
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

    public String getTanggalKadaluarsa() { return tanggalKadaluarsa; }

    public boolean isDiskonAktif() { return sisaHari() >= 0 && sisaHari() <= 14; }

    @Override
    public boolean isLayakJual() { return super.isLayakJual() && sisaHari() >= 0; }

    @Override
    public double hitungHargaJual() { return isDiskonAktif() ? harga * 80 / 100 : harga; }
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

    public String getKondisiKemasan() { return kondisiKemasan; }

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

    public int getPoin() { return poin; }

    // Tukar poin: minimal 1.000, 1 poin = Rp 1
    public boolean redeemPoin(int jumlah) {
        if (jumlah < 1000 || jumlah > poin) return false;
        poin -= jumlah;
        return true;
    }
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

    private String formatInfoKhususSubclass(Barang barang) {
        if (barang instanceof BarangKonsumsi) {
            BarangKonsumsi k = (BarangKonsumsi) barang;
            return "[Info Konsumsi | Exp: " + k.getTanggalKadaluarsa() + "]";
        } else if (barang instanceof BarangRumahTangga) {
            BarangRumahTangga r = (BarangRumahTangga) barang;
            return "[Info Rumah Tangga | Kemasan: " + r.getKondisiKemasan() + "]";
        }
        return "";
    }

    public String cetakStruk(int redeem, double bayar, int poinBaru, String biodata) {
        String garis = "-".repeat(82) + "\n";
        double akhir = getTotal() - redeem;
        StringBuilder s = new StringBuilder(garis);
        s.append("WARUNG MAKMUR JAYA - STRUK BELANJA\n");
        s.append("No. Transaksi         : " + noTransaksi + "\n").append(garis);
        int no = 1;
        for (ItemBelanja i : daftarItem) {
            Barang b = i.getBarang();
            s.append(String.format("%d. %-40s x %3d @ Rp %,9.0f = Rp %,9.0f%n", no++, b.getNama(),
                    i.getJumlah(), b.hitungHargaJual(), i.hitungSubtotal()));
            s.append("   " + formatInfoKhususSubclass(b) + "\n");
        }
        s.append(garis);
        s.append(String.format("Total Belanja         : Rp %,.0f%n", getTotal()));
        if (redeem > 0) {
            s.append(String.format("Redeem Poin (%d pt) : -Rp %,d%n", redeem, redeem));
        }
        s.append(String.format("Total Tagihan Akhir   : Rp %,.0f%n", akhir));
        s.append(String.format("Uang Dibayar          : Rp %,.0f%n", bayar));
        s.append(String.format("Uang Kembalian        : Rp %,.0f%n", bayar - akhir));
        s.append("Poin Transaksi Ini    : +" + poinBaru + " poin\n");
        s.append("Status Pelanggan      : " + pelanggan.getInfo() + "\n");
        s.append(garis).append(biodata).append(garis);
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

    private int totalTransaksi = 0;
    private double omzet = 0;

    public Kasir() {
        Locale.setDefault(Locale.forLanguageTag("id-ID"));
        isiEtalase();
        isiPelanggan();
    }

    private void isiEtalase() {
        // 4 barang baseline
        etalase.add(new BarangKonsumsi("BRG10", "Sirup Marjan Boudoin Cocopandan 460 ml", "Minuman", 22000, 30, "Botol", "12-12-2026"));
        etalase.add(new BarangRumahTangga("BRG19", "Cairan Pencuci Piring Jeruk Nipis 750 ml", "Kebersihan", 14000, 25, "Pouch", "RUSAK_RINGAN"));
        etalase.add(new BarangKonsumsi("BRG04", "Tepung Terigu 1 kg", "Sembako", 12000, 30, "Bungkus"));
        etalase.add(new BarangRumahTangga("BRG18", "Pembersih Lantai 800 ml", "Kebersihan", 16000, 15, "Botol", "RUSAK_BERAT"));
        // 6 barang tambahan
        etalase.add(new BarangKonsumsi("BRG01", "Beras Ramos Pandan Wangi 5 kg", "Sembako", 68000, 25, "Karung"));
        etalase.add(new BarangKonsumsi("BRG02", "Minyak Goreng 2L", "Sembako", 34000, 30, "Pouch"));
        etalase.add(new BarangKonsumsi("BRG03", "Gula Pasir 1 kg", "Sembako", 17500, 35, "Kg"));
        etalase.add(new BarangKonsumsi("BRG09", "Air Mineral Galon 19 L", "Minuman", 20000, 20, "Galon", "01-11-2026"));
        etalase.add(new BarangRumahTangga("BRG14", "Sabun Mandi Cair 450 ml", "Kebersihan", 25000, 40, "Pouch"));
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
                + "\nVersi Program : Versi 3c30\n";
    }

    public void jalankan() {
        tampilHeader();
        int nomor = 1;
        while (true) {
            int pilih = pilihPelanggan();
            if (pilih == 0) break;
            if (layani(daftarPelanggan.get(pilih - 1), nomor)) nomor++;
        }
        tampilkanRekapitulasiShift();
    }

    private void tampilHeader() {
        System.out.println("==================================================================================");
        System.out.println("             WARUNG MAKMUR JAYA - SISTEM KASIR RETAIL (VERSI 3c30)");
        System.out.println("        PBO ENGINE: INSTANCEOF & SAFE DOWNCASTING");
        System.out.println("       Jl. ZA. Pagar Alam No. 9-11, Labuhan Ratu, Kedaton, Bandar Lampung");
        System.out.println("==================================================================================");
        System.out.println("Identitas Pengembang : Rakhmat Dedi G");
        System.out.println("----------------------------------------------------------------------------------");
        System.out.print(biodata());
        System.out.println("----------------------------------------------------------------------------------");
    }

    private void tampilEtalase() {
        String garis = "-".repeat(135);
        System.out.println("\nDAFTAR ETALASE PRODUK TOKO (HARGA & KELAYAKAN JUAL DINAMIS):");
        System.out.println(garis);
        System.out.printf("%-3s %-6s %-40s %-17s %-7s %10s %5s %-12s %s%n",
                "No", "Kode", "Nama Produk", "Subclass", "Satuan", "Harga Jual", "Stok", "Status", "Info");
        System.out.println(garis);
        for (int i = 0; i < etalase.size(); i++) {
            Barang b = etalase.get(i);
            System.out.printf("%-3d %-6s %-40s %-17s %-7s %,10.0f %5d %-12s %s%n", i + 1, b.getKode(),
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
        int redeem = 0;
        if (pelanggan instanceof PelangganMember) {
            redeem = prosesRedeem((PelangganMember) pelanggan, trx.getTotal());
        }
        double akhir = trx.getTotal() - redeem;
        System.out.printf("Total Tagihan Akhir: Rp %,.0f%n", akhir);
        double uang = bacaAngka("Uang Bayar: Rp ");
        while (uang < akhir) {
            System.out.println("[GALAT] Uang tidak cukup!");
            uang = bacaAngka("Uang Bayar: Rp ");
        }
        int poinBaru = pelanggan.tambahPoin(akhir);
        String struk = trx.cetakStruk(redeem, uang, poinBaru, biodata());
        System.out.print("\n" + struk);
        trx.simpanStruk(struk);
        totalTransaksi++;
        omzet += akhir;
    }

    private int prosesRedeem(PelangganMember member, double total) {
        if (member.getPoin() < 1000) {
            System.out.println("[INFO] Saldo poin belum mencapai 1000, redeem tidak tersedia.");
            return 0;
        }
        while (true) {
            int poin = bacaAngka("Tukar poin (saldo " + member.getPoin() + ", min 1000, 0 = lewati): ");
            if (poin == 0) return 0;
            if (poin > total) {
                System.out.println("[GALAT] Poin yang ditukar melebihi total belanja!");
            } else if (member.redeemPoin(poin)) {
                return poin;
            } else {
                System.out.println("[GALAT] Redeem ditolak: minimal 1.000 poin dan tidak melebihi saldo.");
            }
        }
    }

    // TGS-3C30-02: audit dengan instanceof
    private void tampilkanRingkasanAudit_25316011() {
        int konsumsi = 0, rumahTangga = 0, bertanda = 0, tidakLayak = 0, totalPoin = 0;
        for (Barang b : this.etalase) {
            if (b instanceof BarangKonsumsi) {
                konsumsi++;
                if (((BarangKonsumsi) b).isDiskonAktif()) bertanda++;
            } else if (b instanceof BarangRumahTangga) {
                rumahTangga++;
                if (((BarangRumahTangga) b).getKondisiKemasan().equals("RUSAK_RINGAN")) bertanda++;
            }
            if (!b.isLayakJual()) tidakLayak++;
        }
        for (Pelanggan p : this.daftarPelanggan) {
            if (p instanceof PelangganMember) totalPoin += ((PelangganMember) p).getPoin();
        }
        System.out.println("\n=============== RINGKASAN AUDIT INVENTARIS & POIN ===============");
        System.out.printf("| %-45s | %12d |%n", "Jumlah BarangKonsumsi", konsumsi);
        System.out.printf("| %-45s | %12d |%n", "Jumlah BarangRumahTangga", rumahTangga);
        System.out.printf("| %-45s | %12d |%n", "Kedaluwarsa <= 14 hari / RUSAK_RINGAN", bertanda);
        System.out.printf("| %-45s | %12d |%n", "Produk tidak layak jual", tidakLayak);
        System.out.printf("| %-45s | %,12d |%n", "Total saldo poin member", totalPoin);
        System.out.println("=================================================================");
    }

    // TGS-3C30-03
    private void tampilkanRekapitulasiShift() {
        System.out.println("\n==================================================================================");
        System.out.println("SHIFT DITUTUP - Total transaksi: " + totalTransaksi);
        System.out.printf("Total pendapatan: Rp %,.0f%n", omzet);
        tampilkanRingkasanAudit_25316011();
        System.out.print(biodata());
        System.out.println("==================================================================================");
    }
}
