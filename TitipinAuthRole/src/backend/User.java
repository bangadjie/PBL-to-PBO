package backend;

import java.util.ArrayList;

public abstract class User {
    private String nim;
    private String username;
    private String namaLengkap;
    private String email;
    private String passwordHash;
    private String jurusan;
    private String kelas;
    private String noTelepon;
    private String statusAkun;

    public User(String nim, String username, String namaLengkap, String email, String statusAkun) {
        this.nim = nim;
        this.username = username;
        this.namaLengkap = namaLengkap;
        this.email = email;
        this.statusAkun = (statusAkun == null || statusAkun.isEmpty()) ? "Aktif" : statusAkun;
    }

    public String getNim() { return nim; }
    public String getUsername() { return username; }
    public String getNamaLengkap() { return namaLengkap; }
    public String getEmail() { return email; }
    public String getPasswordHash() { return passwordHash; }
    public String getJurusan() { return jurusan; }
    public String getKelas() { return kelas; }
    public String getNoTelepon() { return noTelepon; }
    public String getStatusAkun() { return statusAkun; }

    public void setNim(String nim) { this.nim = nim; }
    public void setUsername(String username) { this.username = username; }
    public void setNamaLengkap(String namaLengkap) { this.namaLengkap = namaLengkap; }
    public void setEmail(String email) { this.email = email; }
    public void setPasswordHash(String passwordHash) { this.passwordHash = passwordHash; }
    public void setJurusan(String jurusan) { this.jurusan = jurusan; }
    public void setKelas(String kelas) { this.kelas = kelas; }
    public void setNoTelepon(String noTelepon) { this.noTelepon = noTelepon; }
    public void setStatusAkun(String statusAkun) { this.statusAkun = statusAkun; }

    public boolean isAktif() {
        return "Aktif".equals(this.statusAkun);
    }

    // Method abstrak & polimorfik: perilaku berbeda tiap peran tanpa if/switch
    public abstract String getRoleName();
    public abstract String getHalamanUtama();
    public abstract ArrayList<String> getDaftarHakAkses();
    public abstract boolean bisaVerifikasiKlaim();
    public abstract boolean bisaKelolaPengguna();
}