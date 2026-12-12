package frontend;

import backend.AnalitikLokasiException;
import backend.AnalitikLokasiService;
import backend.CsvReportExporter;
import backend.HtmlReportExporter;
import backend.Lokasi;
import backend.LokasiKriteria;
import backend.LokasiUrutLantai;
import backend.LokasiUrutTemuan;
import backend.Pengaturan;
import backend.PostgresAnalitikLokasiRepository;
import backend.ReportExporter;
import backend.StatistikRingkasan;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.io.File;
import java.util.ArrayList;
import java.util.Map;
import javax.swing.BorderFactory;  
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFileChooser;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;

public class FrmAnalitikLokasi extends JFrame {
    private final AnalitikLokasiService service;

    private JLabel lblTotalLaporan, lblPersenSelesai, lblDalamProses, lblKlaimPending, lblTotalPengguna;
    private JTable tblKategori;
    private DefaultTableModel modelKategori;
    private JButton btnRefreshAnalitik, btnEksporCsv, btnEksporHtml;

    private JTextField txtIdLokasi, txtNamaLokasi, txtGedung, txtCariLokasi;
    private JComboBox<String> cmbModeUrut;
    private JButton btnSimpanLokasi, btnBaruLokasi, btnNonaktifLokasi, btnFilterLokasi;
    private JTable tblLokasi;
    private DefaultTableModel modelLokasi;

    private JTextField txtNamaAplikasi, txtRetensiHari, txtTargetSelesai;
    private JComboBox<String> cmbNotifikasi;
    private JButton btnSimpanPengaturan;

    public FrmAnalitikLokasi() {
        this.service = new AnalitikLokasiService(new PostgresAnalitikLokasiRepository());
        initComponents();
        setLocationRelativeTo(null);
        muatAnalitik();
        kosongkanFormLokasi();
        muatTabelLokasi();
        muatPengaturan();
    }

    private void initComponents() {
        setTitle("TITIPIN - Modul Analitik, Lokasi & Pengaturan");
        setSize(900, 600);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("Analitik & Ekspor", buatPanelAnalitik());
        tabs.addTab("Master Lokasi", buatPanelLokasi());
        tabs.addTab("Pengaturan Sistem", buatPanelPengaturan());

        add(tabs, BorderLayout.CENTER);
    }

    private JPanel buatPanelAnalitik() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

        JPanel gridRingkasan = new JPanel(new GridLayout(1, 5, 10, 10));
        lblTotalLaporan = buatKartuStat(gridRingkasan, "Total Laporan");
        lblPersenSelesai = buatKartuStat(gridRingkasan, "% Selesai");
        lblDalamProses = buatKartuStat(gridRingkasan, "Dalam Proses");
        lblKlaimPending = buatKartuStat(gridRingkasan, "Klaim Pending");
        lblTotalPengguna = buatKartuStat(gridRingkasan, "Total Pengguna");

        modelKategori = new DefaultTableModel(new Object[]{"Kategori", "Jumlah Laporan"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        tblKategori = new JTable(modelKategori);
        JScrollPane scrollKategori = new JScrollPane(tblKategori);
        scrollKategori.setBorder(BorderFactory.createTitledBorder("Rekap Laporan per Kategori"));

        JPanel panelTombol = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 4));
        btnRefreshAnalitik = new JButton("Muat Ulang Statistik");
        btnEksporCsv = new JButton("Ekspor Laporan ke CSV");
        btnEksporHtml = new JButton("Ekspor Laporan ke HTML");

        btnRefreshAnalitik.addActionListener(e -> muatAnalitik());
        btnEksporCsv.addActionListener(e -> eksporDengan(new CsvReportExporter()));
        btnEksporHtml.addActionListener(e -> eksporDengan(new HtmlReportExporter()));

        panelTombol.add(btnRefreshAnalitik);
        panelTombol.add(btnEksporCsv);
        panelTombol.add(btnEksporHtml);

