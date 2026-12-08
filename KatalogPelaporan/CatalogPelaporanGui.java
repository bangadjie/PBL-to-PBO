package KatalogPelaporan;

import java.awt.*;
import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

public class CatalogPelaporanGui extends JFrame {
    private static final String DB_URL = "jdbc:postgresql://localhost:5432/titipin";
    private static final String DB_USER = "hafiz";
    private static final String DB_PASS = "mesebehcupwoi";

    private final DatabaseConnectionFactory connectionFactory;

    private final JComboBox<String> cmbType = new JComboBox<>(new String[]{"BARANG TEMUAN", "FASILITAS"});
    private final JTextField txtId = new JTextField(10);
    private final JTextField txtTitle = new JTextField(16);
    private final JTextField txtLocation = new JTextField(14);
    private final JTextField txtStatus = new JTextField("OPEN", 10);
    private final JTextField txtExtra1 = new JTextField(14); // Pos simpan / Ruang
    private final JTextField txtExtra2 = new JTextField(14); // Kode tiket / Tingkat kerusakan
    private final JLabel lblExtra1 = new JLabel("Pos Simpan:");
    private final JLabel lblExtra2 = new JLabel("Kode Tiket:");

    private final JTextField txtFilterKeyword = new JTextField(12);
    private final JTextField txtFilterStatus = new JTextField(10);
    private final JComboBox<String> cmbExporter = new JComboBox<>(new String[]{"TEXT", "CSV"});

    private final DefaultTableModel tableModel = new DefaultTableModel(
            new Object[]{"ID", "Jenis", "Judul", "Lokasi", "Tanggal", "Status", "Info Tambahan"}, 0
    );
    private final JTable tblCatalog = new JTable(tableModel);
    private final JTextArea txtReportOutput = new JTextArea(10, 60);

    public CatalogPelaporanGui() {
        super("TITIPIN - Modul Katalog & Pelaporan (GUI)");
        this.connectionFactory = new DatabaseConnectionFactory(DB_URL, DB_USER, DB_PASS);

        initSchemaOnce();
        initComponents();
        refreshCatalogTable(null);
    }

    private void initSchemaOnce() {
        try (Connection conn = connectionFactory.getConnection()) {
            JdbcCatalogRepository repo = new JdbcCatalogRepository(conn);
            repo.ensureTableExists();
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this,
                    "Gagal inisialisasi database: " + e.getMessage(),
                    "Error Koneksi", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void initComponents() {
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(980, 680);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(8, 8));

        // Panel atas: Form input item katalog baru
        JPanel formPanel = new JPanel(new GridLayout(4, 4, 6, 6));
        formPanel.setBorder(BorderFactory.createTitledBorder("Tambah Data Katalog"));

        formPanel.add(new JLabel("Jenis Item:"));
        formPanel.add(cmbType);
        formPanel.add(new JLabel("ID:"));
        formPanel.add(txtId);

        formPanel.add(new JLabel("Judul:"));
        formPanel.add(txtTitle);
        formPanel.add(new JLabel("Lokasi:"));
        formPanel.add(txtLocation);

        formPanel.add(new JLabel("Status:"));
        formPanel.add(txtStatus);
        formPanel.add(lblExtra1);
        formPanel.add(txtExtra1);

        formPanel.add(lblExtra2);
        formPanel.add(txtExtra2);

        JButton btnSave = new JButton("Simpan ke DB");
        btnSave.addActionListener(e -> handleSaveItem());
        formPanel.add(btnSave);

        JButton btnRefresh = new JButton("Muat Ulang");
        btnRefresh.addActionListener(e -> refreshCatalogTable(null));
        formPanel.add(btnRefresh);

        cmbType.addActionListener(e -> updateExtraLabels());
        updateExtraLabels();

        // Panel tengah: Tabel katalog + filter & pelaporan
        JPanel centerPanel = new JPanel(new BorderLayout(6, 6));
        centerPanel.setBorder(BorderFactory.createTitledBorder("Daftar Katalog"));
        centerPanel.add(new JScrollPane(tblCatalog), BorderLayout.CENTER);

        JPanel filterReportPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 4));
        filterReportPanel.add(new JLabel("Keyword:"));
        filterReportPanel.add(txtFilterKeyword);
        filterReportPanel.add(new JLabel("Status:"));
        filterReportPanel.add(txtFilterStatus);

        JButton btnFilter = new JButton("Filter Tabel");
        btnFilter.addActionListener(e -> handleFilterTable());
        filterReportPanel.add(btnFilter);

        filterReportPanel.add(new JLabel("Format Laporan:"));
        filterReportPanel.add(cmbExporter);

        JButton btnGenerateReport = new JButton("Buat Laporan");
        btnGenerateReport.addActionListener(e -> handleGenerateReport());
        filterReportPanel.add(btnGenerateReport);

