import java.io.IOException;
import java.io.PrintWriter;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Scanner;

// Class utama diletakkan paling atas agar bisa dijalankan di compiler online
public class Program_Kasir_3b20_25316011 {
    public static void main(String[] args) {
        Kasir kasir = new Kasir();
        kasir.bukaShift();
        kasir.layaniPelanggan();
        kasir.tutupShift();
    }
}

class Kasir {
    private final String namaMahasiswa = "Muhamad Riva";
    private final String npmMahasiswa = "25316011";
    private final String kelasMahasiswa = "TK 25 PBO";
    private final List<Barang> etalase = new ArrayList<>();
    private int jumlahTransaksi;
    private int totalOmset;
    private int totalPotongan;
    private final Scanner input = new Scanner(System.in);
    // Disimpan selama shift agar saldo poin berlanjut antar transaksi
    private final PelangganMember andi = new PelangganMember("PLG-002", "Pak Andi", "MBR-2026-01", 1200);

    public Kasir() {
        // 4 barang baseline dosen
        etalase.add(new BarangRumahTangga("BRG18", "Deterjen Bubuk Konsentrat 800 g", "Perlengkapan Rumah", 19500, 40, "Bungkus", "BAIK"));
        etalase.add(new BarangKonsumsi("BRG03", "Gula Pasir Kristal Putih 1 kg", "Sembako", 16500, 60, "Kg", "10-03-2028"));
        etalase.add(new BarangRumahTangga("BRG20", "Pembersih Lantai Karbol Wangi Pouch 780 ml", "Perlengkapan Rumah", 13000, 35, "Pouch", "BAIK"));
        etalase.add(new BarangKonsumsi("BRG06", "Kopi Bubuk Robusta Lampung 250 g", "Minuman", 18000, 50, "Bungkus", "15-09-2027"));
        // 6 barang tambahan
        etalase.add(new BarangKonsumsi("BRG01", "Beras Premium 5 kg", "Sembako", 75000, 20, "Karung", "20-10-2027"));
        etalase.add(new BarangKonsumsi("BRG02", "Minyak Goreng 1 L", "Sembako", 19000, 25, "Pouch", "12-08-2027"));
        etalase.add(new BarangKonsumsi("BRG07", "Teh Celup Melati Kotak 25s", "Minuman", 7500, 50, "Kotak", "15-06-2027"));
        etalase.add(new BarangKonsumsi("BRG12", "Mie Instan Goreng Spesial 85 g", "Makanan Cepat Saji", 3500, 100, "Bungkus", "05-12-2027"));
        etalase.add(new BarangRumahTangga("BRG15", "Sabun Mandi Batang 85 g", "Perlengkapan Mandi", 4500, 70, "Batang", "BAIK"));
        etalase.add(new BarangRumahTangga("BRG19", "Cairan Pencuci Piring Jeruk Nipis 750 ml", "Perlengkapan Rumah", 14000, 45, "Pouch", "BAIK"));
    }

    private Barang cari(String kode) {
        for (Barang b : etalase) {
            if (b.getKode().equals(kode)) return b;
        }
        throw new IllegalArgumentException("Kode tidak ditemukan: " + kode);
    }

    public void bukaShift() {
        System.out.println("=".repeat(72));
        System.out.println("                  WARUNG MAKMUR JAYA - SHIFT KASIR 3b20");
        System.out.println("         Pewarisan Lanjut (protected) & Hierarki Pelanggan (Poin)");
        System.out.println("=".repeat(72));
        cetakBiodata();
        System.out.println("Alamat       : Jl. ZA. Pagar Alam No. 9-11, Labuhan Ratu, Bandar Lampung");
        System.out.println("-".repeat(72));
        tampilkanEtalase("ETALASE BARANG (AWAL SHIFT)");
        System.out.println("\nCONTOH DETAIL BARANG:");
        etalase.get(0).tampilkanDetail();
        System.out.println();
        etalase.get(1).tampilkanDetail();
    }

    private void tampilkanEtalase(String judul) {
        String format = "%-3s| %-6s| %-43s| %-18s| %-10s| %s%n";
        System.out.println(judul);
        System.out.printf(format, "No", "Kode", "Nama Barang", "Jenis Subclass", "Harga", "Stok");
        System.out.println("-".repeat(102));
        for (int i = 0; i < etalase.size(); i++) {
            Barang b = etalase.get(i);
            System.out.printf(format, i + 1, b.getKode(), b.getNama(), b.getClass().getSimpleName(),
                    Rupiah.format(b.getHarga()), b.getStok() + " " + b.getSatuan_25316011());
        }
        System.out.println("-".repeat(102));
    }

