import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Scanner;

class MenuItem {
    String nama;
    double harga;
    String kategori; 

    public MenuItem(String nama, double harga, String kategori) {
        this.nama = nama;
        this.harga = harga;
        this.kategori = kategori;
    }
}

class OrderItem {
    MenuItem item;
    int jumlah;

    public OrderItem(MenuItem item, int jumlah) {
        this.item = item;
        this.jumlah = jumlah;
    }
}

public class Tugas2 {
    static ArrayList<MenuItem> daftarMenu = new ArrayList<>();
    static Scanner scanner = new Scanner(System.in);
    
    // Format mata uang Rupiah
    static NumberFormat formatRupiah = NumberFormat.getCurrencyInstance(new Locale("id", "ID"));

    public static void main(String[] args) {
        inisialisasiMenuAwal();

        boolean isRunning = true;
        while (isRunning) {
            System.out.println("\n=== APLIKASI RESTORAN ===");
            System.out.println("1. Pesan Menu (Pelanggan)");
            System.out.println("2. Manajemen Menu (Admin)");
            System.out.println("3. Keluar");
            System.out.print("Pilih menu (1-3): ");
            
            String pilihan = scanner.nextLine().trim();
            
            switch (pilihan) {
                case "1":
                    menuPemesanan();
                    break;
                case "2":
                    menuManajemen();
                    break;
                case "3":
                    isRunning = false;
                    System.out.println("Terima kasih telah menggunakan aplikasi ini!");
                    break;
                default:
                    System.out.println("Input tidak valid. Silakan pilih 1, 2, atau 3.");
            }
        }
    }

    private static void inisialisasiMenuAwal() {
        daftarMenu.add(new MenuItem("Nasi Goreng", 25000, "Makanan"));
        daftarMenu.add(new MenuItem("Mie Goreng", 20000, "Makanan"));
        daftarMenu.add(new MenuItem("Ayam Bakar", 30000, "Makanan"));
        daftarMenu.add(new MenuItem("Es Teh", 8000, "Minuman"));
        daftarMenu.add(new MenuItem("Es Jeruk", 10000, "Minuman"));
        daftarMenu.add(new MenuItem("Kopi", 15000, "Minuman"));
    }

    // ================= FITUR PELANGGAN =================

    private static void menuPemesanan() {
        List<OrderItem> pesanan = new ArrayList<>();
        boolean sedangMemesan = true;

        System.out.println("\n=== DAFTAR MENU RESTORAN ===");
        tampilkanMenu();

        while (sedangMemesan) {
            System.out.print("\nMasukkan nama menu yang ingin dipesan (atau ketik 'selesai' untuk mengakhiri): ");
            String inputNama = scanner.nextLine().trim();

            if (inputNama.equalsIgnoreCase("selesai")) {
                sedangMemesan = false;
                if (!pesanan.isEmpty()) {
                    cetakStruk(pesanan);
                } else {
                    System.out.println("Anda belum memesan apapun.");
                }
                break;
            }

            MenuItem itemDitemukan = cariMenuBerdasarkanNama(inputNama);

            if (itemDitemukan == null) {
                System.out.println("Maaf, menu '" + inputNama + "' tidak ada dalam daftar. Silakan input kembali.");
                continue; // Meminta input kembali (Catatan no 2)
            }

            int jumlah = 0;
            while (true) {
                System.out.print("Masukkan jumlah pesanan untuk " + itemDitemukan.nama + ": ");
                try {
                    jumlah = Integer.parseInt(scanner.nextLine().trim());
                    if (jumlah > 0) break;
                    else System.out.println("Jumlah harus lebih dari 0.");
                } catch (NumberFormatException e) {
                    System.out.println("Input tidak valid. Harap masukkan angka.");
                }
            }

            pesanan.add(new OrderItem(itemDitemukan, jumlah));
            System.out.println(jumlah + " " + itemDitemukan.nama + " berhasil ditambahkan ke pesanan.");
        }
    }