        centerPanel.add(filterReportPanel, BorderLayout.SOUTH);

        // Panel bawah: Hasil laporan
        JPanel reportPanel = new JPanel(new BorderLayout(4, 4));
        reportPanel.setBorder(BorderFactory.createTitledBorder("Output Pelaporan"));
        txtReportOutput.setEditable(false);
        txtReportOutput.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 12));
        reportPanel.add(new JScrollPane(txtReportOutput), BorderLayout.CENTER);

        add(formPanel, BorderLayout.NORTH);
        add(centerPanel, BorderLayout.CENTER);
        add(reportPanel, BorderLayout.SOUTH);
    }

    private void updateExtraLabels() {
        boolean isFacility = "FASILITAS".equals(cmbType.getSelectedItem());
        if (isFacility) {
            lblExtra1.setText("Gedung / Ruang:");
            lblExtra2.setText("Tingkat Kerusakan:");
        } else {
            lblExtra1.setText("Pos Simpan:");
            lblExtra2.setText("Kode Tiket:");
        }
    }

    private void handleSaveItem() {
        String id = txtId.getText().trim();
        String title = txtTitle.getText().trim();
        String location = txtLocation.getText().trim();
        String status = txtStatus.getText().trim();
        String extra1 = txtExtra1.getText().trim();
        String extra2 = txtExtra2.getText().trim();

        if (id.isEmpty() || title.isEmpty() || location.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "ID, Judul, dan Lokasi wajib diisi.",
                    "Validasi", JOptionPane.WARNING_MESSAGE);
            return;
        }

        CatalogItem newItem;
        if ("FASILITAS".equals(cmbType.getSelectedItem())) {
            newItem = new FacilityItem(id, title, location, LocalDate.now(), status, extra1, extra2);
        } else {
            newItem = new LostItem(id, title, location, LocalDate.now(), status, extra1, extra2);
        }

        try (Connection conn = connectionFactory.getConnection()) {
            CatalogService service = new CatalogService(new JdbcCatalogRepository(conn));
            service.addCatalogItem(newItem);
            clearInputForm();
            refreshCatalogTable(null);
            JOptionPane.showMessageDialog(this, "Data berhasil disimpan ke database.");
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this,
                    "Gagal menyimpan data: " + ex.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void handleFilterTable() {
        String kw = txtFilterKeyword.getText().trim();
        String st = txtFilterStatus.getText().trim();

        CatalogFilter filter = buildFilter(kw, st);
        refreshCatalogTable(filter);
    }

    private void handleGenerateReport() {
        String kw = txtFilterKeyword.getText().trim();
        String st = txtFilterStatus.getText().trim();
        CatalogFilter filter = buildFilter(kw, st);

        ReportExporter exporter = "CSV".equals(cmbExporter.getSelectedItem())
                ? new CsvReportExporter()
                : new TextReportExporter();

        try (Connection conn = connectionFactory.getConnection()) {
            CatalogService catalogService = new CatalogService(new JdbcCatalogRepository(conn));
            ReportingService reportingService = new ReportingService(catalogService);

            String reportText = reportingService.generateReport(
                    "Laporan Katalog & Pelaporan TITIPIN",
                    filter,
                    exporter
            );
            txtReportOutput.setText(reportText);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this,
                    "Gagal membuat laporan: " + ex.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private CatalogFilter buildFilter(String keyword, String status) {
        CatalogFilter kwFilter = keyword.isEmpty() ? null : new KeywordCatalogFilter(keyword);
        CatalogFilter stFilter = status.isEmpty() ? null : new StatusCatalogFilter(status);

        if (kwFilter == null && stFilter == null) {
            return null;
        }
        if (kwFilter != null && stFilter == null) {
            return kwFilter;
        }
        if (kwFilter == null) {
            return stFilter;
        }
        return item -> kwFilter.matches(item) && stFilter.matches(item);
    }

    private void refreshCatalogTable(CatalogFilter filter) {
        tableModel.setRowCount(0);
        try (Connection conn = connectionFactory.getConnection()) {
            CatalogService service = new CatalogService(new JdbcCatalogRepository(conn));
            List<CatalogItem> items = service.getCatalog(filter);

            for (CatalogItem item : items) {
                tableModel.addRow(new Object[]{
                        item.getId(),
                        item.getTypeLabel(),
                        item.getTitle(),
                        item.getLocation(),
                        item.getReportedDate(),
                        item.getStatus(),
                        item.getExtraInfo()
                });
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this,
                    "Gagal memuat katalog: " + ex.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void clearInputForm() {
        txtId.setText("");
        txtTitle.setText("");
        txtLocation.setText("");
        txtStatus.setText("OPEN");
        txtExtra1.setText("");
        txtExtra2.setText("");
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception ignored) {
            }
            new CatalogPelaporanGui().setVisible(true);
        });
    }
}