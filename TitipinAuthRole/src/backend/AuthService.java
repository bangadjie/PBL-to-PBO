package backend;

import java.util.ArrayList;

public class AuthService {
    private UserRepository repository;
    private PasswordHasher hasher;

    // DIP: Bergantung pada interface UserRepository & PasswordHasher
    public AuthService(UserRepository repository, PasswordHasher hasher) {
        this.repository = repository;
        this.hasher = hasher;
    }

    public User login(String email, String rawPassword) throws AuthException {
        if (email == null || email.trim().isEmpty() || rawPassword == null || rawPassword.isEmpty()) {
            throw new AuthException("Email dan password wajib diisi.");
        }

        User user = repository.findByEmail(email.trim());
        if (user == null || !hasher.verify(rawPassword, user.getPasswordHash())) {
            throw new AuthException("Email atau password salah.");
        }

        if (!user.isAktif()) {
            throw new AuthException("Akun kamu sedang ditangguhkan. Hubungi Super Admin.");
        }

        return user;
    }

    public User registerMahasiswa(String nim, String username, String namaLengkap,
                                  String email, String rawPassword, String jurusan, String kelas)
            throws AuthException {
        if (nim == null || nim.trim().isEmpty() || namaLengkap == null || namaLengkap.trim().isEmpty()
                || email == null || email.trim().isEmpty()) {
            throw new AuthException("NIM, nama lengkap, dan email wajib diisi.");
        }
        if (rawPassword == null || rawPassword.length() < 8) {
            throw new AuthException("Password minimal 8 karakter.");
        }
        if (repository.existsNim(nim)) {
            throw new AuthException("NIM sudah terdaftar.");
        }
        if (repository.existsEmail(email)) {
            throw new AuthException("Email sudah terdaftar.");
        }

        Mahasiswa mhs = new Mahasiswa(
            nim.trim(),
            (username == null || username.trim().isEmpty()) ? nim.trim() : username.trim(),
            namaLengkap.trim(),
            email.trim(),
            "Aktif"
        );
        mhs.setPasswordHash(hasher.hash(rawPassword));
        mhs.setJurusan(jurusan);
        mhs.setKelas(kelas);

        repository.save(mhs);
        return mhs;
    }

    public ArrayList<User> daftarPengguna() {
        return repository.findAll();
    }

    public void ubahRoleDanStatus(User aktor, String targetNim, String roleBaru, String statusBaru)
            throws AuthException {
        if (aktor == null || !aktor.bisaKelolaPengguna()) {
            throw new AuthException("Akses ditolak: hanya Super Admin yang boleh mengubah peran pengguna.");
        }
        if (aktor.getNim().equals(targetNim) && !aktor.getRoleName().equals(roleBaru)) {
            throw new AuthException("Kamu tidak dapat mengubah peran akunmu sendiri.");
        }
        if (repository.findByNim(targetNim) == null) {
            throw new AuthException("Pengguna target tidak ditemukan.");
        }

        repository.updateRoleAndStatus(targetNim, roleBaru, statusBaru);
    }
}