    private static void cetakStruk(List<OrderItem> pesanan) {
        System.out.println("\n==============================================");
        System.out.println("               STRUK PEMESANAN                ");
        System.out.println("==============================================");

        double totalBiayaPesanan = 0;
        double diskonBeliSatuGratisSatu = 0;

        // Cetak item yang dipesan
        for (OrderItem order : pesanan) {
            double totalPerItem = order.item.harga * order.jumlah;
            totalBiayaPesanan += totalPerItem;
            System.out.printf("%-15s x%-3d %-10s = %s\n", 
                order.item.nama, 
                order.jumlah, 
                "@" + formatRupiah.format(order.item.harga), 
                formatRupiah.format(totalPerItem));
        }

        System.out.println("----------------------------------------------");
        System.out.println("Total Subtotal               : " + formatRupiah.format(totalBiayaPesanan));

        // Cek Promo Beli 1 Gratis 1 Minuman (Jika total keseluruhan > Rp 50.000)
        if (totalBiayaPesanan > 50000) {
            for (OrderItem order : pesanan) {
                if (order.item.kategori.equalsIgnoreCase("Minuman") && order.jumlah >= 2) {
                    // Setiap pembelian 2 gratis 1 (jadi diskon adalah setengah dari jumlah genap)
                    int jumlahGratis = order.jumlah / 2;
                    double diskonMinuman = jumlahGratis * order.item.harga;
                    diskonBeliSatuGratisSatu += diskonMinuman;
                    System.out.println("Promo Beli 1 Gratis 1 (" + order.item.nama + "): -" + formatRupiah.format(diskonMinuman));
                }
            }
        }

        double totalSetelahPromoBogo = totalBiayaPesanan - diskonBeliSatuGratisSatu;
        double diskon10Persen = 0;

        // Cek Diskon 10% (Jika total > Rp 100.000)
        if (totalSetelahPromoBogo > 100000) {
            diskon10Persen = totalSetelahPromoBogo * 0.10;
            System.out.println("Diskon 10% (Belanja >100k)   : -" + formatRupiah.format(diskon10Persen));
        }

        double totalSetelahSemuaDiskon = totalSetelahPromoBogo - diskon10Persen;
        
        // Pajak 10% dan Biaya Pelayanan Rp 20.000
        double pajak = totalSetelahSemuaDiskon * 0.10;
        double biayaPelayanan = 20000;

        System.out.println("----------------------------------------------");
        System.out.println("Pajak 10%                    : " + formatRupiah.format(pajak));
        System.out.println("Biaya Pelayanan              : " + formatRupiah.format(biayaPelayanan));
        
        double grandTotal = totalSetelahSemuaDiskon + pajak + biayaPelayanan;
        System.out.println("==============================================");
        System.out.println("TOTAL PEMBAYARAN             : " + formatRupiah.format(grandTotal));
        System.out.println("==============================================\n");
    }

    // ================= FITUR MANAJEMEN MENU =================

    private static void menuManajemen() {
        boolean diMenuManajemen = true;
        while (diMenuManajemen) {
            System.out.println("\n=== MANAJEMEN MENU (Admin) ===");
            System.out.println("1. Tambah Menu Baru");
            System.out.println("2. Ubah Harga Menu");
            System.out.println("3. Hapus Menu");
            System.out.println("4. Kembali ke Menu Utama");
            System.out.print("Pilih opsi (1-4): ");
            
            String pilihan = scanner.nextLine().trim();

            switch (pilihan) {
                case "1":
                    tambahMenu();
                    break;
                case "2":
                    ubahHargaMenu();
                    break;
                case "3":
                    hapusMenu();
                    break;
                case "4":
                    diMenuManajemen = false;
                    break;
                default:
                    System.out.println("Pilihan tidak valid!");
            }
        }
    }

    private static void tambahMenu() {
        System.out.print("\nMasukkan Nama Menu Baru: ");
        String nama = scanner.nextLine().trim();
        
        double harga = 0;
        while (true) {
            System.out.print("Masukkan Harga Menu: ");
            try {
                harga = Double.parseDouble(scanner.nextLine().trim());
                if (harga >= 0) break;
                System.out.println("Harga tidak boleh negatif.");
            } catch (NumberFormatException e) {
                System.out.println("Input tidak valid. Harap masukkan angka.");
            }
        }

        String kategori = "";
        while (true) {
            System.out.print("Masukkan Kategori (Makanan/Minuman): ");
            kategori = scanner.nextLine().trim();
            if (kategori.equalsIgnoreCase("Makanan") || kategori.equalsIgnoreCase("Minuman")) {
                // Standarisasi kapitalisasi
                kategori = kategori.substring(0, 1).toUpperCase() + kategori.substring(1).toLowerCase();
                break;
            } else {
                System.out.println("Kategori hanya boleh 'Makanan' atau 'Minuman'.");
            }
        }

        daftarMenu.add(new MenuItem(nama, harga, kategori));
        System.out.println("Menu berhasil ditambahkan!");
    }

