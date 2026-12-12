package backend;

import java.util.ArrayList;

public class Admin extends User {
    public Admin(String nim, String username, String namaLengkap, String email, String statusAkun) {
        super(nim, username, namaLengkap, email, statusAkun);
    }

    @Override
    public String getRoleName() {
        return "Admin";
    }

    @Override
    public String getHalamanUtama() {
        return "/verifikasi (Loket Verifikasi Klaim & Moderasi Barang)";
    }

    @Override
    public ArrayList<String> getDaftarHakAkses() {
        ArrayList<String> akses = new ArrayList<>();
        akses.add("Memverifikasi tiket klaim & kode redeem 5 karakter");
        akses.add("Menyetujui serah terima atau menolak klaim barang");
        akses.add("Memoderasi laporan barang masuk menjadi Tersedia");
        akses.add("Memperbarui status perbaikan kerusakan fasilitas");
        return akses;
    }

    @Override
    public boolean bisaVerifikasiKlaim() {
        return true;
    }

    @Override
    public boolean bisaKelolaPengguna() {
        return false;
    }
}