    public void layaniPelanggan() {
        int urutan = 1;
        do {
            System.out.println("\n========== TRANSAKSI " + urutan + " ==========");
            System.out.println("1. Pelanggan Reguler");
            System.out.println("2. Pelanggan Member (Pak Andi, poin: " + andi.getPoin() + ")");
            boolean member = bacaAngka("Pilih jenis pelanggan (1/2): ", 1, 2) == 2;
            Pelanggan pelanggan = member ? andi
                    : new PelangganReguler("PLG-001", bacaTeks("Nama pelanggan: "));
            Transaksi t = new Transaksi(String.format("TRX261130-%03d", urutan), pelanggan);

            belanja(t);
            if (t.hitungTotal() == 0) {
                System.out.println("Tidak ada barang dibeli, transaksi dibatalkan.");
            } else {
                System.out.println("\nKERANJANG BELANJA:");
                t.cetakRincian();
                System.out.println("Total Tagihan : " + Rupiah.format(t.hitungTotal()));
                if (member) tukarPoin(t);
                selesaikan(urutan, t, bayar(t.hitungTagihan()));
                urutan++;
            }
        } while (bacaAngka("\nLayani pelanggan berikutnya? (1: Ya / 0: Tutup Kasir): ", 0, 1) == 1);
    }

    private void belanja(Transaksi t) {
        System.out.println();
        tampilkanEtalase("ETALASE BARANG");
        while (true) {
            int pilih = bacaAngka("Pilih nomor barang (1-" + etalase.size() + ", 0 = selesai): ",
                    0, etalase.size());
            if (pilih == 0) return;
            Barang b = etalase.get(pilih - 1);
            if (b.getStok() == 0) {
                System.out.println("Stok habis.");
                continue;
            }
            int jumlah = bacaAngka("Jumlah " + b.getNama() + " (" + b.getSatuan_25316011() + "): ",
                    1, Integer.MAX_VALUE);
            if (b.isStokCukup(jumlah)) {
                t.tambahItem(b, jumlah);
                System.out.println("[OK] Masuk keranjang. Total sementara: " + Rupiah.format(t.hitungTotal()));
            } else {
                System.out.println("Stok tidak mencukupi. Sisa: " + b.getStok() + " " + b.getSatuan_25316011());
            }
        }
    }

    private void tukarPoin(Transaksi t) {
        while (true) {
            System.out.println("Saldo poin: " + andi.getPoin() + " (minimal tukar 1000, 1 poin = Rp 1)");
            int poin = bacaAngka("Jumlah poin yang ditukar (0 = tidak): ", 0, Integer.MAX_VALUE);
            if (poin == 0) return;
            if (poin > t.hitungTotal()) {
                System.out.println("Poin melebihi total tagihan.");
                continue;
            }
            int nominal = andi.redeemPoin_25316011(poin);
            if (nominal > 0) {
                t.pakaiPotongan(nominal, andi.getPoin());
                System.out.println("[OK] Potongan " + Rupiah.format(nominal));
                return;
            }
            System.out.println("Ditolak: poin kurang dari 1000 atau melebihi saldo.");
        }
    }

    private int bayar(int tagihan) {
        System.out.println("Harus Dibayar : " + Rupiah.format(tagihan));
        while (true) {
            int tunai = bacaAngka("Uang tunai (Rp, angka saja): ", 0, Integer.MAX_VALUE);
            if (tunai >= tagihan) return tunai;
            System.out.println("Uang kurang " + Rupiah.format(tagihan - tunai));
        }
    }

    private String bacaTeks(String pesan) {
        while (true) {
            System.out.print(pesan);
            if (!input.hasNextLine()) {
                System.out.println("\nInput berakhir, program dihentikan.");
                System.exit(0);
            }
            String teks = input.nextLine().trim();
            if (!teks.isEmpty()) return teks;
        }
    }

    private int bacaAngka(String pesan, int min, int max) {
        while (true) {
            try {
                int nilai = Integer.parseInt(bacaTeks(pesan));
                if (nilai >= min && nilai <= max) return nilai;
            } catch (NumberFormatException e) {
                // ditangani oleh pesan di bawah
            }
            System.out.println("Input tidak valid.");
        }
    }