    private static void ubahHargaMenu() {
        if (daftarMenu.isEmpty()) {
            System.out.println("Daftar menu kosong.");
            return;
        }

        tampilkanMenu();
        int indeks = mintaInputNomorMenu();
        if (indeks == -1) return; // Kembali jika input tidak valid terus menerus/batal
        
        MenuItem itemPilihan = daftarMenu.get(indeks);

        double hargaBaru = 0;
        while (true) {
            System.out.print("Masukkan Harga Baru untuk " + itemPilihan.nama + ": ");
            try {
                hargaBaru = Double.parseDouble(scanner.nextLine().trim());
                if (hargaBaru >= 0) break;
            } catch (NumberFormatException e) {
                System.out.println("Input tidak valid. Masukkan angka.");
            }
        }

        if (konfirmasi("Apakah Anda yakin ingin mengubah harga " + itemPilihan.nama + " menjadi " + formatRupiah.format(hargaBaru) + "?")) {
            itemPilihan.harga = hargaBaru;
            System.out.println("Harga berhasil diubah.");
        } else {
            System.out.println("Perubahan dibatalkan.");
        }
    }

    private static void hapusMenu() {
        if (daftarMenu.isEmpty()) {
            System.out.println("Daftar menu kosong.");
            return;
        }

        tampilkanMenu();
        int indeks = mintaInputNomorMenu();
        if (indeks == -1) return;

        MenuItem itemPilihan = daftarMenu.get(indeks);

        if (konfirmasi("Apakah Anda yakin ingin menghapus menu '" + itemPilihan.nama + "'?")) {
            daftarMenu.remove(indeks);
            System.out.println("Menu berhasil dihapus.");
        } else {
            System.out.println("Penghapusan dibatalkan.");
        }
    }

    // ================= HELPER METHODS =================

    private static void tampilkanMenu() {
        System.out.println("------------------------------------------------");
        System.out.printf("%-5s | %-20s | %-12s | %s\n", "No", "Nama Menu", "Harga", "Kategori");
        System.out.println("------------------------------------------------");
        for (int i = 0; i < daftarMenu.size(); i++) {
            MenuItem item = daftarMenu.get(i);
            System.out.printf("%-5d | %-20s | %-12s | %s\n", (i + 1), item.nama, formatRupiah.format(item.harga), item.kategori);
        }
        System.out.println("------------------------------------------------");
    }

    private static MenuItem cariMenuBerdasarkanNama(String nama) {
        for (MenuItem item : daftarMenu) {
            if (item.nama.equalsIgnoreCase(nama)) {
                return item;
            }
        }
        return null;
    }

    private static int mintaInputNomorMenu() {
        while (true) {
            System.out.print("Masukkan nomor menu (atau ketik '0' untuk batal): ");
            try {
                int nomor = Integer.parseInt(scanner.nextLine().trim());
                if (nomor == 0) return -1;
                
                if (nomor >= 1 && nomor <= daftarMenu.size()) {
                    return nomor - 1; // Return indeks array
                } else {
                    System.out.println("Nomor menu di luar jangkauan (Pilih 1 - " + daftarMenu.size() + ")."); // Catatan No 5
                }
            } catch (NumberFormatException e) {
                System.out.println("Input tidak valid. Harap masukkan angka.");
            }
        }
    }

    private static boolean konfirmasi(String pesan) {
        while (true) {
            System.out.print(pesan + " (Ya/Tidak): ");
            String jawaban = scanner.nextLine().trim();
            if (jawaban.equalsIgnoreCase("Ya")) {
                return true;
            } else if (jawaban.equalsIgnoreCase("Tidak")) {
                return false;
            } else {
                System.out.println("Input tidak valid. Harap ketik 'Ya' atau 'Tidak'.");
            }
        }
    }
}