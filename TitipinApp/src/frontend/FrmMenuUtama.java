package frontend;

import KatalogPelaporan.CatalogPelaporanGui;
import java.awt.BorderLayout;
import java.awt.Font;
import java.awt.GridLayout;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.SwingConstants;

public class FrmMenuUtama extends JFrame {
    private final JTextField txtNimPetugas;

    public FrmMenuUtama() {
        setTitle("TITIPIN - Sistem Pelaporan Barang Hilang, Temuan & Fasilitas Kampus");
        setSize(680, 420);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(12, 12));

        // Header Judul Aplikasi
        JPanel pnlHeader = new JPanel(new GridLayout(2, 1, 4, 4));
        pnlHeader.setBorder(BorderFactory.createEmptyBorder(16, 16, 4, 16));

        JLabel lblJudul = new JLabel("APLIKASI TERPADU TITIPIN", SwingConstants.CENTER);
        lblJudul.setFont(new Font("SansSerif", Font.BOLD, 20));

        JLabel lblSub = new JLabel("Pilih modul layanan yang ingin dijalankan:", SwingConstants.CENTER);
        lblSub.setFont(new Font("SansSerif", Font.PLAIN, 13));

        pnlHeader.add(lblJudul);
        pnlHeader.add(lblSub);
        add(pnlHeader, BorderLayout.NORTH);

        // Panel 4 Tombol Fitur Utama
        JPanel pnlMenu = new JPanel(new GridLayout(2, 2, 14, 14));
        pnlMenu.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));

        JButton btnAuthRole = buatTombolMenu(
            "1. Autentikasi & Manajemen Role",
            "Login Mahasiswa/Admin/Super Admin & Hak Akses"
        );
        JButton btnKatalog = buatTombolMenu(
            "2. Katalog & Pelaporan",
            "Input & Filter Barang Temuan / Kerusakan Fasilitas"
        );
        JButton btnVerifikasi = buatTombolMenu(
            "3. Verifikasi Klaim Petugas",
            "Cek Tiket, Kode Redeem 5 Karakter & Serah Terima"
        );
        JButton btnAnalitik = buatTombolMenu(
            "4. Analitik, Lokasi & Pengaturan",
            "Statistik Kinerja, Ekspor CSV/HTML & Master Ruang"
        );

        pnlMenu.add(btnAuthRole);
        pnlMenu.add(btnKatalog);
        pnlMenu.add(btnVerifikasi);
        pnlMenu.add(btnAnalitik);
        add(pnlMenu, BorderLayout.CENTER);

        // Footer NIM Petugas Aktif (untuk modul Verifikasi Klaim)
        JPanel pnlFooter = new JPanel(new BorderLayout(8, 0));
        pnlFooter.setBorder(BorderFactory.createEmptyBorder(6, 20, 14, 20));
        pnlFooter.add(new JLabel("NIM Petugas Aktif (Verifikasi Klaim):"), BorderLayout.WEST);
        txtNimPetugas = new JTextField("000000001");
        pnlFooter.add(txtNimPetugas, BorderLayout.CENTER);
        add(pnlFooter, BorderLayout.SOUTH);

        // Aksi memanggil masing-masing JFrame fitur
        btnAuthRole.addActionListener(e -> new FrmAuthRole().setVisible(true));
        btnKatalog.addActionListener(e -> new CatalogPelaporanGui().setVisible(true));
        btnVerifikasi.addActionListener(e -> {
            String nim = txtNimPetugas.getText().trim();
            if (nim.isEmpty()) {
                nim = "000000001";
            }
            new FrmVerifikasiKlaim(nim).setVisible(true);
        });
        btnAnalitik.addActionListener(e -> new FrmAnalitikLokasi().setVisible(true));
    }

    private JButton buatTombolMenu(String judul, String deskripsi) {
        JButton btn = new JButton(
            "<html><center><b>" + judul + "</b><br><small>" + deskripsi + "</small></center></html>"
        );
        btn.setFont(new Font("SansSerif", Font.PLAIN, 13));
        return btn;
    }
}