    private void selesaikan(int urutan, Transaksi t, int tunai) {
        Pelanggan p = t.getPelanggan();
        System.out.println("\n[TRANSAKSI " + urutan + "] " + t.getNomor());
        p.tampilkanInfo();
        t.cetakRincian();
        int poinBaru = p.prosesPoinBelanja(t.hitungTotal());
        System.out.println("Total Tagihan : " + Rupiah.format(t.hitungTotal()));
        if (t.getPotongan() > 0) {
            System.out.println("Potongan Poin : -" + Rupiah.format(t.getPotongan())
                    + " (sisa poin setelah ditukar: " + t.getSisaPoin() + ")");
            System.out.println("Harus Dibayar : " + Rupiah.format(t.hitungTagihan()));
        }
        System.out.println("Tunai         : " + Rupiah.format(tunai));
        System.out.println("Kembalian     : " + Rupiah.format(tunai - t.hitungTagihan()));
        System.out.println("Poin Didapat  : " + poinBaru + " poin (" + p.getJenisPelanggan() + ")");
        System.out.println("Saldo Poin    : " + p.getPoin() + " poin");
        try {
            System.out.println("Nota resmi berhasil diekspor ke: " + t.eksporStruk(tunai, poinBaru));
        } catch (IOException e) {
            System.out.println("Nota gagal disimpan: " + e.getMessage());
        }
        jumlahTransaksi++;
        totalOmset += t.hitungTotal();
        totalPotongan += t.getPotongan();
    }

    public void tutupShift() {
        System.out.println();
        tampilkanEtalase("SISA STOK (AKHIR SHIFT)");
        System.out.println("=".repeat(72));
        System.out.println("REKAPITULASI SHIFT KASIR");
        System.out.println("Total Transaksi Lunas : " + jumlahTransaksi);
        System.out.println("Total Omset Penjualan : " + Rupiah.format(totalOmset));
        System.out.println("Total Potongan Poin   : " + Rupiah.format(totalPotongan));
        System.out.println("Uang Diterima         : " + Rupiah.format(totalOmset - totalPotongan));
        System.out.println("-".repeat(72));
        cetakBiodata();
        System.out.println("=".repeat(72));
    }

    private void cetakBiodata() {
        System.out.println("Pengembang   : Rakhmat Dedi G");
        System.out.println("Operator/Mhs : " + namaMahasiswa + " (NPM: " + npmMahasiswa
                + " | Kelas: " + kelasMahasiswa + ")");
    }
}

// ===================== HIERARKI BARANG =====================
class Barang {
    protected String kode;
    protected String nama;
    protected String kategori;
    protected int harga;
    protected int stok;
    protected String satuan_25316011;

    public Barang(String kode, String nama, String kategori, int harga, int stok, String satuan_25316011) {
        this.kode = kode;
        this.nama = nama;
        this.kategori = kategori;
        this.harga = harga;
        this.stok = stok;
        this.satuan_25316011 = satuan_25316011;
    }

    public String getKode() { return kode; }
    public String getNama() { return nama; }
    public int getHarga() { return harga; }
    public int getStok() { return stok; }
    public String getSatuan_25316011() { return satuan_25316011; }
    public void setStok(int stok) { if (stok >= 0) this.stok = stok; }
    public void setSatuan_25316011(String satuan) { this.satuan_25316011 = satuan; }

    public boolean isStokCukup(int jumlah) { return jumlah > 0 && jumlah <= stok; }

    public boolean kurangiStok(int jumlah) {
        if (!isStokCukup(jumlah)) return false;
        stok -= jumlah;
        return true;
    }

    public void tampilkanDetail() {
        System.out.println(kode + " - " + nama + " | " + kategori + " | " + Rupiah.format(harga)
                + " | Stok: " + stok + " " + satuan_25316011);
    }
}

class BarangKonsumsi extends Barang {
    private final String tanggalKadaluarsa;

    public BarangKonsumsi(String kode, String nama, String kategori, int harga, int stok,
                          String satuan, String tanggalKadaluarsa) {
        super(kode, nama, kategori, harga, stok, satuan);
        this.tanggalKadaluarsa = tanggalKadaluarsa;
    }

    @Override
    public void tampilkanDetail() {
        System.out.println(kode + " - " + nama + " | " + kategori + " | " + Rupiah.format(harga)
                + " | Stok: " + stok + " " + satuan_25316011);
        System.out.println("Tgl. Kadaluarsa : " + tanggalKadaluarsa);
    }
}

class BarangRumahTangga extends Barang {
    private final String kondisiKemasan;

    public BarangRumahTangga(String kode, String nama, String kategori, int harga, int stok,
                             String satuan, String kondisiKemasan) {
        super(kode, nama, kategori, harga, stok, satuan);
        this.kondisiKemasan = kondisiKemasan;
    }

    @Override
    public void tampilkanDetail() {
        System.out.println(kode + " - " + nama + " | " + kategori + " | " + Rupiah.format(harga)
                + " | Stok: " + stok + " " + satuan_25316011);
        System.out.println("Kondisi Kemasan : " + kondisiKemasan);
    }
}

