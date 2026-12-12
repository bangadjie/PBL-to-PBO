package backend;

import java.util.ArrayList;

public class Mahasiswa extends User {
    public Mahasiswa(String nim, String username, String namaLengkap, String email, String statusAkun) {
        super(nim, username, namaLengkap, email, statusAkun);
    }

    @Override
    public String getRoleName() {
        return "Mahasiswa";
    }

    @Override
    public String getHalamanUtama() {
        return "/beranda (Katalog Barang Temuan & Laporan Saya)";
    }

    @Override
    public ArrayList<String> getDaftarHakAkses() {
        ArrayList<String> akses = new ArrayList<>();
        akses.add("Melihat katalog barang temuan yang tersedia");
        akses.add("Membuat laporan barang hilang (Lost) & barang temuan (Found)");
        akses.add("Mengajukan klaim barang temuan & mendapatkan kode redeem");
        akses.add("Melaporkan kerusakan fasilitas kampus");
        return akses;
    }

    @Override
    public boolean bisaVerifikasiKlaim() {
        return false;
    }

    @Override
    public boolean bisaKelolaPengguna() {
        return false;
    }
}