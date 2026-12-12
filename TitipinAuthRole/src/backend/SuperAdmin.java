package backend;

import java.util.ArrayList;

public class SuperAdmin extends User {
    public SuperAdmin(String nim, String username, String namaLengkap, String email, String statusAkun) {
        super(nim, username, namaLengkap, email, statusAkun);
    }

    @Override
    public String getRoleName() {
        return "Super Admin";
    }

    @Override
    public String getHalamanUtama() {
        return "/admin/pengguna (Dasbor Penuh & Manajemen Hak Akses)";
    }

    @Override
    public ArrayList<String> getDaftarHakAkses() {
        ArrayList<String> akses = new ArrayList<>();
        akses.add("Seluruh hak akses Petugas / Admin loket");
        akses.add("Menambahkan akun pengguna baru (Mahasiswa / Admin / Super Admin)");
        akses.add("Mengubah peran (role) pengguna");
        akses.add("Menangguhkan atau mengaktifkan kembali akun pengguna");
        return akses;
    }

    @Override
    public boolean bisaVerifikasiKlaim() {
        return true;
    }

    @Override
    public boolean bisaKelolaPengguna() {
        return true;
    }
}