        panel.add(gridRingkasan, BorderLayout.NORTH);
        panel.add(scrollKategori, BorderLayout.CENTER);
        panel.add(panelTombol, BorderLayout.SOUTH);
        return panel;
    }

    private JLabel buatKartuStat(JPanel parent, String judul) {
        JPanel kartu = new JPanel(new BorderLayout(4, 4));
        kartu.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createEtchedBorder(),
                BorderFactory.createEmptyBorder(8, 8, 8, 8)
        ));
        JLabel lblJudul = new JLabel(judul);
        lblJudul.setFont(new Font("SansSerif", Font.PLAIN, 12));
        JLabel lblNilai = new JLabel("0");
        lblNilai.setFont(new Font("SansSerif", Font.BOLD, 16));
        kartu.add(lblJudul, BorderLayout.NORTH);
        kartu.add(lblNilai, BorderLayout.CENTER);
        parent.add(kartu);
        return lblNilai;
    }

    private JPanel buatPanelLokasi() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

        JPanel panelAtas = new JPanel(new BorderLayout(8, 8));

        JPanel form = new JPanel(new GridLayout(2, 4, 8, 8));
        form.setBorder(BorderFactory.createTitledBorder("Form Master Lokasi"));

        txtIdLokasi = new JTextField();
        txtIdLokasi.setEditable(false);
        txtNamaLokasi = new JTextField();
        txtGedung = new JTextField();

        form.add(new JLabel("ID Lokasi:"));
        form.add(txtIdLokasi);
        form.add(new JLabel("Nama Ruangan / Lokasi:"));
        form.add(txtNamaLokasi);
        form.add(new JLabel("Gedung / Lantai:"));
        form.add(txtGedung);

        JPanel aksiForm = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 0));
        btnBaruLokasi = new JButton("Baru");
        btnSimpanLokasi = new JButton("Simpan");
        btnNonaktifLokasi = new JButton("Nonaktifkan");

        btnBaruLokasi.addActionListener(e -> kosongkanFormLokasi());
        btnSimpanLokasi.addActionListener(e -> simpanLokasi());
        btnNonaktifLokasi.addActionListener(e -> nonaktifkanLokasi());

        aksiForm.add(btnBaruLokasi);
        aksiForm.add(btnSimpanLokasi);
        aksiForm.add(btnNonaktifLokasi);
        form.add(new JLabel(""));
        form.add(aksiForm);

        JPanel filterPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        filterPanel.setBorder(BorderFactory.createTitledBorder("Pencarian & Pengurutan Polimorfik"));
        txtCariLokasi = new JTextField(18);
        cmbModeUrut = new JComboBox<>(new String[]{
                "Urut Lantai / Gedung",
                "Titik Rawan (Barang Temuan Terbanyak)"
        });
        btnFilterLokasi = new JButton("Cari & Urutkan");
        btnFilterLokasi.addActionListener(e -> muatTabelLokasi());

        filterPanel.add(new JLabel("Kata Kunci:"));
        filterPanel.add(txtCariLokasi);
        filterPanel.add(new JLabel("Mode Urut:"));
        filterPanel.add(cmbModeUrut);
        filterPanel.add(btnFilterLokasi);

        panelAtas.add(form, BorderLayout.NORTH);
        panelAtas.add(filterPanel, BorderLayout.SOUTH);

        modelLokasi = new DefaultTableModel(
                new Object[]{"ID", "Nama Lokasi", "Gedung / Lantai", "Dipakai Laporan", "Barang Temuan"}, 0
        ) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        tblLokasi = new JTable(modelLokasi);
        tblLokasi.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                int baris = tblLokasi.getSelectedRow();
                if (baris >= 0) {
                    txtIdLokasi.setText(String.valueOf(modelLokasi.getValueAt(baris, 0)));
                    txtNamaLokasi.setText(String.valueOf(modelLokasi.getValueAt(baris, 1)));
                    txtGedung.setText(String.valueOf(modelLokasi.getValueAt(baris, 2)));
                }
            }
        });

        panel.add(panelAtas, BorderLayout.NORTH);
        panel.add(new JScrollPane(tblLokasi), BorderLayout.CENTER);
        return panel;
    }

    private JPanel buatPanelPengaturan() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JPanel form = new JPanel(new GridLayout(4, 2, 10, 12));
        form.setBorder(BorderFactory.createTitledBorder("Konfigurasi Sistem TITIPIN"));

        txtNamaAplikasi = new JTextField();
        txtRetensiHari = new JTextField();
        txtTargetSelesai = new JTextField();
        cmbNotifikasi = new JComboBox<>(new String[]{"Aktif", "Nonaktif"});

        form.add(new JLabel("Nama Aplikasi:"));
        form.add(txtNamaAplikasi);
        form.add(new JLabel("Batas Retensi Penyimpanan (Hari):"));
        form.add(txtRetensiHari);
        form.add(new JLabel("Target Penyelesaian (%):"));
        form.add(txtTargetSelesai);
        form.add(new JLabel("Notifikasi Email:"));
        form.add(cmbNotifikasi);

        btnSimpanPengaturan = new JButton("Simpan Pengaturan");
        btnSimpanPengaturan.addActionListener(e -> simpanPengaturan());

        JPanel bawah = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        bawah.add(btnSimpanPengaturan);

        panel.add(form, BorderLayout.NORTH);
        panel.add(bawah, BorderLayout.SOUTH);
        return panel;
    }

    private LokasiKriteria buatKriteriaAktif() {
        String keyword = txtCariLokasi.getText();
        int idx = cmbModeUrut.getSelectedIndex();
        if (idx == 1) {
            return new LokasiUrutTemuan(keyword);
        }
        return new LokasiUrutLantai(keyword);
    }

    private void muatAnalitik() {
        try {
            StatistikRingkasan stat = service.ambilStatistik();
            lblTotalLaporan.setText(String.valueOf(stat.getTotalLaporan()));
            lblPersenSelesai.setText(stat.getPersentaseSelesai() + "% / " + stat.getTargetSelesai() + "%");
            lblDalamProses.setText(String.valueOf(stat.getDalamProses()));
            lblKlaimPending.setText(String.valueOf(stat.getKlaimPending()));
            lblTotalPengguna.setText(String.valueOf(stat.getTotalPengguna()));

            modelKategori.setRowCount(0);
            for (Map.Entry<String, Integer> entry : stat.getLaporanPerKategori().entrySet()) {
                modelKategori.addRow(new Object[]{entry.getKey(), entry.getValue()});
            }
        } catch (RuntimeException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Galat Analitik", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void eksporDengan(ReportExporter exporter) {
        JFileChooser chooser = new JFileChooser();
        chooser.setSelectedFile(new File("laporan_titipin." + exporter.getEkstensi()));
        int hasil = chooser.showSaveDialog(this);
        if (hasil == JFileChooser.APPROVE_OPTION) {
            try {
                File tersimpan = service.eksporLaporan(exporter, chooser.getSelectedFile(), buatKriteriaAktif());
                JOptionPane.showMessageDialog(
                        this,
                        "Laporan " + exporter.getNamaFormat() + " berhasil disimpan ke:\n" + tersimpan.getAbsolutePath(),
                        "Ekspor Berhasil",
                        JOptionPane.INFORMATION_MESSAGE
                );
            } catch (AnalitikLokasiException | RuntimeException ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage(), "Galat Ekspor", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void kosongkanFormLokasi() {
        txtIdLokasi.setText("0");
        txtNamaLokasi.setText("");
        txtGedung.setText("");
        tblLokasi.clearSelection();
    }

    private void muatTabelLokasi() {
        try {
            ArrayList<Lokasi> daftar = service.daftarLokasi(buatKriteriaAktif());
            modelLokasi.setRowCount(0);
            for (Lokasi lok : daftar) {
                modelLokasi.addRow(new Object[]{
                        lok.getIdLokasi(),
                        lok.getNamaLokasi(),
                        lok.getGedung(),
                        lok.getTotalPemakaian(),
                        lok.getJumlahTemuan()
                });
            }
        } catch (RuntimeException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Galat Lokasi", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void simpanLokasi() {
        try {
            int id = txtIdLokasi.getText().trim().isEmpty() ? 0 : Integer.parseInt(txtIdLokasi.getText().trim());
            service.simpanLokasi(id, txtNamaLokasi.getText(), txtGedung.getText());
            kosongkanFormLokasi();
            muatTabelLokasi();
            JOptionPane.showMessageDialog(this, "Data lokasi berhasil disimpan.");
        } catch (AnalitikLokasiException | RuntimeException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Validasi / Galat", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void nonaktifkanLokasi() {
        try {
            int id = txtIdLokasi.getText().trim().isEmpty() ? 0 : Integer.parseInt(txtIdLokasi.getText().trim());
            if (id <= 0) {
                JOptionPane.showMessageDialog(this, "Pilih lokasi pada tabel terlebih dahulu.");
                return;
            }
            service.nonaktifkanLokasi(id);
            kosongkanFormLokasi();
            muatTabelLokasi();
            JOptionPane.showMessageDialog(this, "Lokasi berhasil dinonaktifkan.");
        } catch (AnalitikLokasiException | RuntimeException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Tidak Dapat Menonaktifkan", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void muatPengaturan() {
        try {
            Pengaturan peng = service.ambilPengaturan();
            txtNamaAplikasi.setText(peng.getNamaAplikasi());
            txtRetensiHari.setText(String.valueOf(peng.getRetensiHari()));
            txtTargetSelesai.setText(String.valueOf(peng.getTargetSelesai()));
            cmbNotifikasi.setSelectedItem(peng.getNotifikasiEmail());
        } catch (RuntimeException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Galat Pengaturan", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void simpanPengaturan() {
        try {
            service.simpanPengaturan(
                    txtNamaAplikasi.getText(),
                    txtRetensiHari.getText(),
                    txtTargetSelesai.getText(),
                    String.valueOf(cmbNotifikasi.getSelectedItem())
            );
            JOptionPane.showMessageDialog(this, "Pengaturan sistem berhasil disimpan.");
        } catch (AnalitikLokasiException | RuntimeException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Validasi Pengaturan", JOptionPane.WARNING_MESSAGE);
        }
    }
}