// ===================== HIERARKI PELANGGAN =====================
class Pelanggan {
    protected String idPelanggan;
    protected String namaPelanggan;

    public Pelanggan(String idPelanggan, String namaPelanggan) {
        this.idPelanggan = idPelanggan;
        this.namaPelanggan = namaPelanggan;
    }

    public String getNamaPelanggan() { return namaPelanggan; }
    public String getJenisPelanggan() { return "Umum"; }
    public int getPoin() { return 0; }
    public int hitungPoinBaru(int totalBelanja) { return 0; }
    public int prosesPoinBelanja(int totalBelanja) { return hitungPoinBaru(totalBelanja); }

    public void tampilkanInfo() {
        System.out.println("Pelanggan     : " + namaPelanggan + " [" + getJenisPelanggan() + "]");
    }
}

class PelangganReguler extends Pelanggan {
    public PelangganReguler(String id, String nama) {
        super(id, nama);
    }

    @Override
    public String getJenisPelanggan() { return "Reguler"; }
}

class PelangganMember extends Pelanggan {
    private final String noMember;
    private int poin;

    public PelangganMember(String id, String nama, String noMember, int poin) {
        super(id, nama);
        this.noMember = noMember;
        this.poin = poin;
    }

    @Override
    public String getJenisPelanggan() { return "Member: " + noMember; }

    @Override
    public int getPoin() { return poin; }

    @Override
    public int hitungPoinBaru(int totalBelanja) { return totalBelanja / 100; }

    @Override
    public int prosesPoinBelanja(int totalBelanja) {
        int baru = hitungPoinBaru(totalBelanja);
        poin += baru;
        return baru;
    }

    // 1 poin = Rp 1, minimal penukaran 1000 poin
    public int redeemPoin_25316011(int jumlahPoin) {
        if (jumlahPoin < 1000 || jumlahPoin > poin) return 0;
        this.poin -= jumlahPoin;
        return jumlahPoin;
    }
}

// ===================== TRANSAKSI =====================
class Transaksi {
    private final String nomor;
    private final Pelanggan pelanggan;
    private final List<String> rincian = new ArrayList<>();
    private int total;
    private int potongan;
    private int sisaPoin;

    public Transaksi(String nomor, Pelanggan pelanggan) {
        this.nomor = nomor;
        this.pelanggan = pelanggan;
    }

    public String getNomor() { return nomor; }
    public Pelanggan getPelanggan() { return pelanggan; }
    public int getPotongan() { return potongan; }
    public int getSisaPoin() { return sisaPoin; }
    public int hitungTotal() { return total; }
    public int hitungTagihan() { return total - potongan; }

    public void tambahItem(Barang barang, int jumlah) {
        if (!barang.kurangiStok(jumlah)) {
            System.out.println("Stok " + barang.getNama() + " tidak mencukupi.");
            return;
        }
        int subtotal = barang.getHarga() * jumlah;
        total += subtotal;
        rincian.add("  " + jumlah + " " + barang.getSatuan_25316011() + " x " + barang.getNama()
                + " = " + Rupiah.format(subtotal));
    }

    public void pakaiPotongan(int nominal, int sisaPoin) {
        this.potongan = Math.min(nominal, total);
        this.sisaPoin = sisaPoin;
    }

    public void cetakRincian() {
        for (String baris : rincian) System.out.println(baris);
    }

    public String eksporStruk(int tunai, int poinBaru) throws IOException {
        String namaFile = "struk_" + nomor + ".txt";
        try (PrintWriter out = new PrintWriter(namaFile, "UTF-8")) {
            out.println("WARUNG MAKMUR JAYA - NOTA " + nomor);
            out.println("Pelanggan     : " + pelanggan.getNamaPelanggan() + " [" + pelanggan.getJenisPelanggan() + "]");
            for (String baris : rincian) out.println(baris);
            out.println("Total Tagihan : " + Rupiah.format(total));
            if (potongan > 0) {
                out.println("Potongan Poin : -" + Rupiah.format(potongan));
                out.println("Sisa Poin     : " + sisaPoin + " (setelah ditukar)");
                out.println("Harus Dibayar : " + Rupiah.format(hitungTagihan()));
            }
            out.println("Tunai         : " + Rupiah.format(tunai));
            out.println("Kembalian     : " + Rupiah.format(tunai - hitungTagihan()));
            out.println("Poin Didapat  : " + poinBaru);
            out.println("Saldo Poin    : " + pelanggan.getPoin());
        }
        return namaFile;
    }
}

class Rupiah {
    public static String format(int nilai) {
        return "Rp " + String.format(Locale.US, "%,d", nilai).replace(',', '.');
    }
}
