package frontend;

import backend.*;
import java.awt.BorderLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;

public class FrmAuthRole extends JFrame {
    private AuthService authService;
    private User currentUser;

    // Panel Login & Info Sesi Polimorfik
    private JTextField txtLoginEmail;
    private JPasswordField txtLoginPassword;
    private JButton btnLogin;
    private JButton btnLogout;
    private JLabel lblSesiAktif;
    private JTextArea txtHakAkses;

    // Panel Registrasi Mahasiswa
    private JTextField txtRegNim;
    private JTextField txtRegNama;
    private JTextField txtRegEmail;
    private JPasswordField txtRegPassword;
    private JTextField txtRegJurusan;
    private JTextField txtRegKelas;
    private JButton btnRegister;

    // Panel Manajemen Role (Khusus Super Admin)
    private JTextField txtTargetNim;
    private JComboBox<String> cmbRole;
    private JComboBox<String> cmbStatusAkun;
    private JButton btnSimpanRole;
    private JTable tblUsers;

    public FrmAuthRole() {
        this.authService = new AuthService(
            new PostgresUserRepository(),
            new Sha256PasswordHasher()
        );

        initComponents();
        setLocationRelativeTo(null);
        perbaruiTampilanSesi();
        tampilkanData();
    }

    private void initComponents() {
        setTitle("TITIPIN - Modul Pengguna, Autentikasi & Hak Akses Role");
        setSize(980, 650);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLayout(new BorderLayout(10, 10));

        // --- BAGIAN ATAS: LOGIN & REGISTRASI BERDAMPINGAN ---
        JPanel pnlAtas = new JPanel(new GridLayout(1, 2, 12, 0));
        pnlAtas.setBorder(BorderFactory.createEmptyBorder(10, 10, 0, 10));

        // 1. Form Login + Info Hak Akses Polimorfik
        JPanel pnlLogin = new JPanel(new BorderLayout(6, 6));
        pnlLogin.setBorder(BorderFactory.createTitledBorder("1. Autentikasi & Cek Hak Akses Peran"));

        JPanel pnlFormLogin = new JPanel(new GridLayout(3, 2, 6, 6));
        txtLoginEmail = new JTextField("super@titipin.ac.id");
        txtLoginPassword = new JPasswordField("super123");
        btnLogin = new JButton("Masuk (Login)");
        btnLogout = new JButton("Keluar (Logout)");

        pnlFormLogin.add(new JLabel("Email Kampus:"));
        pnlFormLogin.add(txtLoginEmail);
        pnlFormLogin.add(new JLabel("Password:"));
        pnlFormLogin.add(txtLoginPassword);
        pnlFormLogin.add(btnLogout);
        pnlFormLogin.add(btnLogin);

        lblSesiAktif = new JLabel("Status Sesi: Belum Login");
        lblSesiAktif.setFont(lblSesiAktif.getFont().deriveFont(Font.BOLD));

        txtHakAkses = new JTextArea(5, 25);
        txtHakAkses.setEditable(false);

        JPanel pnlSesi = new JPanel(new BorderLayout(4, 4));
        pnlSesi.add(lblSesiAktif, BorderLayout.NORTH);
        pnlSesi.add(new JScrollPane(txtHakAkses), BorderLayout.CENTER);

        pnlLogin.add(pnlFormLogin, BorderLayout.NORTH);
        pnlLogin.add(pnlSesi, BorderLayout.CENTER);

        // 2. Form Registrasi Mahasiswa Baru
        JPanel pnlReg = new JPanel(new GridLayout(7, 2, 6, 6));
        pnlReg.setBorder(BorderFactory.createTitledBorder("2. Registrasi Akun Mahasiswa Baru"));

        txtRegNim = new JTextField();
        txtRegNama = new JTextField();
        txtRegEmail = new JTextField();
        txtRegPassword = new JPasswordField();
        txtRegJurusan = new JTextField("Teknologi Informasi");
        txtRegKelas = new JTextField("TI-2G");
        btnRegister = new JButton("Daftar Mahasiswa");

        pnlReg.add(new JLabel("NIM:"));
        pnlReg.add(txtRegNim);
        pnlReg.add(new JLabel("Nama Lengkap:"));
        pnlReg.add(txtRegNama);
        pnlReg.add(new JLabel("Email:"));
        pnlReg.add(txtRegEmail);
        pnlReg.add(new JLabel("Password (Min. 8):"));
        pnlReg.add(txtRegPassword);
        pnlReg.add(new JLabel("Jurusan:"));
        pnlReg.add(txtRegJurusan);
        pnlReg.add(new JLabel("Kelas:"));
        pnlReg.add(txtRegKelas);
        pnlReg.add(new JLabel(""));
        pnlReg.add(btnRegister);

        pnlAtas.add(pnlLogin);
        pnlAtas.add(pnlReg);
        add(pnlAtas, BorderLayout.NORTH);

        // --- BAGIAN BAWAH: MANAJEMEN ROLE (SUPER ADMIN) & TABEL PENGGUNA ---
        JPanel pnlBawah = new JPanel(new BorderLayout(6, 6));
        pnlBawah.setBorder(BorderFactory.createTitledBorder("3. Manajemen Pengguna & Role (Khusus Super Admin)"));

        JPanel pnlEditRole = new JPanel(new GridLayout(1, 7, 6, 6));
        txtTargetNim = new JTextField();
        txtTargetNim.setEnabled(false);
        cmbRole = new JComboBox<>(new String[]{"Mahasiswa", "Admin", "Super Admin"});
        cmbStatusAkun = new JComboBox<>(new String[]{"Aktif", "Ditangguhkan"});
        btnSimpanRole = new JButton("Ubah Role / Status");

        pnlEditRole.add(new JLabel("NIM Terpilih:"));
        pnlEditRole.add(txtTargetNim);
        pnlEditRole.add(new JLabel("Peran (Role):"));
        pnlEditRole.add(cmbRole);
        pnlEditRole.add(new JLabel("Status Akun:"));
        pnlEditRole.add(cmbStatusAkun);
        pnlEditRole.add(btnSimpanRole);

        tblUsers = new JTable();
        pnlBawah.add(pnlEditRole, BorderLayout.NORTH);
        pnlBawah.add(new JScrollPane(tblUsers), BorderLayout.CENTER);
        add(pnlBawah, BorderLayout.CENTER);

        // --- EVENT LISTENERS ---
        btnLogin.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent evt) {
                btnLoginActionPerformed(evt);
            }
        });

        btnLogout.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent evt) {
                currentUser = null;
                perbaruiTampilanSesi();
            }
        });

        btnRegister.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent evt) {
                btnRegisterActionPerformed(evt);
            }
        });

        btnSimpanRole.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent evt) {
                btnSimpanRoleActionPerformed(evt);
            }
        });

        tblUsers.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent evt) {
                int row = tblUsers.getSelectedRow();
                if (row >= 0) {
                    txtTargetNim.setText(tblUsers.getValueAt(row, 0).toString());
                    cmbRole.setSelectedItem(tblUsers.getValueAt(row, 3).toString());
                    cmbStatusAkun.setSelectedItem(tblUsers.getValueAt(row, 4).toString());
                }
            }
        });
    }

    // Polimorfisme: seluruh informasi perilaku diambil langsung dari objek User tanpa if/switch role
    private void perbaruiTampilanSesi() {
        if (currentUser == null) {
            lblSesiAktif.setText("Status Sesi: Belum Login");
            txtHakAkses.setText("Silakan login menggunakan akun Mahasiswa, Admin, atau Super Admin\n" +
                                "untuk melihat perbedaan hak akses secara polimorfik.");
            btnSimpanRole.setEnabled(false);
            cmbRole.setEnabled(false);
            cmbStatusAkun.setEnabled(false);
            return;
        }

        lblSesiAktif.setText("Login sebagai: " + currentUser.getNamaLengkap() +
                             " [" + currentUser.getRoleName() + "]");

        StringBuilder sb = new StringBuilder();
        sb.append("Halaman Utama : ").append(currentUser.getHalamanUtama()).append("\n");
        sb.append("Verifikasi Klaim : ").append(currentUser.bisaVerifikasiKlaim() ? "DIIZINKAN" : "TIDAK DIIZINKAN").append("\n");
        sb.append("Kelola Pengguna : ").append(currentUser.bisaKelolaPengguna() ? "DIIZINKAN" : "TIDAK DIIZINKAN").append("\n");
        sb.append("Daftar Hak Akses:\n");
        for (String hak : currentUser.getDaftarHakAkses()) {
            sb.append(" - ").append(hak).append("\n");
        }
        txtHakAkses.setText(sb.toString());

        // Kontrol akses tombol ditentukan oleh method polimorfik bisaKelolaPengguna()
        boolean bolehKelola = currentUser.bisaKelolaPengguna();
        btnSimpanRole.setEnabled(bolehKelola);
        cmbRole.setEnabled(bolehKelola);
        cmbStatusAkun.setEnabled(bolehKelola);
    }

    private void tampilkanData() {
        try {
            ArrayList<User> list = authService.daftarPengguna();
            String[] kolom = {"NIM", "Nama Lengkap", "Email", "Role", "Status Akun", "Jurusan / Kelas"};
            DefaultTableModel model = new DefaultTableModel(kolom, 0) {
                @Override
                public boolean isCellEditable(int row, int column) {
                    return false;
                }
            };

            for (User u : list) {
                String infoKelas = (u.getJurusan() == null ? "-" : u.getJurusan()) + " / " +
                                   (u.getKelas() == null ? "-" : u.getKelas());
                model.addRow(new Object[]{
                    u.getNim(),
                    u.getNamaLengkap(),
                    u.getEmail(),
                    u.getRoleName(),
                    u.getStatusAkun(),
                    infoKelas
                });
            }
            tblUsers.setModel(model);
        } catch (RuntimeException ex) {
            JOptionPane.showMessageDialog(this, "Gagal memuat tabel pengguna: " + ex.getMessage());
        }
    }

    private void btnLoginActionPerformed(ActionEvent evt) {
        try {
            String email = txtLoginEmail.getText();
            String password = new String(txtLoginPassword.getPassword());
            currentUser = authService.login(email, password);
            perbaruiTampilanSesi();
            JOptionPane.showMessageDialog(this, "Selamat datang, " + currentUser.getNamaLengkap() +
                    " (" + currentUser.getRoleName() + ")!");
        } catch (AuthException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage());
        } catch (RuntimeException ex) {
            JOptionPane.showMessageDialog(this, "Kesalahan database: " + ex.getMessage());
        }
    }

    private void btnRegisterActionPerformed(ActionEvent evt) {
        try {
            User baru = authService.registerMahasiswa(
                txtRegNim.getText(),
                txtRegNim.getText(),
                txtRegNama.getText(),
                txtRegEmail.getText(),
                new String(txtRegPassword.getPassword()),
                txtRegJurusan.getText(),
                txtRegKelas.getText()
            );
            JOptionPane.showMessageDialog(this, "Akun Mahasiswa " + baru.getNamaLengkap() + " berhasil dibuat.");
            txtRegNim.setText("");
            txtRegNama.setText("");
            txtRegEmail.setText("");
            txtRegPassword.setText("");
            tampilkanData();
        } catch (AuthException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage());
        } catch (RuntimeException ex) {
            JOptionPane.showMessageDialog(this, "Kesalahan database: " + ex.getMessage());
        }
    }

    private void btnSimpanRoleActionPerformed(ActionEvent evt) {
        if (txtTargetNim.getText().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Klik salah satu pengguna di tabel terlebih dahulu.");
            return;
        }
        try {
            String nim = txtTargetNim.getText();
            String roleBaru = cmbRole.getSelectedItem().toString();
            String statusBaru = cmbStatusAkun.getSelectedItem().toString();
            authService.ubahRoleDanStatus(currentUser, nim, roleBaru, statusBaru);
            JOptionPane.showMessageDialog(this, "Peran & status akun NIM " + nim + " berhasil diperbarui.");
            tampilkanData();
        } catch (AuthException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage());
        } catch (RuntimeException ex) {
            JOptionPane.showMessageDialog(this, "Kesalahan database: " + ex.getMessage());
        }
    }
}